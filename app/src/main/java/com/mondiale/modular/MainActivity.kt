
package com.mondiale.modular

import android.os.Bundle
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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MondialeApp()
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

                "employee" -> {
                    EmployeeScreen()
                }

                "admin" -> {
                    AdminScreen()
                }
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

    Text("Employee Login", color = White, fontSize = 21.sp)

    Spacer(Modifier.height(18.dp))

    AppField("Email Address", email) { email = it }

    Spacer(Modifier.height(12.dp))

    AppField("Password", password, true) { password = it }

    Spacer(Modifier.height(22.dp))

    PortalButton("LOGIN") {
        // Supabase authentication will be connected next.
    }

    Text(
        "Login will work after backend connection.",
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

    Text("New Employee Registration", color = White, fontSize = 21.sp)

    Spacer(Modifier.height(18.dp))

    AppField("Email Address", email) { email = it }

    Spacer(Modifier.height(12.dp))

    AppField("Create Password", password, true) { password = it }

    Spacer(Modifier.height(12.dp))

    AppField("Mobile Number", mobile) { mobile = it }

    Spacer(Modifier.height(12.dp))

    AppField("Department", department) { department = it }

    Spacer(Modifier.height(18.dp))

    Text("Work Location", color = Gold, fontWeight = FontWeight.Bold)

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

    PortalButton("SUBMIT REGISTRATION") {
        // Registration and Admin approval will be connected next.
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

    AppField("Admin Email", email) { email = it }

    Spacer(Modifier.height(12.dp))

    AppField("Admin Password", password, true) { password = it }

    Spacer(Modifier.height(22.dp))

    PortalButton("ADMIN LOGIN") {
        // Only the authorized Supabase owner will be allowed.
    }

    Text(
        "Admin access will be verified securely by the backend.",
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
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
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
