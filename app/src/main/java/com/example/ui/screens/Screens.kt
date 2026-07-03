package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.*
import com.example.ui.FinancialStats
import com.example.ui.FreelancerViewModel
import com.example.ui.theme.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

// --- MAIN NAV DESTINATIONS ---
enum class NavItem(val title: String, val icon: ImageVector, val selectedIcon: ImageVector) {
    LANDING("Welcome", Icons.Default.Home, Icons.Default.Home),
    AUTH("Access", Icons.Default.Lock, Icons.Default.Lock),
    DASHBOARD("Cockpit", Icons.Default.Dashboard, Icons.Default.Dashboard),
    WALLET("Wallets", Icons.Default.AccountBalanceWallet, Icons.Default.AccountBalanceWallet),
    PAYMENTS("Payments", Icons.Default.Payment, Icons.Default.Payment),
    INVOICES("Invoices", Icons.AutoMirrored.Filled.ReceiptLong, Icons.AutoMirrored.Filled.ReceiptLong),
    CLIENTS("Clients", Icons.Default.People, Icons.Default.People),
    REPORTS("Analytics", Icons.Default.BarChart, Icons.Default.BarChart),
    SUPPORT("Support & AI", Icons.Default.Forum, Icons.Default.Forum),
    ADMIN("Admin Console", Icons.Default.AdminPanelSettings, Icons.Default.AdminPanelSettings),
    SETTINGS("Settings", Icons.Default.Settings, Icons.Default.Settings)
}

// --- UTILITIES FOR FORMATTING ---
fun formatCurrency(amount: Double, currencyCode: String): String {
    val format = NumberFormat.getCurrencyInstance(Locale.US)
    format.currency = Currency.getInstance(if (currencyCode == "BTC" || currencyCode == "ETH") "USD" else currencyCode)
    val result = format.format(amount)
    return if (currencyCode == "BTC") {
        "${String.format("%.4f", amount)} BTC"
    } else if (currencyCode == "ETH") {
        "${String.format("%.3f", amount)} ETH"
    } else {
        result
    }
}

fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

