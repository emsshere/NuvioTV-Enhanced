package com.nuvio.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nuvio.app.core.auth.DeviceLinkAuthFailure
import com.nuvio.app.core.auth.DeviceLinkAuthState
import com.nuvio.app.core.network.ServerConfiguration

internal val LocalShieldQr = staticCompositionLocalOf<(String) -> List<BooleanArray>> { { emptyList() } }
private val glow = Color(0xFF75E6FF)
private val ink = Color(0xFF101224)
private val panel = Color(0xFF23263D)
private val shape = RoundedCornerShape(14.dp)

@Composable
internal fun ShieldAction(
    title: String, modifier: Modifier = Modifier, enabled: Boolean = true,
    action: () -> Unit,
) {
    var focus by remember { mutableStateOf(false) }
    Box(
        modifier.fillMaxWidth().heightIn(min = 46.dp)
            .onFocusChanged { focus = it.isFocused }
            .background(if (focus) glow else panel, shape)
            .border(if (focus) 3.dp else 1.dp, if (focus) glow else Color(0xFF555977), shape)
            .clickable(enabled = enabled, onClick = action)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(title, color = when {
            focus -> ink
            enabled -> Color.White
            else -> Color(0xFFA8ACC0)
        }, fontSize = 16.sp)
    }
}

@Composable
internal fun ShieldField(
    value: String, label: String, change: (String) -> Unit, modifier: Modifier = Modifier,
    type: KeyboardType = KeyboardType.Text, done: (() -> Unit)? = null,
) {
    val manager = LocalFocusManager.current
    val currentDone by rememberUpdatedState(done)
    var reveal by remember { mutableStateOf(false) }
    var focus by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value, onValueChange = change, singleLine = true,
        label = { Text(label) }, shape = shape,
        modifier = modifier.fillMaxWidth().onFocusChanged { focus = it.hasFocus }
            .border(if (focus) 3.dp else 1.dp, if (focus) glow else Color(0xFF767B95), shape),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color(0xFF263B59), unfocusedContainerColor = ink,
            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
            focusedLabelColor = glow, unfocusedLabelColor = Color.White,
            focusedBorderColor = Color.Transparent, unfocusedBorderColor = Color.Transparent,
            cursorColor = glow,
        ),
        visualTransformation = if (type == KeyboardType.Password && !reveal) PasswordVisualTransformation() else VisualTransformation.None,
        trailingIcon = if (type != KeyboardType.Password) null else ({
            TextButton(onClick = { reveal = !reveal }, modifier = Modifier.tvHighlight()) {
                Text(if (reveal) "Hide" else "Show", color = glow)
            }
        }),
        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = type, imeAction = if (done == null) ImeAction.Next else ImeAction.Done),
        keyboardActions = KeyboardActions(
            onNext = { manager.moveFocus(FocusDirection.Down) },
            onDone = { currentDone?.invoke() },
        ),
    )
}

