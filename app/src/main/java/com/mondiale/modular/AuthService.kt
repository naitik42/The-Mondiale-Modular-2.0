
package com.mondiale.modular

import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import org.json.JSONObject
import org.json.JSONArray
import java.io.IOException
import java.net.URLEncoder

object AuthService {

    private val client = OkHttpClient()

    fun register(
    email: String,
    password: String,
    mobile: String,
    department: String,
    location: String,
    callback: (Boolean, String, String?) -> Unit
) {
    val metadata = JSONObject().apply {
        put("mobile_number", mobile.trim())
        put("department", department.trim())
        put("work_location", location)
    }

    val body = JSONObject().apply {
        put("email", email.trim())
        put("password", password)
        put("data", metadata)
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
fun getEmployeeProfile(
    accessToken: String,
    email: String,
    callback: (Boolean, String, JSONObject?) -> Unit
) {
    val encodedEmail = URLEncoder.encode(email.trim(), "UTF-8")

    val request = Request.Builder()
        .url(
            SupabaseConfig.PROJECT_URL.trimEnd('/') +
            "/rest/v1/employee_profiles?select=user_id,email,approval_status,department,work_location,mobile_number&email=eq.$encodedEmail&limit=1"
        )
        .addHeader("apikey", SupabaseConfig.PUBLISHABLE_KEY)
        .addHeader("Authorization", "Bearer $accessToken")
        .addHeader("Accept", "application/json")
        .get()
        .build()

    client.newCall(request).enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            callback(false, "Network error. Please try again.", null)
        }

        override fun onResponse(call: Call, response: Response) {
            response.use {
                val responseText = it.body?.string().orEmpty()

                if (!it.isSuccessful) {
                    callback(false, "Unable to verify employee approval.", null)
                    return
                }

                try {
                    val profiles = JSONArray(responseText)

                    if (profiles.length() == 0) {
                        callback(false, "Employee profile not found.", null)
                    } else {
                        callback(true, "Profile loaded.", profiles.getJSONObject(0))
                    }
                } catch (e: Exception) {
                    callback(false, "Invalid profile response.", null)
                }
            }
        }
    })
}
    fun requestPasswordReset(
        email: String,
        callback: (Boolean, String) -> Unit
    ) {
        val redirect = URLEncoder.encode(
            "mondiale://auth-callback", "UTF-8"
        )

        val body = JSONObject().apply {
            put("email", email)
        }

        val requestBody = RequestBody.create(
            "application/json; charset=utf-8".toMediaType(),
            body.toString()
        )

        val request = Request.Builder()
            .url(
                SupabaseConfig.PROJECT_URL.trimEnd('/') +
                "/auth/v1/recover?redirect_to=$redirect"
            )
            .addHeader("apikey", SupabaseConfig.PUBLISHABLE_KEY)
            .addHeader("Content-Type", "application/json")
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback(false, "Network error. Please try again.")
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    callback(
                        it.isSuccessful,
                        if (it.isSuccessful)
                            "Password reset email sent. Check your inbox."
                        else
                            "Unable to send reset email. Please try again."
                    )
                }
            }
        })
    }

    fun updatePassword(
        accessToken: String,
        newPassword: String,
        callback: (Boolean, String) -> Unit
    ) {
        val body = JSONObject().apply {
            put("password", newPassword)
        }

        val requestBody = RequestBody.create(
            "application/json; charset=utf-8".toMediaType(),
            body.toString()
        )

        val request = Request.Builder()
            .url(
                SupabaseConfig.PROJECT_URL.trimEnd('/') +
                "/auth/v1/user"
            )
            .addHeader("apikey", SupabaseConfig.PUBLISHABLE_KEY)
            .addHeader("Authorization", "Bearer $accessToken")
            .addHeader("Content-Type", "application/json")
            .patch(requestBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback(false, "Network error. Please try again.")
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    callback(
                        it.isSuccessful,
                        if (it.isSuccessful)
                            "Password updated successfully!"
                        else
                            "Password update failed. Request a new reset link."
                    )
                }
            }
        })
    }

    // Admin login now returns the verified session token and user ID.
    fun adminLogin(
        email: String,
        password: String,
        callback: (Boolean, String, String?, String?) -> Unit
    ) {
        val body = JSONObject().apply {
            put("email", email)
            put("password", password)
        }

        val requestBody = RequestBody.create(
            "application/json; charset=utf-8".toMediaType(),
            body.toString()
        )

        val request = Request.Builder()
            .url(
                SupabaseConfig.PROJECT_URL.trimEnd('/') +
                "/auth/v1/token?grant_type=password"
            )
            .addHeader("apikey", SupabaseConfig.PUBLISHABLE_KEY)
            .addHeader("Content-Type", "application/json")
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback(
                    false,
                    "Network error. Please try again.",
                    null,
                    null
                )
            }

            override fun onResponse(call: Call, response: Response) {
                val responseText = response.use {
                    it.body?.string().orEmpty()
                }

                if (!response.isSuccessful) {
                    callback(
                        false,
                        "Login failed. Check your email and password.",
                        null,
                        null
                    )
                    return
                }

                try {
                    val json = JSONObject(responseText)
                    val token = json.optString("access_token")
                    val userId = json.optJSONObject("user")
                        ?.optString("id").orEmpty()

                    if (token.isBlank() || userId.isBlank()) {
                        callback(
                            false,
                            "Invalid authentication response.",
                            null,
                            null
                        )
                        return
                    }

                    verifyAdmin(userId, token, callback)

                } catch (e: Exception) {
                    callback(
                        false,
                        "Unable to verify Admin account.",
                        null,
                        null
                    )
                }
            }
        })
    }

    private fun verifyAdmin(
        userId: String,
        token: String,
        callback: (Boolean, String, String?, String?) -> Unit
    ) {
        val url = SupabaseConfig.PROJECT_URL.trimEnd('/') +
            "/rest/v1/owner_accounts" +
            "?select=user_id" +
            "&user_id=eq.$userId" +
            "&active=eq.true"

        val request = Request.Builder()
            .url(url)
            .get()
            .addHeader("apikey", SupabaseConfig.PUBLISHABLE_KEY)
            .addHeader("Authorization", "Bearer $token")
            .addHeader("Accept", "application/json")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback(
                    false,
                    "Admin verification network error.",
                    null,
                    null
                )
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    if (!it.isSuccessful) {
                        callback(
                            false,
                            "Admin verification failed.",
                            null,
                            null
                        )
                        return
                    }

                    try {
                        val result = JSONArray(
                            it.body?.string().orEmpty()
                        )

                        if (result.length() > 0) {
                            callback(
                                true,
                                "Admin login successful!",
                                token,
                                userId
                            )
                        } else {
                            callback(
                                false,
                                "Access denied. This account is not an active Admin.",
                                null,
                                null
                            )
                        }
                    } catch (e: Exception) {
                        callback(
                            false,
                            "Unable to read Admin verification.",
                            null,
                            null
                        )
                    }
                }
            }
        })
    }
