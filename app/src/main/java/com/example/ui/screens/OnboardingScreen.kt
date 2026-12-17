package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ai.maskApiKey
import com.example.automation.TouchAiAccessibilityService
import com.example.data.prefs.AssistantSettings
import com.example.data.prefs.ProviderSelectionMode
import com.example.device.DeviceControlManager
import com.example.i18n.AppLanguage
import com.example.i18n.LocalizedStrings
import com.example.ui.OnboardingKeyValidationState
import com.example.ui.components.CosmicBackground
import com.example.ui.components.OrbState
import com.example.ui.components.TouchAiOrb
import com.example.ui.theme.BorderCyanSubtle
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleSoft
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceCardBottom
import com.example.ui.theme.SurfaceCardTop
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceGlass
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import com.example.ui.theme.WarningAmber
import com.example.voice.VoiceEngineState
import com.google.firebase.auth.FirebaseUser

@Composable
fun OnboardingWizardScreen(
    strings: LocalizedStrings,
    settings: AssistantSettings,
    currentUser: FirebaseUser?,
    isAuthBusy: Boolean,
    authStatusMessage: String?,
    voiceState: VoiceEngineState,
    keyValidationState: OnboardingKeyValidationState,
    deviceManager: DeviceControlManager,
    onSelectAppLanguage: (AppLanguage) -> Unit,
    onSelectEntryMode: (String) -> Unit = {},
    onSignInClick: () -> Unit,
    onValidateApiKey: (String, String) -> Unit,
    onSaveCustomProvider: (ProviderSelectionMode, String, String, String, String) -> Unit,
    onSaveGeminiByokKey: (String) -> Unit = {},
    onRemoveGeminiByokKey: () -> Unit = {},
    onSelectVoice: (String, Float, Float) -> Unit,
    onPreviewVoice: (String, Float, Float) -> Unit,
    onSaveWakeWord: (Boolean, String, Int) -> Unit,
    onCompleteOnboarding: () -> Unit
) {
    var stepIndex by rememberSaveable { mutableIntStateOf(0) }
    val totalSteps = 6

    BackHandler(enabled = stepIndex > 0) {
        stepIndex = (stepIndex - 1).coerceAtLeast(0)
    }

    val stepTitle = when (stepIndex) {
        0 -> "প্রাথমিক সেটআপ (Permission Gate)"
        1 -> strings.languageSettingsTitle
        2 -> strings.onboardingAiSetupTitle
        3 -> strings.onboardingVoiceTitle
        4 -> strings.onboardingWakeTitle
        else -> strings.onboardingReadyTitle
    }

    CosmicBackground(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Back, Progress, and Skip (Skip strictly hidden on Permission Gate step 0)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (stepIndex > 0) {
                    IconButton(
                        onClick = { stepIndex-- },
                        modifier = Modifier.testTag("onboarding_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.onboardingBack,
                            tint = TextWhite
                        )
                    }
                } else {
                    Spacer(Modifier.size(48.dp))
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "${stepIndex + 1} / $totalSteps • $stepTitle",
                        style = MaterialTheme.typography.labelLarge,
                        color = CyanGlow,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (stepIndex + 1f) / totalSteps.toFloat() },
                        color = NeonPurple,
                        trackColor = SurfaceDark,
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }

                if (stepIndex >= 1) {
                    TextButton(
                        onClick = {
                            if (stepIndex < totalSteps - 1) {
                                stepIndex++
                            } else {
                                onCompleteOnboarding()
                            }
                        },
                        modifier = Modifier.testTag("onboarding_skip_button")
                    ) {
                        Text(strings.onboardingSkip, color = TextMuted)
                    }
                } else {
                    Spacer(Modifier.size(48.dp))
                }
            }

            // Main scrollable body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (stepIndex) {
                    0 -> OnboardingPermissionScreen(
                        strings = strings,
                        settings = settings,
                        currentUser = currentUser,
                        isAuthBusy = isAuthBusy,
                        authStatusMessage = authStatusMessage,
                        deviceManager = deviceManager,
                        onSelectEntryMode = onSelectEntryMode,
                        onSignInClick = onSignInClick,
                        onComplete = { stepIndex = 1 }
                    )
                    1 -> StepTwoSetupScreen(
                        strings = strings,
                        settings = settings,
                        onSelectAppLanguage = onSelectAppLanguage,
                        onNext = { stepIndex = 2 }
                    )
                    2 -> AiProviderStep(
                        strings = strings,
                        settings = settings,
                        deviceManager = deviceManager,
                        keyValidationState = keyValidationState,
                        onValidateApiKey = onValidateApiKey,
                        onSaveCustomProvider = onSaveCustomProvider,
                        onSaveGeminiByokKey = onSaveGeminiByokKey,
                        onRemoveGeminiByokKey = onRemoveGeminiByokKey,
                        onContinue = { stepIndex = 3 }
                    )
                    3 -> VoiceSelectionStep(
                        strings = strings,
                        settings = settings,
                        voiceState = voiceState,
                        onSelectVoice = onSelectVoice,
                        onPreviewVoice = onPreviewVoice,
                        onContinue = { stepIndex = 4 }
                    )
                    4 -> WakeWordStep(
                        strings = strings,
                        settings = settings,
                        onSaveWakeWord = onSaveWakeWord,
                        onContinue = { stepIndex = 5 }
                    )
                    else -> ReadyStep(
                        strings = strings,
                        settings = settings,
                        currentUser = currentUser,
                        onFinish = onCompleteOnboarding
                    )
                }
            }
        }
    }
}