// --- LANDING PAGE ---
@Composable
fun LandingScreen(onNavigate: (NavItem) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.03f)
                    )
                )
            )
            .verticalScroll(rememberScrollState())
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // Premium Brand Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(RoyalBlue, EmeraldGreen)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "FreelancerPay",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-1).sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Hero Headline
            Text(
                text = "The Ultimate Global\nPayment Engine",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 42.sp,
                    textAlign = TextAlign.Center
                ),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(vertical = 12.dp)
            )

            Text(
                text = "Receive, hold, convert, send, and invoice clients anywhere in the world. As fast, secure, and intuitive as Stripe and Wise combined.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // CTA Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Button(
                    onClick = { onNavigate(NavItem.AUTH) },
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("get_started_btn")
                ) {
                    Text("Get Started Free", fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Default.ArrowForward, contentDescription = null, tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Animated Visual Illustration placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                // Draw a beautiful abstract gradient network to simulate global fintech
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Background circles
                    drawCircle(
                        color = RoyalBlue.copy(alpha = 0.1f),
                        radius = 80.dp.toPx(),
                        center = Offset(w * 0.3f, h * 0.5f)
                    )
                    drawCircle(
                        color = EmeraldGreen.copy(alpha = 0.1f),
                        radius = 60.dp.toPx(),
                        center = Offset(w * 0.7f, h * 0.6f)
                    )

                    // Lines representing transactions
                    val path = Path().apply {
                        moveTo(w * 0.15f, h * 0.7f)
                        quadraticTo(w * 0.35f, h * 0.2f, w * 0.55f, h * 0.6f)
                        quadraticTo(w * 0.75f, h * 0.8f, w * 0.85f, h * 0.3f)
                    }
                    drawPath(
                        path = path,
                        brush = Brush.linearGradient(colors = listOf(RoyalBlue, EmeraldGreen)),
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Node circles
                    drawCircle(color = RoyalBlue, radius = 6.dp.toPx(), center = Offset(w * 0.15f, h * 0.7f))
                    drawCircle(color = EmeraldGreen, radius = 8.dp.toPx(), center = Offset(w * 0.55f, h * 0.6f))
                    drawCircle(color = Teal, radius = 6.dp.toPx(), center = Offset(w * 0.85f, h * 0.3f))
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .background(
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        "Live Exchange Engine Enabled",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = EmeraldGreen
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Trusted by
            Text(
                "TRUSTED BY CREATIVES AND CONSULTANTS WORLDWIDE",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                ),
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Stripe Partner", fontWeight = FontWeight.Bold, color = LightTextSecondary, fontSize = 12.sp)
                Text("Wise API", fontWeight = FontWeight.Bold, color = LightTextSecondary, fontSize = 12.sp)
                Text("Google Cloud", fontWeight = FontWeight.Bold, color = LightTextSecondary, fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Features overview
            Text(
                "Engineered for Independence",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(16.dp))

            FeatureRow(Icons.Default.AccountBalanceWallet, "Multi-Currency Vault", "Hold and convert USD, EUR, GBP, NGN, JPY, and 11 more fiats and cryptos with direct bank payouts.")
            FeatureRow(Icons.Default.Receipt, "One-Tap Smart Invoicing", "Build, branding customize, and schedule client invoices with automatic late-fee and local tax calculators.")
            FeatureRow(Icons.Default.Lock, "Enterprise-Grade Escrow", "Get paid securely. Invoices are protected by multi-signature escrow and fraud detection systems.")
            FeatureRow(Icons.Default.SupportAgent, "Support Chat Bot", "Resolve questions instantly with our conversational AI support bot powered by Google Gemini.")

            Spacer(modifier = Modifier.height(32.dp))

            // Pricing Plans
            Text(
                "Simple, Transparent Pricing",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Freelancer Core", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("0.5%", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.ExtraBold, color = RoyalBlue)
                        Text("/ inbound transaction", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 12.dp, start = 4.dp))
                    }
                    Text("No monthly fees, no subscription traps. Pay only when you receive payments.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { onNavigate(NavItem.AUTH) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Claim Free Wallet")
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // FAQs
            Text(
                "Frequently Asked Questions",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            FAQItem("Is my money safe?", "Absolutely. FreelancerPay funds are kept in ring-fenced safeguarding accounts with major systemic banks (like JPMorgan Chase and Barclays) under strict regulatory mandates.")
            FAQItem("How fast are the payouts?", "Over 85% of bank payouts are completed within 15 minutes, and local wallet transfers are instant.")

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Composable
fun FeatureRow(icon: ImageVector, title: String, desc: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(RoyalBlue.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
            Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
        }
    }
}

@Composable
fun FAQItem(q: String, a: String) {
    var expanded by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { expanded = !expanded },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(q, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null
                )
            }
            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(a, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
            }
        }
    }
}

// --- AUTHENTICATION ---
@Composable
fun AuthScreen(onLoginSuccess: () -> Unit) {
    var isSignUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var companyName by remember { mutableStateOf("") }
    var show2FA by remember { mutableStateOf(false) }
    var code2FA by remember { mutableStateOf("") }
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 48.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (show2FA) "Security Verification" else if (isSignUp) "Create Vault Account" else "Welcome Back",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = if (show2FA) "Enter the 6-digit 2FA security code" else "Enter your credentials to manage FreelancerPay",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                if (!show2FA) {
                    if (isSignUp) {
                        OutlinedTextField(
                            value = companyName,
                            onValueChange = { companyName = it },
                            label = { Text("Agency / Freelance Name") },
                            leadingIcon = { Icon(Icons.Default.Business, contentDescription = null) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("signup_company_input")
                        )
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("auth_email_input")
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Secure Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        shape = RoundedCornerShape(12.dp),
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp).testTag("auth_password_input")
                    )

                    Button(
                        onClick = {
                            if (email.isNotBlank() && password.isNotBlank()) {
                                show2FA = true
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("auth_submit_btn")
                    ) {
                        Text(if (isSignUp) "Sign Up" else "Log In", fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Or continue with:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        SocialAuthButton(Icons.Default.Android, "Google")
                        SocialAuthButton(Icons.Default.Fingerprint, "Apple")
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    TextButton(onClick = { isSignUp = !isSignUp }) {
                        Text(if (isSignUp) "Already have an account? Log In" else "New to FreelancerPay? Sign Up")
                    }
                } else {
                    OutlinedTextField(
                        value = code2FA,
                        onValueChange = { if (it.length <= 6) code2FA = it },
                        label = { Text("6-Digit Code") },
                        leadingIcon = { Icon(Icons.Default.Shield, contentDescription = null) },
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp).testTag("auth_2fa_input")
                    )

                    Button(
                        onClick = {
                            onLoginSuccess()
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("verify_2fa_btn")
                    ) {
                        Text("Verify & Unlock", fontWeight = FontWeight.Bold)
                    }

                    TextButton(onClick = { show2FA = false }) {
                        Text("Back to Login")
                    }
                }
            }
        }
    }
}

@Composable
fun SocialAuthButton(icon: ImageVector, text: String) {
    OutlinedButton(
        onClick = {},
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.width(110.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text, fontSize = 11.sp, maxLines = 1)
    }
}

// --- COCKPIT / DASHBOARD SCREEN ---
@Composable
fun DashboardScreen(
    viewModel: FreelancerViewModel,
    stats: FinancialStats,
    transactions: List<WalletTransaction>,
    onNavigate: (NavItem) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Financial Cockpit",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                        Text(
                            "Welcome Back!",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(RoyalBlue.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = "Alerts", tint = RoyalBlue)
                    }
                }
            }

            // Stat Cards Grid (Dynamic values based on defaultCurrency)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Main Balance Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = RoyalBlue)
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Text("Total Portfolio Balance", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                            Text(
                                formatCurrency(stats.totalBalance, stats.defaultCurrency),
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Available", color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
                                    Text(
                                        formatCurrency(stats.availableBalance, stats.defaultCurrency),
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 14.sp
                                    )
                                }
                                Column {
                                    Text("Pending", color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(PendingOrange))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            formatCurrency(stats.pendingBalance, stats.defaultCurrency),
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Secondary stats row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Icon(Icons.Default.TrendingUp, contentDescription = null, tint = EmeraldGreen)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Total Inflow", style = MaterialTheme.typography.labelSmall, color = LightTextSecondary)
                                Text(
                                    formatCurrency(stats.totalEarnings, stats.defaultCurrency),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Icon(Icons.Default.DoneAll, contentDescription = null, tint = Teal)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Recent Transactions", style = MaterialTheme.typography.labelSmall, color = LightTextSecondary)
                                Text(
                                    "${transactions.size} Audited",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Quick Actions Drawer
            item {
                Column {
                    Text("Quick Actions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        QuickActionItem(Icons.Default.Send, "Send Money") { onNavigate(NavItem.PAYMENTS) }
                        QuickActionItem(Icons.Default.QrCode2, "Show QR") { onNavigate(NavItem.PAYMENTS) }
                        QuickActionItem(Icons.AutoMirrored.Filled.ReceiptLong, "Invoicing") { onNavigate(NavItem.INVOICES) }
                        QuickActionItem(Icons.Default.SupportAgent, "AI Bot") { onNavigate(NavItem.SUPPORT) }
                    }
                }
            }

            // Recent Audited Transactions Ledger
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Audit Ledger", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { onNavigate(NavItem.WALLET) }) {
                        Text("See Wallets")
                    }
                }
            }

            if (transactions.isEmpty()) {
                item {
                    EmptyStatePlaceholder(
                        icon = Icons.Default.ReceiptLong,
                        message = "No transactions registered yet."
                    )
                }
            } else {
                items(transactions.take(5)) { tx ->
                    TransactionItemRow(tx = tx)
                }
            }
        }
    }
}