fun getPendingEmployees(
    token: String,
    callback: (Boolean, String, JSONArray?) -> Unit
) {
    val url = SupabaseConfig.PROJECT_URL.trimEnd('/') +
        "/rest/v1/employee_profiles" +
        "?select=user_id,email,mobile_number,department,work_location,approval_status,created_at" +
        "&approval_status=eq.pending" +
        "&order=created_at.desc"

    val request = Request.Builder()
        .url(url)
        .get()
        .addHeader("apikey", SupabaseConfig.PUBLISHABLE_KEY)
        .addHeader("Authorization", "Bearer $token")
        .addHeader("Accept", "application/json")
        .build()

    client.newCall(request).enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            callback(false, "Network error while loading employees.", null)
        }

        override fun onResponse(call: Call, response: Response) {
            response.use {
                if (!it.isSuccessful) {
                    callback(false, "Unable to load pending employees.", null)
                    return
                }

                try {
                    val result = JSONArray(it.body?.string().orEmpty())
                    callback(true, "Employees loaded successfully.", result)
                } catch (e: Exception) {
                    callback(false, "Unable to read employee data.", null)
                }
            }
        }
    })
}

fun updateEmployeeApproval(
    token: String,
    userId: String,
    status: String,
    callback: (Boolean, String) -> Unit
) {
    if (status != "approved" && status != "rejected") {
        callback(false, "Invalid approval status.")
        return
    }

    val url = SupabaseConfig.PROJECT_URL.trimEnd('/') +
        "/rest/v1/employee_profiles" +
        "?user_id=eq.$userId"

    val body = JSONObject().apply {
        put("approval_status", status)
    }

    val requestBody = RequestBody.create(
        "application/json; charset=utf-8".toMediaType(),
        body.toString()
    )

    val request = Request.Builder()
        .url(url)
        .patch(requestBody)
        .addHeader("apikey", SupabaseConfig.PUBLISHABLE_KEY)
        .addHeader("Authorization", "Bearer $token")
        .addHeader("Content-Type", "application/json")
        .addHeader("Prefer", "return=representation")
        .build()

    client.newCall(request).enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            callback(false, "Network error while updating employee.")
        }

        override fun onResponse(call: Call, response: Response) {
            response.use {
                if (!it.isSuccessful) {
                    callback(false, "Unable to update employee approval.")
                    return
                }

                try {
                    val result = JSONArray(it.body?.string().orEmpty())

                    if (result.length() > 0) {
                        callback(true, "Employee $status successfully.")
                    } else {
                        callback(false, "No employee was updated. Check Admin permissions.")
                    }
                } catch (e: Exception) {
                    callback(false, "Unable to verify approval update.")
                }
            }
        }
    })
}
fun employeeCheckIn(
    token: String,
    latitude: Double,
    longitude: Double,
    address: String,
    selfiePath: String,
    callback: (Boolean, String) -> Unit
) {
    val body = JSONObject().apply {
        put("p_lat", latitude)
        put("p_long", longitude)
        put("p_address", address)
        put("p_selfie_path", selfiePath)
    }

    val request = Request.Builder()
        .url(
            SupabaseConfig.PROJECT_URL.trimEnd('/') +
                "/rest/v1/rpc/employee_check_in"
        )
        .post(
            RequestBody.create(
                "application/json; charset=utf-8".toMediaType(),
                body.toString()
            )
        )
        .addHeader("apikey", SupabaseConfig.PUBLISHABLE_KEY)
        .addHeader("Authorization", "Bearer $token")
        .addHeader("Content-Type", "application/json")
        .build()

    client.newCall(request).enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            callback(false, "Network error during check-in.")
        }

        override fun onResponse(call: Call, response: Response) {
            response.use {
                callback(
                    it.isSuccessful,
                    if (it.isSuccessful) "Check-in successful."
                    else "Check-in failed. Please try again."
                )
            }
        }
    })
}

