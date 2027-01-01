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
private val glow = Color(0xFFB4CCFF)
private val ink = Color(0xFF101015)
private val panel = Color(0xFF1B1B22)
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
            focusedContainerColor = Color(0xFF202438), unfocusedContainerColor = ink,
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
    registering:Boolean, registrationSent:Boolean,
    server: ServerConfiguration, link: DeviceLinkAuthState,
    email: String, password: String, setEmail: (String) -> Unit, setPassword: (String) -> Unit,
    busy: Boolean, error: String?, submit: () -> Unit, register: () -> Unit,
    start: () -> Unit, cancel: () -> Unit, guest: () -> Unit,
) {
    val hasKey = server.backendUrl.isNotBlank() && server.publishableKey.isNotBlank()
    val canLink = hasKey && server.capabilities.tvLogin
    val canEmail = hasKey && server.capabilities.emailPasswordAuth
    val completing = (link as? DeviceLinkAuthState.Waiting)?.isCompleting == true
    val pending=busy || completing
    var usePhone by remember(server.backendUrl,canLink,registering,registrationSent) {
        mutableStateOf(canLink && !registering && !registrationSent)
    }
    var confirm by remember(server.backendUrl,registering) { mutableStateOf("") }
    val ready = canEmail && email.isNotBlank() && password.isNotEmpty() &&
        (!registering || (password.length>=6 && password==confirm)) && !pending
    val first=remember { FocusRequester() }
    val emailFocus=remember { FocusRequester() }
    val submitFocus=remember { FocusRequester() }
    val guestFocus=remember { FocusRequester() }
    val active=link is DeviceLinkAuthState.Starting || link is DeviceLinkAuthState.Waiting
    fun swap() {
        if(pending) return
        if(usePhone) cancel()
        usePhone=!usePhone
    }
    val scroll=rememberScrollState()
    LaunchedEffect(usePhone,server.backendUrl,registering,canEmail,registrationSent) {
        scroll.scrollTo(0)
        withFrameNanos { }
        val target=if(usePhone) first else if(canEmail) emailFocus else guestFocus
        runCatching { target.requestFocus() }
    }
    LaunchedEffect(busy,error) {
        if(error!=null && ready && !usePhone) runCatching { submitFocus.requestFocus() }
    }
    com.nuvio.app.core.ui.PlatformBackHandler(enabled=registering || active || pending || (!usePhone && canLink)) {
        if(!pending) when {
            registering -> register()
            active -> cancel()
            canLink && !usePhone -> swap()
            else -> Unit
        }
    }
    Box(Modifier.fillMaxSize().background(Color.Black).imePadding()){
        Canvas(Modifier.fillMaxSize()) {
            val r=size.width*.39f
            val c=Offset(size.width*.19f,size.height*.83f+r)
            drawCircle(androidx.compose.ui.graphics.Brush.radialGradient(
                .68f to Color(0xFF465A99),.79f to Color(0xFF1F2341),1f to Color.Transparent,
                center=c,radius=r*1.35f),r*1.35f,c)
            drawCircle(Color(0xFFDCE7FF),r,c)
            drawCircle(Color.Black,r,c+Offset(0f,1.5.dp.toPx()))
        }
        Row(Modifier.fillMaxSize().padding(horizontal=48.dp,vertical=22.dp),
            horizontalArrangement=Arrangement.spacedBy(36.dp),verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(bottom=26.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
                com.nuvio.app.features.settings.AppBrandWordmark(contentDescription="Nuvio",modifier=Modifier.height(32.dp))
                Text(if(registering) "Make it\nyours." else "Welcome\nback.",color=Color.White,
                    fontWeight=androidx.compose.ui.text.font.FontWeight.Bold,fontSize=54.sp,lineHeight=55.sp,letterSpacing=(-2).sp)
                Text(if(registering) "Keep your library, profiles and watch history together." else
                    "Sign in to pick up where you left off.",color=Color(0xFFC1C3CF),fontSize=17.sp,lineHeight=23.sp)
                if(server.isCustom) Text(server.backendUrl,color=glow,fontSize=13.sp,maxLines=2)
            }
            Column(Modifier.weight(1.09f).heightIn(max=530.dp)
                .background(Color(0xF40C0C10),RoundedCornerShape(24.dp))
                .border(1.dp,Color(0xFF292A33),RoundedCornerShape(24.dp))
                .tvScrollContainer().verticalScroll(scroll).padding(horizontal=24.dp,vertical=18.dp),
                horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(9.dp)){
                Text(when {
                    registering -> "Create your account"
                    usePhone -> "Sign in with your phone"
                    canEmail -> "Sign in with email"
                    else -> "Continue as guest"
                },color=Color.White,fontWeight=androidx.compose.ui.text.font.FontWeight.SemiBold,fontSize=23.sp,lineHeight=28.sp)
                if(usePhone) {
                    when(link){
                        DeviceLinkAuthState.Idle -> Text("Get a code, then scan it with your phone.",color=Color.LightGray,fontSize=15.sp)
                        DeviceLinkAuthState.Starting -> Text("Getting your code…",color=glow)
                        is DeviceLinkAuthState.Waiting -> {
                            val encode=LocalShieldQr.current
                            val matrix=remember(link.verificationUrl){runCatching {encode(link.verificationUrl)}.getOrNull()}
                            if(!matrix.isNullOrEmpty()) Canvas(Modifier.size(144.dp).background(Color.White)){
                                val unit=(size.minDimension/(matrix.size+8)).toInt().coerceAtLeast(1).toFloat()
                                val margin=((size.minDimension-unit*matrix.size)/2).toInt()
                                matrix.forEachIndexed { y,row->row.forEachIndexed { x,dark->
                                    if(dark) drawRect(Color.Black,Offset(margin+x*unit,margin+y*unit),Size(unit,unit))
                                } }
                            }
                            Text(if(completing) "Signing in…" else (if(server.isCustom) "" else "nuvio.tv/link   ·   ")+link.code,color=glow,fontSize=17.sp)
                        }
                        is DeviceLinkAuthState.Failed -> Text(when(link.reason){
                            DeviceLinkAuthFailure.Start -> "Could not get a code. Check your connection."
                            DeviceLinkAuthFailure.Expired -> "Code expired. Request a new one."
                            DeviceLinkAuthFailure.Complete -> "Sign-in failed. Try another code."
                        },color=Color(0xFFFFB8AF))
                    }
                    ShieldAction(if(active) "Cancel pairing" else if(link is DeviceLinkAuthState.Failed) "Get a new code" else "Show QR code",
                        Modifier.focusRequester(first),!pending,if(active) cancel else start)
                } else if(canEmail){
                    if(registrationSent) Text("Check your inbox for a confirmation link, then sign in.",color=glow,fontSize=14.sp)
                    ShieldField(email,"Email",setEmail,Modifier.focusRequester(emailFocus),KeyboardType.Email)
                    val finish:()->Unit={ if(ready) submit() }
                    ShieldField(password,"Password",setPassword,type=KeyboardType.Password,done=if(registering) null else finish)
                    if(registering){
                        ShieldField(confirm,"Confirm password",{confirm=it},type=KeyboardType.Password,done=finish)
                        if(password.length<6) Text("Use at least six characters.",color=Color.LightGray,fontSize=14.sp)
                        else if(confirm.isNotEmpty() && password!=confirm) Text("Passwords don’t match.",color=Color(0xFFFFB8AF),fontSize=14.sp)
                    }
                    error?.let { Text(it,color=Color(0xFFFFB8AF),fontSize=14.sp) }
                    ShieldAction(if(registering) (if(busy) "Creating…" else "Create account") else (if(busy) "Signing in…" else "Sign in"),
                        Modifier.focusRequester(submitFocus),ready,submit)
                } else Text("This server has no sign-in method available.",color=Color.LightGray)
                if(!registering && canLink && canEmail)
                    ShieldAction(if(usePhone) "Use email instead" else "Use phone instead",enabled=!pending,action=::swap)
                if(canEmail) ShieldAction(if(registering) "Back to sign in" else "Create an account",enabled=!pending,action=register)
                if(!registering) ShieldAction("Continue as guest",Modifier.focusRequester(guestFocus),!pending,guest)
            }
        }
    }
}
