
package com.mondiale.modular

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF101C32)
private val Gold = Color(0xFFD6B15E)
private val White = Color(0xFFF7F8FA)

private val mainHandler = Handler(Looper.getMainLooper())

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        handleAuthIntent(intent)

        setContent {
            MondialeApp()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleAuthIntent(intent)
    }

    private fun handleAuthIntent(intent: Intent?) {
        val data: Uri = intent?.data ?: return

        if (data.scheme == "mondiale" && data.host == "auth-callback") {
            val error = data.getQueryParameter("error_description")
                ?: data.getQueryParameter("error")

            val message = when {
                !error.isNullOrBlank() ->
                    "Email verification issue: $error"

                else ->
                    "Verification link opened. Please try logging in with your email and password."
            }

            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        }
    }
}

@Composable
fun MondialeApp() {
    var screen by remember { mutableStateOf("home") }

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Navy)
                .verticalScroll(rememberScrollState())
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(25.dp))

            Text(
                "THE MONDIALE",
                color = Gold,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "MODULAR",
                color = White,
                fontSize = 16.sp,
                letterSpacing = 7.sp
            )

            Spacer(Modifier.height(35.dp))

            if (screen != "home") {
                OutlinedButton(
                    onClick = { screen = "home" },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Gold
                    )
                ) {
                    Text("← Back to Home")
                }

                Spacer(Modifier.height(25.dp))
            }

            when (screen) {
                "home" -> {
                    Text(
                        "Welcome",
                        color = White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Choose your portal to continue",
                        color = Color.LightGray
                    )

                    Spacer(Modifier.height(35.dp))

                    PortalButton("EMPLOYEE PORTAL") {
                        screen = "employee"
                    }

                    Spacer(Modifier.height(18.dp))

                    PortalButton("ADMIN PORTAL") {
                        screen = "admin"
                    }
                }

                "employee" -> EmployeeScreen()
                "admin" -> AdminScreen()
            }

            Spacer(Modifier.height(45.dp))

            Text(
                "PREMIUM ATTENDANCE & MANAGEMENT SYSTEM",
                color = Gold,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun EmployeeScreen() {
    var showRegistration by remember { mutableStateOf(false) }

    Text(
        "EMPLOYEE PORTAL",
        color = Gold,
        fontSize = 23.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(Modifier.height(20.dp))

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
            onClick = { showRegistration = false },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (!showRegistration) Gold else Color.DarkGray,
                contentColor = Navy
            )
        ) {
            Text("Login")
        }

        Button(
            onClick = { showRegistration = true },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (showRegistration) Gold else Color.DarkGray,
                contentColor = Navy
            )
        ) {
            Text("Register")
        }
    }

    Spacer(Modifier.height(25.dp))

    if (showRegistration) {
        EmployeeRegistrationForm()
    } else {
        EmployeeLoginForm()
    }
}

@Composable
fun EmployeeLoginForm() {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    Text("Employee Login", color = White, fontSize = 21.sp)

    Spacer(Modifier.height(18.dp))

    AppField("Email Address", email) { email = it }

    Spacer(Modifier.height(12.dp))

    AppField("Password", password, true) { password = it }

    Spacer(Modifier.height(22.dp))

    PortalButton(
        title = if (loading) "PLEASE WAIT..." else "LOGIN",
        enabled = !loading
    ) {
        if (email.isBlank() || password.isBlank()) {
            message = "Please enter email and password."
        } else {
            loading = true
            message = "Connecting to Supabase..."

            AuthService.login(
                email.trim(),
                password
            ) { success, result, token ->

                mainHandler.post {
                    loading = false
                    message = if (success && token != null) {
                        "Authentication successful! Employee approval verification is still pending."
                    } else {
                        result
                    }
                }
            }
        }
    }

    if (message.isNotBlank()) {
        Spacer(Modifier.height(12.dp))
        Text(message, color = Gold, fontSize = 13.sp)
    }

    Text(
        "Employee access requires account and approval verification.",
        color = Color.LightGray,
        fontSize = 12.sp
    )
}

