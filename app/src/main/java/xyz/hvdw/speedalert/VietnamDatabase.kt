package xyz.hvdw.speedalert

import android.content.Context
import java.io.File

/** Extract on the lookup worker. A killed copy cannot leave a partial database in use. */
internal object VietnamDatabase {
    const val VERSION = "202612"

    @Synchronized
    fun unpack(context: Context): File {
        val dir = File(context.noBackupFilesDir, "speed-$VERSION")
        check(dir.isDirectory || dir.mkdirs())
        val dest = File(dir, "vn.sqlite")
        if (!dest.isFile) {
            val temp = File.createTempFile("vndb", ".tmp", dir)
            try {
                context.assets.open("vn.sqlite").use { input ->
                    temp.outputStream().use { output -> input.copyTo(output) }
                }
                check(temp.renameTo(dest))
            } finally {
                temp.delete()
            }
        }
        return dest
    }
}
