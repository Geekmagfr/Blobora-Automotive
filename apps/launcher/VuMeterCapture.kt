package org.blobora.automotive.launcher

import android.annotation.TargetApi
import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioPlaybackCaptureConfiguration
import android.media.AudioRecord
import android.media.audiofx.Visualizer
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock

/** Runtime permission helpers shared by the widget and the home activity. */
internal object VuMeterAccess {
    const val RECORD_AUDIO = "android.permission.RECORD_AUDIO"

    fun audioPermissionGranted(context: Context): Boolean =
        Build.VERSION.SDK_INT < 23 || context.checkSelfPermission(RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

    /** True stereo needs AudioPlaybackCapture, available from Android 10 (API 29). */
    fun stereoSupported(): Boolean = Build.VERSION.SDK_INT >= 29
}

/**
 * Mono fallback: Android's Visualizer on the global output mix (session 0) only exposes a
 * mixed level, so both needles follow the same value and the widget says « MONO ».
 */
internal class VisualizerMonoSource {
    private var visualizer: Visualizer? = null
    private val measurement = Visualizer.MeasurementPeakRms()
    var failure: String? = null
        private set

    val running: Boolean get() = visualizer != null

    fun clearFailure() { failure = null }

    fun start(): Boolean {
        if (visualizer != null) return true
        return try {
            val created = Visualizer(0)
            visualizer = created
            created.setEnabled(false)
            created.setCaptureSize(Visualizer.getCaptureSizeRange()[0])
            created.setMeasurementMode(Visualizer.MEASUREMENT_MODE_PEAK_RMS)
            check(created.setEnabled(true) == Visualizer.SUCCESS) { "Visualizer not enabled" }
            failure = null
            true
        } catch (error: Exception) {
            failure = error.javaClass.simpleName
            stop()
            false
        } catch (error: UnsatisfiedLinkError) {
            failure = "UnsatisfiedLinkError"
            stop()
            false
        }
    }

    fun poll(): ChannelLevel? {
        val current = visualizer ?: return null
        return try {
            if (current.getMeasurementPeakRms(measurement) != Visualizer.SUCCESS) null
            else PcmLevels.fromMillibels(measurement.mRms, measurement.mPeak)
        } catch (_: Exception) {
            null
        }
    }

