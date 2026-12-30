package io.github.trafficdex.app

import android.Manifest.permission.*
import android.app.PendingIntent
import android.content.*
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.hardware.usb.UsbManager
import android.os.*
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val app
        get() = application as DexApp

    private val usbAction
        get() = packageName + ".USB_ACCESS"

    private var pending: Mode? = null

    private fun denied() {
        pending = null
        app.link.value = Link(R.string.permissions)
    }

    private val permissions =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            val mode = pending ?: return@registerForActivityResult
            if (required(mode).all { checkSelfPermission(it) == PERMISSION_GRANTED }) connect(mode)
            else denied()
        }
    private val usbResult =
        object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                val mode = pending ?: return
                if (intent.action != usbAction || mode == Mode.BLE) return
                val device = board()
                if (
                    device != null && getSystemService(UsbManager::class.java).hasPermission(device)
                )
                    start(mode)
                else denied()
            }
        }

    private fun required(mode: Mode) =
        when {
            mode == Mode.USB -> emptyList()
            Build.VERSION.SDK_INT >= 31 -> listOf(BLUETOOTH_SCAN, BLUETOOTH_CONNECT)
            else -> listOf(ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION)
        }

    private fun request(mode: Mode) {
        if (pending != null || app.link.value.busy) return
        pending = mode
        val ask = required(mode).toMutableList()
        if (Build.VERSION.SDK_INT >= 33) ask += POST_NOTIFICATIONS
        if (ask.any { checkSelfPermission(it) != PERMISSION_GRANTED })
            permissions.launch(ask.toTypedArray())
        else connect(mode)
    }

    private fun connect(mode: Mode) {
        if (mode != Mode.BLE) {
            val device = board()
            if (device == null) {
                pending = null
                app.link.value = Link(R.string.board)
                return
            }
            val usb = getSystemService(UsbManager::class.java)
            if (!usb.hasPermission(device)) {
                usb.requestPermission(
                    device,
                    PendingIntent.getBroadcast(
                        this,
                        2,
                        Intent(usbAction).setPackage(packageName),
                        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
                    ),
                )
                return
            }
        }
        start(mode)
    }

    private fun start(mode: Mode) {
        pending = null
        try {
            startForegroundService(Intent(this, WalkService::class.java).setAction(mode.name))
        } catch (_: RuntimeException) {
            denied()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("pending", pending?.name)
        super.onSaveInstanceState(outState)
    }

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        pending = Mode.entries.find { it.name == state?.getString("pending") }
        ContextCompat.registerReceiver(
            this,
            usbResult,
            IntentFilter(usbAction),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        setContent {
            val link by app.link.collectAsStateWithLifecycle()
            val album by app.album.summaries.collectAsStateWithLifecycle(Summary(emptyList()))
            val scope = rememberCoroutineScope()
            DexScreen(
                link,
                album,
                ::request,
                { stopService(Intent(this, WalkService::class.java)) },
                { item, name -> scope.launch { app.album.choose(item, name) } },
                { scope.launch { app.album.reset() } },
            )
        }
    }

    override fun onDestroy() {
        unregisterReceiver(usbResult)
        super.onDestroy()
    }
}
