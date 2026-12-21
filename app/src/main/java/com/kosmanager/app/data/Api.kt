package com.kosmanager.app.data

import java.io.IOException
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

class ApiException(message: String) : Exception(message)

object Api {
    suspend fun get(path: String, base: String = ApiConfig.baseUrl): JSONObject =
        withContext(Dispatchers.IO) {
            call("GET", base, path, null)
        }

    suspend fun post(path: String, body: JSONObject): JSONObject =
        withContext(Dispatchers.IO) {
            call("POST", ApiConfig.baseUrl, path, body)
        }

    private fun call(method: String, base: String, path: String, body: JSONObject?): JSONObject {
        var conn: HttpURLConnection? = null
        try {
            val c = URL(base + path).openConnection() as HttpURLConnection
            conn = c
            c.requestMethod = method
            c.connectTimeout = 6000
            c.readTimeout = 10000
            c.setRequestProperty("Accept", "application/json")
            if (body != null) {
                c.doOutput = true
                c.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                c.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            }
            val code = c.responseCode
            val stream = if (code in 200..299) c.inputStream else c.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
            val json = try {
                JSONObject(text)
            } catch (e: JSONException) {
                throw ApiException(
                    "Server membalas (kode " + code + ") tetapi bukan dari API Kos Manager. " +
                        "Pastikan folder kos_api ada di C:\\xampp\\htdocs\\kos_api dan alamat: " + base
                )
            }
            if (!json.optBoolean("ok", false)) {
                throw ApiException(json.optString("message", "Terjadi kesalahan di server"))
            }
            return json
        } catch (e: ApiException) {
            throw e
        } catch (e: SocketTimeoutException) {
            throw ApiException(
                "Waktu habis saat menghubungi " + base + ". Biasanya firewall Windows memblokir Apache, " +
                    "atau HP dan laptop tidak satu WiFi."
            )
        } catch (e: ConnectException) {
            throw ApiException(
                "Sambungan ditolak oleh " + base + ". Pastikan Apache di XAMPP menyala (hijau) dan port benar."
            )
        } catch (e: UnknownHostException) {
            throw ApiException("Alamat server tidak dikenali: " + base + ". Periksa penulisan IP-nya.")
        } catch (e: IOException) {
            throw ApiException(
                "Tidak bisa terhubung ke " + base + " (" + (e.message ?: e.javaClass.simpleName) + ")"
            )
        } finally {
            conn?.disconnect()
        }
    }
}
