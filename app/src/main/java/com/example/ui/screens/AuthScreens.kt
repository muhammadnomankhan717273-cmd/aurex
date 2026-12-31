package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.AurexCard
import com.example.ui.components.AurexOutlinedButton
import com.example.ui.components.AurexQrCodeBox
import com.example.ui.components.AurexTextField
import com.example.ui.components.AurexTopBar
import com.example.ui.components.GoldGradientButton
import com.example.ui.theme.AurexGold
import com.example.ui.theme.AurexThemeTokens
import com.example.ui.theme.MonoPriceMedium
import com.example.ui.theme.MonoPriceSmall
import com.example.ui.theme.ObsidianBlack
import com.example.viewmodel.AurexViewModel
import kotlinx.coroutines.delay

enum class AuthStep {
    SPLASH,
    ONBOARDING,
    WELCOME,
    LOGIN,
    SIGN_UP,
    EMAIL_VERIFICATION,
    PHONE_VERIFICATION,
    OTP_VERIFICATION,
    FORGOT_PASSWORD,
    RESET_PASSWORD,
    CREATE_PIN,
    BIOMETRIC_AUTH,
    TWO_FACTOR_AUTH
}

@Composable
fun AuthFlowContainer(
    initialStep: AuthStep = AuthStep.SPLASH,
    viewModel: AurexViewModel,
    onAuthComplete: () -> Unit,
    onCancelToApp: (() -> Unit)? = null
) {
    var step by remember(initialStep) { mutableStateOf(initialStep) }
    var pendingEmail by remember { mutableStateOf("alex.mercer@aurextrade.io") }
    var pendingName by remember { mutableStateOf("Alex Mercer") }
    var pendingPhone by remember { mutableStateOf("+1 415 890 4421") }
    var otpTargetNext by remember { mutableStateOf(AuthStep.CREATE_PIN) }

    BackHandler(enabled = step != AuthStep.SPLASH && step != AuthStep.ONBOARDING) {
        step = when (step) {
            AuthStep.WELCOME -> if (onCancelToApp != null) { onCancelToApp(); return@BackHandler } else AuthStep.ONBOARDING
            AuthStep.LOGIN, AuthStep.SIGN_UP -> AuthStep.WELCOME
            AuthStep.FORGOT_PASSWORD -> AuthStep.LOGIN
            AuthStep.RESET_PASSWORD -> AuthStep.FORGOT_PASSWORD
            AuthStep.EMAIL_VERIFICATION -> AuthStep.SIGN_UP
            AuthStep.PHONE_VERIFICATION -> AuthStep.EMAIL_VERIFICATION
            AuthStep.OTP_VERIFICATION -> AuthStep.PHONE_VERIFICATION
            AuthStep.CREATE_PIN -> AuthStep.WELCOME
            AuthStep.BIOMETRIC_AUTH -> AuthStep.CREATE_PIN
            AuthStep.TWO_FACTOR_AUTH -> AuthStep.BIOMETRIC_AUTH
            else -> AuthStep.WELCOME
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        AnimatedContent(targetState = step, label = "authStep") { current ->
            when (current) {
                AuthStep.SPLASH -> SplashScreenView(
                    onFinished = { step = AuthStep.ONBOARDING }
                )

                AuthStep.ONBOARDING -> OnboardingScreenView(
                    onEnterDemo = {
                        viewModel.setDemoMode(true)
                        viewModel.completeAuth()
                        onAuthComplete()
                    },
                    onGetStarted = { step = AuthStep.WELCOME }
                )

                AuthStep.WELCOME -> WelcomeScreenView(
                    onLogin = { step = AuthStep.LOGIN },
                    onSignUp = { step = AuthStep.SIGN_UP },
                    onDemoBypass = {
                        viewModel.setDemoMode(true)
                        viewModel.completeAuth()
                        onAuthComplete()
                    },
                    onOpenSecuritySetup = { step = AuthStep.CREATE_PIN }
                )

                AuthStep.LOGIN -> LoginScreenView(
                    initialEmail = pendingEmail,
                    onBack = { step = AuthStep.WELCOME },
                    onForgotPassword = { step = AuthStep.FORGOT_PASSWORD },
                    onSignUp = { step = AuthStep.SIGN_UP },
                    onBiometric = { step = AuthStep.BIOMETRIC_AUTH },
                    onSubmitLogin = { email ->
                        pendingEmail = email
                        otpTargetNext = AuthStep.BIOMETRIC_AUTH
                        step = AuthStep.OTP_VERIFICATION
                    }
                )

                AuthStep.SIGN_UP -> SignUpScreenView(
                    onBack = { step = AuthStep.WELCOME },
                    onLogin = { step = AuthStep.LOGIN },
                    onSubmitSignUp = { name, email, phone ->
                        pendingName = name
                        pendingEmail = email
                        pendingPhone = phone
                        step = AuthStep.EMAIL_VERIFICATION
                    }
                )

                AuthStep.EMAIL_VERIFICATION -> EmailVerificationView(
                    email = pendingEmail,
                    onBack = { step = AuthStep.SIGN_UP },
                    onVerified = { step = AuthStep.PHONE_VERIFICATION }
                )

                AuthStep.PHONE_VERIFICATION -> PhoneVerificationView(
                    initialPhone = pendingPhone,
                    onBack = { step = AuthStep.EMAIL_VERIFICATION },
                    onSendCode = { phone ->
                        pendingPhone = phone
                        otpTargetNext = AuthStep.CREATE_PIN
                        step = AuthStep.OTP_VERIFICATION
                    }
                )

                AuthStep.OTP_VERIFICATION -> OtpVerificationView(
                    destination = pendingPhone,
                    onBack = { step = AuthStep.WELCOME },
                    onVerified = { step = otpTargetNext }
                )

                AuthStep.FORGOT_PASSWORD -> ForgotPasswordView(
                    initialEmail = pendingEmail,
                    onBack = { step = AuthStep.LOGIN },
                    onContinue = { email ->
                        pendingEmail = email
                        step = AuthStep.RESET_PASSWORD
                    }
                )

                AuthStep.RESET_PASSWORD -> ResetPasswordView(
                    onBack = { step = AuthStep.FORGOT_PASSWORD },
                    onPasswordReset = { step = AuthStep.LOGIN }
                )

                AuthStep.CREATE_PIN -> CreatePinView(
                    onBack = { step = AuthStep.WELCOME },
                    onPinCreated = { pin ->
                        viewModel.setPinCode(pin)
                        step = AuthStep.BIOMETRIC_AUTH
                    }
                )

                AuthStep.BIOMETRIC_AUTH -> BiometricAuthView(
                    onBack = { step = AuthStep.WELCOME },
                    onEnableAndContinue = {
                        viewModel.setBiometric(true)
                        step = AuthStep.TWO_FACTOR_AUTH
                    },
                    onSkip = { step = AuthStep.TWO_FACTOR_AUTH }
                )

                AuthStep.TWO_FACTOR_AUTH -> TwoFactorAuthView(
                    onBack = { step = AuthStep.BIOMETRIC_AUTH },
                    onComplete = { enabled ->
                        viewModel.setTwoFactor(enabled)
                        viewModel.completeAuth(name = pendingName, email = pendingEmail)
                        onAuthComplete()
                    }
                )
            }
        }
    }
}

@Composable
private fun SplashScreenView(onFinished: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.78f,
        animationSpec = tween(750),
        label = "splashScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(750),
        label = "splashAlpha"
    )

    LaunchedEffect(Unit) {
        visible = true
        delay(1500L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF15120A), ObsidianBlack, ObsidianBlack)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(scale)
                .alpha(alpha)
        ) {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.aurex_icon_fg_1798642066816)
            } else null
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .border(1.5.dp, AurexGold.copy(alpha = 0.55f), RoundedCornerShape(26.dp))
            ) {
                AsyncImage(
                    model = R.drawable.aurex_icon_fg_1798642066816,
                    contentDescription = "Aurex Trade Logo",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(Modifier.height(22.dp))
            Text(
                text = "AUREX TRADE",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                letterSpacing = 3.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "INSTITUTIONAL MULTI-ASSET EXCHANGE",
                style = MaterialTheme.typography.labelSmall,
                color = AurexGold,
                letterSpacing = 1.6.sp
            )
        }
    }
}

