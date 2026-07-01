package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Drug
import com.example.data.Patient
import com.example.data.Report
import java.text.SimpleDateFormat
import java.util.*

// --- HELPER GRAPHICS & COMPONENTES ---

@Composable
fun MedicalCrossIcon(modifier: Modifier = Modifier, tint: Color = MaterialTheme.colorScheme.primary) {
    Canvas(modifier = modifier.size(48.dp)) {
        val w = size.width
        val h = size.height
        val barWidth = w * 0.28f
        
        // Draw Shadow
        drawCircle(
            color = tint.copy(alpha = 0.1f),
            radius = w * 0.5f,
            center = Offset(w / 2f, h / 2f)
        )

        // Vertical Bar
        drawRect(
            color = tint,
            topLeft = Offset((w - barWidth) / 2f, h * 0.15f),
            size = Size(barWidth, h * 0.7f)
        )
        // Horizontal Bar
        drawRect(
            color = tint,
            topLeft = Offset(w * 0.15f, (h - barWidth) / 2f),
            size = Size(w * 0.7f, barWidth)
        )
    }
}

// --- MAIN RESPONSIVE SHELL ---

sealed class Screen(val title: String, val icon: ImageVector, val route: String) {
    object Dashboard : Screen("Dashboard", Icons.Default.Dashboard, "dashboard")
    object Patients : Screen("Pasien", Icons.Default.People, "patients")
    object Drugs : Screen("Obat", Icons.Default.LocalPharmacy, "drugs")
    object Reports : Screen("Laporan", Icons.AutoMirrored.Filled.Assignment, "reports")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppShell(
    viewModel: RitmaViewModel,
    onLogout: () -> Unit
) {
    val configuration = LocalConfiguration.current
    val isWideScreen = configuration.screenWidthDp >= 600
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Dashboard) }

    val patients by viewModel.patients.collectAsStateWithLifecycle()
    val drugs by viewModel.drugs.collectAsStateWithLifecycle()
    val reports by viewModel.reports.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            if (!isWideScreen) {
                NavigationBar(
                    modifier = Modifier
                        .height(80.dp)
                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                        .testTag("bottom_nav_bar"),
                    containerColor = Color(0xFFF3EDF7),
                    tonalElevation = 8.dp
                ) {
                    val screens = listOf(Screen.Dashboard, Screen.Patients, Screen.Drugs, Screen.Reports)
                    screens.forEach { screen ->
                        NavigationBarItem(
                            modifier = Modifier.testTag("nav_btn_${screen.route}"),
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                            selected = currentScreen == screen,
                            onClick = { currentScreen = screen },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF006A6A),
                                selectedTextColor = Color(0xFF006A6A),
                                indicatorColor = Color(0xFFCCE8E8),
                                unselectedIconColor = Color(0xFF64748B),
                                unselectedTextColor = Color(0xFF64748B)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isWideScreen) {
                // Navigation Rail for Wide Screens (Tablets / Landscape)
                NavigationRail(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(80.dp)
                        .testTag("side_nav_rail"),
                    containerColor = MaterialTheme.colorScheme.surface,
                    header = {
                        Box(
                            modifier = Modifier
                                .padding(vertical = 16.dp)
                                .size(48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            MedicalCrossIcon(modifier = Modifier.fillMaxSize(0.8f))
                        }
                    }
                ) {
                    val screens = listOf(Screen.Dashboard, Screen.Patients, Screen.Drugs, Screen.Reports)
                    Spacer(modifier = Modifier.weight(1f))
                    screens.forEach { screen ->
                        NavigationRailItem(
                            modifier = Modifier.testTag("rail_btn_${screen.route}"),
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title, fontSize = 11.sp) },
                            selected = currentScreen == screen,
                            onClick = { currentScreen = screen }
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    NavigationRailItem(
                        modifier = Modifier.testTag("rail_btn_logout"),
                        icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Keluar") },
                        label = { Text("Keluar", fontSize = 11.sp) },
                        selected = false,
                        onClick = {
                            viewModel.logout()
                            onLogout()
                        }
                    )
                }
            }

            // Main Content Area with Staggered Transition
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
                    },
                    label = "ScreenTransition"
                ) { target ->
                    when (target) {
                        is Screen.Dashboard -> DashboardScreen(viewModel, patients, drugs, reports, onNavigateTo = { currentScreen = it })
                        is Screen.Patients -> PatientsScreen(viewModel, patients, drugs)
                        is Screen.Drugs -> DrugsScreen(viewModel, drugs)
                        is Screen.Reports -> ReportsScreen(viewModel, reports, patients, drugs)
                    }
                }
            }
        }
    }
}

// --- SCREEN 1: LOGIN SCREEN ---

