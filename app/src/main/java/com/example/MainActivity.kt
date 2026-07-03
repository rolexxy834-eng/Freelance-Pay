package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.FinancialStats
import com.example.ui.FreelancerViewModel
import com.example.ui.FreelancerViewModelFactory
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val viewModel: FreelancerViewModel by viewModels {
        FreelancerViewModelFactory(
            application,
            (application as FreelancerApplication).repository
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
            
            // support automatic and manual theme toggling from DB profile settings
            val isDarkTheme = when (userProfile.themeMode) {
                "DARK" -> true
                "LIGHT" -> false
                else -> androidx.compose.foundation.isSystemInDarkTheme()
            }

            MyApplicationTheme(darkTheme = isDarkTheme) {
                MainAppScaffold(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScaffold(viewModel: FreelancerViewModel) {
    var currentScreen by remember { mutableStateOf(NavItem.LANDING) }
    var isLoggedIn by remember { mutableStateOf(false) }

    val financialStats by viewModel.financialStats.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val walletBalances by viewModel.walletBalances.collectAsStateWithLifecycle()
    val invoices by viewModel.invoices.collectAsStateWithLifecycle()
    val clients by viewModel.clients.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val tickets by viewModel.tickets.collectAsStateWithLifecycle()
    val chatMessages by viewModel.activeChatMessages.collectAsStateWithLifecycle()
    val isAITyping by viewModel.isAITyping.collectAsStateWithLifecycle()

    val scaffoldState = rememberBottomSheetScaffoldState()
    var showMoreMenu by remember { mutableStateOf(false) }

    val configuration = LocalConfiguration.current
    val isExpandedScreen = configuration.screenWidthDp > 600

    Scaffold(
        topBar = {
            if (isLoggedIn && currentScreen != NavItem.LANDING && currentScreen != NavItem.AUTH) {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF2563EB)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.TrendingUp, null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "FreelancerPay",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-0.5).sp
                            )
                        }
                    },
                    actions = {
                        // Quick badge or user initials
                        Box(
                            modifier = Modifier
                                .padding(end = 16.dp)
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                .clickable { currentScreen = NavItem.SETTINGS },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                userProfile.fullName.take(2).uppercase(),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 12.sp
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        },
        bottomBar = {
            // Adaptive Navigation: Bottom navigation on mobile, side rail on tablet
            if (isLoggedIn && !isExpandedScreen && currentScreen != NavItem.LANDING && currentScreen != NavItem.AUTH) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    val mobileTabs = listOf(
                        NavItem.DASHBOARD,
                        NavItem.WALLET,
                        NavItem.INVOICES,
                        NavItem.SUPPORT
                    )

                    mobileTabs.forEach { item ->
                        val isSelected = currentScreen == item
                        NavigationBarItem(
                            icon = { Icon(if (isSelected) item.selectedIcon else item.icon, contentDescription = item.title) },
                            label = { Text(item.title, fontSize = 10.sp, maxLines = 1) },
                            selected = isSelected,
                            onClick = { currentScreen = item },
                            modifier = Modifier.testTag("nav_item_${item.name.lowercase()}")
                        )
                    }

                    // "More" item to pop secondary menu
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Menu, contentDescription = "More Options") },
                        label = { Text("More", fontSize = 10.sp, maxLines = 1) },
                        selected = showMoreMenu,
                        onClick = { showMoreMenu = true },
                        modifier = Modifier.testTag("nav_item_more")
                    )
                }
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Adaptive Navigation: Side Rail for wider/expanded displays
            if (isLoggedIn && isExpandedScreen && currentScreen != NavItem.LANDING && currentScreen != NavItem.AUTH) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    NavItem.values().forEach { item ->
                        if (item != NavItem.LANDING && item != NavItem.AUTH) {
                            val isSelected = currentScreen == item
                            NavigationRailItem(
                                icon = { Icon(if (isSelected) item.selectedIcon else item.icon, contentDescription = item.title) },
                                label = { Text(item.title, fontSize = 10.sp) },
                                selected = isSelected,
                                onClick = { currentScreen = item },
                                modifier = Modifier.testTag("nav_item_${item.name.lowercase()}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Sign Out option at the bottom
                    NavigationRailItem(
                        icon = { Icon(Icons.Default.Logout, contentDescription = "Sign Out") },
                        label = { Text("Log Out") },
                        selected = false,
                        onClick = {
                            isLoggedIn = false
                            currentScreen = NavItem.LANDING
                        }
                    )
                }
            }

            // Main screen content host with crossfade transitions
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                when (currentScreen) {
                    NavItem.LANDING -> LandingScreen(
                        onNavigate = { dest ->
                            if (dest == NavItem.AUTH && isLoggedIn) {
                                currentScreen = NavItem.DASHBOARD
                            } else {
                                currentScreen = dest
                            }
                        }
                    )
                    NavItem.AUTH -> AuthScreen(
                        onLoginSuccess = {
                            isLoggedIn = true
                            currentScreen = NavItem.DASHBOARD
                        }
                    )
                    NavItem.DASHBOARD -> DashboardScreen(
                        viewModel = viewModel,
                        stats = financialStats,
                        transactions = transactions,
                        onNavigate = { dest -> currentScreen = dest }
                    )
                    NavItem.WALLET -> WalletScreen(
                        viewModel = viewModel,
                        balances = walletBalances,
                        transactions = transactions
                    )
                    NavItem.PAYMENTS -> PaymentsScreen(
                        viewModel = viewModel,
                        balances = walletBalances
                    )
                    NavItem.INVOICES -> InvoicesScreen(
                        viewModel = viewModel,
                        invoices = invoices,
                        clients = clients
                    )
                    NavItem.CLIENTS -> ClientsScreen(
                        viewModel = viewModel,
                        clients = clients
                    )
                    NavItem.REPORTS -> ReportsScreen(
                        stats = financialStats,
                        transactions = transactions
                    )
                    NavItem.SUPPORT -> SupportScreen(
                        viewModel = viewModel,
                        tickets = tickets,
                        chatMessages = chatMessages,
                        isTyping = isAITyping
                    )
                    NavItem.ADMIN -> AdminDashboardScreen()
                    NavItem.SETTINGS -> SettingsScreen(
                        viewModel = viewModel,
                        profile = userProfile
                    )
                }
            }
        }
    }

    // Modal Bottom Sheet representing secondary "More" menu on mobile displays
    if (showMoreMenu) {
        ModalBottomSheet(
            onDismissRequest = { showMoreMenu = false },
            sheetState = rememberModalBottomSheetState()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "More Platform Options",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    MoreMenuGridItem(Icons.Default.People, "Clients CRM") {
                        currentScreen = NavItem.CLIENTS
                        showMoreMenu = false
                    }
                    MoreMenuGridItem(Icons.Default.BarChart, "Analytics Reports") {
                        currentScreen = NavItem.REPORTS
                        showMoreMenu = false
                    }
                    MoreMenuGridItem(Icons.Default.Payment, "Direct Payments") {
                        currentScreen = NavItem.PAYMENTS
                        showMoreMenu = false
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    MoreMenuGridItem(Icons.Default.AdminPanelSettings, "Admin Panel") {
                        currentScreen = NavItem.ADMIN
                        showMoreMenu = false
                    }
                    MoreMenuGridItem(Icons.Default.Settings, "Settings") {
                        currentScreen = NavItem.SETTINGS
                        showMoreMenu = false
                    }
                    MoreMenuGridItem(Icons.Default.Logout, "Log Out", iconColor = Color(0xFFEF4444)) {
                        isLoggedIn = false
                        currentScreen = NavItem.LANDING
                        showMoreMenu = false
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun MoreMenuGridItem(
    icon: ImageVector,
    label: String,
    iconColor: Color = Color(0xFF2563EB),
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(100.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = iconColor)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            textAlign = TextAlign.Center
        )
    }
}