fun employeeCheckOut(
    token: String,
    latitude: Double,
    longitude: Double,
    address: String,
    selfiePath: String,
    callback: (Boolean, String) -> Unit
) {
    val body = JSONObject().apply {
        put("p_lat", latitude)
        put("p_long", longitude)
        put("p_address", address)
        put("p_selfie_path", selfiePath)
    }

    val request = Request.Builder()
        .url(
            SupabaseConfig.PROJECT_URL.trimEnd('/') +
                "/rest/v1/rpc/employee_check_out"
        )
        .post(
            RequestBody.create(
                "application/json; charset=utf-8".toMediaType(),
                body.toString()
            )
        )
        .addHeader("apikey", SupabaseConfig.PUBLISHABLE_KEY)
        .addHeader("Authorization", "Bearer $token")
        .addHeader("Content-Type", "application/json")
        .build()

    client.newCall(request).enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            callback(false, "Network error during check-out.")
        }

        override fun onResponse(call: Call, response: Response) {
            response.use {
                callback(
                    it.isSuccessful,
                    if (it.isSuccessful) "Check-out successful."
                    else "Check-out failed. Please try again."
                )
            }
        }
    })
}
    fun getAttendanceRecords(
        token: String,
        callback: (Boolean, String, JSONArray?) -> Unit
    ) {
        val url = SupabaseConfig.PROJECT_URL.trimEnd('/') +
            "/rest/v1/attendance" +
            "?select=id,employee_id,attendance_date,check_in_at,check_in_address,check_out_at,check_out_address,attendance_type,admin_reason" +
            "&order=attendance_date.desc" +
            "&limit=100"

        val request = Request.Builder()
            .url(url)
            .get()
            .addHeader("apikey", SupabaseConfig.PUBLISHABLE_KEY)
            .addHeader("Authorization", "Bearer $token")
            .addHeader("Accept", "application/json")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback(false, "Network error while loading attendance.", null)
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    if (!it.isSuccessful) {
                        callback(false, "Unable to load attendance records.", null)
                        return
                    }

                    try {
                        val result = JSONArray(it.body?.string().orEmpty())
                        callback(true, "Attendance records loaded.", result)
                    } catch (e: Exception) {
                        callback(false, "Unable to read attendance data.", null)
                    }
                }
            }
        })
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
            .url(
                SupabaseConfig.PROJECT_URL.trimEnd('/') + endpoint
            )
            .addHeader("apikey", SupabaseConfig.PUBLISHABLE_KEY)
            .addHeader("Content-Type", "application/json")
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback(false, "Network error. Please try again.", null)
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
                            "Authentication failed. Check your details or email confirmation.",
                            null
                        )
                    }
                }
            }
        })
    }

fun uploadAttendanceSelfie(
    token: String,
    employeeUserId: String,
    photoFile: java.io.File,
    callback: (Boolean, String) -> Unit
) {
    val fileName = photoFile.name
    val storagePath = "$employeeUserId/$fileName"

    val request = Request.Builder()
        .url(
            SupabaseConfig.PROJECT_URL.trimEnd('/') +
                "/storage/v1/object/attendance-selfies/$storagePath"
        )
        .post(
            RequestBody.create(
                "image/jpeg".toMediaType(),
                photoFile
            )
        )
        .addHeader("apikey", SupabaseConfig.PUBLISHABLE_KEY)
        .addHeader("Authorization", "Bearer $token")
        .addHeader("Content-Type", "image/jpeg")
        .build()

    client.newCall(request).enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            callback(false, "Selfie upload failed. Check internet.")
        }

        override fun onResponse(call: Call, response: Response) {
            response.use {
                callback(
                    it.isSuccessful,
                    if (it.isSuccessful) storagePath
                    else "Selfie upload failed. Please try again."
                )
            }
        }
    })
}
}
