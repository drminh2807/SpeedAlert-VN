package xyz.hvdw.speedalert

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

// Only ciphertext and its random IV reach disk. The wrapping key stays in AndroidKeyStore.
internal object GoongSecret {
    private const val ALIAS = "vn.goong.v1"
    private const val PROVIDER = "AndroidKeyStore"
    @Volatile var revision = 0L
        private set
    private fun file(ctx: Context) = AtomicFile(File(ctx.noBackupFilesDir, ALIAS))
    private fun prefs(ctx: Context) = ctx.getSharedPreferences("goong", Context.MODE_PRIVATE)
    fun enabled(ctx: Context) = prefs(ctx).getBoolean("enabled", false)
    fun enable(ctx: Context, value: Boolean) {
        prefs(ctx).edit().putBoolean("enabled", value).apply()
        revision++
    }
    private fun store() = KeyStore.getInstance(PROVIDER).apply { load(null) }
    private fun generate(): SecretKey {
        val spec = KeyGenParameterSpec.Builder(ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setKeySize(256).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build()
        return KeyGenerator.getInstance("AES", PROVIDER).run {
            init(spec)
            generateKey()
        }
    }

    @Synchronized fun save(ctx: Context, token: String) {
        require(token.isNotBlank())
        val key = store().getKey(ALIAS, null) as? SecretKey ?: generate()
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key)
        check(cipher.iv.size == 12)
        val data = cipher.iv + cipher.doFinal(token.toByteArray())
        val target = file(ctx)
        val stream = target.startWrite()
        try {
            stream.write(data)
            target.finishWrite(stream)
        } catch (e: Exception) {
            target.failWrite(stream)
            throw e
        }
        revision++
    }

    @Synchronized fun read(ctx: Context): String? = try {
        val data = file(ctx).readFully()
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, store().getKey(ALIAS, null), GCMParameterSpec(128, data, 0, 12))
        String(cipher.doFinal(data, 12, data.size - 12), Charsets.UTF_8)
    } catch (_: Exception) { null }

    @Synchronized fun delete(ctx: Context) {
        enable(ctx, false)
        file(ctx).delete()
        store().deleteEntry(ALIAS)
    }
}
