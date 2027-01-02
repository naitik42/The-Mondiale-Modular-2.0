²
package com.mondiale.modular

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.content.Intent
import android.net.Uri
import android.Manifest
import android.location.Location
import android.location.Geocoder
import android.location.LocationManager
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import java.util.Locale
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import java.io.File
import androidx.camera.core.Preview
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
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

    private var recoveryToken by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleAuthIntent(intent)

        setContent {
            MondialeApp(
                recoveryToken = recoveryToken,
                onRecoveryComplete = { recoveryToken = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleAuthIntent(intent)
    }

    private fun handleAuthIntent(intent: Intent?) {
        val data = intent?.data ?: return

        if (data.scheme == "mondiale" && data.host == "auth-callback") {
            val fragmentParams = Uri.parse(
                "https://callback.example/?${data.fragment.orEmpty()}"
            )

            val token = data.getQueryParameter("access_token")
                ?: fragmentParams.getQueryParameter("access_token")

            val type = data.getQueryParameter("type")
                ?: fragmentParams.getQueryParameter("type")

            val error = data.getQueryParameter("error_description")
                ?: fragmentParams.getQueryParameter("error_description")

            if (!error.isNullOrBlank()) {
                Toast.makeText(
                    this,
                    "Recovery link error. Request a new link.",
                    Toast.LENGTH_LONG
                ).show()
            } else if (!token.isNullOrBlank() && type == "recovery") {
                recoveryToken = token
            } else {
                Toast.makeText(
                    this,
                    "Verification link opened. Please log in.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}

@Composable
fun MondialeApp(
    recoveryToken: String?,
    onRecoveryComplete: () -> Unit
) {
    var screen by remember { mutableStateOf("home") }

    var adminAccessToken by remember { mutableStateOf<String?>(null) }
    var adminUserId by remember { mutableStateOf<String?>(null) }
    var adminEmail by remember { mutableStateOf("") }
    var employeeAccessToken by remember { mutableStateOf<String?>(null) }
    var employeeEmail by remember { mutableStateOf("") }
    var employeeUserId by remember { mutableStateOf<String?>(null) }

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

            if (!recoveryToken.isNullOrBlank()) {
                NewPasswordScreen(
                    token = recoveryToken,
                    onComplete = onRecoveryComplete
                )
            } else {

                if (screen != "home" && screen != "admin_dashboard") {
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

                    "employee" -> EmployeeScreen(
    onLoginSuccess = { token, email, userId ->
        employeeAccessToken = token
        employeeEmail = email
        employeeUserId = userId
        screen = "employee_dashboard"
    }
)
                    "admin" -> AdminScreen(
                        onLoginSuccess = { token, userId, email ->
                            adminAccessToken = token
                            adminUserId = userId
                            adminEmail = email
                            screen = "admin_dashboard"
                        }
                    )

                                        "admin_dashboard" -> AdminDashboardScreen(
                        adminEmail = adminEmail,
                        adminToken = adminAccessToken.orEmpty(),
                        onLogout = {
                            adminAccessToken = null
                            adminUserId = null
                            adminEmail = ""
                            screen = "home"
                        }
                    )

                    "employee_dashboard" -> EmployeeDashboardScreen(
                        employeeEmail = employeeEmail,
                        employeeToken = employeeAccessToken.orEmpty(),
                        employeeUserId = employeeUserId.orEmpty(),
                        onLogout = {
                            employeeAccessToken = null
                            employeeUserId = null
                            employeeEmail = ""
                            screen = "home"
                        }
                    )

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
}


@Composable
fun EmployeeScreen(onLoginSuccess: (String, String, String) -> Unit) {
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
        EmployeeLoginForm(onLoginSuccess)
        }
}
@Composable
fun EmployeeDashboardScreen(
    employeeEmail: String,
    employeeToken: String,
    employeeUserId: String,
    onLogout: () -> Unit
) {
    var permissionMessage by remember {
        mutableStateOf("")
    }

    var cameraOpen by remember {
        mutableStateOf(false)
    }
    var gpsMessage by remember {
        mutableStateOf("Location not fetched")
    }

    var currentLatitude by remember {
        mutableStateOf<Double?>(null)
    }

    var currentLongitude by remember {
        mutableStateOf<Double?>(null)
    }

    val context = LocalContext.current

    val fusedLocationClient = remember(context) {
        LocationServices.getFusedLocationProviderClient(context)
    }

    fun fetchEmployeeLocation() {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!fineGranted && !coarseGranted) {
            gpsMessage = "Location permission required"
            return
        }

        gpsMessage = "Fetching GPS location..."

        try {
            val cancellationToken = CancellationTokenSource()

            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationToken.token
            ).addOnSuccessListener { location ->

                if (location != null) {
                    currentLatitude = location.latitude
                    currentLongitude = location.longitude

                    gpsMessage =
                        "GPS captured: ${location.latitude}, ${location.longitude}"
                } else {
                    gpsMessage = "Location unavailable. Please try again."
                }

            }.addOnFailureListener { error ->
                gpsMessage = "GPS error: ${error.message}"
            }

        } catch (e: SecurityException) {
            gpsMessage = "Location permission denied"
        }
    }
    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val cameraGranted =
                permissions[Manifest.permission.CAMERA] == true

            val locationGranted =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true

            if (cameraGranted && locationGranted) {
                permissionMessage = "Camera and GPS permissions granted."
                fetchEmployeeLocation()
                cameraOpen = true
            } else {
                permissionMessage =
                    "Camera and GPS permissions are required."
                cameraOpen = false
            }
        }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "EMPLOYEE DASHBOARD",
            color = Gold,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(25.dp))

        Text(
            "Welcome",
            color = White,
            fontSize = 22.sp
        )

        Text(
            employeeEmail,
            color = Color.LightGray,
            fontSize = 15.sp
        )

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                if (cameraOpen) {
                    cameraOpen = false
                } else {
                    permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.CAMERA,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (cameraOpen) "CLOSE CAMERA"
                else "ENABLE CAMERA & GPS"
            )
        }
        Spacer(Modifier.height(12.dp))

        Text(
            text = gpsMessage,
            color = Gold,
            fontSize = 14.sp
        )

        if (currentLatitude != null && currentLongitude != null) {
            Text(
                text = "Latitude: $currentLatitude\nLongitude: $currentLongitude",
                color = White,
                fontSize = 13.sp
            )
        }
        if (permissionMessage.isNotBlank()) {
            Spacer(Modifier.height(12.dp))

            Text(
                permissionMessage,
                color = Gold
            )
        }

        if (cameraOpen) {
            Spacer(Modifier.height(20.dp))

            CameraPreview(
                employeeToken = employeeToken,
                employeeUserId = employeeUserId,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(35.dp))

        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("LOG OUT")
        }
    }
}

@Composable
fun EmployeeLoginForm(
    onLoginSuccess: (String, String, String) -> Unit
) {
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
            message = "Verifying login..."

            AuthService.login(email.trim(), password) { success, result, token ->
                if (!success || token.isNullOrBlank()) {
                    mainHandler.post {
                        loading = false
                        message = result
                    }
                } else {
                    AuthService.getEmployeeProfile(token, email.trim()) {
                  profileSuccess, profileMessage, profile ->

                        mainHandler.post {
                            loading = false

                            if (!profileSuccess || profile == null) {
                                message = profileMessage
                            } else {
                                when (profile.optString("approval_status")) {
                                    "approved" -> {
    onLoginSuccess(
        token,
        email.trim(),
        profile.optString("user_id")
    )
}

                                    "pending" -> {
                                        message = "Your registration is pending Admin approval."
                                    }

                                    "rejected" -> {
                                        message = "Your registration was rejected. Contact Admin."
                                    }

                                    else -> {
                                        message = "Unable to verify your approval status."
                                    }
                                }
                            }
                        }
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

    PortalButton(
        title = if (loading) "PLEASE WAIT..." else "SUBMIT REGISTRATION",
        enabled = !loading
    ) {
        if (email.isBlank() || password.isBlank() ||
            mobile.isBlank() || department.isBlank()
        ) {
            message = "Please complete all fields."
        } else if (password.length < 6) {
            message = "Password must have at least 6 characters."
        } else {
            loading = true
            message = "Submitting registration..."

            AuthService.register(
    email.trim(),
    password,
    mobile.trim(),
    department.trim(),
    location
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
fun AdminScreen(
    onLoginSuccess: (String, String, String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var forgotPassword by remember { mutableStateOf(false) }

    Text(
        "ADMIN PORTAL",
        color = Gold,
        fontSize = 23.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(Modifier.height(15.dp))

    Text(
        if (forgotPassword) "Reset Admin Password" else "Authorized Owner Login",
        color = White,
        fontSize = 17.sp
    )

    Spacer(Modifier.height(22.dp))

    AppField("Admin Email", email) { email = it }

    if (!forgotPassword) {
        Spacer(Modifier.height(12.dp))

        AppField("Admin Password", password, true) { password = it }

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

                AuthService.adminLogin(email.trim(), password) {
                        success, result, token, userId ->

                    mainHandler.post {
                        loading = false
                        message = result

                        if (
                            success &&
                            !token.isNullOrBlank() &&
                            !userId.isNullOrBlank()
                        ) {
                            onLoginSuccess(
                                token,
                                userId,
                                email.trim()
                            )
                        }
                    }
                }
            }
        }

        TextButton(
            onClick = {
                forgotPassword = true
                message = ""
            }
        ) {
            Text("Forgot Password?", color = Gold)
        }

    } else {
        Spacer(Modifier.height(20.dp))

        PortalButton(
            title = if (loading) "SENDING..." else "SEND RESET EMAIL",
            enabled = !loading
        ) {
            if (email.isBlank()) {
                message = "Please enter your Admin email."
            } else {
                loading = true
                message = "Sending reset email..."

                AuthService.requestPasswordReset(email.trim()) { success, result ->
                    mainHandler.post {
                        loading = false
                        message = result
                    }
                }
            }
        }

        TextButton(
            onClick = {
                forgotPassword = false
                message = ""
            }
        ) {
            Text("Back to Admin Login", color = Gold)
        }
    }

    if (message.isNotBlank()) {
        Spacer(Modifier.height(15.dp))
        Text(message, color = Gold, fontSize = 13.sp)
    }

    Text(
        "Only authorized and active Admin accounts can log in.",
        color = Color.LightGray,
        fontSize = 12.sp
    )
}

@Composable
fun AdminDashboardScreen(
    adminEmail: String,
    adminToken: String,
    onLogout: () -> Unit
) {
    var employees by remember {
        mutableStateOf(org.json.JSONArray())
    }
    var message by remember { mutableStateOf("Loading pending employees...") }
    var loading by remember { mutableStateOf(false) }
    var processingUserId by remember { mutableStateOf("") }
    var attendanceRecords by remember {
        mutableStateOf(org.json.JSONArray())
    }
    var attendanceMessage by remember {
        mutableStateOf("Attendance records not loaded.")
    }
    var attendanceLoading by remember {
        mutableStateOf(false)
    }


    fun loadEmployees() {
        loading = true
        message = "Loading pending employees..."

        AuthService.getPendingEmployees(adminToken) { success, result, data ->
            mainHandler.post {
                loading = false
                if (success && data != null) {
                    employees = data
                    message = if (data.length() == 0) {
                        "No pending employee registrations."
                    } else {
                        "${data.length()} pending employee(s) found."
                    }
                } else {
                    message = result
                }
            }
        }
    }


    fun loadAttendanceRecords() {
        attendanceLoading = true
        attendanceMessage = "Loading attendance records..."

        AuthService.getAttendanceRecords(adminToken) { success, result, data ->
            mainHandler.post {
                attendanceLoading = false

                if (success && data != null) {
                    attendanceRecords = data
                    attendanceMessage =
                        if (data.length() == 0) {
                            "No attendance records found."
                        } else {
                            "${data.length()} attendance record(s) found."
                        }
                } else {
                    attendanceMessage = result
                }
            }
        }
    }

    LaunchedEffect(adminToken) {
        loadEmployees()
    }

    Text(
        "ADMIN DASHBOARD",
        color = Gold,
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(Modifier.height(10.dp))

    Text(
        "Welcome, Admin",
        color = White,
        fontSize = 21.sp,
        fontWeight = FontWeight.SemiBold
    )

    Text(adminEmail, color = Color.LightGray, fontSize = 13.sp)

    Spacer(Modifier.height(20.dp))

    Text(
        "EMPLOYEE MANAGEMENT",
        color = Gold,
        fontSize = 19.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(Modifier.height(10.dp))

    Button(
        onClick = { loadEmployees() },
        enabled = !loading,
        colors = ButtonDefaults.buttonColors(containerColor = Gold)
    ) {
        Text("REFRESH EMPLOYEES", color = Navy)
    }

    Spacer(Modifier.height(10.dp))

    Text(message, color = White, fontSize = 13.sp)

    Spacer(Modifier.height(12.dp))

    for (index in 0 until employees.length()) {
        val employee = employees.optJSONObject(index) ?: continue
        val userId = employee.optString("user_id")
        val email = employee.optString("email", "No email")
        val mobile = employee.optString("mobile_number", "Not provided")
        val department = employee.optString("department", "Not provided")
        val location = employee.optString("work_location", "Not provided")

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 7.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1C2B45)
            ),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(email, color = Gold, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(7.dp))
                Text("Mobile: $mobile", color = White)
                Text("Department: $department", color = White)
                Text("Work Location: $location", color = White)
                Text("Status: Pending", color = Color.LightGray)

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            processingUserId = userId
                            AuthService.updateEmployeeApproval(
                                adminToken, userId, "approved"
                            ) { success, result ->
                                mainHandler.post {
                                    processingUserId = ""
                                    message = result
                                    if (success) loadEmployees()
                                }
                            }
                        },
                        enabled = processingUserId.isEmpty(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF247A4A)
                        )
                    ) {
                        Text("APPROVE")
                    }

                    Button(
                        onClick = {
                            processingUserId = userId
                            AuthService.updateEmployeeApproval(
                                adminToken, userId, "rejected"
                            ) { success, result ->
                                mainHandler.post {
                                    processingUserId = ""
                                    message = result
                                    if (success) loadEmployees()
                                }
                            }
                        },
                        enabled = processingUserId.isEmpty(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF9B3434)
                        )
                    ) {
                        Text("REJECT")
                    }
                }

                if (processingUserId == userId) {
                    Text("Updating...", color = Gold, fontSize = 12.sp)
                }
            }
        }
    }

    Spacer(Modifier.height(20.dp))


    Spacer(Modifier.height(20.dp))

    Text(
        "ATTENDANCE RECORDS",
        color = Gold,
        fontSize = 19.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(Modifier.height(10.dp))

    Button(
        onClick = { loadAttendanceRecords() },
        enabled = !attendanceLoading,
        colors = ButtonDefaults.buttonColors(containerColor = Gold)
    ) {
        Text(
            if (attendanceLoading) "LOADING..." else "REFRESH ATTENDANCE",
            color = Navy
        )
    }

    Spacer(Modifier.height(10.dp))

    Text(attendanceMessage, color = White, fontSize = 13.sp)

    Spacer(Modifier.height(10.dp))

    for (index in 0 until attendanceRecords.length()) {
        val record = attendanceRecords.optJSONObject(index) ?: continue

        val employeeId = record.optString("employee_id", "Unknown")
        val date = record.optString("attendance_date", "Not available")
        val checkIn = record.optString("check_in_at", "Not recorded")
        val checkInAddress = record.optString("check_in_address", "Not available")
        val checkOut = record.optString("check_out_at", "Not recorded")
        val checkOutAddress = record.optString("check_out_address", "Not available")
        val type = record.optString("attendance_type", "Unknown")
        val reason = record.optString("admin_reason", "")

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 7.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1C2B45)
            ),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Date: $date", color = Gold, fontWeight = FontWeight.Bold)
                Text("Employee ID: $employeeId", color = White)
                Spacer(Modifier.height(8.dp))
                Text("Check-in: $checkIn", color = White)
                Text("Check-in location: $checkInAddress", color = Color.LightGray)
                Spacer(Modifier.height(8.dp))
                Text("Check-out: $checkOut", color = White)
                Text("Check-out location: $checkOutAddress", color = Color.LightGray)
                Spacer(Modifier.height(8.dp))
                Text("Type: $type", color = Gold)

                if (reason.isNotBlank()) {
                    Text("Admin reason: $reason", color = Color.LightGray)
                }
            }
        }
    }


    DashboardItem(
        title = "Leave Requests",
        description = "Review and manage employee leave applications"
    )


    Spacer(Modifier.height(25.dp))

    PortalButton("LOG OUT") {
        onLogout()
    }
}