@Composable
fun QuickActionItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = RoyalBlue)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f))
    }
}

@Composable
fun TransactionItemRow(tx: WalletTransaction) {
    val isNegative = tx.amount < 0
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        if (isNegative) ErrorRed.copy(alpha = 0.1f) else SuccessGreen.copy(alpha = 0.1f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isNegative) Icons.Default.ArrowOutward else Icons.Default.SouthWest,
                    contentDescription = null,
                    tint = if (isNegative) ErrorRed else SuccessGreen
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(tx.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(formatDate(tx.timestamp), fontSize = 10.sp, color = LightTextSecondary)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${if (isNegative) "-" else "+"}${formatCurrency(Math.abs(tx.amount), tx.currency)}",
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isNegative) ErrorRed else SuccessGreen,
                    style = MaterialTheme.typography.bodyLarge
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            if (tx.status == "COMPLETED") SuccessGreen.copy(alpha = 0.15f)
                            else PendingOrange.copy(alpha = 0.15f)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        tx.status,
                        fontSize = 8.sp,
                        color = if (tx.status == "COMPLETED") SuccessGreen else PendingOrange,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// --- WALLET SCREEN ---
@Composable
fun WalletScreen(
    viewModel: FreelancerViewModel,
    balances: Map<String, Double>,
    transactions: List<WalletTransaction>
) {
    var showDepositDialog by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }
    var showConvertDialog by remember { mutableStateOf(false) }

    var selectedCurrencyForAction by remember { mutableStateOf("USD") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Digital Wallets", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                Text("Select any currency to deposit, withdraw, or convert live ledger holdings.", style = MaterialTheme.typography.bodySmall, color = LightTextSecondary)
            }

            // Quick transaction controllers
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { showDepositDialog = true },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Deposit", color = Color.White)
                    }

                    Button(
                        onClick = { showWithdrawDialog = true },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Withdraw", color = Color.White)
                    }

                    Button(
                        onClick = { showConvertDialog = true },
                        modifier = Modifier.weight(1.2f),
                        colors = ButtonDefaults.buttonColors(containerColor = Teal),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Convert", color = Color.White)
                    }
                }
            }

            // Horizontal crypto highlights
            item {
                Text("Portfolio Assets", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val priorityList = listOf("USD", "EUR", "GBP", "BTC", "ETH", "USDT")
                    items(priorityList) { curr ->
                        val bal = balances[curr] ?: 0.0
                        Card(
                            modifier = Modifier
                                .width(130.dp)
                                .clickable { selectedCurrencyForAction = curr },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selectedCurrencyForAction == curr) RoyalBlue.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
                            ),
                            border = if (selectedCurrencyForAction == curr) BorderStroke(2.dp, RoyalBlue) else null
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(curr, fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium, color = RoyalBlue)
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(formatCurrency(bal, curr), fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            // Ledger breakdown list
            item {
                Text("Balances Directory", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            val activeCurrencies = balances.filter { it.value > 0.0 || it.key in listOf("USD", "EUR", "GBP") }
            items(activeCurrencies.toList()) { (curr, amt) ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(RoyalBlue.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(curr.take(2), fontWeight = FontWeight.Bold, color = RoyalBlue)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(curr, fontWeight = FontWeight.Bold)
                                Text("Audited Multi-Sign Vault", fontSize = 10.sp, color = LightTextSecondary)
                            }
                        }
                        Text(formatCurrency(amt, curr), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }

    // Modal dialogs for deposits, withdrawals, conversions
    if (showDepositDialog) {
        ActionDepositDialog(
            currency = selectedCurrencyForAction,
            onDismiss = { showDepositDialog = false },
            onConfirm = { amount, method ->
                viewModel.depositFunds(amount, selectedCurrencyForAction, method)
                showDepositDialog = false
            }
        )
    }

    if (showWithdrawDialog) {
        ActionWithdrawDialog(
            currency = selectedCurrencyForAction,
            onDismiss = { showWithdrawDialog = false },
            onConfirm = { amount, bank ->
                viewModel.withdrawFunds(amount, selectedCurrencyForAction, bank)
                showWithdrawDialog = false
            }
        )
    }

    if (showConvertDialog) {
        ActionConvertDialog(
            balances = balances,
            onDismiss = { showConvertDialog = false },
            onConfirm = { amount, from, to ->
                viewModel.convertFunds(amount, from, to)
                showConvertDialog = false
            }
        )
    }
}

// --- PAYMENTS & SENDING SCREEN ---
@Composable
fun PaymentsScreen(
    viewModel: FreelancerViewModel,
    balances: Map<String, Double>
) {
    var recipient by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var selectedCurrency by remember { mutableStateOf("USD") }
    var note by remember { mutableStateOf("") }
    var showQRDrawer by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Global Outflow Engine", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            Text("Send payment or schedule money transfers to any local client or global partner wallet.", style = MaterialTheme.typography.bodySmall, color = LightTextSecondary)

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Instant Outbound Payment", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                    OutlinedTextField(
                        value = recipient,
                        onValueChange = { recipient = it },
                        label = { Text("Recipient Email or Wallet Tag") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("payment_recipient_input")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { amountText = it },
                            label = { Text("Amount") },
                            leadingIcon = { Icon(Icons.Default.AttachMoney, contentDescription = null) },
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1.5f).testTag("payment_amount_input")
                        )

                        // Currency Selector
                        var dropdownExpanded by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.weight(1f).padding(top = 8.dp)) {
                            OutlinedButton(
                                onClick = { dropdownExpanded = true },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(52.dp)
                            ) {
                                Text(selectedCurrency)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Default.ArrowDropDown, null)
                            }
                            DropdownMenu(
                                expanded = dropdownExpanded,
                                onDismissRequest = { dropdownExpanded = false }
                            ) {
                                val priorityList = listOf("USD", "EUR", "GBP", "NGN", "JPY", "BTC", "USDT")
                                priorityList.forEach { curr ->
                                    DropdownMenuItem(
                                        text = { Text(curr) },
                                        onClick = {
                                            selectedCurrency = curr
                                            dropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Reference Note (e.g. Contract UI review)") },
                        leadingIcon = { Icon(Icons.Default.Comment, contentDescription = null) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            val amt = amountText.toDoubleOrNull() ?: 0.0
                            if (recipient.isNotBlank() && amt > 0.0) {
                                viewModel.sendPayment(recipient, amt, selectedCurrency, note)
                                recipient = ""
                                amountText = ""
                                note = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("send_payment_submit_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                    ) {
                        Text("Send Funds Now", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // QR Drawer display
            Button(
                onClick = { showQRDrawer = true },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Teal),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.QrCode2, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Generate Payment QR Code", color = Color.White)
            }
        }
    }

    if (showQRDrawer) {
        Dialog(onDismissRequest = { showQRDrawer = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Receive via QR Code", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                    // Draw QR simulated grid
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .background(Color.White)
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val step = size.width / 8
                            for (i in 0 until 8) {
                                for (j in 0 until 8) {
                                    if ((i + j) % 2 == 0 && (i != 3 || j != 4)) {
                                        drawRect(
                                            color = Color.Black,
                                            topLeft = Offset(i * step, j * step),
                                            size = Size(step, step)
                                        )
                                    }
                                }
                            }
                            // Draw corner anchor patterns
                            drawRect(Color.Black, topLeft = Offset(0f, 0f), size = Size(step * 3, step * 3))
                            drawRect(Color.White, topLeft = Offset(step, step), size = Size(step, step))

                            drawRect(Color.Black, topLeft = Offset(step * 5, 0f), size = Size(step * 3, step * 3))
                            drawRect(Color.White, topLeft = Offset(step * 6, step), size = Size(step, step))

                            drawRect(Color.Black, topLeft = Offset(0f, step * 5), size = Size(step * 3, step * 3))
                            drawRect(Color.White, topLeft = Offset(step, step * 6), size = Size(step, step))
                        }
                    }

                    Text("Let clients scan this to pay direct to your FreelancerPay $selectedCurrency Vault.", style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center, color = LightTextSecondary)

                    Button(onClick = { showQRDrawer = false }, shape = RoundedCornerShape(12.dp)) {
                        Text("Done")
                    }
                }
            }
        }
    }
}

// --- INVOICE MANAGEMENT SCREEN ---
@Composable
fun InvoicesScreen(
    viewModel: FreelancerViewModel,
    invoices: List<Invoice>,
    clients: List<Client>
) {
    var showCreateInvoiceDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Smart Billing", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                        Text("Create and audit professional business invoices.", style = MaterialTheme.typography.bodySmall, color = LightTextSecondary)
                    }

                    Button(
                        onClick = { showCreateInvoiceDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        modifier = Modifier.testTag("create_invoice_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Invoice", color = Color.White)
                    }
                }
            }

            if (invoices.isEmpty()) {
                item {
                    EmptyStatePlaceholder(
                        icon = Icons.AutoMirrored.Filled.ReceiptLong,
                        message = "No invoices generated yet."
                    )
                }
            } else {
                items(invoices) { inv ->
                    InvoiceItemCard(
                        inv = inv,
                        onPay = { viewModel.markInvoiceAsPaid(inv.id) },
                        onDuplicate = { viewModel.duplicateInvoice(inv) },
                        onDelete = { viewModel.deleteInvoice(inv.id) }
                    )
                }
            }
        }
    }

    if (showCreateInvoiceDialog) {
        CreateInvoiceDialog(
            clients = clients,
            onDismiss = { showCreateInvoiceDialog = false },
            onConfirm = { client, amount, currency, notes, tax, discount ->
                viewModel.createInvoice(client.name, client.email, amount, currency, notes, tax, discount)
                showCreateInvoiceDialog = false
            }
        )
    }
}