    fun stop() {
        val current = visualizer ?: return
        visualizer = null
        try { current.setEnabled(false) } catch (_: Exception) { }
        try { current.release() } catch (_: Exception) { }
    }
}

/**
 * Foreground service holding the user-approved MediaProjection and reading the playback mix
 * in 16-bit stereo PCM. It only publishes RMS/peak levels to [VuLevelHub]: no audio is stored,
 * sent or played back, and nothing is written to the vehicle.
 */
@TargetApi(29)
class VuCaptureService : Service() {
    private var projection: MediaProjection? = null
    private var worker: Thread? = null
    @Volatile private var capturing = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP || Build.VERSION.SDK_INT < 29) {
            stopSelf()
            return START_NOT_STICKY
        }
        val resultCode = intent?.getIntExtra(EXTRA_RESULT_CODE, Activity.RESULT_CANCELED) ?: Activity.RESULT_CANCELED
        val data: Intent? = if (Build.VERSION.SDK_INT >= 33) {
            intent?.getParcelableExtra(EXTRA_RESULT_DATA, Intent::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent?.getParcelableExtra(EXTRA_RESULT_DATA)
        }
        if (resultCode != Activity.RESULT_OK || data == null || projection != null) {
            if (projection == null) stopSelf()
            return START_NOT_STICKY
        }
        // Android 14 requires the mediaProjection foreground type before getMediaProjection().
        startForeground(NOTIFICATION_ID, buildNotification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
        val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        val granted = try { manager.getMediaProjection(resultCode, data) } catch (_: Exception) { null }
        if (granted == null) {
            VuLevelHub.lastError = "Capture refusée par le système"
            stopSelf()
            return START_NOT_STICKY
        }
        projection = granted
        granted.registerCallback(object : MediaProjection.Callback() {
            override fun onStop() { stopSelf() }
        }, Handler(Looper.getMainLooper()))
        startCapture(granted)
        return START_NOT_STICKY
    }

    private fun startCapture(granted: MediaProjection) {
        val record = try {
            val config = AudioPlaybackCaptureConfiguration.Builder(granted)
                .addMatchingUsage(AudioAttributes.USAGE_MEDIA)
                .addMatchingUsage(AudioAttributes.USAGE_GAME)
                .addMatchingUsage(AudioAttributes.USAGE_UNKNOWN)
                .build()
            val format = AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(SAMPLE_RATE)
                .setChannelMask(AudioFormat.CHANNEL_IN_STEREO)
                .build()
            val minimum = AudioRecord.getMinBufferSize(SAMPLE_RATE, AudioFormat.CHANNEL_IN_STEREO, AudioFormat.ENCODING_PCM_16BIT)
            AudioRecord.Builder()
                .setAudioFormat(format)
                .setBufferSizeInBytes(maxOf(minimum, BLOCK_SAMPLES * 2 * 4))
                .setAudioPlaybackCaptureConfig(config)
                .build()
        } catch (error: Exception) {
            VuLevelHub.lastError = "Capture stéréo indisponible (${error.javaClass.simpleName})"
            stopSelf()
            return
        }
        if (record.state != AudioRecord.STATE_INITIALIZED) {
            record.release()
            VuLevelHub.lastError = "Capture stéréo non initialisée"
            stopSelf()
            return
        }
        capturing = true
        VuLevelHub.lastError = null
        VuLevelHub.stereoCaptureRunning = true
        worker = Thread({ readLoop(record) }, "blobora-vu-capture").apply { isDaemon = true; start() }
    }

    private fun readLoop(record: AudioRecord) {
        val buffer = ShortArray(BLOCK_SAMPLES)
        try {
            record.startRecording()
            while (capturing) {
                val read = record.read(buffer, 0, buffer.size)
                if (read < 0) {
                    VuLevelHub.lastError = "Lecture audio interrompue ($read)"
                    break
                }
                if (read == 0) continue
                val (left, right) = PcmLevels.analyzeStereo16(buffer, read)
                VuLevelHub.publish(StereoLevelSample(left, right, VuSourceMode.STEREO, SystemClock.uptimeMillis()))
            }
        } catch (error: Exception) {
            VuLevelHub.lastError = "Capture stéréo arrêtée (${error.javaClass.simpleName})"
        } finally {
            try { record.stop() } catch (_: Exception) { }
            record.release()
            VuLevelHub.stereoCaptureRunning = false
        }
    }

    private fun buildNotification(): Notification {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26 && manager.getNotificationChannel(CHANNEL_ID) == null) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Vu-mètre stéréo", NotificationManager.IMPORTANCE_LOW).apply {
                    description = "Mesure locale du niveau gauche/droite de la lecture audio"
                }
            )
        }
        val stop = PendingIntent.getService(
            this, 0, Intent(this, VuCaptureService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, CHANNEL_ID) else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        @Suppress("DEPRECATION")
        return builder
            .setSmallIcon(android.R.drawable.presence_audio_online)
            .setContentTitle("Vu-mètre stéréo actif")
            .setContentText("Niveaux gauche/droite mesurés localement, sans enregistrement.")
            .setOngoing(true)
            .addAction(Notification.Action.Builder(android.R.drawable.ic_menu_close_clear_cancel, "Arrêter", stop).build())
            .build()
    }

    override fun onDestroy() {
        capturing = false
        worker?.interrupt()
        worker = null
        VuLevelHub.stereoCaptureRunning = false
        VuLevelHub.clear()
        projection?.let { current ->
            projection = null
            try { current.stop() } catch (_: Exception) { }
        }
        super.onDestroy()
    }

    companion object {
        const val ACTION_STOP = "org.blobora.automotive.launcher.action.STOP_VU_CAPTURE"
        const val EXTRA_RESULT_CODE = "resultCode"
        const val EXTRA_RESULT_DATA = "resultData"
        private const val CHANNEL_ID = "blobora-vu-meter"
        private const val NOTIFICATION_ID = 0x7517
        private const val SAMPLE_RATE = 48_000
        /** 800 stereo frames ≈ 16.7 ms per published level. */
        private const val BLOCK_SAMPLES = 1_600

        fun start(context: Context, resultCode: Int, data: Intent) {
            val intent = Intent(context, VuCaptureService::class.java)
                .putExtra(EXTRA_RESULT_CODE, resultCode)
                .putExtra(EXTRA_RESULT_DATA, data)
            if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(intent) else context.startService(intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, VuCaptureService::class.java))
        }
    }
}