@Composable
fun OnboardingPermissionScreen(
    strings: LocalizedStrings,
    settings: AssistantSettings,
    currentUser: FirebaseUser?,
    isAuthBusy: Boolean,
    authStatusMessage: String?,
    deviceManager: DeviceControlManager,
    onSelectEntryMode: (String) -> Unit,
    onSignInClick: () -> Unit,
    onComplete: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var selectedMode by rememberSaveable(settings.entryMode) {
        mutableStateOf(settings.entryMode.ifBlank { "SCRIPT" })
    }
    var overlayGranted by remember { mutableStateOf(deviceManager.hasOverlayPermission()) }
    var accessGranted by remember { mutableStateOf(TouchAiAccessibilityService.isServiceEnabled(context)) }
    var micGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    var notifGranted by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            } else true
        )
    }
    // Google Play Policy compliant: Photo Picker needs zero broad storage permission
    val storageGranted = true
    var showNotGrantedError by remember { mutableStateOf(false) }

    val refreshPermissions: () -> Boolean = remember(context, deviceManager) {
        {
            val overlay = deviceManager.hasOverlayPermission()
            val access = TouchAiAccessibilityService.isServiceEnabled(context)
            val mic = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            val notif = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else true
            overlayGranted = overlay
            accessGranted = access
            micGranted = mic
            notifGranted = notif
            val granted = overlay && access && mic && notif && storageGranted
            if (granted) {
                showNotGrantedError = false
            }
            granted
        }
    }

    DisposableEffect(lifecycleOwner, refreshPermissions) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { refreshPermissions() }
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { refreshPermissions() }

    val missingRequired = remember(micGranted, notifGranted, overlayGranted, accessGranted) {
        buildList {
            if (!overlayGranted) add("Overlay Permission")
            if (!accessGranted) add("Accessibility Service")
            if (!micGranted) add("Microphone")
            if (!notifGranted) add("Notifications")
        }
    }
    val allGranted = overlayGranted && accessGranted && micGranted && notifGranted && storageGranted
    val grantedCount = 4 - missingRequired.size

    LaunchedEffect(allGranted) {
        if (allGranted) {
            showNotGrantedError = false
        }
    }

    Box(contentAlignment = Alignment.Center) {
        TouchAiOrb(
            state = OrbState.IDLE,
            size = 112.dp,
            modifier = Modifier.testTag("onboarding_orb")
        )
    }

    Text(
        text = "প্রাথমিক সেটআপ (Permission Gate)",
        style = MaterialTheme.typography.titleLarge,
        color = TextWhite,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        modifier = Modifier.testTag("onboarding_gate_heading")
    )

    // 1. Script Option (স্ক্রিপ্ট অপশন)
    EntryOptionCard(
        optionBadge = "Option 1",
        title = "1. Script Option (স্ক্রিপ্ট অপশন)",
        subtitle = "Automation workflows, voice scripts & scheduled routines",
        icon = Icons.Default.Bolt,
        accentColor = NeonPurple,
        selected = selectedMode == "SCRIPT",
        testTag = "onboarding_option_script",
        onClick = {
            selectedMode = "SCRIPT"
            onSelectEntryMode("SCRIPT")
        }
    )

    // Login section right above 2. Test Option
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "Login",
            style = MaterialTheme.typography.labelLarge,
            color = CyanGlow,
            modifier = Modifier
                .padding(horizontal = 4.dp)
                .testTag("onboarding_login_label")
        )
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SurfaceGlass,
            border = BorderStroke(
                1.dp,
                Brush.horizontalGradient(listOf(BorderSubtle, BorderCyanSubtle))
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = null,
                        tint = if (currentUser != null) SuccessGreen else CyanGlow,
                        modifier = Modifier.size(28.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (currentUser != null) "Signed In" else "Google Account",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextWhite
                        )
                        Text(
                            text = currentUser?.email ?: "Optional cloud sync for Memory & Saved Books",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (currentUser != null) SuccessGreen else TextMuted
                        )
                    }
                }
                if (!statusMessageOrNull(authStatusMessage).isNullOrBlank()) {
                    Text(
                        text = authStatusMessage!!,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanGlow
                    )
                }
                if (currentUser == null) {
                    OutlinedButton(
                        onClick = onSignInClick,
                        enabled = !isAuthBusy,
                        border = BorderStroke(1.dp, CyanGlow.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("onboarding_google_signin_button")
                    ) {
                        if (isAuthBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Text(strings.signInWithGoogle, color = TextWhite, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }

    // 2. Test Option located directly below Login (লগইনের নিচের Test option)
    EntryOptionCard(
        optionBadge = "Option 2",
        title = "2. Test Option",
        subtitle = "System diagnostics, voice & AI connectivity check",
        icon = Icons.Default.Science,
        accentColor = CyanGlow,
        selected = selectedMode == "TEST",
        testTag = "onboarding_option_test",
        onClick = {
            selectedMode = "TEST"
            onSelectEntryMode("TEST")
        }
    )

    Spacer(Modifier.height(4.dp))

    // Gate status banner
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (allGranted) SuccessGreen.copy(alpha = 0.12f) else SurfaceGlass,
        border = BorderStroke(
            1.dp,
            if (allGranted) SuccessGreen.copy(alpha = 0.65f) else WarningAmber.copy(alpha = 0.55f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("permission_gate_status_banner")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (allGranted) Icons.Default.CheckCircle else Icons.Default.Lock,
                contentDescription = null,
                tint = if (allGranted) SuccessGreen else WarningAmber,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (allGranted) {
                        "All Required Permissions Granted ($grantedCount/4)"
                    } else {
                        "Permission Gate Locked ($grantedCount/4 Allowed)"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = if (allGranted) SuccessGreen else WarningAmber,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (allGranted) {
                        "Continue is unlocked."
                    } else {
                        "Allow every required permission below to unlock Continue."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }
    }

    // Required Permissions List
    PermissionRow(
        icon = Icons.Default.Layers,
        title = "Overlay Permission",
        subtitle = "Enables the floating Touch AI quick assistant bubble.",
        isGranted = overlayGranted,
        testTag = "onboarding_perm_overlay",
        onAction = {
            deviceManager.openOverlayPermissionSettings()
            refreshPermissions()
        }
    )
    PermissionRow(
        icon = Icons.Default.AccessibilityNew,
        title = "Accessibility Service",
        subtitle = "Enables user-approved navigation with instant touch-to-cancel.",
        isGranted = accessGranted,
        testTag = "onboarding_perm_accessibility",
        onAction = {
            deviceManager.openAccessibilitySettings()
            refreshPermissions()
        }
    )
    PermissionRow(
        icon = Icons.Default.Mic,
        title = "Microphone",
        subtitle = "Used when you tap Mic or enable voice features.",
        isGranted = micGranted,
        testTag = "onboarding_perm_mic",
        onAction = {
            if (!micGranted) micLauncher.launch(Manifest.permission.RECORD_AUDIO)
            else deviceManager.openAppDetailsSettings()
            refreshPermissions()
        }
    )
    PermissionRow(
        icon = Icons.Default.Notifications,
        title = "Notifications",
        subtitle = "Shows active assistant listening and reminder alerts.",
        isGranted = notifGranted,
        testTag = "onboarding_perm_notif",
        onAction = {
            if (!notifGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                deviceManager.openNotificationSettings()
            }
            refreshPermissions()
        }
    )
    PermissionRow(
        icon = Icons.Default.PhotoLibrary,
        title = "Storage & Media (Photo Picker)",
        subtitle = "Uses Android's zero-permission Photo Picker when you attach an image.",
        isGranted = storageGranted,
        testTag = "onboarding_perm_media",
        onAction = { refreshPermissions() }
    )
    OnboardingPermissionRow(
        icon = Icons.Default.BatterySaver,
        title = "Background Battery (Optional)",
        purpose = "Manage Android battery optimization for uninterrupted voice standby.",
        granted = false,
        actionLabel = "Battery",
        onClick = { deviceManager.openBatteryOptimizationSettings() },
        testTag = "onboarding_perm_background",
        showStatusIcon = false,
        isOptional = true
    )

    Spacer(Modifier.height(4.dp))

    if (showNotGrantedError && !allGranted) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = ErrorCrimson.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, ErrorCrimson.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("permission_gate_premature_warning")
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = ErrorCrimson, modifier = Modifier.size(18.dp))
                Text(
                    text = "অনুগ্রহ করে সবকটি পারমিশন এলাও করুন। Missing: ${missingRequired.joinToString(", ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextWhite
                )
            }
        }
    }

    Button(
        onClick = {
            if (refreshPermissions()) {
                showNotGrantedError = false
                onSelectEntryMode(selectedMode)
                onComplete()
            } else {
                showNotGrantedError = true
            }
        },
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = TextWhite
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(28.dp))
            .then(
                if (allGranted) {
                    Modifier.background(Brush.horizontalGradient(listOf(NeonPurple, NeonMagenta, ElectricBlue)))
                } else {
                    Modifier
                        .background(SurfaceDark)
                        .border(1.dp, WarningAmber.copy(alpha = 0.45f), RoundedCornerShape(28.dp))
                }
            )
            .alpha(if (allGranted) 1f else 0.78f)
            .testTag("onboarding_continue_button")
    ) {
        if (!allGranted) {
            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text = "Continue", fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun StepTwoSetupScreen(
    strings: LocalizedStrings,
    settings: AssistantSettings,
    onSelectAppLanguage: (AppLanguage) -> Unit,
    onNext: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SurfaceGlass,
        border = BorderStroke(1.dp, Brush.horizontalGradient(listOf(BorderSubtle, BorderCyanSubtle))),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Default.Language, contentDescription = null, tint = CyanGlow)
                Text(
                    text = strings.languageSettingsTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextWhite,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.testTag("onboarding_step2_language_title")
                )
            }
            Text(
                text = "Choose your interface language and confirm your startup workflow (${if (settings.entryMode == "TEST") "Test Mode" else "Script Mode"}).",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )

            AppLanguage.entries.forEach { lang ->
                val isSelected = settings.appLanguage == lang
                Surface(
                    onClick = { onSelectAppLanguage(lang) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) SurfaceCardTop else SurfaceDark,
                    border = BorderStroke(1.dp, if (isSelected) NeonPurple else BorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_lang_${lang.code}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(lang.nativeName, style = MaterialTheme.typography.titleSmall, color = TextWhite)
                            Text(lang.displayName, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                        RadioButton(
                            selected = isSelected,
                            onClick = { onSelectAppLanguage(lang) }
                        )
                    }
                }
            }
        }
    }

    Button(
        onClick = onNext,
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = TextWhite),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.horizontalGradient(listOf(NeonPurple, NeonMagenta, ElectricBlue)))
            .testTag("onboarding_continue_button")
    ) {
        Text(strings.onboardingNext, fontWeight = FontWeight.SemiBold)
    }
}