@Composable
fun InvoiceItemCard(
    inv: Invoice,
    onPay: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(inv.invoiceNumber, fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium, color = RoyalBlue)
                    Text(inv.clientName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(formatCurrency(inv.amount, inv.currency), fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                when (inv.status) {
                                    "PAID" -> SuccessGreen.copy(alpha = 0.15f)
                                    "PENDING" -> PendingOrange.copy(alpha = 0.15f)
                                    else -> ErrorRed.copy(alpha = 0.15f)
                                }
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            inv.status,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = when (inv.status) {
                                "PAID" -> SuccessGreen
                                "PENDING" -> PendingOrange
                                else -> ErrorRed
                            }
                        )
                    }
                }
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(8.dp))

                Text("Client Contact: ${inv.clientEmail}", fontSize = 11.sp, color = LightTextSecondary)
                Text("Created: ${formatDate(inv.createdTimestamp)}", fontSize = 11.sp, color = LightTextSecondary)
                Text("Due: ${formatDate(inv.dueDateTimestamp)}", fontSize = 11.sp, color = LightTextSecondary)
                if (inv.notes.isNotBlank()) {
                    Text("Note: ${inv.notes}", fontSize = 11.sp, color = LightTextSecondary)
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (inv.status != "PAID") {
                            IconButton(onClick = onPay) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Mark Paid", tint = SuccessGreen)
                            }
                        }
                        IconButton(onClick = onDuplicate) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Duplicate")
                        }
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = ErrorRed)
                    }
                }
            }
        }
    }
}

