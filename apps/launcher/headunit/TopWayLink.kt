package org.blobora.automotive.launcher.headunit

import android.os.Handler
import android.os.Looper
import android.os.Message

/** Listens to the microcontroller messages of TopWay units through their own system class; never writes. */
internal class TopWayLink(looper: Looper, private val onMessage: (what: Int, arg1: Int, data: ByteArray?) -> Unit) {
    private var util: Any? = null
    private val handler = object : Handler(looper) {
        override fun handleMessage(message: Message) {
            val data = when (val content = message.obj) {
                is ByteArray -> content.copyOf()
                else -> null
            }
            onMessage(message.what, message.arg1, data)
        }
    }
    val connected: Boolean get() = util != null

    fun start(): Boolean {
        if (util != null) return true
        return try {
            val type = Class.forName(CLASS)
            val instance = try {
                type.getConstructor().newInstance()
            } catch (_: ReflectiveOperationException) {
                type.getConstructor(Int::class.javaPrimitiveType).newInstance(16)
            }
            val opened = type.getMethod("open", ShortArray::class.java).invoke(instance, MESSAGES)
            if (opened is Int && opened != 0) return false
            type.getMethod("start").invoke(instance)
            type.getMethod("addHandler", String::class.java, Handler::class.java).invoke(instance, NAME, handler)
            util = instance
            true
        } catch (_: ReflectiveOperationException) {
            false
        } catch (_: RuntimeException) {
            false
        } catch (_: LinkageError) {
            false
        }
    }

    fun stop() {
        val instance = util ?: return
        util = null
        call(instance, "removeHandler", NAME)
        call(instance, "stop")
        call(instance, "close")
    }

    private fun call(instance: Any, name: String, vararg arguments: String) {
        try {
            instance.javaClass.getMethod(name, *Array(arguments.size) { String::class.java }).invoke(instance, *arguments)
        } catch (_: ReflectiveOperationException) {
        } catch (_: RuntimeException) {
        }
    }

    companion object {
        private const val CLASS = "android.tw.john.TWUtil"
        private const val NAME = "blobora"
        /** CAN frames, door state, unit version and reverse gear only. */
        private val MESSAGES = shortArrayOf(0x010A, 0x0501, 0x0505, 0x9F1C.toShort())

        fun isPresent(): Boolean = try {
            Class.forName(CLASS)
            true
        } catch (_: ClassNotFoundException) {
            false
        } catch (_: LinkageError) {
            false
        }
    }
}