@Composable
fun DashboardItem(
    title: String,
    description: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1C2B45)
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                title,
                color = Gold,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(description, color = White, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                "Integration pending",
                color = Color.LightGray,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun NewPasswordScreen(
    token: String,
    onComplete: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    Text(
        "CREATE NEW PASSWORD",
        color = Gold,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(Modifier.height(25.dp))

    AppField("New Password", password, true) { password = it }

    Spacer(Modifier.height(12.dp))

    AppField("Confirm New Password", confirmPassword, true) {
        confirmPassword = it
    }

    Spacer(Modifier.height(22.dp))

    PortalButton(
        title = if (loading) "UPDATING..." else "UPDATE PASSWORD",
        enabled = !loading
    ) {
        if (password.length < 6) {
            message = "Password must have at least 6 characters."
        } else if (password != confirmPassword) {
            message = "Passwords do not match."
        } else {
            loading = true
            message = "Updating password..."

            AuthService.updatePassword(token, password) { success, result ->
                mainHandler.post {
                    loading = false
                    message = result

                    if (success) {
                        onComplete()
                    }
                }
            }
        }
    }

    if (message.isNotBlank()) {
        Spacer(Modifier.height(15.dp))
        Text(message, color = Gold, fontSize = 13.sp)
    }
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
@Composable
fun CameraPreview(
    employeeToken: String,
    employeeUserId: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture =
    remember { ProcessCameraProvider.getInstance(context) }

DisposableEffect(lifecycleOwner) {
    onDispose {
        cameraProviderFuture.addListener({
            cameraProviderFuture.get().unbindAll()
        }, ContextCompat.getMainExecutor(context))
    }
}
    val previewView = remember {
        PreviewView(context)
    }

    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(
                ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY
            )
            .build()
    }

    var captureMessage by remember {
        mutableStateOf("Camera ready")
    }

    LaunchedEffect(Unit) {
        cameraProviderFuture.addListener({

            val cameraProvider =
                cameraProviderFuture.get()

            val preview = Preview.Builder()
                .build()
                .also {
                    it.surfaceProvider =
                        previewView.surfaceProvider
                }

            try {
                cameraProvider.unbindAll()

                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_FRONT_CAMERA,
                    preview,
                    imageCapture
                )
            } catch (e: Exception) {
                captureMessage = "Camera failed: ${e.message}"
            }

        }, ContextCompat.getMainExecutor(context))
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
        )

        Spacer(Modifier.height(15.dp))

        Button(
            onClick = {
                val photoFile = File(
                    context.cacheDir,
                    "selfie_${System.currentTimeMillis()}.jpg"
                )

                val outputOptions =
                    ImageCapture.OutputFileOptions
                        .Builder(photoFile)
                        .build()

                imageCapture.takePicture(
                    outputOptions,
                    ContextCompat.getMainExecutor(context),
                    object : ImageCapture.OnImageSavedCallback {


override fun onImageSaved(
    output: ImageCapture.OutputFileResults
) {
    captureMessage = "Uploading selfie..."

    AuthService.uploadAttendanceSelfie(
        token = employeeToken,
        employeeUserId = employeeUserId,
        photoFile = photoFile
    ) { success, result ->

        ContextCompat.getMainExecutor(context).execute {
            captureMessage = if (success) {
                "Selfie uploaded successfully!"
            } else {
                result
            }
        }
    }
}

                        override fun onError(
                            exception: ImageCaptureException
                        ) {
                            captureMessage =
                                "Capture failed: ${exception.message}"
                        }
                    }
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("CAPTURE SELFIE")
        }

        Text(
            captureMessage,
            color = Gold
        )
    }
}