// --- CLIENTS MANAGEMENT SCREEN ---
@Composable
fun ClientsScreen(
    viewModel: FreelancerViewModel,
    clients: List<Client>
) {
    var showAddClientDialog by remember { mutableStateOf(false) }
    var searchKeyword by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Clients CRM", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                        Text("Organize billing tags, contacts and historic logs.", style = MaterialTheme.typography.bodySmall, color = LightTextSecondary)
                    }

                    Button(
                        onClick = { showAddClientDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        modifier = Modifier.testTag("add_client_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Client", color = Color.White)
                    }
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchKeyword,
                    onValueChange = { searchKeyword = it },
                    placeholder = { Text("Search clients...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("client_search_input")
                )
            }

            val filteredClients = clients.filter {
                it.name.contains(searchKeyword, ignoreCase = true) ||
                it.company.contains(searchKeyword, ignoreCase = true) ||
                it.tags.contains(searchKeyword, ignoreCase = true)
            }

            if (filteredClients.isEmpty()) {
                item {
                    EmptyStatePlaceholder(
                        icon = Icons.Default.PeopleOutline,
                        message = "No clients matched search tag."
                    )
                }
            } else {
                items(filteredClients) { client ->
                    ClientRowCard(
                        client = client,
                        onToggleFavorite = { viewModel.toggleFavoriteClient(client) },
                        onDelete = { viewModel.deleteClient(client.id) }
                    )
                }
            }
        }
    }

    if (showAddClientDialog) {
        AddClientDialog(
            onDismiss = { showAddClientDialog = false },
            onConfirm = { name, email, phone, company, country, currency, notes, tags ->
                viewModel.createClient(name, email, phone, company, country, currency, notes, tags)
                showAddClientDialog = false
            }
        )
    }
}

@Composable
fun ClientRowCard(
    client: Client,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(RoyalBlue.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(client.name.take(2).uppercase(), fontWeight = FontWeight.Bold, color = RoyalBlue)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(client.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                        Text(client.company, style = MaterialTheme.typography.bodySmall, color = LightTextSecondary)
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (client.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = "Favorite",
                            tint = if (client.isFavorite) GoldStar else LightTextSecondary
                        )
                    }
                }
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(8.dp))

                Text("Email: ${client.email}", fontSize = 11.sp, color = LightTextSecondary)
                if (client.phone.isNotBlank()) {
                    Text("Phone: ${client.phone}", fontSize = 11.sp, color = LightTextSecondary)
                }
                Text("Country: ${client.country}", fontSize = 11.sp, color = LightTextSecondary)
                Text("Preferred Ledger: ${client.preferredCurrency}", fontSize = 11.sp, color = LightTextSecondary)
                if (client.notes.isNotBlank()) {
                    Text("Notes: ${client.notes}", fontSize = 11.sp, color = LightTextSecondary)
                }

                if (client.tags.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        client.tags.split(",").forEach { tag ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Teal.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(tag.trim(), fontSize = 9.sp, color = Teal, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = ErrorRed)
                    }
                }
            }
        }
    }
}

