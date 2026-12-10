package org.blobora.automotive.diagnostic

import org.json.JSONArray
import org.json.JSONObject

/** Reflection deliberately bypasses SDK_INT gates; executes harmless public API calls. */
object ApiProbes {
    fun run(): JSONArray {
        val result = JSONArray()
        fun probe(api: Int, name: String, action: () -> Unit) {
            val status = try { action(); "success" }
            catch (_: ClassNotFoundException) { "missing" }
            catch (_: NoSuchMethodException) { "missing" }
            catch (_: LinkageError) { "missing" }
            catch (_: Exception) { "error" }
            result.put(JSONObject().put("introducedApi",api).put("name",name).put("status",status))
        }
        probe(21,"Size") { Class.forName("android.util.Size").getConstructor(Int::class.javaPrimitiveType,Int::class.javaPrimitiveType).newInstance(1,1) }
        probe(23,"Process.is64Bit") { Class.forName("android.os.Process").getMethod("is64Bit").invoke(null) }
        probe(24,"LocaleList.getDefault") { Class.forName("android.os.LocaleList").getMethod("getDefault").invoke(null) }
        probe(26,"VibrationEffect.createOneShot") {
            Class.forName("android.os.VibrationEffect").getMethod("createOneShot",Long::class.javaPrimitiveType,Int::class.javaPrimitiveType).invoke(null,1L,1)
        }
        probe(30,"SdkExtensions.getExtensionVersion") {
            Class.forName("android.os.ext.SdkExtensions").getMethod("getExtensionVersion",Int::class.javaPrimitiveType).invoke(null,30)
        }
        return result
    }
}
