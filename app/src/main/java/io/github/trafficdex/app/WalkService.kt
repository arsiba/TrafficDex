package io.github.trafficdex.app

import android.app.*
import android.content.*
import android.hardware.usb.*
import android.os.SystemClock
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import org.opentrafficmap.citstogo.protocol.SerialPacketReader
import org.opentrafficmap.citstogo.transport.*

class DexApp : Application() {
    val album by lazy { Album(this) }
    val link = MutableStateFlow(Link())
}

data class Link(
    val message: Int = R.string.ready,
    val busy: Boolean = false,
    val frames: Long = 0,
    val errors: Long = 0,
)

enum class Mode {
    USB,
    BLE,
    PAIR,
}

fun Context.board(): UsbDevice? {
    val devices = getSystemService(UsbManager::class.java)?.deviceList?.values ?: return null
    return devices.singleOrNull { UsbSupport.of(it.vendorId, it.productId) == UsbSupport.Receiver }
}

class WalkService : Service() {
    private val app
        get() = application as DexApp

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var running: Job? = null

    override fun onBind(intent: Intent?) = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "stop") {
            stopSelf()
            return START_NOT_STICKY
        }
        if (running?.isActive == true) return START_NOT_STICKY
        val mode =
            Mode.entries.find { it.name == intent?.action }
                ?: run {
                    stopSelf()
                    return START_NOT_STICKY
                }
        val channel = "walk"
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(
                channel,
                getString(R.string.walk),
                NotificationManager.IMPORTANCE_LOW,
            )
        )
        val stop =
            PendingIntent.getService(
                this,
                1,
                Intent(this, WalkService::class.java).setAction("stop"),
                PendingIntent.FLAG_IMMUTABLE,
            )
        val open =
            PendingIntent.getActivity(
                this,
                0,
                Intent(this, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE,
            )
        val notification =
            Notification.Builder(this, channel)
                .setSmallIcon(R.drawable.radar)
                .setContentTitle(getString(R.string.app_name))
                .setContentText(getString(if (mode == Mode.PAIR) R.string.pair else R.string.walk))
                .setContentIntent(open)
                .setOngoing(true)
                .addAction(
                    Notification.Action.Builder(null, getString(R.string.stop), stop).build()
                )
                .build()
        try {
            startForeground(11, notification)
        } catch (_: SecurityException) {
            app.link.value = Link(R.string.permissions)
            stopSelf()
            return START_NOT_STICKY
        }
        app.link.value = Link(R.string.starting, true)
        running =
            scope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        if (mode == Mode.PAIR)
                            runInterruptible {
                                BluetoothEnrollment(this@WalkService)
                                    .enroll(requireNotNull(board()))
                            }
                        else capture(mode)
                    }
                    app.link.value = Link(R.string.paired)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    app.link.value = app.link.value.copy(message = R.string.error, busy = false)
                } finally {
                    stopSelf()
                }
            }
        return START_NOT_STICKY
    }

    private suspend fun capture(mode: Mode) {
        val album = app.album
        val collector = Collector(album::insert, album::record)
        var frames = 0L
        var errors = 0L
        var last = 0L
        var retries = 0
        try {
            while (currentCoroutineContext().isActive) {
                try {
                    val link: CtgByteTransport =
                        if (mode == Mode.BLE) BleGattSerial(this)
                        else
                            UsbCdcSerial(
                                getSystemService(UsbManager::class.java),
                                requireNotNull(board()),
                            )
                    link.use { serial ->
                        val reader =
                            SerialPacketReader(
                                onPacket = {
                                    frames++
                                    collector.receive(it.payload, SystemClock.elapsedRealtime())
                                },
                                onTxResult = {},
                                onProtocolError = { errors++ },
                                onValidFrame = { retries = 0 },
                            )
                        runInterruptible {
                            when (serial) {
                                is BleGattSerial -> serial.connect()
                                is UsbCdcSerial -> serial.open()
                            }
                        }
                        val bytes = ByteArray(4096)
                        while (currentCoroutineContext().isActive) {
                            val n = serial.read(bytes, 350)
                            currentCoroutineContext().ensureActive()
                            if (n > 0) reader.accept(bytes, n)
                            val now = SystemClock.elapsedRealtime()
                            if (now - last > 500) {
                                if (mode == Mode.USB && board() == null) throw java.io.IOException()
                                collector.expire(now)
                                app.link.value = Link(R.string.listening, true, frames, errors)
                                last = now
                            }
                        }
                    }
                } catch (e: java.io.IOException) {
                    if (mode != Mode.BLE || ++retries > 5) throw e
                    app.link.value = Link(R.string.retry, true, frames, errors)
                    delay(retries * 2000L)
                }
            }
        } finally {
            collector.clear()
        }
    }

    override fun onDestroy() {
        scope.cancel()
        val state = app.link.value
        if (state.busy) app.link.value = state.copy(message = R.string.stopped, busy = false)
        super.onDestroy()
    }
}