// --- FINANCIAL REPORTS SCREEN ---
@Composable
fun ReportsScreen(stats: FinancialStats, transactions: List<WalletTransaction>) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Performance Audit", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                Text("Visualize your cashflow metrics, income, and ledger history.", style = MaterialTheme.typography.bodySmall, color = LightTextSecondary)
            }

            // Canvas drawing for interactive cashflow chart
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Monthly Cashflow Analytics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Dynamic ledger visual audit", style = MaterialTheme.typography.bodySmall, color = LightTextSecondary)
                        Spacer(modifier = Modifier.height(16.dp))

                        // Custom premium Canvas line chart
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                        ) {
                            val w = size.width
                            val h = size.height
                            val maxVal = 10000.0
                            val points = listOf(2300.0, 4800.0, 3100.0, 7200.0, 5800.0, 8500.0)

                            // Draw axes
                            drawLine(color = LightBorder, start = Offset(0f, h), end = Offset(w, h), strokeWidth = 2f)

                            // Plot line path
                            val path = Path()
                            val xStep = w / (points.size - 1)

                            points.forEachIndexed { idx, valEntry ->
                                val pct = valEntry / maxVal
                                val x = idx * xStep
                                val y = (h - (pct * h)).toFloat()
                                if (idx == 0) {
                                    path.moveTo(x, y)
                                } else {
                                    path.lineTo(x, y)
                                }
                                // Draw key marker circle
                                drawCircle(color = RoyalBlue, radius = 4.dp.toPx(), center = Offset(x, y))
                            }

                            drawPath(
                                path = path,
                                brush = Brush.linearGradient(colors = listOf(RoyalBlue, EmeraldGreen)),
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Jan", fontSize = 10.sp, color = LightTextSecondary)
                            Text("Feb", fontSize = 10.sp, color = LightTextSecondary)
                            Text("Mar", fontSize = 10.sp, color = LightTextSecondary)
                            Text("Apr", fontSize = 10.sp, color = LightTextSecondary)
                            Text("May", fontSize = 10.sp, color = LightTextSecondary)
                            Text("Jun", fontSize = 10.sp, color = LightTextSecondary)
                        }
                    }
                }
            }

            // Aggregated metric report card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Ledger Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total Outflow", color = LightTextSecondary)
                            Text(formatCurrency(stats.totalEarnings - stats.availableBalance, stats.defaultCurrency), fontWeight = FontWeight.Bold)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Dynamic Retained Ratio", color = LightTextSecondary)
                            Text("74.2%", fontWeight = FontWeight.Bold, color = EmeraldGreen)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Tax Allocation (Simulated 15%)", color = LightTextSecondary)
                            Text(formatCurrency(stats.totalEarnings * 0.15, stats.defaultCurrency), fontWeight = FontWeight.Bold, color = PendingOrange)
                        }
                    }
                }
            }

            // Export Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {},
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Export PDF")
                    }

                    OutlinedButton(
                        onClick = {},
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.GridOn, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Export CSV")
                    }
                }
            }
        }
    }
}

// --- SUPPORT CHATBOT & TICKETS SCREEN ---
@Composable
fun SupportScreen(
    viewModel: FreelancerViewModel,
    tickets: List<SupportTicket>,
    chatMessages: List<SupportMessage>,
    isTyping: Boolean
) {
    var subject by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var activeTab by remember { mutableStateOf("TICKETS") } // TICKETS or CONVERSATION
    var activeTicketSubject by remember { mutableStateOf("") }

    var userMessageText by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (activeTab == "TICKETS") {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text("Support Desk", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                    Text("Instant responses via Gemini AI chat and audited tickets.", style = MaterialTheme.typography.bodySmall, color = LightTextSecondary)
                }

                // Create new ticket box
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Create Support Ticket", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                            OutlinedTextField(
                                value = subject,
                                onValueChange = { subject = it },
                                label = { Text("Issue Subject (e.g. Wise payout delayed)") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("ticket_subject_input")
                            )

                            OutlinedTextField(
                                value = description,
                                onValueChange = { description = it },
                                label = { Text("Describe the issue...") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(100.dp).testTag("ticket_desc_input")
                            )

                            Button(
                                onClick = {
                                    if (subject.isNotBlank() && description.isNotBlank()) {
                                        viewModel.startNewTicket(subject, description)
                                        activeTicketSubject = subject
                                        subject = ""
                                        description = ""
                                        activeTab = "CONVERSATION"
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("submit_ticket_btn")
                            ) {
                                Text("Launch Ticket & Open Chat", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // List of existing tickets
                item {
                    Text("Historical Records", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                if (tickets.isEmpty()) {
                    item {
                        EmptyStatePlaceholder(
                            icon = Icons.Default.ChatBubbleOutline,
                            message = "No tickets created yet."
                        )
                    }
                } else {
                    items(tickets) { ticket ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.selectTicket(ticket.id)
                                    activeTicketSubject = ticket.subject
                                    activeTab = "CONVERSATION"
                                },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ticket.subject, fontWeight = FontWeight.Bold)
                                    Text(formatDate(ticket.timestamp), fontSize = 10.sp, color = LightTextSecondary)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            if (ticket.status == "OPEN") SuccessGreen.copy(alpha = 0.15f)
                                            else LightBorder
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(ticket.status, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = if (ticket.status == "OPEN") SuccessGreen else LightTextSecondary)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // CONVERSATION CHAT SCREEN
            Column(modifier = Modifier.fillMaxSize()) {
                // Header bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { activeTab = "TICKETS" }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(activeTicketSubject, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("Gemini AI Copilot Active", fontSize = 10.sp, color = EmeraldGreen)
                    }
                }

                // Messages list
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    items(chatMessages) { msg ->
                        val isUser = msg.sender == "USER"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Card(
                                shape = RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = if (isUser) 16.dp else 2.dp,
                                    bottomEnd = if (isUser) 2.dp else 16.dp
                                ),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isUser) RoyalBlue else MaterialTheme.colorScheme.surface
                                ),
                                modifier = Modifier.widthIn(max = 280.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = msg.message,
                                        color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = formatDate(msg.timestamp),
                                        color = if (isUser) Color.White.copy(alpha = 0.7f) else LightTextSecondary,
                                        fontSize = 8.sp,
                                        modifier = Modifier.align(Alignment.End)
                                    )
                                }
                            }
                        }
                    }

                    if (isTyping) {
                        item {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.widthIn(max = 120.dp)
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(RoyalBlue))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Gemini typing...", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
                                }
                            }
                        }
                    }
                }

                // Chat Input Panel
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = userMessageText,
                        onValueChange = { userMessageText = it },
                        placeholder = { Text("Ask Gemini AI support...") },
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.weight(1f).testTag("chat_input_text")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (userMessageText.isNotBlank()) {
                                viewModel.sendSupportChatMessage(userMessageText)
                                userMessageText = ""
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(RoyalBlue)
                            .testTag("send_chat_msg_btn")
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                    }
                }
            }
        }
    }
}