@Composable
fun EmployeeRegistrationForm() {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("Factory") }
    var message by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    Text(
        "New Employee Registration",
        color = White,
        fontSize = 21.sp
    )

    Spacer(Modifier.height(18.dp))

    AppField("Email Address", email) { email = it }

    Spacer(Modifier.height(12.dp))

    AppField("Create Password", password, true) { password = it }

    Spacer(Modifier.height(12.dp))

    AppField("Mobile Number", mobile) { mobile = it }

    Spacer(Modifier.height(12.dp))

    AppField("Department", department) { department = it }

    Spacer(Modifier.height(18.dp))

    Text(
        "Work Location",
        color = Gold,
        fontWeight = FontWeight.Bold
    )

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf("Factory", "Office").forEach { option ->
            Button(
                onClick = { location = option },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (location == option) Gold else Color.DarkGray,
                    contentColor = Navy
                )
            ) {
                Text(option)
            }
        }
    }

    Spacer(Modifier.height(22.dp))

    PortalButton(
        title = if (loading) "PLEASE WAIT..." else "SUBMIT REGISTRATION",
        enabled = !loading
    ) {
        if (
            email.isBlank() ||
            password.isBlank() ||
            mobile.isBlank() ||
            department.isBlank()
        ) {
            message = "Please complete all fields."
        } else if (password.length < 6) {
            message = "Password must have at least 6 characters."
        } else {
            loading = true
            message = "Submitting registration..."

            AuthService.register(
                email.trim(),
                password
            ) { success, result, _ ->

                mainHandler.post {
                    loading = false
                    message = if (success) {
                        "Account created. Check your email if confirmation is required. Admin approval is still pending."
                    } else {
                        result
                    }
                }
            }
        }
    }

    if (message.isNotBlank()) {
        Spacer(Modifier.height(12.dp))
        Text(message, color = Gold, fontSize = 13.sp)
    }

    Text(
        "Your registration will require Admin approval.",
        color = Color.LightGray,
        fontSize = 12.sp
    )
}


@Composable
fun AdminScreen() {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    Text(
        "ADMIN PORTAL",
        color = Gold,
        fontSize = 23.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(Modifier.height(15.dp))

    Text(
        "Authorized Owner Login",
        color = White,
        fontSize = 17.sp
    )

    Spacer(Modifier.height(22.dp))

    AppField("Admin Email", email) {
        email = it
    }

    Spacer(Modifier.height(12.dp))

    AppField("Admin Password", password, true) {
        password = it
    }

    Spacer(Modifier.height(22.dp))

    PortalButton(
        title = if (loading) "VERIFYING..." else "ADMIN LOGIN",
        enabled = !loading
    ) {
        if (email.isBlank() || password.isBlank()) {
            message = "Please enter email and password."
        } else {
            loading = true
            message = "Verifying Admin account..."

            AuthService.adminLogin(
                email.trim(),
                password
            ) { success, result ->

                mainHandler.post {
                    loading = false
                    message = result
                }
            }
        }
    }

    if (message.isNotBlank()) {
        Spacer(Modifier.height(15.dp))
        Text(
            message,
            color = Gold,
            fontSize = 13.sp
        )
    }

    Text(
        "Only authorized and active Admin accounts can log in.",
        color = Color.LightGray,
        fontSize = 12.sp
    )
}

@Composable
fun AppField(
    label: String,
    value: String,
    isPassword: Boolean = false,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        visualTransformation = if (isPassword)
            PasswordVisualTransformation()
        else
            androidx.compose.ui.text.input.VisualTransformation.None,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = White,
            unfocusedTextColor = White,
            focusedBorderColor = Gold,
            unfocusedBorderColor = Color.LightGray,
            focusedLabelColor = Gold,
            unfocusedLabelColor = Color.LightGray,
            cursorColor = Gold
        )
    )
}

@Composable
fun PortalButton(
    title: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Gold,
            contentColor = Navy
        )
    ) {
        Text(
            title,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}
