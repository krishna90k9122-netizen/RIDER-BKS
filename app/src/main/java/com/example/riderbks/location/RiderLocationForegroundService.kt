package com.example.riderbks.location

import android.Manifest
import android.annotation.SuppressLint
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.core.location.LocationCompat
import com.example.riderbks.network.LocationUpdateRequest
import com.example.riderbks.network.RiderNetworkClient
import com.example.riderbks.network.RiderSessionPreferences
import com.example.riderbks.notifications.RiderNotificationManager
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RiderLiveGps(
    val lat: Double,
    val lng: Double,
    val heading: Float = 0f,
    val speedKmh: Float = 0f
)

/**
 * In-process live GPS bus allowing RiderViewModel & ActiveTripScreen to observe
 * real non-mock coordinates pushed by RiderLocationForegroundService.
 */
object RiderLocationBus {
    private val _latestLocation = MutableStateFlow<RiderLiveGps?>(null)
    val latestLocation: StateFlow<RiderLiveGps?> = _latestLocation.asStateFlow()

    fun publish(gps: RiderLiveGps) {
        _latestLocation.value = gps
    }
}

/**
 * Background GPS tracking foreground service.
 * - Idle online interval: 15s
 * - Active trip interval: 5s (or 15m movement)
 * - Uses START_STICKY with persistent notification
 * - Blocks mock / spoofed GPS coordinates via LocationCompat.isMock()
 */
class RiderLocationForegroundService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var fusedClient: FusedLocationProviderClient
    private lateinit var prefs: RiderSessionPreferences

    private var activeOrderId: String? = null
    private var activeOrderCode: String? = null

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val location = result.lastLocation ?: return

            // Mock GPS / spoofing guard
            if (LocationCompat.isMock(location)) {
                Log.w(TAG, "Mock location detected and rejected.")
                return
            }

            val speedKmh = (location.speed * 3.6f).coerceAtLeast(0f)
            val heading = if (location.hasBearing()) location.bearing else 0f

            // Stream live GPS straight into UI state
            RiderLocationBus.publish(
                RiderLiveGps(
                    lat = location.latitude,
                    lng = location.longitude,
                    heading = heading,
                    speedKmh = speedKmh
                )
            )

            if (prefs.riderToken.isNullOrBlank()) {
                return
            }

            scope.launch {
                try {
                    RiderNetworkClient.service().pushLocation(
                        LocationUpdateRequest(
                            lat = location.latitude,
                            lng = location.longitude,
                            heading = heading,
                            speedKmh = speedKmh,
                            orderId = activeOrderId
                        )
                    )
                } catch (e: Exception) {
                    // Silent fail on transient 4G drops per production guidelines
                    Log.d(TAG, "Location push skipped: ${e.message}")
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        fusedClient = LocationServices.getFusedLocationProviderClient(this)
        prefs = RiderSessionPreferences(this)
        RiderNetworkClient.configure(prefs.apiBaseUrl) { prefs.riderToken }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopLocationUpdates()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            else -> {
                if (!hasLocationPermission(this)) {
                    Log.w(TAG, "Skipping foreground location service: location permission not granted.")
                    stopSelf()
                    return START_NOT_STICKY
                }
                activeOrderId = intent?.getStringExtra(EXTRA_ORDER_ID)
                activeOrderCode = intent?.getStringExtra(EXTRA_ORDER_CODE)
                val started = startForegroundWithNotification()
                if (!started) {
                    stopSelf()
                    return START_NOT_STICKY
                }
                restartLocationUpdates()
            }
        }
        return START_STICKY
    }

    private fun startForegroundWithNotification(): Boolean {
        val notification = RiderNotificationManager.buildOnlineNotification(
            context = this,
            activeOrderCode = activeOrderCode
        )
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    RiderNotificationManager.NOTIFICATION_ID_ONLINE,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
                )
            } else {
                startForeground(RiderNotificationManager.NOTIFICATION_ID_ONLINE, notification)
            }
            true
        } catch (e: Exception) {
            // Prevents fatal SecurityException / ForegroundServiceStartNotAllowedException on Android 14+
            Log.e(TAG, "Could not enter foreground mode: ${e.message}")
            false
        }
    }

    @SuppressLint("MissingPermission")
    private fun restartLocationUpdates() {
        stopLocationUpdates()
        val isActiveTrip = !activeOrderId.isNullOrBlank()
        val intervalMs = if (isActiveTrip) 5_000L else 15_000L
        val minDistanceMeters = if (isActiveTrip) 15f else 30f

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, intervalMs)
            .setMinUpdateIntervalMillis(intervalMs)
            .setMinUpdateDistanceMeters(minDistanceMeters)
            .build()

        try {
            fusedClient.requestLocationUpdates(
                request,
                locationCallback,
                Looper.getMainLooper()
            )
        } catch (se: SecurityException) {
            Log.w(TAG, "Location permission missing: ${se.message}")
        }
    }

    private fun stopLocationUpdates() {
        try {
            fusedClient.removeLocationUpdates(locationCallback)
        } catch (_: Exception) {
        }
    }

    override fun onDestroy() {
        stopLocationUpdates()
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val TAG = "BksLocationService"
        const val ACTION_START = "com.example.riderbks.action.START_TRACKING"
        const val ACTION_UPDATE_TRIP = "com.example.riderbks.action.UPDATE_TRIP"
        const val ACTION_STOP = "com.example.riderbks.action.STOP_TRACKING"
        const val EXTRA_ORDER_ID = "extra_order_id"
        const val EXTRA_ORDER_CODE = "extra_order_code"

        fun hasLocationPermission(context: Context): Boolean {
            val fine = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            val coarse = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            return fine || coarse
        }

        fun start(context: Context, orderId: String? = null, orderCode: String? = null) {
            // Never launch a location foreground service without runtime location permission (Android 14+ crashes!)
            if (!hasLocationPermission(context)) {
                Log.w(TAG, "Location permission not granted yet; deferring foreground tracking.")
                return
            }
            val intent = Intent(context, RiderLocationForegroundService::class.java).apply {
                action = if (orderId != null) ACTION_UPDATE_TRIP else ACTION_START
                putExtra(EXTRA_ORDER_ID, orderId)
                putExtra(EXTRA_ORDER_CODE, orderCode)
            }
            try {
                ContextCompat.startForegroundService(context, intent)
            } catch (e: Exception) {
                Log.w(TAG, "Unable to start foreground service: ${e.message}")
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, RiderLocationForegroundService::class.java).apply {
                action = ACTION_STOP
            }
            try {
                context.startService(intent)
            } catch (_: Exception) {
            }
        }
    }
}
