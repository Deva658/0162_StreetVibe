package com.example.streetvibe.repositori

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import com.example.streetvibe.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt

object ImageCompressor {
    // 2.000.000 byte (~1,91 MiB) agar aman untuk batas 2 MB desimal maupun 2 MiB biner di Multer
    private const val BATAS_BYTE = 2_000_000
    private const val SISI_MAKS_AWAL = 1600
    private const val SISI_MINIMAL = 320
    private const val KUALITAS_AWAL = 85
    private const val KUALITAS_MINIMAL = 35
    private const val LANGKAH_KUALITAS = 10
    private const val FAKTOR_SKALA_ULANG = 0.8f

    /**
     * Mengubah Uri gambar menjadi file JPEG <= 2 MB di cacheDir.
     */
    suspend fun kompresKeFile(
        context: Context,
        uri: Uri,
        awalanNama: String = "streetvibe_img"
    ): File = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val tempInput = File.createTempFile("streetvibe_raw_", ".tmp", context.cacheDir)

        try {
            // 1. Salin URI satu kali ke file sementara agar aman untuk semua sumber (Kamera/Galeri/Downloads)
            val inputStream = resolver.openInputStream(uri)
                ?: error(context.getString(R.string.err_gambar_buka))
            inputStream.use { input ->
                tempInput.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            require(tempInput.length() > 0L) {
                context.getString(R.string.err_gambar_kosong)
            }

            // 2. Baca dimensi gambar (decodeFile sengaja mengembalikan null saat inJustDecodeBounds = true)
            val ukuranAsli = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(tempInput.absolutePath, ukuranAsli)

            require(ukuranAsli.outWidth > 0 && ukuranAsli.outHeight > 0) {
                context.getString(R.string.err_gambar_tidak_valid)
            }

            // 3. Decode bitmap sesuai faktor perkecil awal
            val opsiDecode = BitmapFactory.Options().apply {
                inSampleSize = hitungFaktorPerkecil(
                    lebar = ukuranAsli.outWidth,
                    tinggi = ukuranAsli.outHeight,
                    batasSisi = SISI_MAKS_AWAL
                )
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }

            var bitmapAktif = BitmapFactory.decodeFile(tempInput.absolutePath, opsiDecode)
                ?: error(context.getString(R.string.err_gambar_proses))

            try {
                val orientasi = runCatching {
                    ExifInterface(tempInput.absolutePath).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                }.getOrNull() ?: ExifInterface.ORIENTATION_NORMAL

                bitmapAktif = putarSesuaiExif(bitmapAktif, orientasi)
                bitmapAktif = perkecilJikaPerlu(bitmapAktif, SISI_MAKS_AWAL)
                bitmapAktif = ubahLatarTransparanKePutih(bitmapAktif)

                val hasilByte = perkecilSampaiMuat(
                    awal = bitmapAktif,
                    pesanMelebihiBatas = context.getString(R.string.err_gambar_melebihi_batas)
                )
                val fileTujuan = File(
                    context.cacheDir,
                    "${awalanNama}_${System.currentTimeMillis()}.jpg"
                )
                fileTujuan.writeBytes(hasilByte)
                fileTujuan
            } finally {
                if (!bitmapAktif.isRecycled) {
                    bitmapAktif.recycle()
                }
            }
        } finally {
            runCatching { tempInput.delete() }
        }
    }

    /**
     * Menghasilkan MultipartBody.Part untuk Retrofit sekaligus referensi File sementara
     * agar bisa dihapus setelah request selesai.
     * Sesuaikan [namaField] dengan field upload di backend.
     */
    suspend fun buatMultipartGambar(
        context: Context,
        uri: Uri,
        namaField: String = "gambar"
    ): Pair<MultipartBody.Part, File> {
        val fileKompres = kompresKeFile(context, uri)
        val body = fileKompres.asRequestBody("image/jpeg".toMediaTypeOrNull())
        val part = MultipartBody.Part.createFormData(namaField, fileKompres.name, body)
        return part to fileKompres
    }

    private fun perkecilSampaiMuat(
        awal: Bitmap,
        pesanMelebihiBatas: String
    ): ByteArray {
        val penampung = ByteArrayOutputStream()
        var current = awal
        var hasil: ByteArray

        try {
            while (true) {
                var kualitas = KUALITAS_AWAL
                do {
                    penampung.reset()
                    current.compress(Bitmap.CompressFormat.JPEG, kualitas, penampung)
                    hasil = penampung.toByteArray()
                    kualitas -= LANGKAH_KUALITAS
                } while (hasil.size > BATAS_BYTE && kualitas >= KUALITAS_MINIMAL)

                if (hasil.size <= BATAS_BYTE) return hasil

                val sisiTerpanjang = max(current.width, current.height)
                if (sisiTerpanjang <= SISI_MINIMAL) break

                val lebarBaru = max(1, (current.width * FAKTOR_SKALA_ULANG).roundToInt())
                val tinggiBaru = max(1, (current.height * FAKTOR_SKALA_ULANG).roundToInt())
                val kecil = Bitmap.createScaledBitmap(current, lebarBaru, tinggiBaru, true)
                if (kecil !== current) {
                    if (current !== awal) current.recycle()
                    current = kecil
                }
            }

            check(hasil.size <= BATAS_BYTE) { pesanMelebihiBatas }
            return hasil
        } finally {
            if (current !== awal && !current.isRecycled) {
                current.recycle()
            }
        }
    }

    private fun hitungFaktorPerkecil(lebar: Int, tinggi: Int, batasSisi: Int): Int {
        var skala = 1
        while ((lebar / skala) > batasSisi * 2 || (tinggi / skala) > batasSisi * 2) {
            skala *= 2
        }
        return skala
    }

    private fun perkecilJikaPerlu(sumber: Bitmap, batasSisi: Int): Bitmap {
        val terpanjang = max(sumber.width, sumber.height)
        if (terpanjang <= batasSisi) return sumber

        val rasio = batasSisi.toFloat() / terpanjang.toFloat()
        val w = max(1, (sumber.width * rasio).roundToInt())
        val h = max(1, (sumber.height * rasio).roundToInt())
        val hasil = Bitmap.createScaledBitmap(sumber, w, h, true)
        if (hasil !== sumber) sumber.recycle()
        return hasil
    }

    private fun ubahLatarTransparanKePutih(sumber: Bitmap): Bitmap {
        if (!sumber.hasAlpha()) return sumber
        val baru = Bitmap.createBitmap(sumber.width, sumber.height, Bitmap.Config.ARGB_8888)
        Canvas(baru).apply {
            drawColor(Color.WHITE)
            drawBitmap(sumber, 0f, 0f, null)
        }
        sumber.recycle()
        return baru
    }

    private fun putarSesuaiExif(sumber: Bitmap, orientasi: Int): Bitmap {
        val matriks = Matrix().apply {
            when (orientasi) {
                ExifInterface.ORIENTATION_ROTATE_90 -> postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> postRotate(270f)
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> postScale(-1f, 1f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> postScale(1f, -1f)
                ExifInterface.ORIENTATION_TRANSPOSE -> {
                    postRotate(90f)
                    postScale(-1f, 1f)
                }
                ExifInterface.ORIENTATION_TRANSVERSE -> {
                    postRotate(270f)
                    postScale(-1f, 1f)
                }
                else -> return sumber
            }
        }
        val hasil = Bitmap.createBitmap(sumber, 0, 0, sumber.width, sumber.height, matriks, true)
        if (hasil !== sumber) sumber.recycle()
        return hasil
    }
}