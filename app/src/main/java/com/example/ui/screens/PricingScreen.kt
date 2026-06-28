package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun PricingScreen(
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    var isYearly by remember { mutableStateOf(false) }
    var activeCheckoutTierName by remember { mutableStateOf<String?>(null) }
    var checkoutSuccess by remember { mutableStateOf(false) }

    val backgroundBrush = if (isDark) IeltsDarkBackground else IeltsBackground
    val textPrimary = if (isDark) Color.White else IeltsTextPrimary
    val textSecondary = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary
    val surfaceColor = if (isDark) IeltsDarkSurface else Color.White

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Simple, Transparent Plans",
                        fontSize = 14.sp,
                        color = if (isDark) IeltsDarkPrimary else IeltsPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Upgrade Your IELTS Band",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Monthly / Yearly billing cycle toggle
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Monthly", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (!isYearly) textPrimary else textSecondary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = isYearly,
                        onCheckedChange = { isYearly = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = if (isDark) IeltsDarkPrimary else IeltsPrimary
                        ),
                        modifier = Modifier.testTag("billing_cycle_switch")
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Yearly", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (isYearly) textPrimary else textSecondary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Badge(containerColor = IeltsSuccess.copy(alpha = 0.15f), contentColor = IeltsSuccess) {
                            Text("Save 20%", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(2.dp))
                        }
                    }
                }
            }

            // Plans listing
            item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Free Plan
                    PlanTierCard(
                        name = "Free tier",
                        price = "$0",
                        billingCycle = "Forever",
                        desc = "Essential tools to kickstart your preparation journey.",
                        buttonText = "Current Plan",
                        buttonEnabled = false,
                        features = listOf("3 AI Speaking evaluations", "3 AI Writing checked essays", "Access to Vocabulary starter course"),
                        isDark = isDark,
                        onClick = {}
                    )

                    // Premium Plan (Highly recommended)
                    PlanTierCard(
                        name = "Premium Pass",
                        price = if (isYearly) "$19" else "$24",
                        billingCycle = "per month",
                        desc = "The most popular plan for students targeting Band 7.5+ scores.",
                        buttonText = "Upgrade with Stripe",
                        buttonEnabled = true,
                        features = listOf("Unlimited AI speaking diagnostics", "Unlimited AI writing checks", "Access to all 6 core courses", "Detailed grammar breakdowns", "Weekly live mock evaluation tests"),
                        isDark = isDark,
                        popular = true,
                        onClick = { activeCheckoutTierName = "Premium Pass" },
                        testTag = "subscribe_premium_button"
                    )

                    // Pro Plan
                    PlanTierCard(
                        name = "Instructor Pro",
                        price = if (isYearly) "$39" else "$49",
                        billingCycle = "per month",
                        desc = "Ultimate package including active human assessment reviews.",
                        buttonText = "Unlock Instructor Pro",
                        buttonEnabled = true,
                        features = listOf("Everything in Premium Pass", "2 monthly certified human mock exam gradings", "Priority email mentoring with examiners", "Automatic Band 9 rewriting templates"),
                        isDark = isDark,
                        onClick = { activeCheckoutTierName = "Instructor Pro" },
                        testTag = "subscribe_pro_button"
                    )
                }
            }

            // Stripe logo banner secure checkout details
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = "Secure", tint = textSecondary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Secure 256-bit SSL Stripe Checkout. Cancel anytime.", fontSize = 11.sp, color = textSecondary)
                }
            }
        }

        // Stripe Checkout Modal dialog mockup
        activeCheckoutTierName?.let { tierName ->
            StripeCheckoutDialog(
                tierName = tierName,
                price = if (tierName == "Premium Pass") (if (isYearly) "$19" else "$24") else (if (isYearly) "$39" else "$49"),
                isYearly = isYearly,
                isDark = isDark,
                onDismiss = { activeCheckoutTierName = null },
                onPaymentSuccess = {
                    activeCheckoutTierName = null
                    checkoutSuccess = true
                }
            )
        }

        // Subscribed confirmation dialog
        if (checkoutSuccess) {
            AlertDialog(
                onDismissRequest = { checkoutSuccess = false },
                confirmButton = {
                    Button(onClick = { checkoutSuccess = false }) {
                        Text("Let's Practice!", fontWeight = FontWeight.Bold)
                    }
                },
                title = { Text("Welcome to IELTS.Core Premium!", fontWeight = FontWeight.Bold, color = IeltsSuccess) },
                text = { Text("Your account has been successfully upgraded. Unlimited evaluations and mock assessments are now unlocked!") },
                containerColor = if (isDark) IeltsDarkSurface else Color.White,
                shape = RoundedCornerShape(20.dp)
            )
        }
    }
}