private fun statusMessageOrNull(msg: String?): String? = msg?.takeIf { it.isNotBlank() }

@Composable
private fun EntryOptionCard(
    optionBadge: String,
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    val borderBrush = if (selected) {
        Brush.horizontalGradient(listOf(NeonPurple, NeonMagenta, CyanGlow))
    } else {
        Brush.horizontalGradient(listOf(BorderSubtle, BorderCyanSubtle))
    }
    Surface(
        onClick = onClick,
        shape = shape,
        color = if (selected) SurfaceCardTop else SurfaceGlass,
        modifier = Modifier
            .fillMaxWidth()
            .border(if (selected) 1.5.dp else 1.dp, borderBrush, shape)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = if (selected) 0.24f else 0.14f))
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = optionBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextWhite,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
            RadioButton(
                selected = selected,
                onClick = onClick
            )
        }
    }
}

@Composable
fun PermissionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isGranted: Boolean,
    testTag: String,
    onAction: () -> Unit
) {
    OnboardingPermissionRow(
        icon = icon,
        title = title,
        purpose = subtitle,
        granted = isGranted,
        actionLabel = if (isGranted) "Allowed" else "Allow",
        onClick = onAction,
        testTag = testTag
    )
}

@Composable
private fun OnboardingPermissionRow(
    icon: ImageVector,
    title: String,
    purpose: String,
    granted: Boolean,
    actionLabel: String,
    onClick: () -> Unit,
    testTag: String,
    showStatusIcon: Boolean = true,
    isOptional: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceGlass,
        border = BorderStroke(
            1.dp,
            when {
                granted -> SuccessGreen.copy(alpha = 0.55f)
                isOptional -> BorderSubtle
                else -> WarningAmber.copy(alpha = 0.45f)
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background((if (granted) SuccessGreen else NeonPurple).copy(alpha = 0.16f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (granted) SuccessGreen else CyanGlow,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, color = TextWhite)
                    if (showStatusIcon && granted) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Granted", tint = SuccessGreen, modifier = Modifier.size(16.dp))
                    }
                }
                Text(purpose, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (granted) SuccessGreen else ElectricBlue,
                    contentColor = TextWhite
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag(testTag)
            ) {
                Text(actionLabel, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun AiProviderStep(
    strings: LocalizedStrings,
    settings: AssistantSettings,
    deviceManager: DeviceControlManager,
    keyValidationState: OnboardingKeyValidationState,
    onValidateApiKey: (String, String) -> Unit,
    onSaveCustomProvider: (ProviderSelectionMode, String, String, String, String) -> Unit,
    onSaveGeminiByokKey: (String) -> Unit,
    onRemoveGeminiByokKey: () -> Unit,
    onContinue: () -> Unit
) {
    val existingGeminiKey = remember(settings.aiProviders, settings.customProviderApiKey) {
        settings.aiProviders.firstOrNull { it.id == "gemini_byok" }?.apiKey?.ifBlank { null }
            ?: settings.customProviderApiKey
    }
    var baseUrlDraft by rememberSaveable { mutableStateOf(settings.customProviderBaseUrl) }
    var apiKeyDraft by rememberSaveable { mutableStateOf(existingGeminiKey) }
    var showApiKey by rememberSaveable { mutableStateOf(false) }
    var showRemoveKeyConfirm by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SurfaceGlass,
        border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.SmartToy, contentDescription = null, tint = SuccessGreen)
                Text("Built-in Firebase Gemini", style = MaterialTheme.typography.titleMedium, color = TextWhite)
            }
            Text(
                text = "Touch AI includes Firebase AI Logic (Gemini 4 Hydrogen with Gemini 3.5 Flash Lite failover) secured via Firebase App Check.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SurfaceGlass,
        border = BorderStroke(1.dp, Brush.horizontalGradient(listOf(BorderSubtle, BorderCyanSubtle))),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Your Gemini API Key",
                style = MaterialTheme.typography.titleMedium,
                color = TextWhite,
                modifier = Modifier.testTag("onboarding_gemini_key_title")
            )
            Text(
                text = "Touch AI uses Google Gemini for online AI tasks that cannot be completed by the phone alone. You can connect your own Gemini API key from Google AI Studio. The free tier may have usage limits. Paid usage, if applicable, is billed according to Google's current pricing and account configuration.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )

            OutlinedButton(
                onClick = { deviceManager.openExternalUrl("https://aistudio.google.com/app/apikey") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("get_gemini_api_key_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("Get a Gemini API Key")
            }

            if (existingGeminiKey.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Saved Key: ${maskApiKey(existingGeminiKey)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = SuccessGreen,
                        modifier = Modifier.testTag("onboarding_masked_saved_key")
                    )
                    TextButton(
                        onClick = { showRemoveKeyConfirm = true },
                        modifier = Modifier.testTag("onboarding_remove_key_button")
                    ) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Remove saved API key", tint = WarningAmber, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Remove Key", color = WarningAmber)
                    }
                }
            }

            OutlinedTextField(
                value = baseUrlDraft,
                onValueChange = { baseUrlDraft = it },
                label = { Text("Endpoint URL (blank = Google Gemini API)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("onboarding_baseurl_input")
            )

            OutlinedTextField(
                value = apiKeyDraft,
                onValueChange = { apiKeyDraft = it },
                label = { Text("Your Gemini API Key") },
                visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(
                        onClick = { showApiKey = !showApiKey },
                        modifier = Modifier.testTag("toggle_onboarding_key_visibility")
                    ) {
                        Icon(
                            imageVector = if (showApiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = if (showApiKey) "Hide API Key" else "Show API Key",
                            tint = CyanGlow
                        )
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("onboarding_apikey_input")
            )

            if (!keyValidationState.message.isNullOrBlank()) {
                val color = when (keyValidationState.isValid) {
                    true -> SuccessGreen
                    false -> ErrorCrimson
                    null -> CyanGlow
                }
                Text(
                    text = keyValidationState.message,
                    style = MaterialTheme.typography.labelMedium,
                    color = color,
                    modifier = Modifier.testTag("onboarding_key_validation_message")
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { onValidateApiKey(apiKeyDraft, baseUrlDraft) },
                    enabled = apiKeyDraft.isNotBlank() && !keyValidationState.isValidating,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("onboarding_validate_key_button")
                ) {
                    if (keyValidationState.isValidating) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(6.dp))
                        Text("Checking...")
                    } else {
                        Text("Check Connection")
                    }
                }
                if (keyValidationState.isValid == true && apiKeyDraft.isNotBlank()) {
                    Button(
                        onClick = {
                            if (baseUrlDraft.isBlank() || baseUrlDraft.contains("generativelanguage.googleapis.com")) {
                                onSaveGeminiByokKey(apiKeyDraft)
                            } else {
                                onSaveCustomProvider(
                                    ProviderSelectionMode.CUSTOM_BYOK_FIRST,
                                    settings.customProviderName,
                                    baseUrlDraft,
                                    settings.customProviderModel,
                                    apiKeyDraft
                                )
                            }
                        },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("onboarding_save_key_button")
                    ) {
                        Text("Save Key")
                    }
                }
            }

            Text(
                text = "Security Note: Saved keys are encrypted at rest with Android Keystore (AES-GCM). Local encryption protects stored data at rest on this device, but cannot protect secrets kept in memory if a device is compromised or debugged.",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }

    Button(
        onClick = {
            if (apiKeyDraft.isNotBlank() && keyValidationState.isValid == true) {
                if (baseUrlDraft.isBlank() || baseUrlDraft.contains("generativelanguage.googleapis.com")) {
                    onSaveGeminiByokKey(apiKeyDraft)
                } else {
                    onSaveCustomProvider(
                        ProviderSelectionMode.CUSTOM_BYOK_FIRST,
                        settings.customProviderName,
                        baseUrlDraft,
                        settings.customProviderModel,
                        apiKeyDraft
                    )
                }
            }
            onContinue()
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("onboarding_continue_button")
    ) {
        Text(strings.onboardingNext)
    }

    OutlinedButton(
        onClick = {
            onSaveCustomProvider(
                ProviderSelectionMode.OFFLINE_LOCAL_ONLY,
                settings.customProviderName,
                settings.customProviderBaseUrl,
                settings.customProviderModel,
                existingGeminiKey
            )
            onContinue()
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("onboarding_continue_without_key_button")
    ) {
        Text("Continue Without a Key — Phone Commands Only")
    }

    if (showRemoveKeyConfirm) {
        AlertDialog(
            onDismissRequest = { showRemoveKeyConfirm = false },
            title = { Text("Remove API Key?") },
            text = { Text("This deletes your locally encrypted Gemini API key from this device. Phone commands and built-in/offline tools remain available.") },
            confirmButton = {
                Button(onClick = {
                    apiKeyDraft = ""
                    onRemoveGeminiByokKey()
                    showRemoveKeyConfirm = false
                }) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRemoveKeyConfirm = false }) {
                    Text(strings.cancelAction)
                }
            }
        )
    }
}

@Composable
private fun VoiceSelectionStep(
    strings: LocalizedStrings,
    settings: AssistantSettings,
    voiceState: VoiceEngineState,
    onSelectVoice: (String, Float, Float) -> Unit,
    onPreviewVoice: (String, Float, Float) -> Unit,
    onContinue: () -> Unit
) {
    var selectedId by remember(settings.selectedVoiceProfileId) { mutableStateOf(settings.selectedVoiceProfileId) }

    Text(
        text = "Choose a clear voice for spoken replies. Tap Preview to hear the Android Text-to-Speech output.",
        style = MaterialTheme.typography.bodyMedium,
        color = TextMuted
    )

    voiceState.profiles.forEach { profile ->
        val isSelected = selectedId == profile.id
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SurfaceGlass,
            border = BorderStroke(1.dp, if (isSelected) NeonPurple else BorderSubtle),
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    selectedId = profile.id
                    onSelectVoice(profile.id, settings.voiceSpeed, settings.voicePitch)
                }
                .testTag("onboarding_voice_${profile.id}")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = isSelected,
                    onClick = {
                        selectedId = profile.id
                        onSelectVoice(profile.id, settings.voiceSpeed, settings.voicePitch)
                    }
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(profile.displayName, style = MaterialTheme.typography.titleMedium, color = TextWhite)
                    Text(profile.styleTag, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
                OutlinedButton(
                    onClick = {
                        selectedId = profile.id
                        onSelectVoice(profile.id, settings.voiceSpeed, settings.voicePitch)
                        onPreviewVoice(profile.id, settings.voiceSpeed, settings.voicePitch)
                    },
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "Preview ${profile.displayName}", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Preview")
                }
            }
        }
    }

    Button(
        onClick = onContinue,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("onboarding_continue_button")
    ) {
        Text(strings.onboardingNext)
    }
}

@Composable
private fun WakeWordStep(
    strings: LocalizedStrings,
    settings: AssistantSettings,
    onSaveWakeWord: (Boolean, String, Int) -> Unit,
    onContinue: () -> Unit
) {
    var wakeEnabled by rememberSaveable { mutableStateOf(settings.wakeWordEnabled) }
    var wakePhrase by rememberSaveable { mutableStateOf(settings.wakeWordPhrase.ifBlank { "Hey Touch" }) }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SurfaceGlass,
        border = BorderStroke(1.dp, Brush.horizontalGradient(listOf(BorderSubtle, BorderCyanSubtle))),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Default.GraphicEq, contentDescription = null, tint = CyanGlow)
                Text("Wake Phrase Configuration", style = MaterialTheme.typography.titleMedium, color = TextWhite)
            }
            Text(
                text = "Your default wake phrase is \"Hey Touch\". Microphone monitoring is never activated automatically without your consent.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
            val wakeValidation = remember(wakePhrase) {
                com.example.voice.WakeWordMatcher.validateWakePhrase(wakePhrase)
            }
            OutlinedTextField(
                value = wakePhrase,
                onValueChange = { wakePhrase = it },
                label = { Text("Wake Phrase") },
                isError = !wakeValidation.valid,
                supportingText = {
                    Text(
                        text = wakeValidation.errorMessage
                            ?: "Matches spoken SpeechRecognizer transcripts for \"${wakeValidation.normalizedPhrase}\".",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (wakeValidation.valid) TextMuted else ErrorCrimson
                    )
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("onboarding_wake_phrase_input")
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Enable In-App Wake Standby", style = MaterialTheme.typography.titleSmall, color = TextWhite)
                    Text("Works only when you permit microphone use.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
                Switch(
                    checked = wakeEnabled,
                    onCheckedChange = { wakeEnabled = it },
                    modifier = Modifier.testTag("onboarding_wake_switch")
                )
            }
        }
    }

    Button(
        onClick = {
            val effectivePhrase = com.example.voice.WakeWordMatcher.resolveEffectivePhrase(wakePhrase)
            onSaveWakeWord(wakeEnabled, effectivePhrase, settings.idleTimeoutSeconds)
            onContinue()
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("onboarding_continue_button")
    ) {
        Text(strings.onboardingNext)
    }
}

@Composable
private fun ReadyStep(
    strings: LocalizedStrings,
    settings: AssistantSettings,
    currentUser: FirebaseUser?,
    onFinish: () -> Unit
) {
    TouchAiOrb(state = OrbState.SPEAKING, size = 148.dp)
    Text(
        text = strings.onboardingReadyTitle,
        style = MaterialTheme.typography.headlineMedium,
        color = TextWhite,
        textAlign = TextAlign.Center
    )
    Text(
        text = "Here is what works online and offline in Touch AI Assistant:",
        style = MaterialTheme.typography.bodyMedium,
        color = TextMuted,
        textAlign = TextAlign.Center
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceGlass,
        border = BorderStroke(1.dp, CyanGlow.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(Icons.Default.CloudDone, contentDescription = null, tint = CyanGlow)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Online Mode", style = MaterialTheme.typography.titleSmall, color = CyanGlow)
                Text(
                    text = "Gemini cloud reasoning, multimodal photo Q&A, live web search, and ${if (currentUser != null) "active Google cloud sync." else "optional Google cloud sync."}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceGlass,
        border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(Icons.Default.CloudOff, contentDescription = null, tint = SuccessGreen)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Offline / Local Mode", style = MaterialTheme.typography.titleSmall, color = SuccessGreen)
                Text(
                    text = "Flashlight torch, battery telemetry, device clock, calculator, dialer, Saved Books, and local Memory Center.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceGlass,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(18.dp))
            Text(
                text = "Wake Phrase: \"${settings.wakeWordPhrase}\" • Non-Destructive Protection Active",
                style = MaterialTheme.typography.labelMedium,
                color = TextWhite
            )
        }
    }

    Button(
        onClick = onFinish,
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = TextWhite),
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.horizontalGradient(listOf(NeonPurple, NeonMagenta, ElectricBlue)))
            .testTag("onboarding_finish_button")
    ) {
        Text(strings.onboardingFinish, fontWeight = FontWeight.Bold)
    }
}