@Composable
private fun OnboardingScreenView(
    onEnterDemo: () -> Unit,
    onGetStarted: () -> Unit
) {
    val ext = AurexThemeTokens.colors
    val slides = listOf(
        Triple(
            "One Terminal. Five Asset Classes.",
            "Trade Spot Crypto, 125x Perpetual Futures, Global Equities, Forex, and Binary Options from a unified obsidian workspace.",
            "CRYPTO · FUTURES · STOCKS · FOREX · BINARY"
        ),
        Triple(
            "TradingView-Class Mobile Charting",
            "Analyze markets with live Candlesticks, Bollinger Bands, RSI, MACD, Market Depth, and touch drawing tools.",
            "INSTITUTIONAL ANALYTICS"
        ),
        Triple(
            "Escrow P2P & Yield Vaults",
            "Move liquidity across Spot, Funding, Futures, and Earn wallets with verified P2P merchants and zero internal transfer fees.",
            "MULTI-ASSET CUSTODY"
        )
    )
    val pagerState = rememberPagerState(pageCount = { slides.size })
    val previewVault = if (LocalInspectionMode.current) painterResource(R.drawable.img_onboarding_vault_1798642067255) else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "AUREX",
                style = MaterialTheme.typography.titleMedium,
                color = ext.gold,
                letterSpacing = 2.sp,
                fontWeight = FontWeight.Bold
            )
            TextButton(
                onClick = onEnterDemo,
                modifier = Modifier.testTag("onboarding_skip_demo")
            ) {
                Text("Instant Demo", color = ext.gold, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(22.dp))
                .border(1.dp, ext.gold.copy(alpha = 0.25f), RoundedCornerShape(22.dp))
        ) {
            AsyncImage(
                model = R.drawable.img_onboarding_vault_1798642067255,
                contentDescription = "Aurex multi-asset vault artwork",
                placeholder = previewVault,
                error = previewVault,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(Modifier.height(22.dp))

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { page ->
            val (title, body, kicker) = slides[page]
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = kicker,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.gold,
                    letterSpacing = 1.4.sp
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Pager dots
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(slides.size) { i ->
                val active = pagerState.currentPage == i
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(if (active) 24.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (active) ext.gold else ext.cardBorder)
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        GoldGradientButton(
            text = "Enter Demo Dashboard",
            onClick = onEnterDemo,
            modifier = Modifier.fillMaxWidth(),
            testTag = "enter_demo_dashboard_button"
        )
        Spacer(Modifier.height(10.dp))
        AurexOutlinedButton(
            text = "Sign In / Create Account",
            onClick = onGetStarted,
            modifier = Modifier.fillMaxWidth(),
            testTag = "onboarding_get_started_button"
        )
    }
}

@Composable
private fun WelcomeScreenView(
    onLogin: () -> Unit,
    onSignUp: () -> Unit,
    onDemoBypass: () -> Unit,
    onOpenSecuritySetup: () -> Unit
) {
    val ext = AurexThemeTokens.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(22.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Spacer(Modifier.height(18.dp))
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ext.goldContainer)
                    .border(1.dp, ext.gold.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = ext.gold, modifier = Modifier.size(30.dp))
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = "Welcome to Aurex Trade",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Access deep multi-asset liquidity with institutional-grade custody, 2FA protection, and instant simulated paper trading.",
                style = MaterialTheme.typography.bodyLarge,
                color = ext.textSecondary
            )
            Spacer(Modifier.height(24.dp))
            AurexCard(useGoldGradient = true) {
                Text("SECURITY & ENVIRONMENT", style = MaterialTheme.typography.labelSmall, color = ext.gold)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Full authentication suite available: Email & Phone verification, 6-digit OTP, PIN Lock, Biometrics, and TOTP 2FA.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.textSecondary
                )
                Spacer(Modifier.height(10.dp))
                TextButton(onClick = onOpenSecuritySetup, contentPadding = PaddingValues(0.dp)) {
                    Text("Configure PIN, Biometrics & 2FA →", color = ext.gold)
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            GoldGradientButton(
                text = "Create Free Account",
                onClick = onSignUp,
                modifier = Modifier.fillMaxWidth(),
                testTag = "welcome_signup_button"
            )
            AurexOutlinedButton(
                text = "Log In to Existing Account",
                onClick = onLogin,
                modifier = Modifier.fillMaxWidth(),
                testTag = "welcome_login_button"
            )
            TextButton(
                onClick = onDemoBypass,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("welcome_demo_button")
            ) {
                Text("Continue in Paper Trading Demo Mode", color = ext.textSecondary)
            }
        }
    }
}

