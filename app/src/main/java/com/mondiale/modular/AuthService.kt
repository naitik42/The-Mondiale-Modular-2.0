
package com.mondiale.modular

import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import org.json.JSONObject
import java.io.IOException

object AuthService {

    private val client = OkHttpClient()

    private val redirectUrl = "mondiale://auth-callback"

    fun register(
        email: String,
        password: String,
        callback: (Boolean, String, String?) -> Unit
    ) {
        val body = JSONObject().apply {
            put("email", email)
            put("password", password)
        }

        sendRequest(
            "/auth/v1/signup?redirect_to=mondiale%3A%2F%2Fauth-callback",
            body,
            callback
        )
    }

    fun login(
        email: String,
        password: String,
        callback: (Boolean, String, String?) -> Unit
    ) {
        val body = JSONObject().apply {
            put("email", email)
            put("password", password)
        }

        sendRequest(
            "/auth/v1/token?grant_type=password",
            body,
            callback
        )
    }

    private fun sendRequest(
        endpoint: String,
        data: JSONObject,
        callback: (Boolean, String, String?) -> Unit
    ) {
        val requestBody = RequestBody.create(
            "application/json; charset=utf-8".toMediaType(),
            data.toString()
        )

        val request = Request.Builder()
            .url(SupabaseConfig.PROJECT_URL.trimEnd('/') + endpoint)
            .addHeader("apikey", SupabaseConfig.PUBLISHABLE_KEY)
            .addHeader("Content-Type", "application/json")
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : Callback {

            override fun onFailure(call: Call, e: IOException) {
                callback(
                    false,
                    "Network error. Please try again.",
                    null
                )
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    val responseText = it.body?.string().orEmpty()

                    if (it.isSuccessful) {
                        try {
                            val json = JSONObject(responseText)
                            val token = json.optString("access_token")
                                .takeIf { value -> value.isNotBlank() }

                            callback(
                                true,
                                if (token == null)
                                    "Registration submitted. Check your email for verification."
                                else
                                    "Authentication successful.",
                                token
                            )
                        } catch (e: Exception) {
                            callback(
                                false,
                                "Unexpected server response.",
                                null
                            )
                        }
                    } else {
                        callback(
                            false,
                            "Authentication failed. Please check your details or email confirmation.",
                            null
                        )
                    }
                }
            }
        })
    }
}