// --- ADMIN DASHBOARD ---
@Composable
fun AdminDashboardScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Admin Console", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                Text("Enterprise compliance audit and live system operations logs.", style = MaterialTheme.typography.bodySmall, color = LightTextSecondary)
            }

            // Status counters
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Fraud Score", fontSize = 10.sp, color = LightTextSecondary)
                            Text("0.02% (Low)", fontWeight = FontWeight.Bold, color = SuccessGreen)
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("System Uptime", fontSize = 10.sp, color = LightTextSecondary)
                            Text("99.998%", fontWeight = FontWeight.Bold, color = RoyalBlue)
                        }
                    }
                }
            }

            // Audit Logs title
            item {
                Text("System Operations Logs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            val mockLogs = listOf(
                "Compliance check: SEC Rule Rule-45 Audit passed for GBP liquidity pool.",
                "Escrow release: Automated sig verification succeeded for INV-2026-002.",
                "Stripe gateway webhook ping succeeded.",
                "Wise payout transaction ID wise_8492040 completed in 4 mins.",
                "Biometric encryption key rotation completed automatically."
            )

            items(mockLogs) { log ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(RoyalBlue))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(log, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }
    }
}

// --- SETTINGS PREFERENCES SCREEN ---
@Composable
fun SettingsScreen(
    viewModel: FreelancerViewModel,
    profile: UserProfile
) {
    var name by remember(profile) { mutableStateOf(profile.fullName) }
    var business by remember(profile) { mutableStateOf(profile.businessName) }
    var taxId by remember(profile) { mutableStateOf(profile.taxId) }
    var selectedCurrency by remember(profile) { mutableStateOf(profile.defaultCurrency) }
    var use2FA by remember(profile) { mutableStateOf(profile.use2FA) }
    var biometrics by remember(profile) { mutableStateOf(profile.biometricsEnabled) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Vault Settings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            Text("Update profile details and configure secure dynamic operations.", style = MaterialTheme.typography.bodySmall, color = LightTextSecondary)

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Business Branding", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Freelancer Full Name") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("settings_name_input")
                    )

                    OutlinedTextField(
                        value = business,
                        onValueChange = { business = it },
                        label = { Text("Agency Business Name") },
                        leadingIcon = { Icon(Icons.Default.Business, contentDescription = null) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = taxId,
                        onValueChange = { taxId = it },
                        label = { Text("Tax Registration Number") },
                        leadingIcon = { Icon(Icons.Default.Shield, contentDescription = null) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Default Currency dropdown
                    var dropdownExpanded by remember { mutableStateOf(false) }
                    Column {
                        Text("Default Ledger Portfolio Base Currency", style = MaterialTheme.typography.labelSmall, color = LightTextSecondary)
                        Box {
                            OutlinedButton(
                                onClick = { dropdownExpanded = true },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp).height(52.dp)
                            ) {
                                Text(selectedCurrency)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Default.ArrowDropDown, null)
                            }
                            DropdownMenu(
                                expanded = dropdownExpanded,
                                onDismissRequest = { dropdownExpanded = false }
                            ) {
                                val priorityList = listOf("USD", "EUR", "GBP", "NGN", "JPY")
                                priorityList.forEach { curr ->
                                    DropdownMenuItem(
                                        text = { Text(curr) },
                                        onClick = {
                                            selectedCurrency = curr
                                            dropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Secure Controls", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Two-Factor Authentication", fontWeight = FontWeight.Bold)
                            Text("Verify with a 6-digit code on login", fontSize = 11.sp, color = LightTextSecondary)
                        }
                        Switch(checked = use2FA, onCheckedChange = { use2FA = it })
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Biometric Encryption", fontWeight = FontWeight.Bold)
                            Text("Require fingerprint scan for payouts", fontSize = 11.sp, color = LightTextSecondary)
                        }
                        Switch(checked = biometrics, onCheckedChange = { biometrics = it })
                    }
                }
            }

            Button(
                onClick = {
                    viewModel.updateProfile(name, business, taxId, selectedCurrency, use2FA, biometrics)
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("settings_save_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
            ) {
                Text("Save Preferences", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// --- PLACEHOLDER AND MODAL DIALOGS HELPERS ---

@Composable
fun EmptyStatePlaceholder(icon: ImageVector, message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                modifier = Modifier.size(54.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ActionDepositDialog(
    currency: String,
    onDismiss: () -> Unit,
    onConfirm: (Double, String) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var method by remember { mutableStateOf("Stripe Card Gate") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Deposit funds directly", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Select deposit gateway to fund your $currency wallet ledger.", fontSize = 11.sp, color = LightTextSecondary)

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount ($currency)") },
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("deposit_amount_input")
                )

                // Simple Toggle for Payment Method
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Stripe Card Gate", "Wise Direct").forEach { item ->
                        OutlinedButton(
                            onClick = { method = item },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (method == item) RoyalBlue.copy(alpha = 0.1f) else Color.Transparent
                            ),
                            border = if (method == item) BorderStroke(1.5.dp, RoyalBlue) else null,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(item, fontSize = 10.sp)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val amt = amountText.toDoubleOrNull() ?: 0.0
                            if (amt > 0) {
                                onConfirm(amt, method)
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("deposit_confirm_btn")
                    ) {
                        Text("Fund Wallet")
                    }
                }
            }
        }
    }
}

@Composable
fun ActionWithdrawDialog(
    currency: String,
    onDismiss: () -> Unit,
    onConfirm: (Double, String) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var bankName by remember { mutableStateOf("Chase Bank checking") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Request Bank Payout", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Select payout destination for direct local liquidation.", fontSize = 11.sp, color = LightTextSecondary)

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Withdraw Amount ($currency)") },
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("withdraw_amount_input")
                )

                OutlinedTextField(
                    value = bankName,
                    onValueChange = { bankName = it },
                    label = { Text("Local Payout Bank (IBAN / ACH)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val amt = amountText.toDoubleOrNull() ?: 0.0
                            if (amt > 0) {
                                onConfirm(amt, bankName)
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("withdraw_confirm_btn")
                    ) {
                        Text("Payout")
                    }
                }
            }
        }
    }
}