@Composable
private fun LoginScreenView(
    initialEmail: String,
    onBack: () -> Unit,
    onForgotPassword: () -> Unit,
    onSignUp: () -> Unit,
    onBiometric: () -> Unit,
    onSubmitLogin: (String) -> Unit
) {
    val ext = AurexThemeTokens.colors
    var email by remember { mutableStateOf(initialEmail) }
    var password by remember { mutableStateOf("Aurex#2026") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        AurexTopBar(title = "Log In", subtitle = "Access your Aurex desk", onBack = onBack)
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            AurexTextField(
                value = email,
                onValueChange = { email = it },
                label = "Email or Phone",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                testTag = "login_email_input"
            )
            AurexTextField(
                value = password,
                onValueChange = { password = it },
                label = "Password",
                visualTransformation = PasswordVisualTransformation(),
                testTag = "login_password_input"
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onForgotPassword) {
                    Text("Forgot Password?", color = ext.gold)
                }
            }
            GoldGradientButton(
                text = "Continue with OTP Verification",
                onClick = { onSubmitLogin(email) },
                enabled = email.isNotBlank() && password.length >= 6,
                modifier = Modifier.fillMaxWidth(),
                testTag = "login_submit_button"
            )
            AurexOutlinedButton(
                text = "Sign In with Biometrics",
                onClick = onBiometric,
                modifier = Modifier.fillMaxWidth(),
                testTag = "login_biometric_button"
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("New to Aurex?", style = MaterialTheme.typography.bodyMedium, color = ext.textSecondary)
                TextButton(onClick = onSignUp) {
                    Text("Sign Up", color = ext.gold, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SignUpScreenView(
    onBack: () -> Unit,
    onLogin: () -> Unit,
    onSubmitSignUp: (String, String, String) -> Unit
) {
    val ext = AurexThemeTokens.colors
    var fullName by remember { mutableStateOf("Alex Mercer") }
    var email by remember { mutableStateOf("alex.mercer@aurextrade.io") }
    var phone by remember { mutableStateOf("+1 415 890 4421") }
    var password by remember { mutableStateOf("Aurex#2026") }
    var referral by remember { mutableStateOf("") }
    var acceptedTerms by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        AurexTopBar(title = "Create Account", subtitle = "Institutional onboarding", onBack = onBack)
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AurexTextField(value = fullName, onValueChange = { fullName = it }, label = "Full Name", testTag = "signup_name_input")
            AurexTextField(value = email, onValueChange = { email = it }, label = "Email Address", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
            AurexTextField(value = phone, onValueChange = { phone = it }, label = "Phone Number", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
            AurexTextField(value = password, onValueChange = { password = it }, label = "Create Password", visualTransformation = PasswordVisualTransformation())
            AurexTextField(value = referral, onValueChange = { referral = it }, label = "Referral Code (Optional)")

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = acceptedTerms,
                    onCheckedChange = { acceptedTerms = it },
                    colors = CheckboxDefaults.colors(checkedColor = ext.gold, checkmarkColor = ObsidianBlack)
                )
                Text(
                    "I agree to Aurex Terms of Service, Privacy Policy & Risk Disclosure.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.textSecondary
                )
            }

            GoldGradientButton(
                text = "Create Account",
                onClick = { onSubmitSignUp(fullName, email, phone) },
                enabled = fullName.isNotBlank() && email.contains("@") && acceptedTerms,
                modifier = Modifier.fillMaxWidth(),
                testTag = "signup_submit_button"
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Text("Already registered?", style = MaterialTheme.typography.bodyMedium, color = ext.textSecondary)
                TextButton(onClick = onLogin) { Text("Log In", color = ext.gold) }
            }
        }
    }
}

@Composable
private fun EmailVerificationView(
    email: String,
    onBack: () -> Unit,
    onVerified: () -> Unit
) {
    val ext = AurexThemeTokens.colors
    var secondsLeft by remember { mutableIntStateOf(45) }
    LaunchedEffect(secondsLeft) {
        if (secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
        }
    }
    Column(modifier = Modifier.fillMaxSize()) {
        AurexTopBar(title = "Email Verification", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(ext.goldContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Email, contentDescription = null, tint = ext.gold, modifier = Modifier.size(34.dp))
            }
            Spacer(Modifier.height(18.dp))
            Text("Verify Your Email", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                "We dispatched a secure verification link to $email.",
                style = MaterialTheme.typography.bodyMedium,
                color = ext.textSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(28.dp))
            GoldGradientButton(
                text = "Confirm Email Verified",
                onClick = onVerified,
                modifier = Modifier.fillMaxWidth(),
                testTag = "email_verify_confirm"
            )
            Spacer(Modifier.height(12.dp))
            TextButton(onClick = { secondsLeft = 45 }, enabled = secondsLeft == 0) {
                Text(
                    if (secondsLeft > 0) "Resend email in ${secondsLeft}s" else "Resend Verification Email",
                    color = if (secondsLeft > 0) ext.textMuted else ext.gold
                )
            }
        }
    }
}

@Composable
private fun PhoneVerificationView(
    initialPhone: String,
    onBack: () -> Unit,
    onSendCode: (String) -> Unit
) {
    val ext = AurexThemeTokens.colors
    var phone by remember { mutableStateOf(initialPhone) }
    Column(modifier = Modifier.fillMaxSize()) {
        AurexTopBar(title = "Phone Verification", onBack = onBack)
        Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(ext.goldContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = ext.gold, modifier = Modifier.size(30.dp))
            }
            Text("Secure SMS Protection", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Link your mobile number for withdrawal confirmations and real-time login alerts.",
                style = MaterialTheme.typography.bodyMedium,
                color = ext.textSecondary
            )
            AurexTextField(
                value = phone,
                onValueChange = { phone = it },
                label = "Mobile Number",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                testTag = "phone_verify_input"
            )
            GoldGradientButton(
                text = "Send 6-Digit OTP",
                onClick = { onSendCode(phone) },
                enabled = phone.length >= 7,
                modifier = Modifier.fillMaxWidth(),
                testTag = "phone_send_otp"
            )
        }
    }
}

