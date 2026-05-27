package com.example

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.Entry
import com.example.ui.EntryViewModel
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding(),
                    contentWindowInsets = WindowInsets.navigationBars
                ) { innerPadding ->
                    MainScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    viewModel: EntryViewModel = viewModel()
) {
    var activeTab by remember { mutableStateOf(0) } // 0: Quick Calc, 1: Add Entry, 2: History
    val context = LocalContext.current

    // Observe save messages
    LaunchedEffect(viewModel.saveStatusMsg) {
        viewModel.saveStatusMsg?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.saveStatusMsg = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Premium Brand Header
            BrandHeader()

            // Sub-navigation Tabs matching M3 visual rhythm
            TabNavigationRow(
                activeTab = activeTab,
                onTabSelected = { activeTab = it }
            )

            // Content matching selected tab with a gentle crossfade transition
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (activeTab) {
                    0 -> QuickCalcTab(viewModel = viewModel, onSwitchToAddTab = { activeTab = 1 })
                    1 -> AddEntryTab(viewModel = viewModel)
                    2 -> HistoryTab(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun BrandHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Calculate,
                        contentDescription = "App Icon",
                        tint = M3Purple,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "Byaj Calculator",
                        color = Color(0xFF1C1B1F),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp
                    )
                }
                Text(
                    text = "Hisaab barabar rakhein",
                    color = Color(0xFF49454F),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(AvatarBg, CircleShape)
                    .clip(CircleShape)
                    .clickable { }
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "RK",
                    color = DeepPurpleText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun TabNavigationRow(
    activeTab: Int,
    onTabSelected: (Int) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
            .height(56.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TabItem(
                label = "Quick Calc",
                icon = Icons.Default.FlashOn,
                activeIcon = Icons.Default.FlashOn,
                isSelected = activeTab == 0,
                modifier = Modifier
                    .weight(1f)
                    .testTag("tab_quick_calc"),
                onClick = { onTabSelected(0) }
            )
            TabItem(
                label = "Add Entry",
                icon = Icons.Default.AddBox,
                activeIcon = Icons.Default.AddBox,
                isSelected = activeTab == 1,
                modifier = Modifier
                    .weight(1f)
                    .testTag("tab_add_entry"),
                onClick = { onTabSelected(1) }
            )
            TabItem(
                label = "History",
                icon = Icons.Default.HistoryToggleOff,
                activeIcon = Icons.Default.History,
                isSelected = activeTab == 2,
                modifier = Modifier
                    .weight(1f)
                    .testTag("tab_history"),
                onClick = { onTabSelected(2) }
            )
        }
    }
}

@Composable
fun TabItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    activeIcon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgBrush = if (isSelected) {
        Brush.horizontalGradient(colors = listOf(GreenPrimary.copy(alpha = 0.15f), GreenPrimary.copy(alpha = 0.05f)))
    } else {
        null
    }

    val contentColor = if (isSelected) GreenPrimary else NeutralAccent.copy(alpha = 0.7f)
    val textStyle = if (isSelected) FontWeight.Bold else FontWeight.Medium

    Box(
        modifier = modifier
            .fillMaxHeight()
            .then(if (bgBrush != null) Modifier.background(bgBrush, RoundedCornerShape(12.dp)) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (isSelected) activeIcon else icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                color = contentColor,
                fontSize = 13.sp,
                fontWeight = textStyle
            )
        }
    }
}

