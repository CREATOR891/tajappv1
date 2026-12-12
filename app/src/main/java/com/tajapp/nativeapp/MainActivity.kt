package com.tajapp.nativeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.tajapp.nativeapp.data.AuthRepository
import kotlinx.coroutines.launch

private val Ocean = Color(0xFF071629)
private val Cyan = Color(0xFF19D6C5)
private val Arctic = Color(0xFFF1F5FA)
private data class Palette(val name: String, val bg: Color, val accent: Color, val dark: Boolean)
private val palettes = listOf(
    Palette("Ocean Luxury", Color(0xFF071629), Color(0xFF19D6C5), true),
    Palette("Midnight Blue", Color(0xFF10131C), Color(0xFF5688FF), true),
    Palette("Emerald", Color(0xFF10251D), Color(0xFF45D69A), true),
    Palette("Royal Purple", Color(0xFF21142F), Color(0xFFB68AFF), true),
    Palette("Black Gold", Color(0xFF171717), Color(0xFFD5AD62), true),
    Palette("Arctic Light", Color(0xFFF1F5FA), Color(0xFF2478E5), false)
)
private val modules = listOf("TAJ TAXI", "TAJ FOOD", "TAJ DELIVERY", "TAJ MARKET", "TAJ SERVICES", "TAJ FIT", "TAJ SHOPS")
private val cities = listOf("Куляб", "Душанбе", "Худжанд", "Бохтар", "Истаравшан", "Турсунзаде", "Пенджикент", "Хорог", "Вахдат", "Исфара", "Канибадам", "Нурек", "Дангара")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(6,17,31)
        window.navigationBarColor = android.graphics.Color.rgb(6,17,31)
        setContent { TajApp() }
    }
}

@Composable
private fun TajApp() {
    var screen by remember { mutableStateOf("intro") }
    var guestMode by remember { mutableStateOf(false) }
    var selectedCity by remember { mutableStateOf("Куляб") }
    var selectedModule by remember { mutableStateOf("TAJ TAXI") }
    var palette by remember { mutableStateOf(palettes.first()) }
    var customBg by remember { mutableStateOf("#071629") }
    var customAccent by remember { mutableStateOf("#19D6C5") }
    val bg = palette.bg
    val accent = palette.accent
    MaterialTheme(colorScheme = if (palette.dark) darkColorScheme(primary = accent, background = bg, surface = bg, onBackground = Color.White, onSurface = Color.White) else lightColorScheme(primary = accent, background = bg, surface = Color.White)) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = { (fadeIn() + slideInHorizontally { it / 14 }).togetherWith(fadeOut() + slideOutHorizontally { -it / 14 }) },
            label = "app-navigation"
        ) { target ->
            when (target) {
                "intro" -> IntroScreen(onFinished = { screen = "login" })
                "login" -> LoginScreen(accent, onContinue = { guestMode = false; screen = "home" }, onGuest = { guestMode = true; screen = "home" })
                "home" -> HomeScreen(
                    city = selectedCity, onCity = { selectedCity = it },
                    isGuest = guestMode, onLogin = { screen = "login" },
                    module = selectedModule, onModule = { selectedModule = it },
                    palette = palette, onPalette = { palette = it },
                    customBg = customBg, onCustomBg = { customBg = it },
                    customAccent = customAccent, onCustomAccent = { customAccent = it },
                    onLogout = { guestMode = false; screen = "login" }
                )
                else -> IntroScreen(onFinished = { screen = "login" })
            }
        }
    }
}