@Composable
private fun OtpVerificationView(
    destination: String,
    onBack: () -> Unit,
    onVerified: () -> Unit
) {
    val ext = AurexThemeTokens.colors
    var code by remember { mutableStateOf("849201") }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        AurexTopBar(title = "OTP Verification", onBack = onBack)
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Enter 6-Digit Code", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Sent to $destination (Demo code pre-filled for convenience).",
                style = MaterialTheme.typography.bodySmall,
                color = ext.textSecondary,
                textAlign = TextAlign.Center
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(6) { idx ->
                    val char = code.getOrNull(idx)?.toString() ?: ""
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ext.elevatedSurface)
                            .border(
                                1.5.dp,
                                if (char.isNotEmpty()) ext.gold else ext.cardBorder,
                                RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(char, style = MonoPriceMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
            AurexTextField(
                value = code,
                onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) code = it },
                label = "6-Digit Verification Code",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                testTag = "otp_input"
            )
            GoldGradientButton(
                text = "Verify & Continue",
                onClick = onVerified,
                enabled = code.length == 6,
                modifier = Modifier.fillMaxWidth(),
                testTag = "otp_verify_button"
            )
        }
    }
}

@Composable
private fun ForgotPasswordView(
    initialEmail: String,
    onBack: () -> Unit,
    onContinue: (String) -> Unit
) {
    val ext = AurexThemeTokens.colors
    var email by remember { mutableStateOf(initialEmail) }
    Column(modifier = Modifier.fillMaxSize()) {
        AurexTopBar(title = "Forgot Password", onBack = onBack)
        Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Icon(Icons.Default.Lock, contentDescription = null, tint = ext.gold, modifier = Modifier.size(36.dp))
            Text("Account Recovery", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Enter your registered email address to reset your trading password. Withdrawals are locked for 24h after a reset.",
                style = MaterialTheme.typography.bodyMedium,
                color = ext.textSecondary
            )
            AurexTextField(value = email, onValueChange = { email = it }, label = "Registered Email")
            GoldGradientButton(
                text = "Send Recovery Code",
                onClick = { onContinue(email) },
                enabled = email.contains("@"),
                modifier = Modifier.fillMaxWidth(),
                testTag = "forgot_password_submit"
            )
        }
    }
}

