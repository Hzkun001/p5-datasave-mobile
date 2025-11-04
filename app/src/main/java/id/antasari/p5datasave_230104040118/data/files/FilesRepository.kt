package id.antasari.p5datasave_230104040118.data.files

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Data class untuk merepresentasikan metadata sebuah catatan.
 * `lastModified` sudah dihapus dan digantikan oleh `updatedAt` (tipe Long).
 */
data class NoteMeta(
    val id: String,
    val title: String,
    val fileName: String,
    val createdAt: Long,
    val updatedAt: Long,
    val length: Int
) {
    /**
     * Properti tambahan untuk mendapatkan tanggal `updatedAt` dalam format String yang mudah dibaca.
     * Ini akan digunakan oleh UI (FilesScreen.kt).
     */
    val lastModifiedString: String
        get() {
            val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
            return dateFormat.format(Date(updatedAt))
        }
}

class FilesRepository(private val context: Context) {
    private val notesDir = File(context.filesDir, "keva_notes").apply { mkdirs() }
    private val indexFile = File(notesDir, "_index.json")

    // --------- Public APIs ---------

    /**
     * Mengambil daftar semua catatan, diurutkan berdasarkan yang terbaru.
     */
    fun listNotes(): List<NoteMeta> = loadIndex().sortedByDescending { it.updatedAt }

    /**
     * Membaca konten dari sebuah catatan berdasarkan ID-nya.
     */
    fun readNote(id: String): Pair<NoteMeta, String>? {
        val index = loadIndex()
        val meta = index.find { it.id == id } ?: return null
        val file = File(notesDir, meta.fileName)
        val content = runCatching { file.readText() }.getOrDefault("")
        return meta.copy(length = content.length) to content
    }

    /**
     * Membuat catatan baru atau memperbarui yang sudah ada.
     * @param id null untuk catatan baru, isi dengan ID untuk memperbarui.
     * @return ID dari catatan yang disimpan.
     */
    fun saveNote(title: String, content: String, id: String? = null): String {
        val index = loadIndex().toMutableList()
        val now = System.currentTimeMillis()

        return if (id == null) {
            // --- Membuat Catatan Baru ---
            val newId = now.toString()
            val slug = slugify(title)
            val fileName = "${newId}_${slug}.txt"
            File(notesDir, fileName).writeText(content)

            // Membuat objek NoteMeta baru (tanpa lastModified)
            val meta = NoteMeta(
                id = newId,
                title = title.ifBlank { "Untitled" },
                fileName = fileName,
                createdAt = now,
                updatedAt = now,
                length = content.length
            )
            index.add(meta)
            saveIndex(index)
            newId
        } else {
            // --- Memperbarui Catatan yang Ada ---
            val pos = index.indexOfFirst { it.id == id }
            val old = if (pos >= 0) index[pos] else null

            // Jika ID tidak ditemukan di index, buat sebagai file baru.
            val fileName = old?.fileName ?: return saveNote(title, content, id = null)

            File(notesDir, fileName).writeText(content)

            // Membuat objek NoteMeta yang diperbarui (tanpa lastModified)
            val updated = NoteMeta(
                id = id,
                title = title.ifBlank { "Untitled" },
                fileName = fileName,
                createdAt = old.createdAt, // Waktu pembuatan tetap sama
                updatedAt = now,           // Waktu pembaruan diubah
                length = content.length
            )
            index[pos] = updated
            saveIndex(index)
            id
        }
    }

    /**
     * Menghapus catatan berdasarkan ID-nya.
     */
    fun deleteNote(id: String): Boolean {
        val index = loadIndex().toMutableList()
        val pos = index.indexOfFirst { it.id == id }
        if (pos < 0) return false
        val meta = index[pos]

        // Hapus file konten
        File(notesDir, meta.fileName).delete()

        // Hapus entri dari index
        index.removeAt(pos)
        saveIndex(index)

        return true
    }

    // ----------- Internal helpers -----------

    private fun slugify(raw: String): String {
        val s = raw.lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
        return if (s.isBlank()) "note" else s.take(32)
    }

    private fun loadIndex(): MutableList<NoteMeta> = runCatching {
        if (!indexFile.exists()) return mutableListOf()
        val arr = JSONArray(indexFile.readText())
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            // Membaca data dari JSON (tanpa lastModified)
            NoteMeta(
                id = o.getString("id"),
                title = o.optString("title", "Untitled"),
                fileName = o.getString("fileName"),
                createdAt = o.optLong("createdAt", 0L),
                updatedAt = o.optLong("updatedAt", 0L),
                length = o.optInt("length", 0)
            )
        }.toMutableList()
    }.getOrElse { mutableListOf() }

    private fun saveIndex(list: List<NoteMeta>) {
        val arr = JSONArray()
        list.forEach { n ->
            val o = JSONObject()
            // Menulis data ke JSON (tanpa lastModified)
            o.put("id", n.id)
            o.put("title", n.title)
            o.put("fileName", n.fileName)
            o.put("createdAt", n.createdAt)
            o.put("updatedAt", n.updatedAt)
            o.put("length", n.length)
            arr.put(o)
        }
        indexFile.writeText(arr.toString())
    }
}