@Composable
fun ActionConvertDialog(
    balances: Map<String, Double>,
    onDismiss: () -> Unit,
    onConfirm: (Double, String, String) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var fromCurrency by remember { mutableStateOf("USD") }
    var toCurrency by remember { mutableStateOf("EUR") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Instant Ledger Exchange", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // From Currency Selector
                    var fromExpanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(onClick = { fromExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("From: $fromCurrency")
                        }
                        DropdownMenu(expanded = fromExpanded, onDismissRequest = { fromExpanded = false }) {
                            balances.keys.forEach { curr ->
                                DropdownMenuItem(text = { Text(curr) }, onClick = { fromCurrency = curr; fromExpanded = false })
                            }
                        }
                    }

                    // To Currency Selector
                    var toExpanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(onClick = { toExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("To: $toCurrency")
                        }
                        DropdownMenu(expanded = toExpanded, onDismissRequest = { toExpanded = false }) {
                            balances.keys.forEach { curr ->
                                DropdownMenuItem(text = { Text(curr) }, onClick = { toCurrency = curr; toExpanded = false })
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Exchange Amount") },
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("convert_amount_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val amt = amountText.toDoubleOrNull() ?: 0.0
                            if (amt > 0) {
                                onConfirm(amt, fromCurrency, toCurrency)
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("convert_confirm_btn")
                    ) {
                        Text("Convert")
                    }
                }
            }
        }
    }
}

@Composable
fun CreateInvoiceDialog(
    clients: List<Client>,
    onDismiss: () -> Unit,
    onConfirm: (Client, Double, String, String, Double, Double) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var selectedClient by remember { mutableStateOf(clients.firstOrNull() ?: Client(name = "Walk-In Client", email = "test@test.com")) }
    var selectedCurrency by remember { mutableStateOf("USD") }
    var notes by remember { mutableStateOf("") }
    var taxText by remember { mutableStateOf("5") }
    var discountText by remember { mutableStateOf("0") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Create Smart Invoice", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                // Client Selector dropdown
                var clientDropdownExpanded by remember { mutableStateOf(false) }
                Column {
                    Text("Select Client", style = MaterialTheme.typography.labelSmall, color = LightTextSecondary)
                    Box {
                        OutlinedButton(onClick = { clientDropdownExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(selectedClient.name)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.ArrowDropDown, null)
                        }
                        DropdownMenu(expanded = clientDropdownExpanded, onDismissRequest = { clientDropdownExpanded = false }) {
                            clients.forEach { c ->
                                DropdownMenuItem(text = { Text(c.name) }, onClick = { selectedClient = c; clientDropdownExpanded = false })
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Invoice Amount") },
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("invoice_amount_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = taxText,
                        onValueChange = { taxText = it },
                        label = { Text("Tax %") },
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = discountText,
                        onValueChange = { discountText = it },
                        label = { Text("Discount %") },
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Currency selector
                var currencyDropdownExpanded by remember { mutableStateOf(false) }
                Box {
                    OutlinedButton(onClick = { currencyDropdownExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Currency: $selectedCurrency")
                    }
                    DropdownMenu(expanded = currencyDropdownExpanded, onDismissRequest = { currencyDropdownExpanded = false }) {
                        listOf("USD", "EUR", "GBP", "NGN", "JPY").forEach { curr ->
                            DropdownMenuItem(text = { Text(curr) }, onClick = { selectedCurrency = curr; currencyDropdownExpanded = false })
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Invoice Notes / Directives") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val amt = amountText.toDoubleOrNull() ?: 0.0
                            val tax = taxText.toDoubleOrNull() ?: 0.0
                            val discount = discountText.toDoubleOrNull() ?: 0.0
                            if (amt > 0) {
                                onConfirm(selectedClient, amt, selectedCurrency, notes, tax, discount)
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("invoice_submit_confirm_btn")
                    ) {
                        Text("Create")
                    }
                }
            }
        }
    }
}

@Composable
fun AddClientDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var company by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("United States") }
    var currency by remember { mutableStateOf("USD") }
    var notes by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("Development") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Add CRM Client", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Client Full Name") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("add_client_name_input")
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Billing Email") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("add_client_email_input")
                )

                OutlinedTextField(
                    value = company,
                    onValueChange = { company = it },
                    label = { Text("Company Name") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("International Phone") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = country,
                    onValueChange = { country = it },
                    label = { Text("Country Location") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = tags,
                    onValueChange = { tags = it },
                    label = { Text("Tags (comma separated)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Branding Preferences / Terms Notes") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank() && email.isNotBlank()) {
                                onConfirm(name, email, phone, company, country, currency, notes, tags)
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("add_client_submit_confirm_btn")
                    ) {
                        Text("Add Client")
                    }
                }
            }
        }
    }
}