@Composable
private fun ResetPasswordView(
    onBack: () -> Unit,
    onPasswordReset: () -> Unit
) {
    var newPwd by remember { mutableStateOf("") }
    var confirmPwd by remember { mutableStateOf("") }
    val valid = newPwd.length >= 8 && newPwd == confirmPwd
    Column(modifier = Modifier.fillMaxSize()) {
        AurexTopBar(title = "Reset Password", onBack = onBack)
        Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Set New Password", style = MaterialTheme.typography.headlineMedium)
            AurexTextField(
                value = newPwd,
                onValueChange = { newPwd = it },
                label = "New Password (min 8 chars)",
                visualTransformation = PasswordVisualTransformation()
            )
            AurexTextField(
                value = confirmPwd,
                onValueChange = { confirmPwd = it },
                label = "Confirm New Password",
                visualTransformation = PasswordVisualTransformation()
            )
            GoldGradientButton(
                text = "Update Password",
                onClick = onPasswordReset,
                enabled = valid,
                modifier = Modifier.fillMaxWidth(),
                testTag = "reset_password_submit"
            )
        }
    }
}

@Composable
private fun CreatePinView(
    onBack: () -> Unit,
    onPinCreated: (String) -> Unit
) {
    val ext = AurexThemeTokens.colors
    var pin by remember { mutableStateOf("") }
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AurexTopBar(title = "Create Security PIN", subtitle = "4-digit quick unlock", onBack = onBack)
        Spacer(Modifier.height(24.dp))
        Text("Set Your 4-Digit Trading PIN", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            repeat(4) { i ->
                val filled = i < pin.length
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(if (filled) ext.gold else Color.Transparent)
                        .border(2.dp, if (filled) ext.gold else ext.cardBorder, CircleShape)
                )
            }
        }
        Spacer(Modifier.weight(1f))
        val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("", "0", "DEL"))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 36.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    row.forEach { key ->
                        if (key.isEmpty()) {
                            Spacer(Modifier.size(68.dp))
                        } else {
                            Surface(
                                onClick = {
                                    if (key == "DEL") {
                                        if (pin.isNotEmpty()) pin = pin.dropLast(1)
                                    } else if (pin.length < 4) {
                                        pin += key
                                        if (pin.length == 4) onPinCreated(pin)
                                    }
                                },
                                shape = CircleShape,
                                color = ext.elevatedSurface,
                                border = BorderStroke(1.dp, ext.cardBorder),
                                modifier = Modifier.size(68.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (key == "DEL") {
                                        Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Delete")
                                    } else {
                                        Text(key, style = MaterialTheme.typography.headlineMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun BiometricAuthView(
    onBack: () -> Unit,
    onEnableAndContinue: () -> Unit,
    onSkip: () -> Unit
) {
    val ext = AurexThemeTokens.colors
    Column(modifier = Modifier.fillMaxSize()) {
        AurexTopBar(title = "Biometric Login", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(ext.goldContainer)
                    .border(2.dp, ext.gold.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Fingerprint, contentDescription = "Biometric sensor", tint = ext.gold, modifier = Modifier.size(52.dp))
            }
            Spacer(Modifier.height(22.dp))
            Text("Enable Biometric Unlock", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                "Authorize trades, withdrawals, and instant logins using your device fingerprint or Face ID.",
                style = MaterialTheme.typography.bodyMedium,
                color = ext.textSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(28.dp))
            GoldGradientButton(
                text = "Authenticate & Enable",
                onClick = onEnableAndContinue,
                modifier = Modifier.fillMaxWidth(),
                testTag = "biometric_enable_button"
            )
            Spacer(Modifier.height(10.dp))
            TextButton(onClick = onSkip) {
                Text("Skip for Now", color = ext.textSecondary)
            }
        }
    }
}

@Composable
private fun TwoFactorAuthView(
    onBack: () -> Unit,
    onComplete: (Boolean) -> Unit
) {
    val ext = AurexThemeTokens.colors
    val clipboard = LocalClipboardManager.current
    val secretKey = "AX88-K92M-P4QT-71VD"
    var totpCode by remember { mutableStateOf("492817") }
    var copied by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        AurexTopBar(title = "Two-Factor Auth (2FA)", onBack = onBack)
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(Icons.Default.Security, contentDescription = null, tint = ext.gold, modifier = Modifier.size(34.dp))
            Text("Link Authenticator App", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Scan this QR code or copy the setup key into Google Authenticator or Authy.",
                style = MaterialTheme.typography.bodySmall,
                color = ext.textSecondary,
                textAlign = TextAlign.Center
            )
            AurexQrCodeBox(payload = "otpauth://totp/AurexTrade?secret=$secretKey", size = 168.dp)
            AurexCard(
                onClick = {
                    clipboard.setText(AnnotatedString(secretKey))
                    copied = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Setup Key", style = MaterialTheme.typography.labelSmall, color = ext.textSecondary)
                        Text(secretKey, style = MonoPriceSmall, color = ext.gold)
                    }
                    Icon(
                        imageVector = if (copied) Icons.Default.CheckCircle else Icons.Default.ContentCopy,
                        contentDescription = "Copy 2FA secret key",
                        tint = if (copied) ext.positive else ext.gold
                    )
                }
            }
            AurexTextField(
                value = totpCode,
                onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) totpCode = it },
                label = "6-Digit Authenticator Code",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                testTag = "two_fa_code_input"
            )
            GoldGradientButton(
                text = "Activate 2FA & Enter Aurex",
                onClick = { onComplete(true) },
                enabled = totpCode.length == 6,
                modifier = Modifier.fillMaxWidth(),
                testTag = "two_fa_complete_button"
            )
            TextButton(onClick = { onComplete(false) }) {
                Text("Continue Without 2FA", color = ext.textSecondary)
            }
        }
    }
}
