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
import com.nuvio.app.core.ui.PlatformBackHandler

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
            .border(if (focus) 3.dp else 1.dp, if (focus) Color.White else Color(0xFF555977), shape)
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
        visualTransformation = if (type == KeyboardType.Password) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = type, imeAction = if (done == null) ImeAction.Next else ImeAction.Done),
        keyboardActions = KeyboardActions(
            onNext = { manager.moveFocus(FocusDirection.Down) },
            onDone = { done?.invoke() },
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
    val first = remember { FocusRequester() }
    val linking = link !is DeviceLinkAuthState.Idle
    val hasKey = server.backendUrl.isNotBlank() && server.publishableKey.isNotBlank()
    val canLink = hasKey && server.capabilities.tvLogin
    val canEmail = hasKey && server.capabilities.emailPasswordAuth
    val ready = canEmail && email.isNotBlank() && password.isNotEmpty() && !busy
    PlatformBackHandler(enabled = linking) { cancel() }
    val submitFocus = remember { FocusRequester() }
    LaunchedEffect(linking, server.backendUrl) {
        if (!busy) first.requestFocus()
    }
    LaunchedEffect(busy, error) {
        if (error != null && ready && !linking) submitFocus.requestFocus()
    }
    Row(
        Modifier.fillMaxSize().background(ink).padding(horizontal = 50.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(40.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("NUVIO   /   TV", color = glow, fontSize = 17.sp)
            Text(if (linking) "Link your TV" else "Welcome back", color = Color.White, fontSize = 32.sp, lineHeight = 38.sp)
            if (server.isCustom) Text(server.backendUrl, color = glow)
            if (linking) {
                Text("Scan the code with your phone and approve this TV on your account.", color = Color.White)
                if (link is DeviceLinkAuthState.Waiting) {
                    if (!server.isCustom) Text("Or visit nuvio.tv/link and enter", color = Color.White)
                    Text(link.code, fontSize = 30.sp, lineHeight = 36.sp, color = glow)
                }
                ShieldAction("Back to sign in", Modifier.focusRequester(first), action = cancel)
            } else {
                if (!hasKey) Text("This build is missing the account server settings.", color = Color(0xFFFFB8AF))
                if (canLink) ShieldAction("Sign in with QR code", Modifier.focusRequester(first), !busy, start)
                ShieldAction("Continue without an account", if (!canLink && !canEmail) Modifier.focusRequester(first) else Modifier, !busy, guest)
            }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            when (link) {
                DeviceLinkAuthState.Idle -> if (canEmail) {
                    Text("Sign in with email", fontSize = 22.sp, color = Color.White)
                    ShieldField(email, "Email", setEmail, if (!canLink) Modifier.focusRequester(first) else Modifier, KeyboardType.Email)
                    ShieldField(password, "Password", setPassword, type = KeyboardType.Password, done = { if (ready) submit() })
                    error?.let { Text(it, color = Color(0xFFFFB8AF)) }
                    ShieldAction(if (busy) "Signing in…" else "Sign in", Modifier.focusRequester(submitFocus), ready, submit)
                    ShieldAction("Create an account", enabled = !busy, action = register)
                } else {
                    Text("Email sign-in is unavailable on this server.", color = Color.White)
                }
                DeviceLinkAuthState.Starting -> Text("Creating a code…", color = Color.White)
                is DeviceLinkAuthState.Waiting -> {
                    val encode = LocalShieldQr.current
                    val matrix = remember(link.verificationUrl) {
                        runCatching { encode(link.verificationUrl) }.getOrNull()
                    }
                    if (!matrix.isNullOrEmpty()) {
                        Canvas(Modifier.size(248.dp).background(Color.White)) {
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
                is DeviceLinkAuthState.Failed -> {
                    Text(when (link.reason) {
                        DeviceLinkAuthFailure.Start -> "Could not get a code. Check the connection and try again."
                        DeviceLinkAuthFailure.Expired -> "Code expired. Request a new one."
                        DeviceLinkAuthFailure.Complete -> "Could not finish sign-in. Try a new code or use email."
                    }, color = Color.White)
                    ShieldAction("Get a new code", action = start)
                }
            }
        }
    }
}
