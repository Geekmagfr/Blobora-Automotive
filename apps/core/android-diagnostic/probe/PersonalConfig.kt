package org.blobora.automotive.diagnostic

import java.io.InputStream
import java.io.ByteArrayOutputStream
import org.json.JSONObject

/** Only the contact email is consumed by this probe; no VIN or profile data is retained. */
object PersonalConfig {
    fun readEmail(input: InputStream): String {
        val bytes = ByteArrayOutputStream()
        val buffer = ByteArray(4096)
        while (true) {
            val n = input.read(buffer)
            if (n < 0) break
            require(bytes.size() + n <= 16384) { "Too large" }
            bytes.write(buffer, 0, n)
        }
        val root = JSONObject(bytes.toString("UTF-8"))
        require(root.opt("schemaVersion") == 1)
        val email = root.getJSONObject("contact").get("email") as? String ?: error("Invalid contact")
        require(email.length in 3..254 && email == email.trim() &&
            email.matches(Regex("[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9-]+(?:\\.[A-Za-z0-9-]+)+")))
        return email
    }
}