@Composable
fun PlanTierCard(
    name: String,
    price: String,
    billingCycle: String,
    desc: String,
    buttonText: String,
    buttonEnabled: Boolean,
    features: List<String>,
    isDark: Boolean,
    popular: Boolean = false,
    onClick: () -> Unit,
    testTag: String = ""
) {
    val surfaceColor = if (isDark) IeltsDarkSurface else Color.White
    val textPrimary = if (isDark) Color.White else IeltsTextPrimary
    val textSecondary = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary

    val cardBorder = if (popular) {
        BorderStroke(2.dp, if (isDark) IeltsDarkPrimary else IeltsPrimary)
    } else null

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        border = cardBorder,
        elevation = CardDefaults.cardElevation(defaultElevation = if (popular) 4.dp else 1.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(name, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = if (popular) IeltsPrimary else textPrimary)
                if (popular) {
                    Badge(containerColor = IeltsPrimary, contentColor = Color.White) {
                        Text("Recommended", modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(price, fontWeight = FontWeight.Black, fontSize = 36.sp, color = textPrimary)
                Spacer(modifier = Modifier.width(6.dp))
                Text(billingCycle, fontSize = 13.sp, color = textSecondary, modifier = Modifier.padding(bottom = 6.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(desc, fontSize = 13.sp, lineHeight = 18.sp, color = textSecondary)
            
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onClick,
                enabled = buttonEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag(testTag),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (popular) IeltsPrimary else textSecondary.copy(alpha = 0.15f),
                    disabledContainerColor = textSecondary.copy(alpha = 0.08f),
                    disabledContentColor = textSecondary.copy(alpha = 0.4f)
                )
            ) {
                Text(buttonText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Divider(color = textSecondary.copy(alpha = 0.15f))

            Spacer(modifier = Modifier.height(16.dp))

            // Features Checklist
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                features.forEach { feat ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Check, contentDescription = "Check", tint = IeltsSuccess, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(feat, fontSize = 13.sp, color = textPrimary)
                    }
                }
            }
        }
    }
}

@Composable
fun StripeCheckoutDialog(
    tierName: String,
    price: String,
    isYearly: Boolean,
    isDark: Boolean,
    onDismiss: () -> Unit,
    onPaymentSuccess: () -> Unit
) {
    val textPrimary = if (isDark) Color.White else IeltsTextPrimary
    val textSecondary = if (isDark) IeltsDarkTextSecondary else IeltsTextSecondary
    val surfaceColor = if (isDark) IeltsDarkSurface else Color.White

    var cardNumber by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var cvcText by remember { mutableStateOf("") }
    var payProcessing by remember { mutableStateOf(false) }

    LaunchedEffect(payProcessing) {
        if (payProcessing) {
            delay(2000) // Simulating Stripe transaction handling
            onPaymentSuccess()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = { payProcessing = true },
                enabled = cardNumber.length >= 12 && cvcText.length >= 3 && !payProcessing,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("stripe_pay_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF635BFF)), // Stripe Brand Purple
                shape = RoundedCornerShape(8.dp)
            ) {
                if (payProcessing) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp))
                } else {
                    Text("Pay $price now", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        },
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Stripe Secure Payment", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = textPrimary)
                // Simulated Stripe Logo representation
                Text("stripe", color = Color(0xFF635BFF), fontWeight = FontWeight.Black, fontSize = 18.sp)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Upgrading to: $tierName (${if (isYearly) "Yearly" else "Monthly"})",
                    fontSize = 13.sp,
                    color = if (isDark) IeltsDarkPrimary else IeltsPrimary,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = cardNumber,
                    onValueChange = { cardNumber = it },
                    label = { Text("Card Number") },
                    placeholder = { Text("4242 4242 4242 4242") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = expiryDate,
                        onValueChange = { expiryDate = it },
                        label = { Text("MM/YY") },
                        placeholder = { Text("12/28") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    )

                    OutlinedTextField(
                        value = cvcText,
                        onValueChange = { cvcText = it },
                        label = { Text("CVC") },
                        placeholder = { Text("123") },
                        modifier = Modifier.weight(1.0f),
                        shape = RoundedCornerShape(8.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Security, contentDescription = "Secure", tint = IeltsSuccess, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cards are processed securely by Stripe on live cloud servers.", fontSize = 11.sp, color = textSecondary)
                }
            }
        },
        containerColor = surfaceColor,
        shape = RoundedCornerShape(16.dp)
    )
}
