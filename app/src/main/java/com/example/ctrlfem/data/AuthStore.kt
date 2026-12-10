package com.example.ctrlfem.data

import android.content.Context
import android.util.Base64
import org.json.JSONObject
import java.security.SecureRandom
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Cuentas locales. La contraseña/PIN nunca se guarda en claro: se almacena
 * un hash PBKDF2 con sal aleatoria en el almacenamiento privado de la app.
 */
class AuthStore(context: Context) {

    private val prefs = context.getSharedPreferences("ctrlfem_auth", Context.MODE_PRIVATE)

    fun normalize(username: String): String = username.trim().lowercase(Locale.ROOT)

    /** Clave estable (hex) para separar los datos de cada usuaria. */
    fun userKey(username: String): String =
        normalize(username).toByteArray(Charsets.UTF_8).joinToString("") { "%02x".format(it) }

    private fun readUsers(): JSONObject =
        try {
            JSONObject(prefs.getString(KEY_USERS, "{}") ?: "{}")
        } catch (e: Exception) {
            JSONObject()
        }

    private fun toAccount(username: String, o: JSONObject) = UserAccount(
        username = username,
        name = o.optString("name", username),
        salt = o.optString("salt"),
        hash = o.optString("hash")
    )

    /** Crea la cuenta. Devuelve null si el usuario ya existe. */
    fun register(name: String, username: String, secret: String): UserAccount? {
        val key = normalize(username)
        val users = readUsers()
        if (users.has(key)) return null
        val salt = newSalt()
        val hash = hash(secret, salt)
        users.put(
            key,
            JSONObject().put("name", name.trim()).put("salt", salt).put("hash", hash)
        )
        prefs.edit().putString(KEY_USERS, users.toString()).apply()
        return UserAccount(key, name.trim(), salt, hash)
    }

    fun login(username: String, secret: String): UserAccount? {
        val key = normalize(username)
        val o = readUsers().optJSONObject(key) ?: return null
        val acc = toAccount(key, o)
        return if (constantTimeEquals(hash(secret, acc.salt), acc.hash)) acc else null
    }

    fun find(username: String): UserAccount? {
        val key = normalize(username)
        val o = readUsers().optJSONObject(key) ?: return null
        return toAccount(key, o)
    }

    fun savedSession(): UserAccount? {
        val u = prefs.getString(KEY_SESSION, null) ?: return null
        return find(u)
    }

    fun setSession(username: String?) {
        prefs.edit().apply {
            if (username == null) remove(KEY_SESSION) else putString(KEY_SESSION, normalize(username))
        }.apply()
    }

    fun updateName(username: String, name: String): UserAccount? {
        val key = normalize(username)
        val users = readUsers()
        val o = users.optJSONObject(key) ?: return null
        o.put("name", name.trim())
        users.put(key, o)
        prefs.edit().putString(KEY_USERS, users.toString()).apply()
        return toAccount(key, o)
    }

    private fun newSalt(): String {
        val b = ByteArray(16)
        SecureRandom().nextBytes(b)
        return Base64.encodeToString(b, Base64.NO_WRAP)
    }

    private fun hash(secret: String, salt: String): String {
        val spec = PBEKeySpec(
            secret.toCharArray(),
            Base64.decode(salt, Base64.NO_WRAP),
            ITERATIONS,
            256
        )
        val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    private fun constantTimeEquals(a: String, b: String): Boolean {
        if (a.length != b.length) return false
        var r = 0
        for (i in a.indices) r = r or (a[i].code xor b[i].code)
        return r == 0
    }

    private companion object {
        const val KEY_USERS = "users"
        const val KEY_SESSION = "session_user"
        const val ITERATIONS = 10_000
    }
}