@Composable
fun LoginScreen(
    viewModel: RitmaViewModel,
    onLoginSuccess: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isError by remember { mutableStateOf(false) }

    val loginError by viewModel.loginError.collectAsStateWithLifecycle()
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) {
            onLoginSuccess()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4FBFA)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .widthIn(max = 420.dp)
                .testTag("login_card"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFB0D2D2)),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                
                // Custom Medical Icon & Logo styled in Green
                MedicalCrossIcon(modifier = Modifier.size(64.dp), tint = Color(0xFF006A6A))
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Ritma Care",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp
                    ),
                    color = Color(0xFF006A6A),
                    modifier = Modifier.testTag("login_app_title")
                )
                
                Text(
                    text = "Klinik Kesehatan Civitas Akademika",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF475569),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Username Input
                OutlinedTextField(
                    value = username,
                    onValueChange = { 
                        username = it
                        isError = false
                        viewModel.clearLoginError()
                    },
                    label = { Text("Username Admin") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Username", tint = Color(0xFF006A6A)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("username_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    isError = isError || loginError != null,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF006A6A),
                        unfocusedBorderColor = Color(0xFFCBD5E1),
                        focusedLabelColor = Color(0xFF006A6A),
                        unfocusedLabelColor = Color(0xFF64748B)
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Password Input
                OutlinedTextField(
                    value = password,
                    onValueChange = { 
                        password = it
                        isError = false
                        viewModel.clearLoginError()
                    },
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password", tint = Color(0xFF006A6A)) },
                    trailingIcon = {
                        val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                        val description = if (passwordVisible) "Sembunyikan password" else "Tampilkan password"
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(imageVector = image, contentDescription = description, tint = Color(0xFF006A6A))
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("password_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    isError = isError || loginError != null,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF006A6A),
                        unfocusedBorderColor = Color(0xFFCBD5E1),
                        focusedLabelColor = Color(0xFF006A6A),
                        unfocusedLabelColor = Color(0xFF64748B)
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Error Message Panel
                val currentError = loginError
                if (currentError != null) {
                    Text(
                        text = currentError,
                        color = Color(0xFFEF4444),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .testTag("login_error_text"),
                        textAlign = TextAlign.Center
                    )
                }

                // Login Button (Green)
                Button(
                    onClick = {
                        if (username.isBlank() || password.isBlank()) {
                            isError = true
                        } else {
                            viewModel.login(username, password)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("login_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF006A6A),
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Masuk Sistem",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

// --- SCREEN 2: DASHBOARD SCREEN ---

@Composable
fun DashboardScreen(
    viewModel: RitmaViewModel,
    patients: List<Patient>,
    drugs: List<Drug>,
    reports: List<Report>,
    onNavigateTo: (Screen) -> Unit
) {
    val lowStockCount = drugs.count { it.stock < 10 }
    val totalStock = drugs.sumOf { it.stock }

    val isDark by viewModel.isDarkMode.collectAsStateWithLifecycle()
    
    val bgThemeColor = if (isDark) Color(0xFF0A1212) else Color(0xFFF4FBFA)
    val cardThemeColor = if (isDark) Color(0xFF162525) else Color.White
    val borderThemeColor = if (isDark) Color(0xFF263A3A) else Color(0xFFE2E8F0)
    val headerTextColor = if (isDark) Color(0xFFE2F1F1) else Color(0xFF002020)
    val primaryGreenColor = if (isDark) Color(0xFF80D8D8) else Color(0xFF006A6A)
    val lightContainerColor = if (isDark) Color(0xFF1B3B3B) else Color(0xFFCCE8E8)
    val highlightBorderColor = if (isDark) Color(0xFF335C5C) else Color(0xFFB0D2D2)
    val bodyTextColor = if (isDark) Color(0xFFCBD5E1) else Color(0xFF1E293B)
    val labelTextColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_screen")
            .background(bgThemeColor)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Geometric Balance Spec Header Section
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Ritma Care",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp
                        ),
                        color = headerTextColor
                    )
                    Text(
                        text = "ADMIN DASHBOARD",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        ),
                        color = primaryGreenColor
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Dark Mode Toggle Switch
                    IconButton(
                        modifier = Modifier.testTag("dashboard_toggle_dark"),
                        onClick = { viewModel.toggleDarkMode() }
                    ) {
                        Icon(
                            imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle Dark Mode",
                            tint = if (isDark) Color(0xFFFDBA74) else primaryGreenColor
                        )
                    }

                    // Portrait Mobile Logout button placed elegantly
                    val configuration = LocalConfiguration.current
                    val isWideScreen = configuration.screenWidthDp >= 600
                    if (!isWideScreen) {
                        IconButton(
                            modifier = Modifier.testTag("mobile_logout_btn"),
                            onClick = { viewModel.logout() }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Logout",
                                tint = primaryGreenColor
                            )
                        }
                    }

                    // Rounded avatar with border
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(lightContainerColor)
                            .border(2.dp, if (isDark) Color(0xFF263A3A) else Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "AD",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = primaryGreenColor
                        )
                    }
                }
            }
        }

        // Stats Grid Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Card 1: Total Patients (Soft light teal highlight container)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(112.dp)
                        .testTag("stat_patients")
                        .clickable { onNavigateTo(Screen.Patients) },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = lightContainerColor),
                    border = Spacer(modifier = Modifier.size(1.dp)).let {
                        androidx.compose.foundation.BorderStroke(1.dp, highlightBorderColor)
                    }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(if (isDark) Color(0xFF2C4A4A) else Color.White.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Group,
                                contentDescription = "Total Pasien",
                                tint = primaryGreenColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = patients.size.toString(),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = headerTextColor
                            )
                            Text(
                                text = "TOTAL PASIEN",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = primaryGreenColor
                            )
                        }
                    }
                }

                // Card 2: Stock of Drugs (White elegant card with slate text)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(112.dp)
                        .testTag("stat_drugs")
                        .clickable { onNavigateTo(Screen.Drugs) },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = cardThemeColor),
                    border = Spacer(modifier = Modifier.size(1.dp)).let {
                        androidx.compose.foundation.BorderStroke(1.dp, borderThemeColor)
                    }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(bgThemeColor, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Medication,
                                contentDescription = "Stok Obat",
                                tint = primaryGreenColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = totalStock.toString(),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = bodyTextColor
                            )
                            Text(
                                text = "STOK OBAT",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = labelTextColor
                            )
                        }
                    }
                }
            }
        }

        // Low Stock Alert Warning Banner (Dynamic)
        if (lowStockCount > 0) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stat_low_stock"),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                    shape = RoundedCornerShape(16.dp),
                    border = Spacer(modifier = Modifier.size(1.dp)).let {
                        androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFCA5A5))
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFFEF4444), shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = "Peringatan", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Perhatian: Stok Obat Menipis!",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFF991B1B)
                            )
                            Text(
                                text = "Ada $lowStockCount obat yang stoknya kurang dari 10 unit.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFB91C1C)
                            )
                        }
                        TextButton(
                            onClick = { onNavigateTo(Screen.Drugs) },
                            colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFEF4444))
                        ) {
                            Text("Periksa", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Patient Data Section (Geometric Balance spec white card list layout)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = cardThemeColor),
                border = Spacer(modifier = Modifier.size(1.dp)).let {
                    androidx.compose.foundation.BorderStroke(1.dp, borderThemeColor)
                }
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header row inside patient card
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Data Pasien Masuk",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = bodyTextColor
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(100.dp))
                                .background(lightContainerColor)
                                .clickable { onNavigateTo(Screen.Patients) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "LIHAT SEMUA",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = primaryGreenColor
                            )
                        }
                    }

                    // Table headers
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(bgThemeColor)
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "NAMA & JURUSAN",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            ),
                            color = labelTextColor,
                            modifier = Modifier.weight(2f)
                        )
                        Text(
                            text = "NO KAMAR",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            ),
                            color = labelTextColor,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "OBAT",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            ),
                            color = labelTextColor,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.End
                        )
                    }

                    // Table contents (from real Patients database)
                    val displayPatients = patients.take(4)
                    if (displayPatients.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Belum ada pasien terdaftar.",
                                style = MaterialTheme.typography.bodySmall,
                                color = labelTextColor
                            )
                        }
                    } else {
                        Column {
                            displayPatients.forEachIndexed { index, patient ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(2f)) {
                                        Text(
                                            text = patient.fullName,
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                            color = bodyTextColor
                                        )
                                        Text(
                                            text = "${patient.major} • Sem ${patient.semester}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = labelTextColor
                                        )
                                    }
                                    Text(
                                        text = patient.roomNumber.replace("Kamar ", ""),
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                        color = bodyTextColor,
                                        modifier = Modifier.weight(1f),
                                        textAlign = TextAlign.Center
                                    )
                                    
                                    // Custom colored badge depending on the requested medicine
                                    Box(
                                        modifier = Modifier.weight(1f),
                                        contentAlignment = Alignment.CenterEnd
                                    ) {
                                        val med = patient.requestedMedicine
                                        val (badgeBg, badgeText) = when {
                                            med.contains("Paracetamol", ignoreCase = true) -> 
                                                (if (isDark) Color(0xFF3B1E1E) else Color(0xFFFEF2F2)) to Color(0xFFEF4444)
                                            med.contains("Antasida", ignoreCase = true) ->
                                                (if (isDark) Color(0xFF1E2E3E) else Color(0xFFEFF6FF)) to Color(0xFF3B82F6)
                                            med.contains("OBH", ignoreCase = true) ->
                                                (if (isDark) Color(0xFF3E2D1E) else Color(0xFFFFF7ED)) to Color(0xFFF97316)
                                            else ->
                                                (if (isDark) Color(0xFF1E3E2E) else Color(0xFFF0FDF4)) to Color(0xFF10B981)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(badgeBg)
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = if (med.length > 12) med.take(10) + ".." else med,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = badgeText
                                            )
                                        }
                                    }
                                }
                                if (index < displayPatients.size - 1) {
                                    HorizontalDivider(
                                        color = borderThemeColor,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick Actions Section (Geometric Balance footer actions layout)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Action 1: Buat Laporan (Orange)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("stat_reports")
                        .clickable { onNavigateTo(Screen.Reports) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cardThemeColor),
                    border = Spacer(modifier = Modifier.size(1.dp)).let {
                        androidx.compose.foundation.BorderStroke(1.dp, borderThemeColor)
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(if (isDark) Color(0xFF45220F) else Color(0xFFFFEDD5), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = "Buat Laporan",
                                tint = if (isDark) Color(0xFFFB923C) else Color(0xFFEA580C),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = "Buat Laporan",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = bodyTextColor
                        )
                    }
                }

                // Action 2: Update Stok (Green)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateTo(Screen.Drugs) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cardThemeColor),
                    border = Spacer(modifier = Modifier.size(1.dp)).let {
                        androidx.compose.foundation.BorderStroke(1.dp, borderThemeColor)
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(if (isDark) Color(0xFF103E2E) else Color(0xFFD1FAE5), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Inventory2,
                                contentDescription = "Update Stok",
                                tint = if (isDark) Color(0xFF34D399) else Color(0xFF059669),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = "Update Stok",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = bodyTextColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    icon: ImageVector,
    containerColor: Color,
    iconColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(115.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(containerColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = title, tint = iconColor, modifier = Modifier.size(16.dp))
                }
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun QuickNavCard(
    modifier: Modifier = Modifier,
    title: String,
    desc: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(90.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.06f)),
        border = Spacer(modifier = Modifier.size(1.dp)).let {
            androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.15f))
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = title, tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = color,
                textAlign = TextAlign.Center
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// --- SCREEN 3: PATIENT DATA SCREEN (CRUD) ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientsScreen(
    viewModel: RitmaViewModel,
    patients: List<Patient>,
    drugs: List<Drug>
) {
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf<Patient?>(null) }
    var showDeleteConfirm by remember { mutableStateOf<Patient?>(null) }

    val filteredPatients = patients.filter {
        it.fullName.contains(searchQuery, ignoreCase = true) ||
        it.major.contains(searchQuery, ignoreCase = true) ||
        it.roomNumber.contains(searchQuery, ignoreCase = true)
    }

    val isDark by viewModel.isDarkMode.collectAsStateWithLifecycle()
    
    val bgThemeColor = if (isDark) Color(0xFF0A1212) else Color(0xFFF4FBFA)
    val cardThemeColor = if (isDark) Color(0xFF162525) else Color.White
    val borderThemeColor = if (isDark) Color(0xFF263A3A) else Color(0xFFE2E8F0)
    val headerTextColor = if (isDark) Color(0xFFE2F1F1) else Color(0xFF002020)
    val primaryGreenColor = if (isDark) Color(0xFF80D8D8) else Color(0xFF006A6A)
    val lightContainerColor = if (isDark) Color(0xFF1B3B3B) else Color(0xFFCCE8E8)
    val highlightBorderColor = if (isDark) Color(0xFF335C5C) else Color(0xFFB0D2D2)
    val bodyTextColor = if (isDark) Color(0xFFCBD5E1) else Color(0xFF1E293B)
    val labelTextColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                modifier = Modifier.testTag("add_patient_fab"),
                onClick = { showAddDialog = true },
                containerColor = primaryGreenColor,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Pasien")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("patients_screen")
                .background(bgThemeColor)
                .padding(16.dp)
        ) {
            // Geometric Balance Spec Header Section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Ritma Care",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp
                        ),
                        color = headerTextColor
                    )
                    Text(
                        text = "DATA PASIEN MASUK",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        ),
                        color = primaryGreenColor
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Dark Mode Toggle
                    IconButton(
                        modifier = Modifier.testTag("patients_toggle_dark"),
                        onClick = { viewModel.toggleDarkMode() }
                    ) {
                        Icon(
                            imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle Dark Mode",
                            tint = if (isDark) Color(0xFFFDBA74) else primaryGreenColor
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(lightContainerColor)
                            .border(2.dp, if (isDark) Color(0xFF263A3A) else Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "AD",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = primaryGreenColor
                        )
                    }
                }
            }

            // Quick Stats Grid for Patients Screen
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Card 1: Total Patients (Soft light teal highlight container)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(112.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = lightContainerColor),
                    border = Spacer(modifier = Modifier.size(1.dp)).let {
                        androidx.compose.foundation.BorderStroke(1.dp, highlightBorderColor)
                    }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(if (isDark) Color(0xFF2C4A4A) else Color.White.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Group,
                                contentDescription = "Total Pasien",
                                tint = primaryGreenColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = patients.size.toString(),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = headerTextColor
                            )
                            Text(
                                text = "TOTAL PASIEN",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = primaryGreenColor
                            )
                        }
                    }
                }

                // Card 2: Requested Medicine Count (White elegant card)
                val reqCount = patients.count { it.requestedMedicine.isNotBlank() && it.requestedMedicine != "Tidak ada" && it.requestedMedicine != "-" }
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(112.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = cardThemeColor),
                    border = Spacer(modifier = Modifier.size(1.dp)).let {
                        androidx.compose.foundation.BorderStroke(1.dp, borderThemeColor)
                    }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(bgThemeColor, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Medication,
                                contentDescription = "Permintaan Obat",
                                tint = primaryGreenColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = reqCount.toString(),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = bodyTextColor
                            )
                            Text(
                                text = "PERMINTAAN OBAT",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = labelTextColor
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari nama, jurusan, atau no kamar...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = primaryGreenColor) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("patient_search"),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = primaryGreenColor,
                    unfocusedBorderColor = borderThemeColor,
                    focusedLabelColor = primaryGreenColor,
                    unfocusedLabelColor = labelTextColor,
                    focusedTextColor = bodyTextColor,
                    unfocusedTextColor = bodyTextColor,
                    focusedContainerColor = cardThemeColor,
                    unfocusedContainerColor = cardThemeColor
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredPatients.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Not Found",
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tidak ada data pasien yang cocok.",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredPatients) { patient ->
                        PatientItemCard(
                            patient = patient,
                            onEdit = { showEditDialog = patient },
                            onDelete = { showDeleteConfirm = patient }
                        )
                    }
                }
            }
        }
    }

    // Add Patient Dialog
    if (showAddDialog) {
        PatientFormDialog(
            title = "Tambah Pasien Baru",
            drugs = drugs,
            onDismiss = { showAddDialog = false },
            onSubmit = { name, major, sem, room, med ->
                viewModel.addPatient(name, major, sem, room, med)
                showAddDialog = false
            }
        )
    }

    // Edit Patient Dialog
    val editingPatient = showEditDialog
    if (editingPatient != null) {
        PatientFormDialog(
            title = "Edit Data Pasien",
            patient = editingPatient,
            drugs = drugs,
            onDismiss = { showEditDialog = null },
            onSubmit = { name, major, sem, room, med ->
                viewModel.updatePatient(editingPatient.id, name, major, sem, room, med)
                showEditDialog = null
            }
        )
    }

    // Delete Confirm Dialog
    val deletingPatient = showDeleteConfirm
    if (deletingPatient != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = null },
            title = { Text("Hapus Data Pasien?") },
            text = { Text("Apakah Anda yakin ingin menghapus data pasien atas nama ${deletingPatient.fullName}? Tindakan ini tidak dapat dibatalkan.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deletePatient(deletingPatient)
                        showDeleteConfirm = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Hapus", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun PatientItemCard(
    patient: Patient,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background == Color(0xFF0A1212)
    val cardBg = if (isDark) Color(0xFF162525) else Color.White
    val borderCol = if (isDark) Color(0xFF263A3A) else Color(0xFFE2E8F0)
    val primaryGreen = if (isDark) Color(0xFF80D8D8) else Color(0xFF006A6A)
    val bodyText = if (isDark) Color(0xFFCBD5E1) else Color(0xFF1E293B)
    val labelText = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val dividerCol = if (isDark) Color(0xFF263A3A) else Color(0xFFF1F5F9)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("patient_card_${patient.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = androidx.compose.foundation.BorderStroke(1.dp, borderCol),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = patient.fullName,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = primaryGreen,
                        modifier = Modifier.testTag("patient_name_${patient.id}")
                    )
                    Text(
                        text = "${patient.major} • Semester ${patient.semester}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = labelText
                    )
                }
                
                // Action Buttons with test tags
                Row {
                    IconButton(
                        modifier = Modifier.testTag("edit_patient_${patient.id}"),
                        onClick = onEdit
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Pasien", tint = primaryGreen)
                    }
                    IconButton(
                        modifier = Modifier.testTag("delete_patient_${patient.id}"),
                        onClick = onDelete
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus Pasien", tint = Color(0xFFEF4444))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(color = dividerCol)

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Room Number Info Badge
                Column {
                    Text(
                        text = "Nomor Kamar",
                        style = MaterialTheme.typography.labelSmall,
                        color = labelText
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.MeetingRoom,
                            contentDescription = "Room",
                            tint = primaryGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = patient.roomNumber,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = bodyText
                        )
                    }
                }

                // Requested Medicine Info Badge
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Obat yang Diminta",
                        style = MaterialTheme.typography.labelSmall,
                        color = labelText
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.LocalPharmacy,
                            contentDescription = "Obat",
                            tint = primaryGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = patient.requestedMedicine,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryGreen
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientFormDialog(
    title: String,
    patient: Patient? = null,
    drugs: List<Drug> = emptyList(),
    onDismiss: () -> Unit,
    onSubmit: (name: String, major: String, semester: String, roomNumber: String, requestedMedicine: String) -> Unit
) {
    var fullName by remember { mutableStateOf(patient?.fullName ?: "") }
    var major by remember { mutableStateOf(patient?.major ?: "") }
    var semester by remember { mutableStateOf(patient?.semester ?: "") }
    var roomNumber by remember { mutableStateOf(patient?.roomNumber ?: "") }
    var requestedMedicine by remember { mutableStateOf(patient?.requestedMedicine ?: "") }

    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Nama Lengkap") },
                    modifier = Modifier.fillMaxWidth().testTag("form_patient_name"),
                    singleLine = true,
                    isError = isError && fullName.isBlank()
                )

                OutlinedTextField(
                    value = major,
                    onValueChange = { major = it },
                    label = { Text("Jurusan") },
                    modifier = Modifier.fillMaxWidth().testTag("form_patient_major"),
                    singleLine = true,
                    isError = isError && major.isBlank()
                )

                OutlinedTextField(
                    value = semester,
                    onValueChange = { semester = it },
                    label = { Text("Semester") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("form_patient_semester"),
                    singleLine = true,
                    isError = isError && semester.isBlank()
                )

                OutlinedTextField(
                    value = roomNumber,
                    onValueChange = { roomNumber = it },
                    label = { Text("Nomor Kamar / Asrama") },
                    placeholder = { Text("Contoh: Kamar 102") },
                    modifier = Modifier.fillMaxWidth().testTag("form_patient_room"),
                    singleLine = true,
                    isError = isError && roomNumber.isBlank()
                )

                // Simple Dropdown or OutlinedTextField for Requested Medicine
                var expandedMed by remember { mutableStateOf(false) }
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = requestedMedicine,
                        onValueChange = { requestedMedicine = it },
                        label = { Text("Obat yang Diminta") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("form_patient_med")
                            .clickable { expandedMed = true },
                        trailingIcon = {
                            IconButton(onClick = { expandedMed = !expandedMed }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Pilih Obat")
                            }
                        },
                        isError = isError && requestedMedicine.isBlank()
                    )

                    DropdownMenu(
                        expanded = expandedMed,
                        onDismissRequest = { expandedMed = false },
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        drugs.forEach { drug ->
                            DropdownMenuItem(
                                text = { Text("${drug.name} (Stok: ${drug.stock} ${drug.unit})") },
                                onClick = {
                                    requestedMedicine = drug.name
                                    expandedMed = false
                                }
                            )
                        }
                        if (drugs.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("Tidak ada obat tersedia. Ketik manual...") },
                                onClick = { expandedMed = false }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                modifier = Modifier.testTag("form_patient_submit"),
                onClick = {
                    if (fullName.isNotBlank() && major.isNotBlank() && semester.isNotBlank() && roomNumber.isNotBlank() && requestedMedicine.isNotBlank()) {
                        onSubmit(fullName.trim(), major.trim(), semester.trim(), roomNumber.trim(), requestedMedicine.trim())
                    } else {
                        isError = true
                    }
                }
            ) {
                Text("Simpan", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

// --- SCREEN 4: DRUG DATA SCREEN (CRUD) ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrugsScreen(
    viewModel: RitmaViewModel,
    drugs: List<Drug>
) {
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf<Drug?>(null) }
    var showDeleteConfirm by remember { mutableStateOf<Drug?>(null) }

    val filteredDrugs = drugs.filter {
        it.name.contains(searchQuery, ignoreCase = true) ||
        it.description.contains(searchQuery, ignoreCase = true)
    }

    val isDark by viewModel.isDarkMode.collectAsStateWithLifecycle()
    
    val bgThemeColor = if (isDark) Color(0xFF0A1212) else Color(0xFFF4FBFA)
    val cardThemeColor = if (isDark) Color(0xFF162525) else Color.White
    val borderThemeColor = if (isDark) Color(0xFF263A3A) else Color(0xFFE2E8F0)
    val headerTextColor = if (isDark) Color(0xFFE2F1F1) else Color(0xFF002020)
    val primaryGreenColor = if (isDark) Color(0xFF80D8D8) else Color(0xFF006A6A)
    val lightContainerColor = if (isDark) Color(0xFF1B3B3B) else Color(0xFFCCE8E8)
    val highlightBorderColor = if (isDark) Color(0xFF335C5C) else Color(0xFFB0D2D2)
    val bodyTextColor = if (isDark) Color(0xFFCBD5E1) else Color(0xFF1E293B)
    val labelTextColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                modifier = Modifier.testTag("add_drug_fab"),
                onClick = { showAddDialog = true },
                containerColor = primaryGreenColor,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Obat")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("drugs_screen")
                .background(bgThemeColor)
                .padding(16.dp)
        ) {
            // Geometric Balance Spec Header Section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Ritma Care",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp
                        ),
                        color = headerTextColor
                    )
                    Text(
                        text = "MANAJEMEN STOK OBAT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        ),
                        color = primaryGreenColor
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Dark/Light toggle
                    IconButton(
                        modifier = Modifier.testTag("drugs_toggle_dark"),
                        onClick = { viewModel.toggleDarkMode() }
                    ) {
                        Icon(
                            imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle Dark Mode",
                            tint = if (isDark) Color(0xFFFDBA74) else primaryGreenColor
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(lightContainerColor)
                            .border(2.dp, if (isDark) Color(0xFF263A3A) else Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "AD",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = primaryGreenColor
                        )
                    }
                }
            }

            // Quick Stats Grid for Drugs Screen
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Card 1: Total Drug Types (Soft light teal highlight container)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(112.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = lightContainerColor),
                    border = Spacer(modifier = Modifier.size(1.dp)).let {
                        androidx.compose.foundation.BorderStroke(1.dp, highlightBorderColor)
                    }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(if (isDark) Color(0xFF2C4A4A) else Color.White.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalPharmacy,
                                contentDescription = "Jenis Obat",
                                tint = primaryGreenColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = drugs.size.toString(),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = headerTextColor
                            )
                            Text(
                                text = "JENIS OBAT",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = primaryGreenColor
                            )
                        }
                    }
                }

                // Card 2: Total Stock Units (White elegant card)
                val totalStock = drugs.sumOf { it.stock }
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(112.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = cardThemeColor),
                    border = Spacer(modifier = Modifier.size(1.dp)).let {
                        androidx.compose.foundation.BorderStroke(1.dp, borderThemeColor)
                    }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(bgThemeColor, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Inventory,
                                contentDescription = "Total Stok",
                                tint = primaryGreenColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = totalStock.toString(),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = bodyTextColor
                            )
                            Text(
                                text = "TOTAL STOK UNIT",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = labelTextColor
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari nama obat atau deskripsi...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = primaryGreenColor) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("drug_search"),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = primaryGreenColor,
                    unfocusedBorderColor = borderThemeColor,
                    focusedLabelColor = primaryGreenColor,
                    unfocusedLabelColor = labelTextColor,
                    focusedTextColor = bodyTextColor,
                    unfocusedTextColor = bodyTextColor,
                    focusedContainerColor = cardThemeColor,
                    unfocusedContainerColor = cardThemeColor
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredDrugs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Not Found",
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tidak ada obat yang cocok.",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredDrugs) { drug ->
                        DrugItemCard(
                            drug = drug,
                            onEdit = { showEditDialog = drug },
                            onDelete = { showDeleteConfirm = drug }
                        )
                    }
                }
            }
        }
    }

    // Add Drug Dialog
    if (showAddDialog) {
        DrugFormDialog(
            title = "Tambah Persediaan Obat Baru",
            onDismiss = { showAddDialog = false },
            onSubmit = { name, stock, unit, desc ->
                viewModel.addDrug(name, stock, unit, desc)
                showAddDialog = false
            }
        )
    }

    // Edit Drug Dialog
    val editingDrug = showEditDialog
    if (editingDrug != null) {
        DrugFormDialog(
            title = "Edit Data Obat",
            drug = editingDrug,
            onDismiss = { showEditDialog = null },
            onSubmit = { name, stock, unit, desc ->
                viewModel.updateDrug(editingDrug.id, name, stock, unit, desc)
                showEditDialog = null
            }
        )
    }

    // Delete Confirm Dialog
    val deletingDrug = showDeleteConfirm
    if (deletingDrug != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = null },
            title = { Text("Hapus Obat?") },
            text = { Text("Apakah Anda yakin ingin menghapus data obat ${deletingDrug.name}? Tindakan ini tidak dapat dibatalkan.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteDrug(deletingDrug)
                        showDeleteConfirm = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Hapus", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun DrugItemCard(
    drug: Drug,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isLowStock = drug.stock < 10
    
    val isDark = MaterialTheme.colorScheme.background == Color(0xFF0A1212)
    val cardBg = if (isLowStock) {
        if (isDark) Color(0xFF331616) else Color(0xFFFEF2F2)
    } else {
        if (isDark) Color(0xFF162525) else Color.White
    }
    
    val borderCol = if (isLowStock) {
        if (isDark) Color(0xFF6F2626) else Color(0xFFFCA5A5)
    } else {
        if (isDark) Color(0xFF263A3A) else Color(0xFFE2E8F0)
    }
    
    val primaryGreen = if (isDark) Color(0xFF80D8D8) else Color(0xFF006A6A)
    val bodyText = if (isDark) Color(0xFFCBD5E1) else Color(0xFF1E293B)
    val labelText = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val dividerCol = if (isDark) Color(0xFF263A3A) else Color(0xFFF1F5F9)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("drug_card_${drug.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, borderCol)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = drug.name,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = primaryGreen,
                        modifier = Modifier.testTag("drug_name_${drug.id}")
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = drug.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = labelText
                    )
                }
                
                // Edit and Delete buttons
                Row {
                    IconButton(
                        modifier = Modifier.testTag("edit_drug_${drug.id}"),
                        onClick = onEdit
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Obat", tint = primaryGreen)
                    }
                    IconButton(
                        modifier = Modifier.testTag("delete_drug_${drug.id}"),
                        onClick = onDelete
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus Obat", tint = Color(0xFFEF4444))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = dividerCol)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Stock Label Block
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isLowStock) Icons.Default.Warning else Icons.Default.Inventory2,
                        contentDescription = "Stock",
                        tint = if (isLowStock) Color(0xFFEF4444) else primaryGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Persediaan: ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = labelText
                    )
                    Text(
                        text = "${drug.stock} ${drug.unit}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isLowStock) Color(0xFFEF4444) else bodyText
                    )
                }

                // Alert Badge for low stock
                if (isLowStock) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFEF4444)),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "STOK KRITIS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                } else {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF1B3B3B) else Color(0xFFCCE8E8)),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "AMAN",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = primaryGreen,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrugFormDialog(
    title: String,
    drug: Drug? = null,
    onDismiss: () -> Unit,
    onSubmit: (name: String, stock: Int, unit: String, desc: String) -> Unit
) {
    var name by remember { mutableStateOf(drug?.name ?: "") }
    var stockText by remember { mutableStateOf(drug?.stock?.toString() ?: "") }
    var unit by remember { mutableStateOf(drug?.unit ?: "Tablet") }
    var description by remember { mutableStateOf(drug?.description ?: "") }

    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Obat") },
                    modifier = Modifier.fillMaxWidth().testTag("form_drug_name"),
                    singleLine = true,
                    isError = isError && name.isBlank()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = stockText,
                        onValueChange = { stockText = it },
                        label = { Text("Jumlah Stok") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("form_drug_stock"),
                        singleLine = true,
                        isError = isError && (stockText.isBlank() || stockText.toIntOrNull() == null)
                    )

                    // Unit selector (Simple Text field, or common list)
                    var expandedUnit by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = unit,
                            onValueChange = { unit = it },
                            label = { Text("Satuan") },
                            modifier = Modifier.fillMaxWidth().testTag("form_drug_unit").clickable { expandedUnit = true },
                            trailingIcon = {
                                IconButton(onClick = { expandedUnit = !expandedUnit }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Satuan")
                                }
                            },
                            readOnly = true
                        )
                        DropdownMenu(
                            expanded = expandedUnit,
                            onDismissRequest = { expandedUnit = false }
                        ) {
                            val units = listOf("Tablet", "Botol", "Kapsul", "Tube", "Sachet", "ml")
                            units.forEach { u ->
                                DropdownMenuItem(
                                    text = { Text(u) },
                                    onClick = {
                                        unit = u
                                        expandedUnit = false
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Deskripsi / Kegunaan") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .testTag("form_drug_desc"),
                    isError = isError && description.isBlank()
                )
            }
        },
        confirmButton = {
            Button(
                modifier = Modifier.testTag("form_drug_submit"),
                onClick = {
                    val stockInt = stockText.toIntOrNull()
                    if (name.isNotBlank() && stockInt != null && unit.isNotBlank() && description.isNotBlank()) {
                        onSubmit(name.trim(), stockInt, unit.trim(), description.trim())
                    } else {
                        isError = true
                    }
                }
            ) {
                Text("Simpan", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

// --- SCREEN 5: REPORTS / LAPORAN SCREEN (CRUD) ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    viewModel: RitmaViewModel,
    reports: List<Report>,
    patients: List<Patient>,
    drugs: List<Drug>
) {
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf<Report?>(null) }
    var showDeleteConfirm by remember { mutableStateOf<Report?>(null) }

    val filteredReports = reports.filter {
        it.patientName.contains(searchQuery, ignoreCase = true) ||
        it.diagnosis.contains(searchQuery, ignoreCase = true) ||
        it.medicationGiven.contains(searchQuery, ignoreCase = true)
    }

    val isDark by viewModel.isDarkMode.collectAsStateWithLifecycle()
    
    val bgThemeColor = if (isDark) Color(0xFF0A1212) else Color(0xFFF4FBFA)
    val cardThemeColor = if (isDark) Color(0xFF162525) else Color.White
    val borderThemeColor = if (isDark) Color(0xFF263A3A) else Color(0xFFE2E8F0)
    val headerTextColor = if (isDark) Color(0xFFE2F1F1) else Color(0xFF002020)
    val primaryGreenColor = if (isDark) Color(0xFF80D8D8) else Color(0xFF006A6A)
    val lightContainerColor = if (isDark) Color(0xFF1B3B3B) else Color(0xFFCCE8E8)
    val highlightBorderColor = if (isDark) Color(0xFF335C5C) else Color(0xFFB0D2D2)
    val bodyTextColor = if (isDark) Color(0xFFCBD5E1) else Color(0xFF1E293B)
    val labelTextColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                modifier = Modifier.testTag("add_report_fab"),
                onClick = { showAddDialog = true },
                containerColor = primaryGreenColor,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Laporan")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("reports_screen")
                .background(bgThemeColor)
                .padding(16.dp)
        ) {
            // Geometric Balance Spec Header Section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Ritma Care",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp
                        ),
                        color = headerTextColor
                    )
                    Text(
                        text = "REKAM MEDIS PASIEN",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        ),
                        color = primaryGreenColor
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Dark/Light toggle
                    IconButton(
                        modifier = Modifier.testTag("reports_toggle_dark"),
                        onClick = { viewModel.toggleDarkMode() }
                    ) {
                        Icon(
                            imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle Dark Mode",
                            tint = if (isDark) Color(0xFFFDBA74) else primaryGreenColor
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(lightContainerColor)
                            .border(2.dp, if (isDark) Color(0xFF263A3A) else Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "AD",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = primaryGreenColor
                        )
                    }
                }
            }

            // Quick Stats Grid for Reports Screen
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Card 1: Total Reports (Soft light teal highlight container)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(112.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = lightContainerColor),
                    border = Spacer(modifier = Modifier.size(1.dp)).let {
                        androidx.compose.foundation.BorderStroke(1.dp, highlightBorderColor)
                    }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(if (isDark) Color(0xFF2C4A4A) else Color.White.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Assignment,
                                contentDescription = "Total Laporan",
                                tint = primaryGreenColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = reports.size.toString(),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = headerTextColor
                            )
                            Text(
                                text = "TOTAL LAPORAN",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = primaryGreenColor
                            )
                        }
                    }
                }

                // Card 2: Unique Diagnoses Count (White elegant card)
                val uniqueDiagnosisCount = reports.map { it.diagnosis.lowercase().trim() }.distinct().size
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(112.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = cardThemeColor),
                    border = Spacer(modifier = Modifier.size(1.dp)).let {
                        androidx.compose.foundation.BorderStroke(1.dp, borderThemeColor)
                    }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(bgThemeColor, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = "Diagnosa Unik",
                                tint = primaryGreenColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = uniqueDiagnosisCount.toString(),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = bodyTextColor
                            )
                            Text(
                                text = "DIAGNOSA UNIK",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = labelTextColor
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari nama pasien, keluhan, atau obat...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = primaryGreenColor) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("report_search"),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = primaryGreenColor,
                    unfocusedBorderColor = borderThemeColor,
                    focusedLabelColor = primaryGreenColor,
                    unfocusedLabelColor = labelTextColor,
                    focusedTextColor = bodyTextColor,
                    unfocusedTextColor = bodyTextColor,
                    focusedContainerColor = cardThemeColor,
                    unfocusedContainerColor = cardThemeColor
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredReports.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Not Found",
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tidak ada laporan medis yang cocok.",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredReports) { report ->
                        ReportItemCard(
                            report = report,
                            onEdit = { showEditDialog = report },
                            onDelete = { showDeleteConfirm = report }
                        )
                    }
                }
            }
        }
    }

    // Add Report Dialog
    if (showAddDialog) {
        ReportFormDialog(
            title = "Tambah Laporan Baru",
            patients = patients,
            drugs = drugs,
            onDismiss = { showAddDialog = false },
            onSubmit = { pName, diag, med, notes, date ->
                viewModel.addReport(pName, diag, med, notes, date)
                showAddDialog = false
            }
        )
    }

    // Edit Report Dialog
    val editingReport = showEditDialog
    if (editingReport != null) {
        ReportFormDialog(
            title = "Edit Laporan Medis",
            report = editingReport,
            patients = patients,
            drugs = drugs,
            onDismiss = { showEditDialog = null },
            onSubmit = { pName, diag, med, notes, date ->
                viewModel.updateReport(editingReport.id, pName, diag, med, notes, date)
                showEditDialog = null
            }
        )
    }

    // Delete Confirm Dialog
    val deletingReport = showDeleteConfirm
    if (deletingReport != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = null },
            title = { Text("Hapus Laporan Medis?") },
            text = { Text("Apakah Anda yakin ingin menghapus rekam medis pasien atas nama ${deletingReport.patientName}? Tindakan ini tidak dapat dibatalkan.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteReport(deletingReport)
                        showDeleteConfirm = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Hapus", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun ReportItemCard(
    report: Report,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background == Color(0xFF0A1212)
    val cardBg = if (isDark) Color(0xFF162525) else Color.White
    val borderCol = if (isDark) Color(0xFF263A3A) else Color(0xFFE2E8F0)
    val primaryGreen = if (isDark) Color(0xFF80D8D8) else Color(0xFF006A6A)
    val bodyText = if (isDark) Color(0xFFCBD5E1) else Color(0xFF1E293B)
    val labelText = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val dividerCol = if (isDark) Color(0xFF263A3A) else Color(0xFFF1F5F9)
    val innerBg = if (isDark) Color(0xFF0F1A1A) else Color(0xFFF8FAFC)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("report_card_${report.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, borderCol)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(if (isDark) Color(0xFF2C4A4A) else Color(0xFFCCE8E8), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.LocalHospital,
                            contentDescription = "Health",
                            tint = primaryGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = report.patientName,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = primaryGreen,
                            modifier = Modifier.testTag("report_patient_name_${report.id}")
                        )
                        Text(
                            text = "Tanggal: ${report.date}",
                            style = MaterialTheme.typography.labelSmall,
                            color = labelText
                        )
                    }
                }

                // Action Buttons
                Row {
                    IconButton(
                        modifier = Modifier.testTag("edit_report_${report.id}"),
                        onClick = onEdit
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Laporan", tint = primaryGreen)
                    }
                    IconButton(
                        modifier = Modifier.testTag("delete_report_${report.id}"),
                        onClick = onDelete
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus Laporan", tint = Color(0xFFEF4444))
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Body info
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(innerBg, RoundedCornerShape(10.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Diagnosis info
                Column {
                    Text(
                        text = "KELUHAN / DIAGNOSIS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = primaryGreen
                    )
                    Text(
                        text = report.diagnosis,
                        style = MaterialTheme.typography.bodyMedium,
                        color = bodyText
                    )
                }

                HorizontalDivider(color = dividerCol)

                // Medication info
                Column {
                    Text(
                        text = "OBAT YANG DIBERIKAN",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color(0xFF34D399) else Color(0xFF059669)
                    )
                    Text(
                        text = report.medicationGiven,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = bodyText
                    )
                }

                if (report.notes.isNotBlank()) {
                    HorizontalDivider(color = dividerCol)
                    // Notes info
                    Column {
                        Text(
                            text = "CATATAN TAMBAHAN",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = labelText
                        )
                        Text(
                            text = report.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = labelText
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportFormDialog(
    title: String,
    report: Report? = null,
    patients: List<Patient> = emptyList(),
    drugs: List<Drug> = emptyList(),
    onDismiss: () -> Unit,
    onSubmit: (pName: String, diagnosis: String, medGiven: String, notes: String, date: String) -> Unit
) {
    var patientName by remember { mutableStateOf(report?.patientName ?: "") }
    var diagnosis by remember { mutableStateOf(report?.diagnosis ?: "") }
    var medicationGiven by remember { mutableStateOf(report?.medicationGiven ?: "") }
    var notes by remember { mutableStateOf(report?.notes ?: "") }
    
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    var dateString by remember { mutableStateOf(report?.date ?: sdf.format(Date())) }

    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Dropdown of existing patients
                var expandedPatient by remember { mutableStateOf(false) }
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = patientName,
                        onValueChange = { patientName = it },
                        label = { Text("Nama Pasien") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("form_report_patient")
                            .clickable { expandedPatient = true },
                        trailingIcon = {
                            IconButton(onClick = { expandedPatient = !expandedPatient }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Pilih Pasien")
                            }
                        },
                        isError = isError && patientName.isBlank()
                    )
                    DropdownMenu(
                        expanded = expandedPatient,
                        onDismissRequest = { expandedPatient = false },
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        patients.forEach { patient ->
                            DropdownMenuItem(
                                text = { Text("${patient.fullName} (${patient.major})") },
                                onClick = {
                                    patientName = patient.fullName
                                    // Prepopulate patient requested medicine if available
                                    if (medicationGiven.isBlank()) {
                                        medicationGiven = patient.requestedMedicine
                                    }
                                    expandedPatient = false
                                }
                            )
                        }
                        if (patients.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("Ketik manual nama pasien...") },
                                onClick = { expandedPatient = false }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = dateString,
                    onValueChange = { dateString = it },
                    label = { Text("Tanggal (YYYY-MM-DD)") },
                    placeholder = { Text("Contoh: 2026-06-28") },
                    modifier = Modifier.fillMaxWidth().testTag("form_report_date"),
                    singleLine = true,
                    isError = isError && dateString.isBlank()
                )

                OutlinedTextField(
                    value = diagnosis,
                    onValueChange = { diagnosis = it },
                    label = { Text("Keluhan / Diagnosis") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .testTag("form_report_diag"),
                    isError = isError && diagnosis.isBlank()
                )

                // Dropdown of drugs to assign
                var expandedDrug by remember { mutableStateOf(false) }
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = medicationGiven,
                        onValueChange = { medicationGiven = it },
                        label = { Text("Obat yang Diberikan") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("form_report_med")
                            .clickable { expandedDrug = true },
                        trailingIcon = {
                            IconButton(onClick = { expandedDrug = !expandedDrug }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Pilih Obat")
                            }
                        },
                        isError = isError && medicationGiven.isBlank()
                    )
                    DropdownMenu(
                        expanded = expandedDrug,
                        onDismissRequest = { expandedDrug = false },
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        drugs.forEach { drug ->
                            DropdownMenuItem(
                                text = { Text("${drug.name} (Stok: ${drug.stock})") },
                                onClick = {
                                    medicationGiven = drug.name
                                    expandedDrug = false
                                }
                            )
                        }
                        if (drugs.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("Ketik manual nama obat...") },
                                onClick = { expandedDrug = false }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Catatan Tambahan (Opsional)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .testTag("form_report_notes")
                )
            }
        },
        confirmButton = {
            Button(
                modifier = Modifier.testTag("form_report_submit"),
                onClick = {
                    if (patientName.isNotBlank() && diagnosis.isNotBlank() && medicationGiven.isNotBlank() && dateString.isNotBlank()) {
                        onSubmit(patientName.trim(), diagnosis.trim(), medicationGiven.trim(), notes.trim(), dateString.trim())
                    } else {
                        isError = true
                    }
                }
            ) {
                Text("Simpan", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

// --- COMMONLY USED IN COMPOSE SCROLLS ---
@Composable
fun rememberScrollState() = androidx.compose.foundation.rememberScrollState()
