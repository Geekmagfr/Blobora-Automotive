package org.blobora.automotive.launcher.headunit

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Binder
import android.os.Handler
import android.os.IBinder
import android.os.Parcel
import android.os.RemoteException

/**
 * Read-only subscription to the main service of FYT head units (com.syu.ms), which redistributes the
 * values its CAN box decoded. The interface is a plain Binder contract; no command is ever sent.
 * Every callback runs on [handler].
 */
internal class FytLink(
    private val context: Context,
    private val handler: Handler,
    private val onValue: (module: Int, code: Int, ints: IntArray) -> Unit,
    private val onState: (connected: Boolean) -> Unit
) {
    private var service: IBinder? = null
    private var bound = false
    private var stopped = false
    val connected: Boolean get() = service?.isBinderAlive == true

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            handler.post { if (binder != null && !stopped) attach(binder) }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            handler.post { detach() }
        }
    }
    private val retry = Runnable { bind() }

    fun start() = handler.post(retry)

    fun stop() {
        stopped = true
        handler.removeCallbacks(retry)
        if (bound) try { context.unbindService(connection) } catch (_: IllegalArgumentException) { }
        bound = false
        service = null
    }

    private fun bind() {
        if (stopped || connected) return
        if (!bound) bound = try {
            context.bindService(Intent(ACTION).setComponent(ComponentName(PACKAGE, SERVICE)), connection, Context.BIND_AUTO_CREATE) ||
                context.bindService(Intent(ACTION).setPackage(PACKAGE), connection, Context.BIND_AUTO_CREATE)
        } catch (_: SecurityException) {
            false
        }
        handler.removeCallbacks(retry)
        handler.postDelayed(retry, 10_000L)
    }

    private fun attach(binder: IBinder) {
        service = binder
        try {
            module(binder, MODULE_CAN)?.let { subscribe(it, MODULE_CAN, CAN_CODES) }
            onState(true)
        } catch (_: RemoteException) {
            detach()
        } catch (_: RuntimeException) {
            detach()
        }
    }

    private fun detach() {
        service = null
        onState(false)
        // The system reconnects a bound service by itself; the retry covers a refused binding.
        if (!stopped) handler.postDelayed(retry, 4_000L)
    }

    private fun module(toolkit: IBinder, id: Int): IBinder? {
        val data = Parcel.obtain()
        val reply = Parcel.obtain()
        try {
            data.writeInterfaceToken("com.syu.ipc.IRemoteToolkit")
            data.writeInt(id)
            toolkit.transact(GET_MODULE, data, reply, 0)
            reply.readException()
            return reply.readStrongBinder()
        } finally {
            reply.recycle()
            data.recycle()
        }
    }

    /** One-way calls: a code unknown to the service cannot send an exception back into it. */
    private fun subscribe(target: IBinder, id: Int, codes: List<IntRange>) {
        val callback = Callback(id)
        codes.forEach { range ->
            for (code in range) {
                val data = Parcel.obtain()
                try {
                    data.writeInterfaceToken("com.syu.ipc.IRemoteModule")
                    data.writeStrongBinder(callback)
                    data.writeInt(code)
                    data.writeInt(1) // send the current value now, then every change
                    target.transact(REGISTER, data, null, IBinder.FLAG_ONEWAY)
                } finally {
                    data.recycle()
                }
            }
        }
    }

    private inner class Callback(private val module: Int) : Binder() {
        override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean {
            if (code != UPDATE) return super.onTransact(code, data, reply, flags)
            data.enforceInterface("com.syu.ipc.IModuleCallback")
            val signal = data.readInt()
            val ints = data.createIntArray()
            if (ints != null && ints.isNotEmpty() && ints.size <= 256) handler.post { if (!stopped) onValue(module, signal, ints) }
            reply?.writeNoException()
            return true
        }
    }

    companion object {
        const val PACKAGE = "com.syu.ms"
        const val MODULE_CAN = 7
        /** Raw frame of the CAN box, one integer per byte. */
        const val CODE_FRAME = 1019
        private const val ACTION = "com.syu.ms.toolkit"
        private const val SERVICE = "app.ToolkitService"
        private const val GET_MODULE = 1
        private const val REGISTER = 3
        private const val UPDATE = 1
        private val CAN_CODES = listOf(0..400, 500..600, 1000..1060)

        fun isPresent(context: Context): Boolean = try {
            context.packageManager.getPackageInfo(PACKAGE, 0) != null
        } catch (_: android.content.pm.PackageManager.NameNotFoundException) {
            false
        }
    }
}