// ----------------------------------------
// TAB 0: QUICK CALC & AI CHAT
// ----------------------------------------
@Composable
fun QuickCalcTab(
    viewModel: EntryViewModel,
    onSwitchToAddTab: () -> Unit
) {
    var subTabSelector by remember { mutableStateOf(0) } // 0: Manual Calc, 1: AI Chat Hinglish
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Selector Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .background(Color.White, RoundedCornerShape(25.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Button(
                onClick = { subTabSelector = 0 },
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .testTag("qc_manual_toggle"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (subTabSelector == 0) GreenPrimary else Color.Transparent,
                    contentColor = if (subTabSelector == 0) Color.White else GreenPrimary
                ),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.Calculate, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("Manual Calculator", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
            Button(
                onClick = { subTabSelector = 1 },
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .testTag("qc_ai_toggle"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (subTabSelector == 1) GreenPrimary else Color.Transparent,
                    contentColor = if (subTabSelector == 1) Color.White else GreenPrimary
                ),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("Hinglish AI Voice-text", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (subTabSelector == 0) {
            // MANUAL CALCULATOR
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Quick Interest Calculator",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = GreenPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Principal (Amount) Field
                    OutlinedTextField(
                        value = viewModel.calcPrincipal,
                        onValueChange = { viewModel.calcPrincipal = it },
                        label = { Text("Principal Amount (₹)") },
                        leadingIcon = { Icon(Icons.Default.CurrencyRupee, null, tint = GreenPrimary) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("qc_principal_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Rate & Type Switch Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = viewModel.calcRate,
                            onValueChange = { viewModel.calcRate = it },
                            label = { Text("Rate (%)") },
                            leadingIcon = { Icon(Icons.Default.Percent, null, tint = GreenPrimary) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("qc_rate_input")
                        )

                        // Rate frequency toggle
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Rate Frequency", fontSize = 11.sp, color = NeutralAccent)
                            Row(
                                modifier = Modifier
                                    .background(LightBg, RoundedCornerShape(10.dp))
                                    .padding(2.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (viewModel.calcRateType == "Monthly") GreenPrimary else Color.Transparent)
                                        .clickable { viewModel.calcRateType = "Monthly" }
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        "Monthly",
                                        color = if (viewModel.calcRateType == "Monthly") Color.White else Color.Black,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (viewModel.calcRateType == "Yearly") GreenPrimary else Color.Transparent)
                                        .clickable { viewModel.calcRateType = "Yearly" }
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        "Yearly",
                                        color = if (viewModel.calcRateType == "Yearly") Color.White else Color.Black,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Simple vs Compound toggles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Calculation Mode:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier
                                .background(LightBg, RoundedCornerShape(12.dp))
                                .padding(2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (viewModel.calcInterestType == "Simple") GoldAccent else Color.Transparent)
                                    .clickable { viewModel.calcInterestType = "Simple" }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    "Simple (SI)",
                                    color = Color.Black,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (viewModel.calcInterestType == "Compound") GoldAccent else Color.Transparent)
                                    .clickable { viewModel.calcInterestType = "Compound" }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    "Compound (CI)",
                                    color = Color.Black,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Switch Mode Selector: Direct Months Input OR Date-Based Duration
                    var useDatesForDuration by remember { mutableStateOf(false) }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Duration Option:", fontSize = 12.sp, fontWeight = FontWeight.Normal)
                        Row(
                            modifier = Modifier
                                .background(LightBg, RoundedCornerShape(10.dp))
                                .padding(2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (!useDatesForDuration) GreenPrimary else Color.Transparent)
                                    .clickable { useDatesForDuration = false }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    "Enter Months/Years",
                                    color = if (!useDatesForDuration) Color.White else Color.Black,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (useDatesForDuration) GreenPrimary else Color.Transparent)
                                    .clickable { useDatesForDuration = true }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    "Pick Calendars",
                                    color = if (useDatesForDuration) Color.White else Color.Black,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (!useDatesForDuration) {
                        // Direct Input
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = viewModel.calcDuration,
                                onValueChange = { viewModel.calcDuration = it },
                                label = { Text("Duration Value") },
                                leadingIcon = { Icon(Icons.Default.AccessTime, null, tint = GreenPrimary) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("qc_duration_input")
                            )

                            // Months / Years Toggle
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Unit", fontSize = 11.sp, color = NeutralAccent)
                                Row(
                                    modifier = Modifier
                                        .background(LightBg, RoundedCornerShape(10.dp))
                                        .padding(2.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (viewModel.calcDurationType == "Months") GreenPrimary else Color.Transparent)
                                            .clickable { viewModel.calcDurationType = "Months" }
                                            .padding(horizontal = 8.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            "Months",
                                            color = if (viewModel.calcDurationType == "Months") Color.White else Color.Black,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (viewModel.calcDurationType == "Years") GreenPrimary else Color.Transparent)
                                            .clickable { viewModel.calcDurationType = "Years" }
                                            .padding(horizontal = 8.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            "Years",
                                            color = if (viewModel.calcDurationType == "Years") Color.White else Color.Black,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // Date-picker Calculations
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(LightBg.copy(alpha = 0.5f)),
                            colors = CardDefaults.cardColors(containerColor = LightBg),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Start Date", fontSize = 11.sp, color = NeutralAccent)
                                        Text(
                                            text = formatTimestamp(viewModel.calcDateStart),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GreenPrimary
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            showDatePicker(context, viewModel.calcDateStart) {
                                                viewModel.calcDateStart = it
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Choose", fontSize = 11.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("End Date", fontSize = 11.sp, color = NeutralAccent)
                                        Text(
                                            text = formatTimestamp(viewModel.calcDateEnd),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GreenPrimary
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            showDatePicker(context, viewModel.calcDateEnd) {
                                                viewModel.calcDateEnd = it
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Choose", fontSize = 11.sp)
                                    }
                                }

                                Divider(modifier = Modifier.padding(vertical = 10.dp), color = OutlinedBorder.copy(alpha = 0.3f))

                                val computedMonths = viewModel.getMonthsFromDates()
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Computed Duration:", fontSize = 12.sp, color = Color.Black)
                                    Text(
                                        String.format("%.2f Months (Mahine)", computedMonths),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = GoldAccent
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // CALCULATION RESULTS PANEL
                    val calcResults = if (useDatesForDuration) {
                        viewModel.getDateBasedCalculation()
                    } else {
                        viewModel.getQuickCalculations()
                    }

                    val interest = calcResults.first
                    val total = calcResults.second

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(LavenderM3, RoundedCornerShape(24.dp))
                            .border(1.dp, AvatarBg, RoundedCornerShape(24.dp))
                            .padding(20.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                "TOTAL PAYABLE",
                                fontSize = 12.sp,
                                color = DeepPurpleText,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 2.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                Entry.formatIndianCurrency(total),
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Black,
                                color = DeepPurpleText,
                                letterSpacing = (-1).sp
                            )
                            
                            Spacer(modifier = Modifier.height(16.dp))

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("💰 Principal (Mool):", fontSize = 13.sp, color = NeutralAccent, fontWeight = FontWeight.Medium)
                                    Text(
                                        Entry.formatIndianCurrency(viewModel.calcPrincipal.toDoubleOrNull() ?: 0.0),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1C1B1F)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("📈 Byaj (Interest):", fontSize = 13.sp, color = NeutralAccent, fontWeight = FontWeight.Medium)
                                    Text(
                                        Entry.formatIndianCurrency(interest),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1C1B1F)
                                    )
                                }
                                HorizontalDivider(color = OutlinedBorder.copy(alpha = 0.5f))
                                Text(
                                    text = "Calculated using ${viewModel.calcInterestType} Interest (${if (viewModel.calcInterestType == "Simple") "I = P×R×T/100" else "S = P(1+r)^n"})",
                                    fontSize = 11.sp,
                                    color = NeutralAccent,
                                    fontWeight = FontWeight.Normal,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // HINGLISH AI CALCULATOR CHAT
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📱 Hinglish AI Calculation Assistant",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = GreenPrimary
                    )
                    Text(
                        text = "Prashn likhein hinglish mein, jaise: 'Aman ko 20000 diya tha 2% monthly interest pe 8 mahine pehle'. AI calculation aur date automatically determine karega!",
                        fontSize = 12.sp,
                        color = NeutralAccent.copy(alpha = 0.8f),
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = viewModel.aiQuery,
                        onValueChange = { viewModel.aiQuery = it },
                        placeholder = { Text("E.g. Sunny ko 15,000 diya 3% monthly pe, 1 year pehle") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .testTag("ai_query_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { viewModel.runAiCalcQuery() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("run_ai_calc_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                        shape = RoundedCornerShape(12.dp),
                        enabled = viewModel.aiQuery.isNotBlank() && !viewModel.isAiLoading
                    ) {
                        if (viewModel.isAiLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.AutoAwesome, null, modifier = Modifier.size(18.dp))
                                Text("Calculate with AI", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }

                    if (viewModel.aiResponse.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "AI RESPONSE Breakdown:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeutralAccent
                        )

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            colors = CardDefaults.cardColors(containerColor = LightBg.copy(alpha = 0.7f)),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = viewModel.aiResponse,
                                    fontSize = 14.sp,
                                    color = Color.Black,
                                    lineHeight = 20.sp,
                                    fontWeight = FontWeight.Medium
                                )

                                // Check if we have successfully returned a valid structured parsed calculation
                                if (!viewModel.aiResponse.startsWith("❌") && !viewModel.aiResponse.startsWith("Calculating") && !viewModel.aiResponse.contains("Error")) {
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Divider(color = OutlinedBorder.copy(alpha = 0.3f))
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Button(
                                        onClick = {
                                            viewModel.autofillFromAiResponse()
                                            onSwitchToAddTab()
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("ai_autofill_button"),
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color.Black),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Default.AddCard, null, modifier = Modifier.size(16.dp))
                                            Text("Fill details into Add Entry form", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------
// TAB 1: ADD ENTRY FORM
// ----------------------------------------
@Composable
fun AddEntryTab(viewModel: EntryViewModel) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Naya Loan Record Add Karein",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = GreenPrimary
                )
                Text(
                    text = "Name aur transaction type select karke details fill karein.",
                    fontSize = 12.sp,
                    color = NeutralAccent.copy(alpha = 0.7f),
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Name Input
                OutlinedTextField(
                    value = viewModel.formName,
                    onValueChange = { viewModel.formName = it },
                    label = { Text("Person Full Name *") },
                    leadingIcon = { Icon(Icons.Default.Person, null, tint = GreenPrimary) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("form_name_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Phone Input
                OutlinedTextField(
                    value = viewModel.formPhone,
                    onValueChange = { viewModel.formPhone = it },
                    label = { Text("Phone Number / WhatsApp") },
                    leadingIcon = { Icon(Icons.Default.Phone, null, tint = GreenPrimary) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("form_phone_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Principal Amount
                OutlinedTextField(
                    value = viewModel.formAmount,
                    onValueChange = { viewModel.formAmount = it },
                    label = { Text("Principal Amount (₹) *") },
                    leadingIcon = { Icon(Icons.Default.CurrencyRupee, null, tint = GreenPrimary) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("form_amount_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Interest Rate & Period Selector Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = viewModel.formRate,
                        onValueChange = { viewModel.formRate = it },
                        label = { Text("Interest Rate (%) *") },
                        leadingIcon = { Icon(Icons.Default.Percent, null, tint = GreenPrimary) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("form_rate_input"),
                        singleLine = true
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(0.8f)
                    ) {
                        Text("Rate Frequency", fontSize = 11.sp, color = NeutralAccent)
                        Row(
                            modifier = Modifier
                                .background(LightBg, RoundedCornerShape(10.dp))
                                .padding(2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (viewModel.formRateType == "Monthly") GreenPrimary else Color.Transparent)
                                    .clickable { viewModel.formRateType = "Monthly" }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    "Monthly",
                                    color = if (viewModel.formRateType == "Monthly") Color.White else Color.Black,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (viewModel.formRateType == "Yearly") GreenPrimary else Color.Transparent)
                                    .clickable { viewModel.formRateType = "Yearly" }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    "Yearly",
                                    color = if (viewModel.formRateType == "Yearly") Color.White else Color.Black,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Transaction Type Option: Diya vs Liya Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Transaction Type:", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .background(LightBg, RoundedCornerShape(20.dp))
                            .padding(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (viewModel.formType == "diya") LentColor else Color.Transparent)
                                .clickable { viewModel.formType = "diya" }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.ArrowOutward,
                                    null,
                                    tint = if (viewModel.formType == "diya") Color.White else LentColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    "Diya (Lent)",
                                    color = if (viewModel.formType == "diya") Color.White else Color.Black,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (viewModel.formType == "liya") BorrowedColor else Color.Transparent)
                                .clickable { viewModel.formType = "liya" }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.CallReceived,
                                    null,
                                    tint = if (viewModel.formType == "liya") Color.White else BorrowedColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    "Liya (Borrowed)",
                                    color = if (viewModel.formType == "liya") Color.White else Color.Black,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Date Picker Picker
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(LightBg, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Transaction Date", fontSize = 11.sp, color = NeutralAccent)
                        Text(
                            text = formatTimestamp(viewModel.formStartDate),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = GreenPrimary
                        )
                    }
                    Button(
                        onClick = {
                            showDatePicker(context, viewModel.formStartDate) {
                                viewModel.formStartDate = it
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.CalendarToday, null, modifier = Modifier.size(14.dp))
                            Text("Change Date", fontSize = 11.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Compound / Simple toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Interest Format:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .background(LightBg, RoundedCornerShape(10.dp))
                            .padding(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (viewModel.formInterestType == "Simple") GoldAccent else Color.Transparent)
                                .clickable { viewModel.formInterestType = "Simple" }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                "Simple",
                                color = Color.Black,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (viewModel.formInterestType == "Compound") GoldAccent else Color.Transparent)
                                .clickable { viewModel.formInterestType = "Compound" }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                "Compound",
                                color = Color.Black,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Custom Note Info
                OutlinedTextField(
                    value = viewModel.formNote,
                    onValueChange = { viewModel.formNote = it },
                    label = { Text("Note / Comment / Reason") },
                    leadingIcon = { Icon(Icons.Default.Note, null, tint = GreenPrimary) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("form_note_input"),
                    singleLine = false,
                    maxLines = 3
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { viewModel.saveEntry() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("save_form_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(20.dp))
                        Text(
                            "SAVE loan to database",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// ----------------------------------------
// TAB 2: LOAN HISTORY RECORDS & BALANCE SHEETS
// ----------------------------------------
@Composable
fun HistoryTab(viewModel: EntryViewModel) {
    val entries by viewModel.entries.collectAsState()
    var searchFilter by remember { mutableStateOf("") }
    val context = LocalContext.current

    val filteredEntries = entries.filter {
        it.name.contains(searchFilter, ignoreCase = true) || it.phone.contains(searchFilter)
    }

    // Dynamic stats computation
    var totalLentPrincipal = 0.0
    var totalBorrowedPrincipal = 0.0
    var totalInterestSIs = 0.0

    entries.forEach { entry ->
        if (!entry.isSettled) {
            val dynamicInt = entry.calculateInterest()
            totalInterestSIs += dynamicInt
            
            val remainingPrincipal = entry.amount - entry.getRemainingPartialPaymentsSum()
            if (entry.type == "diya") {
                totalLentPrincipal += remainingPrincipal
            } else {
                totalBorrowedPrincipal += remainingPrincipal
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // SUMMARY BALANCE SHET CARD
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "📊 Ledger Live Balance Sheets",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = GreenPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text("Total Diya", fontSize = 11.sp, color = NeutralAccent)
                        Text(
                            Entry.formatIndianCurrency(totalLentPrincipal),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = LentColor
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text("Total Liya", fontSize = 11.sp, color = NeutralAccent)
                        Text(
                            Entry.formatIndianCurrency(totalBorrowedPrincipal),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = BorrowedColor
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text("Active Byaj", fontSize = 11.sp, color = NeutralAccent)
                        Text(
                            Entry.formatIndianCurrency(totalInterestSIs),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = GoldAccent
                        )
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 12.dp), color = OutlinedBorder.copy(alpha = 0.3f))

                val netBalance = totalLentPrincipal + totalInterestSIs - totalBorrowedPrincipal
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pura Outstanding Balance:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = if (netBalance >= 0) {
                            "+" + Entry.formatIndianCurrency(netBalance) + " (Lending Profit)"
                        } else {
                            Entry.formatIndianCurrency(netBalance) + " (Borrowed Due)"
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = if (netBalance >= 0) LentColor else BorrowedColor
                    )
                }
            }
        }

        // SEARCH BAR
        OutlinedTextField(
            value = searchFilter,
            onValueChange = { searchFilter = it },
            placeholder = { Text("Search records by name / number...") },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = GreenPrimary) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp)
                .testTag("loan_search_field"),
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )

        if (filteredEntries.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = "Empty",
                        tint = OutlinedBorder,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        "Koi loan data nahi mila! 💰\nNaya entry add kijiye tab pe jaakar.",
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp,
                        color = NeutralAccent.copy(alpha = 0.6f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp)
            ) {
                items(filteredEntries, key = { it.id }) { entry ->
                    HistoryCard(entry = entry, viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun HistoryCard(entry: Entry, viewModel: EntryViewModel) {
    val context = LocalContext.current
    var expandPaymentsBlock by remember { mutableStateOf(false) }
    var partAmountInput by remember { mutableStateOf("") }
    var partNoteInput by remember { mutableStateOf("") }

    val dynamicInterest = entry.calculateInterest()
    val formattedInterest = Entry.formatIndianCurrency(dynamicInterest)
    val totalOutstanding = entry.getTotalAmount()
    val partialPaymentsSum = entry.getRemainingPartialPaymentsSum()
    val currentBalance = totalOutstanding

    val cardColor = if (entry.isSettled) {
        Color(0xFFE8F5E9) // Light green settled indicator
    } else {
        Color.White
    }

    val typeColor = if (entry.type == "diya") LentColor else BorrowedColor
    val typeSymbol = if (entry.type == "diya") "Diya (Lent 📤)" else "Liya (Borrowed 📥)"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .testTag("record_card_${entry.id}"),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(
            1.dp,
            if (entry.isSettled) LentColor.copy(alpha = 0.3f) else typeColor.copy(alpha = 0.15f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Customer Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = entry.name.uppercase(),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = Color.Black
                    )
                    if (entry.phone.isNotEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Phone, null, modifier = Modifier.size(10.dp), tint = NeutralAccent)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(entry.phone, fontSize = 11.sp, color = NeutralAccent)
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .background(typeColor.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = typeSymbol,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = typeColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main Details Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Original Principal", fontSize = 11.sp, color = NeutralAccent)
                    Text(
                        entry.getFormattedAmount(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Byaj (Interest)", fontSize = 11.sp, color = NeutralAccent)
                    Text(
                        formattedInterest,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Pura Outstanding", fontSize = 11.sp, color = NeutralAccent)
                    Text(
                        Entry.formatIndianCurrency(currentBalance),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = typeColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Date metadata
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Start Date: ${entry.getFormattedStartDate()} | Rate: ${entry.rate}% ${entry.rateType}",
                    fontSize = 11.sp,
                    color = NeutralAccent.copy(alpha = 0.8f)
                )

                if (partialPaymentsSum > 0) {
                    Text(
                        "Paid: " + Entry.formatIndianCurrency(partialPaymentsSum),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = LentColor
                    )
                }
            }

            if (entry.note.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "📝 Note: ${entry.note}",
                    fontSize = 11.sp,
                    color = NeutralAccent
                )
            }

            Divider(modifier = Modifier.padding(vertical = 10.dp), color = OutlinedBorder.copy(alpha = 0.3f))

            // Expand Payments Toggle button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandPaymentsBlock = !expandPaymentsBlock }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (expandPaymentsBlock) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = GreenPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Partial Payments & Logs (Kist Hisab)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = GreenPrimary
                )
            }

            if (expandPaymentsBlock) {
                Spacer(modifier = Modifier.height(8.dp))

                // Log display list
                val payments = viewModel.getPaymentsList(entry)
                if (payments.isEmpty()) {
                    Text(
                        "Koi partial payments (kist) nahi mili.",
                        fontSize = 11.sp,
                        color = NeutralAccent.copy(alpha = 0.6f),
                        modifier = Modifier.padding(start = 12.dp)
                    )
                } else {
                    payments.forEach { ppt ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "▪ ₹${ppt.amount} (${formatTimestamp(ppt.date)})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                            if (ppt.note.isNotEmpty()) {
                                Text(
                                    ppt.note,
                                    fontSize = 11.sp,
                                    color = NeutralAccent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                if (!entry.isSettled) {
                    Spacer(modifier = Modifier.height(10.dp))

                    // Input Form inline to add payment
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = partAmountInput,
                            onValueChange = { partAmountInput = it },
                            placeholder = { Text("Kist Amt ₹") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("part_amt_input_${entry.id}"),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = partNoteInput,
                            onValueChange = { partNoteInput = it },
                            placeholder = { Text("Remark") },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("part_note_input_${entry.id}"),
                            singleLine = true
                        )

                        Button(
                            onClick = {
                                val amtNum = partAmountInput.toDoubleOrNull()
                                if (amtNum != null && amtNum > 0) {
                                    viewModel.addPartialPayment(entry, amtNum, partNoteInput)
                                    partAmountInput = ""
                                    partNoteInput = ""
                                    Toast.makeText(context, "✅ Payment update saved!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "⚠️ Please input valid paid amount!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                            modifier = Modifier.height(50.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Pay", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Divider(modifier = Modifier.padding(vertical = 10.dp), color = OutlinedBorder.copy(alpha = 0.3f))

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!entry.isSettled) {
                    Button(
                        onClick = {
                            viewModel.settleEntry(entry)
                            Toast.makeText(context, "✅ Settle completed!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LentColor),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(36.dp)
                            .testTag("entry_settle_${entry.id}"),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.DoneAll, null, modifier = Modifier.size(12.dp))
                            Text("Chukta (Settle)", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }

                // Share Receipt WhatsApp Code
                IconButton(
                    onClick = {
                        val monthsPassed = Entry.calculateMonthsBetween(entry.startDate, System.currentTimeMillis())
                        val totalInterest = entry.calculateInterest()
                        val outstandingSum = entry.getTotalAmount()
                        val paymentsSum = entry.getRemainingPartialPaymentsSum()
                        val currentBalanceText = outstandingSum
                        
                        val txt = """
*BYAJ CALCULATOR RECEIPT* 💰
-----------------------------------------
👤 *Person Name:* ${entry.name}
📱 *Phone Number:* ${entry.phone}
💸 *Transaction Type:* ${if (entry.type == "diya") "Paisa Diya (Lent)" else "Paisa Liya (Borrowed)"}
📅 *Start Date:* ${entry.getFormattedStartDate()}
📈 *Interest Rate:* ${entry.rate}% per ${entry.rateType}
⏳ *Time elapsed:* ${String.format("%.2f", monthsPassed)} Months

💵 *Original Principal:* ${entry.getFormattedAmount()}
💳 *Partial Paid sum:* ${Entry.formatIndianCurrency(paymentsSum)}
🧮 *Accrued Interest (Byaj):* ${Entry.formatIndianCurrency(totalInterest)}
=========================================
🔥 *TOTAL DUE / PAYABLE:* *${Entry.formatIndianCurrency(currentBalanceText)}*
=========================================
_Generated via Byaj Calculator app_
                        """.trimIndent()
                        
                        shareText(context, txt)
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .background(LightBg, CircleShape)
                        .testTag("entry_receipt_${entry.id}")
                ) {
                    Icon(Icons.Default.Share, "Receipt", tint = GreenPrimary, modifier = Modifier.size(16.dp))
                }

                // WhatsApp polite Reminder Code
                IconButton(
                    onClick = {
                        val outstandingVal = entry.getTotalAmount()
                        val msg = "Namaste *${entry.name}*, aapka Byaj Calculator loan balance *${Entry.formatIndianCurrency(outstandingVal)}* (original amount: ${entry.getFormattedAmount()}) remaining hai. Kripya iska jaldi bhugtan karein. Dhanyawad!"
                        shareText(context, msg)
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .background(LightBg, CircleShape)
                        .testTag("entry_reminder_${entry.id}")
                ) {
                    Icon(Icons.Default.Notifications, "Reminder", tint = GoldAccent, modifier = Modifier.size(16.dp))
                }

                Spacer(modifier = Modifier.weight(1f))

                IconButton(
                    onClick = { viewModel.deleteEntry(entry) },
                    modifier = Modifier
                        .size(36.dp)
                        .background(LightBg, CircleShape)
                        .testTag("entry_delete_${entry.id}")
                ) {
                    Icon(Icons.Default.Delete, "Delete", tint = BorrowedColor, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

// Helper methods
fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

fun showDatePicker(context: Context, initialDate: Long, onDateSelected: (Long) -> Unit) {
    val calendar = Calendar.getInstance().apply { timeInMillis = initialDate }
    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH)
    val day = calendar.get(Calendar.DAY_OF_MONTH)

    android.app.DatePickerDialog(
        context,
        { _, sYear, sMonth, sDay ->
            val resCal = Calendar.getInstance().apply {
                set(Calendar.YEAR, sYear)
                set(Calendar.MONTH, sMonth)
                set(Calendar.DAY_OF_MONTH, sDay)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            onDateSelected(resCal.timeInMillis)
        },
        year,
        month,
        day
    ).show()
}

fun shareText(context: Context, text: String) {
    try {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Byaj Hisab Share karein")
        context.startActivity(shareIntent)
    } catch (e: Exception) {
        Toast.makeText(context, "Unable to share message.", Toast.LENGTH_SHORT).show()
    }
}