@Composable
private fun IntroScreen(onFinished: () -> Unit) {
    val context = LocalContext.current
    var missing by remember { mutableStateOf(false) }
    var completed by remember { mutableStateOf(false) }
    val player = remember {
        val id = context.resources.getIdentifier("intro", "raw", context.packageName)
        if (id == 0) null else ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri("android.resource://${context.packageName}/$id"))
            repeatMode = Player.REPEAT_MODE_OFF
            playWhenReady = true
            prepare()
            addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) completed = true
                }
            })
        }
    }
    LaunchedEffect(player) { if (player == null) missing = true }
    LaunchedEffect(completed, missing) { if (completed || missing) onFinished() }
    DisposableEffect(player) { onDispose { player?.release() } }
    Box(Modifier.fillMaxSize().background(Ocean), contentAlignment = Alignment.Center) {
        if (player != null) {
            AndroidView(
                factory = { ctx -> PlayerView(ctx).apply {
                    this.player = player
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                } },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                MountainMark()
                Spacer(Modifier.height(22.dp))
                Text("TAJ APP", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold, letterSpacing = 5.sp)
                Spacer(Modifier.height(12.dp))
                Text("Подготовьте intro.mp4 в res/raw", color = Color(0xFF9DB6C7), fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun MountainMark() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("△", color = Cyan, fontSize = 94.sp, fontWeight = FontWeight.Thin)
        Text("⌁", color = Color(0xFF53AFC3), fontSize = 44.sp)
    }
}

@Composable
private fun LoginScreen(
    accent: Color,
    onContinue: () -> Unit,
    onGuest: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var isRegister by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Box(
        Modifier.fillMaxSize().background(Ocean).padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            MountainMark()
            Spacer(Modifier.height(12.dp))
            Text("TAJ APP", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
            Text("Всё нужное рядом", color = Color(0xFF91AFC0))
            Spacer(Modifier.height(28.dp))
            Text(
                if (isRegister) "Создать аккаунт" else "Войти в аккаунт",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(16.dp))
            if (isRegister) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Имя и фамилия") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Номер телефона (без SMS)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
            }
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Электронная почта") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Пароль") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            if (error != null) {
                Spacer(Modifier.height(10.dp))
                Text(error!!, color = Color(0xFFFF8B8B), fontSize = 12.sp)
            }
            if (message != null) {
                Spacer(Modifier.height(10.dp))
                Text(message!!, color = Cyan, fontSize = 12.sp)
            }
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = {
                    error = null
                    message = null
                    scope.launch {
                        isLoading = true
                        try {
                            val repository = AuthRepository()
                            if (isRegister) {
                                repository.signUp(email, password, fullName, phone)
                                message = "Письмо подтверждения отправлено. Подтвердите Email, затем войдите."
                            } else {
                                repository.signIn(email, password)
                                onContinue()
                            }
                        } catch (e: Exception) {
                            error = e.message ?: "Не удалось выполнить запрос. Проверьте подключение и данные."
                        } finally {
                            isLoading = false
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = accent)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Ocean,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        if (isRegister) "Зарегистрироваться" else "Войти",
                        color = Ocean,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            TextButton(onClick = {
                isRegister = !isRegister
                error = null
                message = null
            }) {
                Text(
                    if (isRegister) "Уже есть аккаунт? Войти" else "Нет аккаунта? Зарегистрироваться",
                    color = Color(0xFFB7D0DE)
                )
            }
            TextButton(onClick = onGuest) {
                Text("Продолжить как гость", color = Cyan)
            }
        }
    }
}

@Composable
private fun HomeScreen(
    city: String, onCity: (String) -> Unit,
    isGuest: Boolean, onLogin: () -> Unit,
    module: String, onModule: (String) -> Unit,
    palette: Palette, onPalette: (Palette) -> Unit,
    customBg: String, onCustomBg: (String) -> Unit,
    customAccent: String, onCustomAccent: (String) -> Unit,
    onLogout: () -> Unit
) {
    var showCities by remember { mutableStateOf(false) }
    var showPalette by remember { mutableStateOf(false) }
    var showMap by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    val foreground = if (palette.dark) Color.White else Color(0xFF172334)
    Scaffold(
        containerColor = palette.bg,
        topBar = {
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("TAJ APP", color = foreground, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, letterSpacing = 2.sp)
                    Text(city, color = palette.accent, modifier = Modifier.clickable { showCities = true })
                }
                IconButton(onClick = { showSettings = true }) { Icon(Icons.Default.Tune, "Настройки", tint = foreground) }
                IconButton(onClick = onLogout) { Icon(Icons.Default.AccountCircle, "Профиль", tint = foreground) }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = palette.bg) {
                NavigationBarItem(selected = !showMap, onClick = { showMap = false }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("Главная") })
                NavigationBarItem(selected = showMap, onClick = { showMap = true }, icon = { Icon(Icons.Default.Map, null) }, label = { Text("Карта") })
                NavigationBarItem(selected = false, onClick = { showSettings = true }, icon = { Icon(Icons.Default.Person, null) }, label = { Text("Профиль") })
            }
        }
    ) { padding ->
        if (showMap) {
            CityMap(city, Modifier.padding(padding))
        } else {
            LazyColumn(Modifier.padding(padding).fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                item {
                    Text("Открой город по-новому", color = foreground, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("Сервисы и места рядом с тобой", color = foreground.copy(alpha = .65f))
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = true, onClick = { showCities = true }, label = { Text(city) }, leadingIcon = { Icon(Icons.Default.LocationOn, null) })
                        FilterChip(selected = false, onClick = { showMap = true }, label = { Text("Открыть карту") }, leadingIcon = { Icon(Icons.Default.Map, null) })
                    }
                }
                if (isGuest) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = palette.accent.copy(alpha = .13f)),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text("Гостевой режим", color = foreground, fontWeight = FontWeight.Bold)
                                Text("Просматривать сервисы можно без регистрации. Чтобы размещать объявления и оформлять заказы, войдите в аккаунт.", color = foreground.copy(alpha = .72f), fontSize = 12.sp)
                                TextButton(onClick = onLogin) { Text("Войти или зарегистрироваться") }
                            }
                        }
                    }
                }
                item { Text("РАЗДЕЛЫ TAJ", color = palette.accent, fontWeight = FontWeight.Bold, letterSpacing = 2.sp) }
                items(modules) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onModule(item) },
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = if (palette.dark) .07f else 1f)),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(46.dp).background(palette.accent.copy(alpha = .16f), CircleShape), contentAlignment = Alignment.Center) {
                                Icon(moduleIcon(item), null, tint = palette.accent)
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(item, color = foreground, fontWeight = FontWeight.Bold)
                                Text(moduleSubtitle(item), color = foreground.copy(alpha = .62f), fontSize = 12.sp)
                            }
                            Icon(Icons.Default.ChevronRight, null, tint = foreground.copy(alpha = .6f))
                        }
                    }
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = palette.accent.copy(alpha = .12f)), shape = RoundedCornerShape(20.dp)) {
                        Column(Modifier.padding(18.dp)) {
                            Text("Выбран раздел: $module", color = foreground, fontWeight = FontWeight.Bold)
                            Text("Смотри места на карте или добавь свою организацию.", color = foreground.copy(alpha = .7f), fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
    if (showCities) AlertDialog(onDismissRequest = { showCities = false }, title = { Text("Выбери город") }, text = {
        LazyColumn { items(cities) { c -> Text(c, Modifier.fillMaxWidth().clickable { onCity(c); showCities = false }.padding(12.dp)) } }
    }, confirmButton = { TextButton(onClick = { showCities = false }) { Text("Закрыть") } })
    if (showPalette) PaletteDialog(palette, onPalette, { showPalette = false })
    if (showSettings) AlertDialog(onDismissRequest = { showSettings = false }, title = { Text("Настройки TAJ APP") }, text = {
        Column {
            Text("Цветовая тема")
            palettes.forEach { p -> Text(p.name, Modifier.fillMaxWidth().clickable { onPalette(p); showSettings = false }.padding(vertical = 9.dp), color = p.accent) }
            Text("Язык: Русский / Тоҷикӣ / English", modifier = Modifier.padding(top = 12.dp))
        }
    }, confirmButton = { TextButton(onClick = { showSettings = false }) { Text("Готово") } })
}

private fun moduleIcon(name: String) = when (name) {
    "TAJ TAXI" -> Icons.Default.LocalTaxi
    "TAJ FOOD" -> Icons.Default.Restaurant
    "TAJ DELIVERY" -> Icons.Default.DeliveryDining
    "TAJ MARKET" -> Icons.Default.ShoppingBasket
    "TAJ SERVICES" -> Icons.Default.Handyman
    "TAJ FIT" -> Icons.Default.FitnessCenter
    else -> Icons.Default.Storefront
}
private fun moduleSubtitle(name: String) = when (name) {
    "TAJ TAXI" -> "Водители, компании и стоянки"
    "TAJ FOOD" -> "Кафе, рестораны и меню"
    "TAJ DELIVERY" -> "Доставка и курьерские услуги"
    "TAJ MARKET" -> "Супермаркеты и магазины"
    "TAJ SERVICES" -> "Полезные услуги в городе"
    "TAJ FIT" -> "Спортзалы и тренировки"
    else -> "Магазины и торговые точки"
}

@Composable
private fun CityMap(city: String, modifier: Modifier = Modifier) {
    // Only show a marker where the project has verified city-center coordinates.
    val center = when (city) {
        "Душанбе" -> LatLng(38.5598, 68.7870)
        "Куляб" -> LatLng(37.9125, 69.7845)
        else -> null
    }
    val camera = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(center ?: LatLng(37.9125, 69.7845), 13f)
    }
    val markerState = remember(city) { center?.let { MarkerState(position = it) } }

    LaunchedEffect(city, center) {
        if (center != null) {
            markerState?.position = center
            camera.animate(
                update = CameraUpdateFactory.newLatLngZoom(center, 13f),
                durationMs = 700
            )
        }
    }

    Box(modifier.fillMaxSize()) {
        if (BuildConfig.MAPS_API_KEY_CONFIGURED) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = camera
            ) {
                if (center != null && markerState != null) {
                    Marker(
                        state = markerState,
                        title = city,
                        snippet = "Ориентир центра города"
                    )
                }
            }
            if (center == null) {
                Card(
                    Modifier.align(Alignment.TopCenter).padding(16.dp).fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Ocean.copy(alpha = .94f))
                ) {
                    Text(
                        "Для города $city пока не добавлены проверенные координаты. Карта доступна, но метка города не показана.",
                        Modifier.padding(14.dp),
                        color = Color.White
                    )
                }
            }
        } else {
            Card(
                Modifier.align(Alignment.Center).fillMaxWidth().padding(20.dp),
                colors = CardDefaults.cardColors(containerColor = Ocean)
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Map, contentDescription = null, tint = Cyan)
                    Text("Google Maps API key не подключён", color = Color.White, fontWeight = FontWeight.Bold)
                    Text(
                        "Добавь действительный ключ в GitHub → Settings → Secrets and variables → Actions с именем MAPS_API_KEY, включи Maps SDK for Android и проверь ограничения ключа для приложения com.tajapp.nativeapp.",
                        color = Color(0xFFB8CBD8),
                        fontSize = 13.sp
                    )
                }
            }
        }
        Card(
            Modifier.align(Alignment.BottomCenter).padding(16.dp).fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Ocean.copy(alpha = .94f))
        ) {
            Text("Карта • $city", Modifier.padding(16.dp), color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AddListingDialog(module: String, onDismiss: () -> Unit, onSave: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var extra by remember { mutableStateOf("") }
    val kindOptions = when (module) {
        "TAJ TAXI" -> listOf("Я таксист", "Компания такси", "Стоянка такси")
        "TAJ FOOD" -> listOf("Кофейня", "Ресторан", "Кафе / столовая")
        "TAJ DELIVERY" -> listOf("Курьер", "Служба доставки")
        "TAJ MARKET" -> listOf("Супермаркет", "Магазин", "Рынок")
        "TAJ FIT" -> listOf("Фитнес-клуб", "Спортзал", "Спортивная площадка")
        "TAJ SERVICES" -> listOf("Мастер", "Компания услуг", "Частный специалист")
        else -> listOf("Магазин", "Торговая точка")
    }
    var kind by remember { mutableStateOf(kindOptions.first()) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Добавить в $module") }, text = {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item { Text("Тип объявления", fontWeight = FontWeight.Bold) }
            items(kindOptions) { option ->
                FilterChip(selected = kind == option, onClick = { kind = option }, label = { Text(option) })
            }
            item { OutlinedTextField(title, { title = it }, label = { Text(if (module == "TAJ TAXI" && kind == "Я таксист") "Имя / номер автомобиля" else "Название") }, singleLine = true) }
            item { OutlinedTextField(address, { address = it }, label = { Text("Адрес / точка на карте") }) }
            item { OutlinedTextField(contact, { contact = it }, label = { Text("Телефон для связи") }, singleLine = true) }
            item { OutlinedTextField(extra, { extra = it }, label = { Text("Дополнительно (часы, меню, авто...)") }) }
            item { Text("После подключения сервера публикация будет отправляться на модерацию.", fontSize = 11.sp) }
        }
    }, confirmButton = { Button(onClick = onSave, enabled = title.isNotBlank() && address.isNotBlank()) { Text("Отправить") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } })
}

@Composable
private fun PaletteDialog(current: Palette, onPick: (Palette) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Готовые палитры") }, text = {
        Column {
            palettes.forEach { p ->
                Row(Modifier.fillMaxWidth().clickable { onPick(p) }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(28.dp).background(p.bg, CircleShape))
                    Spacer(Modifier.width(10.dp))
                    Text(p.name, Modifier.weight(1f))
                    Box(Modifier.size(24.dp).background(p.accent, CircleShape))
                    if (p.name == current.name) Icon(Icons.Default.Check, null, tint = p.accent)
                }
            }
            Text("Сбросить к Ocean Luxury можно выбором первой палитры.", fontSize = 11.sp)
        }
    }, confirmButton = { TextButton(onClick = onDismiss) { Text("Закрыть") } })
}