@Composable
internal fun ShieldLogin(
    server: ServerConfiguration, link: DeviceLinkAuthState,
    email: String, password: String, setEmail: (String) -> Unit, setPassword: (String) -> Unit,
    busy: Boolean, error: String?, submit: () -> Unit, register: () -> Unit,
    start: () -> Unit, cancel: () -> Unit, guest: () -> Unit,
) {
    val hasKey = server.backendUrl.isNotBlank() && server.publishableKey.isNotBlank()
    val canLink = hasKey && server.capabilities.tvLogin
    val canEmail = hasKey && server.capabilities.emailPasswordAuth
    val completing = (link as? DeviceLinkAuthState.Waiting)?.isCompleting == true
    val ready = canEmail && email.isNotBlank() && password.isNotEmpty() && !busy && !completing
    val first = remember { FocusRequester() }
    val submitFocus = remember { FocusRequester() }
    val passwordFocus = remember { FocusRequester() }
    val emailFocus = remember { FocusRequester() }
    val guestFocus = remember { FocusRequester() }
    LaunchedEffect(server.backendUrl, canLink, canEmail) {
        androidx.compose.runtime.withFrameNanos { }
        if (!busy && !completing) {
            (if (canLink) first else if (canEmail) emailFocus else guestFocus).requestFocus()
        }
    }
    LaunchedEffect(busy, error) {
        if (error != null && ready) submitFocus.requestFocus()
    }
    com.nuvio.app.core.ui.PlatformBackHandler(enabled = link !is DeviceLinkAuthState.Idle && !completing) { cancel() }
    val card = RoundedCornerShape(24.dp)
    Column(
        Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Brush.linearGradient(
            listOf(Color(0xFF191B3D), Color(0xFF090B14), Color(0xFF171028))))
            .padding(horizontal = 44.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        com.nuvio.app.features.settings.AppBrandWordmark(contentDescription = "Nuvio", modifier = Modifier.height(34.dp))
        Text(if (server.isCustom) server.backendUrl else "Sign in to sync your library and watch history",
            fontSize = 15.sp, color = Color(0xFFD8D9EE), maxLines = 1)
        Row(Modifier.weight(1f, fill = false).widthIn(max = 920.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).background(ink, card).tvScrollContainer()
                .verticalScroll(rememberScrollState()).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Use your phone", fontSize = 22.sp, color = Color.White)
                if (!hasKey) Text("This build is missing the account server settings.", color = Color(0xFFFFB8AF))
                else if (!canLink) Text("Phone linking is unavailable on this server.", color = Color.LightGray)
                else when (link) {
                    DeviceLinkAuthState.Idle -> Text("Get a code to sign in without typing on your TV.", color = Color.LightGray)
                    DeviceLinkAuthState.Starting -> Text("Creating a code…", color = Color.White)
                    is DeviceLinkAuthState.Waiting -> {
                        val encode = LocalShieldQr.current
                        val matrix = remember(link.verificationUrl) {
                            runCatching { encode(link.verificationUrl) }.getOrNull()
                        }
                        if (!matrix.isNullOrEmpty()) {
                            Canvas(Modifier.size(156.dp).background(Color.White)) {
                                val unit = (size.minDimension / matrix.size).toInt().coerceAtLeast(1).toFloat()
                                val margin = (size.minDimension - unit * matrix.size).toInt() / 2
                                matrix.forEachIndexed { y, row ->
                                    row.forEachIndexed { x, dark ->
                                        if (dark) drawRect(Color.Black, Offset(margin + x * unit, margin + y * unit), Size(unit, unit))
                                    }
                                }
                            }
                        } else Text("QR unavailable. Use the pairing code.", color = Color.White)
                        Text(if (link.isCompleting) "Signing in…" else "Waiting for approval…", color = glow)
                    }
                    is DeviceLinkAuthState.Failed -> Text(when (link.reason) {
                        DeviceLinkAuthFailure.Start -> "Could not get a code. Check your connection."
                        DeviceLinkAuthFailure.Expired -> "Code expired. Request a new one."
                        DeviceLinkAuthFailure.Complete -> "Could not finish sign-in. Try a new code or use email."
                    }, color = Color(0xFFFFB8AF))
                }
                if (link is DeviceLinkAuthState.Waiting) {
                    Text(if (server.isCustom) link.code else "nuvio.tv/link   ·   " + link.code,
                        color = Color.White, fontSize = 18.sp)
                }
                if (canLink) {
                    val active = link is DeviceLinkAuthState.Starting || link is DeviceLinkAuthState.Waiting
                    ShieldAction(if (active) "Cancel pairing" else if (link is DeviceLinkAuthState.Failed) "Get a new code" else "Show QR code",
                        Modifier.focusRequester(first).focusProperties {
                            if (canEmail) right = emailFocus
                            down = guestFocus
                        }, !busy && !completing, if (active) cancel else start)
                }
            }
            Column(Modifier.weight(1f).background(ink, card).tvScrollContainer()
                .verticalScroll(rememberScrollState()).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Sign in with email", fontSize = 22.sp, color = Color.White)
                if (canEmail) {
                    ShieldField(email, "Email", setEmail, Modifier.focusRequester(emailFocus).focusProperties { down = passwordFocus }, KeyboardType.Email)
                    ShieldField(password, "Password", setPassword, Modifier.focusRequester(passwordFocus).focusProperties {
                        up = emailFocus
                        if (ready) down = submitFocus
                    }, type = KeyboardType.Password, done = { if (ready) submit() })
                    error?.let { Text(it, color = Color(0xFFFFB8AF)) }
                    ShieldAction(if (busy) "Signing in…" else "Sign in", Modifier.focusRequester(submitFocus).focusProperties { up = passwordFocus }, ready, submit)
                    ShieldAction("Create an account", enabled = !busy && !completing, action = register)
                } else Text("Email sign-in is unavailable on this server.", color = Color.LightGray)
            }
        }
        Box(Modifier.widthIn(max = 330.dp)) {
            ShieldAction("Continue without an account", Modifier.focusRequester(guestFocus), !busy && !completing, guest)
        }
    }
}
