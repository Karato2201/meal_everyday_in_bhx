package vn.mamcom.app

import android.animation.ValueAnimator
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalGroceryStore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sunny
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalIndication
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toSp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.intuit.sdp.R as SdpR
import com.intuit.ssp.R as SspR
import kotlinx.coroutines.delay
import soup.compose.material.motion.animation.MaterialFadeThrough
import soup.compose.material.motion.animation.MaterialSharedAxisX
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Green = Color(0xFF059669)
private val GreenDark = Color(0xFF065F46)
private val Amber = Color(0xFFD97706)
private val Ink = Color(0xFF0F172A)
private val Muted = Color(0xFF64748B)
private val LightBg = Color(0xFFF6F8F7)
private val DarkBg = Color(0xFF0A1210)
private val DarkSurface = Color(0xFF121A17)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = LightBg.toArgb()
        window.navigationBarColor = LightBg.toArgb()
        setContent { MamComApp() }
    }
}

@Composable
private fun MamComApp() {
    val context = LocalContext.current
    val controller = remember { MealController(context.applicationContext) }
    val reduceMotion = remember { Build.VERSION.SDK_INT >= 26 && !ValueAnimator.areAnimatorsEnabled() }
    var splash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) { delay(if (reduceMotion) 50 else 650); splash = false }

    val bg by animateColorAsState(if (controller.darkTheme) DarkBg else LightBg, tween(if (reduceMotion) 0 else 320), label = "theme-background")
    val surface by animateColorAsState(if (controller.darkTheme) DarkSurface else Color.White, tween(if (reduceMotion) 0 else 320), label = "theme-surface")
    val primary by animateColorAsState(if (controller.darkTheme) Color(0xFF34D399) else Green, tween(if (reduceMotion) 0 else 320), label = "theme-primary")
    val colors = if (controller.darkTheme) darkColorScheme(primary = primary, secondary = Color(0xFFFBBF24), background = bg, surface = surface, onBackground = Color(0xFFECFDF5), onSurface = Color(0xFFECFDF5), surfaceVariant = Color(0xFF17211D), onSurfaceVariant = Color(0xFFA8C0B8))
    else lightColorScheme(primary = primary, secondary = Amber, background = bg, surface = surface, onBackground = Ink, onSurface = Ink, surfaceVariant = Color(0xFFEFF4F1), onSurfaceVariant = Color(0xFF475569))

    SideEffect {
        val activity = context as? ComponentActivity
        activity?.window?.let { window ->
            window.statusBarColor = bg.toArgb()
            window.navigationBarColor = bg.toArgb()
            WindowCompat.getInsetsController(window, window.decorView).apply {
                isAppearanceLightStatusBars = !controller.darkTheme
                isAppearanceLightNavigationBars = !controller.darkTheme
            }
        }
    }

    MaterialTheme(colorScheme = colors) {
        if (splash) SplashMark(reduceMotion)
        else if (!controller.onboarded) SetupFlow(controller, reduceMotion)
        else MainShell(controller, reduceMotion)
    }
}

@Composable
private fun SplashMark(reduceMotion: Boolean) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.Center) {
        AnimatedVisibility(visible, enter = fadeIn(tween(if (reduceMotion) 0 else 380)) + scaleIn(initialScale = .88f, animationSpec = tween(if (reduceMotion) 0 else 420))) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(84.dp)) {
                    Image(painterResource(R.drawable.brand_logo), null, modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(24.dp)))
                }
                Spacer(Modifier.height(12.dp))
                Text("Mâm Cơm", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Dinh dưỡng mỗi ngày", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SetupFlow(c: MealController, reduceMotion: Boolean) {
    val headings = listOf("Ngân sách ăn uống", "Chọn thực phẩm", "Lịch và dinh dưỡng")
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (c.setupStep > 0) PressSurface(onClick = { c.setupStep-- }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant, minHeight = 52.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) { Icon(Icons.Filled.ArrowBack, null, modifier = Modifier.size(18.dp)); Text("Quay lại", modifier = Modifier.padding(start = 6.dp), fontWeight = FontWeight.SemiBold) }
                    }
                    PressSurface(onClick = {
                        if (c.setupStep < 2) c.setupStep++ else c.finishSetup()
                    }, modifier = Modifier.weight(2f), shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.primary, contentColor = Color.White, minHeight = 52.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            Text(if (c.setupStep < 2) "Tiếp tục" else "Tạo kế hoạch tuần", fontWeight = FontWeight.Bold)
                            Icon(if (c.setupStep < 2) Icons.Filled.ChevronRight else Icons.Filled.Check, null, modifier = Modifier.padding(start = 6.dp).size(19.dp))
                        }
                    }
                }
            }
        }
    ) { insets ->
        Box(Modifier.fillMaxSize().padding(insets), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.fillMaxHeight().widthIn(max = 640.dp)) {
                SetupHeader(c, headings[c.setupStep])
                Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(3) { idx ->
                        Box(Modifier.weight(1f).height(4.dp).clip(CircleShape).background(if (idx <= c.setupStep) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant))
                    }
                }
                if (!reduceMotion) {
                    MaterialSharedAxisX(targetState = c.setupStep, forward = true, slideDistance = 22.dp) { step ->
                        when (step) { 0 -> BudgetStep(c); 1 -> FoodPicker(c); else -> ScheduleStep(c) }
                    }
                } else {
                    when (c.setupStep) { 0 -> BudgetStep(c); 1 -> FoodPicker(c); else -> ScheduleStep(c) }
                }
            }
        }
    }
}

@Composable
private fun SetupHeader(c: MealController, title: String) {
    val side = dimensionResource(SdpR.dimen._16sdp)
    val titleSize = with(LocalDensity.current) { dimensionResource(SspR.dimen._18ssp).toSp() }
    Row(Modifier.fillMaxWidth().padding(horizontal = side, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(color = MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(13.dp), modifier = Modifier.size(42.dp)) {
            Image(painterResource(R.drawable.brand_logo), null, modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(13.dp)))
        }
        Column(Modifier.weight(1f).padding(start = 10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontSize = titleSize), fontWeight = FontWeight.Bold)
            Text("Bước ${c.setupStep + 1} trên 3", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        ThemeButton(c)
    }
}

@Composable
private fun BudgetStep(c: MealController) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 18.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Lên thực đơn vừa túi tiền", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Chia ngân sách cho cả tuần, rồi chọn món hợp khẩu vị.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            SectionCard {
                Text("Ngân sách mỗi tuần", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = NumberFormatInput(c.budget), onValueChange = { raw -> c.setBudget(raw.filter(Char::isDigit).toIntOrNull() ?: 0) }, label = { Text("Số tiền (₫)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), singleLine = true)
                Text("Khoảng ${c.money(c.budget / 7)} mỗi ngày", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
            }
        }
        item {
            SectionCard {
                Text("Số bữa chính mỗi ngày", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PressChip("2 bữa", c.mealsPerDay == 2, Modifier.weight(1f)) { c.setMealCount(2) }
                    PressChip("3 bữa", c.mealsPerDay == 3, Modifier.weight(1f)) { c.setMealCount(3) }
                }
                Text(if (c.mealsPerDay == 3) "Sáng · Trưa · Tối" else "Trưa · Tối", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
            }
        }
        item {
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Mood, null, tint = MaterialTheme.colorScheme.primary)
                    Text("Mâm Cơm ưu tiên món bạn đã chọn và cân đối dinh dưỡng.", modifier = Modifier.padding(start = 10.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

private fun NumberFormatInput(value: Int) = java.text.NumberFormat.getNumberInstance(Locale("vi", "VN")).format(value)

@Composable
private fun SectionCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), content = content)
    }
}

@Composable
private fun PressSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(14.dp),
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    minHeight: androidx.compose.ui.unit.Dp = 48.dp,
    border: BorderStroke? = null,
    content: @Composable () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) .965f else 1f, tween(105), label = "press-scale")
    Surface(
        modifier = modifier.heightIn(min = minHeight).graphicsLayer { scaleX = scale; scaleY = scale }
            .clickable(interactionSource = interaction, indication = LocalIndication.current, role = Role.Button, onClick = onClick),
        shape = shape, color = color, contentColor = contentColor, border = border
    ) { Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().heightIn(min = minHeight).padding(horizontal = 12.dp, vertical = 8.dp)) { content() } }
}

@Composable
private fun PressChip(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    PressSurface(onClick, modifier, RoundedCornerShape(12.dp), if (selected) MaterialTheme.colorScheme.primary.copy(alpha = .12f) else MaterialTheme.colorScheme.surfaceVariant,
        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, 48.dp,
        if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null) {
        Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun ThemeButton(c: MealController) {
    PressSurface(onClick = c::themeToggle, modifier = Modifier.size(48.dp), shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant, minHeight = 48.dp) {
        Icon(if (c.darkTheme) Icons.Filled.Sunny else Icons.Filled.DarkMode, contentDescription = if (c.darkTheme) "Chuyển sang sáng" else "Chuyển sang tối", tint = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun FoodPicker(c: MealController) {
    var sortMenu by remember { mutableStateOf(false) }
    var avoidExpanded by remember { mutableStateOf(false) }
    val selectedCategory = c.catalog.categories.firstOrNull { it.id == c.selectedCategory }
    val popular = c.catalog.popular[c.selectedCategory].orEmpty()
    val groupOrder = c.catalog.groups.flatMap { it.children }
    val orderedFoods = c.catalog.ingredients.filter { it.category == c.selectedCategory }.let { foods ->
        when (c.sortMode) {
            "az" -> foods.sortedBy { it.name.lowercase(Locale("vi")) }
            "selected" -> foods.sortedWith(compareByDescending<Food> { it.id in c.selected }.thenBy { it.name.lowercase(Locale("vi")) })
            else -> if (c.selectedCategory == "thit") foods.sortedBy { groupOrder.indexOf(it.id).let { index -> if (index < 0) Int.MAX_VALUE else index } }
                else foods.sortedBy { popular.indexOf(it.id).let { index -> if (index < 0) Int.MAX_VALUE else index } }
        }
    }.filter { c.search.isBlank() || it.name.contains(c.search, ignoreCase = true) }

    LaunchedEffect(Unit) { c.loadLiveCategories() }
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), contentPadding = PaddingValues(bottom = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(top = 6.dp)) {
                Text("Chọn món bạn thích", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("${c.selected.size} món đã chọn · mỗi nhóm có sắp xếp riêng", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                c.catalog.categories.forEach { category ->
                    PressChip(category.name, c.selectedCategory == category.id, onClick = {
                        c.selectedCategory = category.id; c.sortMode = "popular"; c.search = ""
                    })
                }
            }
        }
        item {
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(selectedCategory?.name ?: "Thực phẩm", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${orderedFoods.count { it.id in c.selected }} / ${c.catalog.ingredients.count { it.category == c.selectedCategory }} đã chọn", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Box {
                        PressSurface(onClick = { sortMenu = true }, modifier = Modifier.width(48.dp), shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                            Icon(Icons.Filled.FilterList, contentDescription = "Sắp xếp ${selectedCategory?.name}", tint = MaterialTheme.colorScheme.primary)
                        }
                        DropdownMenu(expanded = sortMenu, onDismissRequest = { sortMenu = false }) {
                            listOf("popular" to "Phổ biến", "selected" to "Đã chọn trước", "az" to "Tên A–Z").forEach { (mode, title) ->
                                DropdownMenuItemPress(title, c.sortMode == mode) { c.sortMode = mode; sortMenu = false }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = c.search, onValueChange = { c.search = it }, leadingIcon = { Icon(Icons.Filled.Search, null) }, placeholder = { Text("Tìm trong ${selectedCategory?.name ?: "thực phẩm"}") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(8.dp))
                if (c.selectedCategory == "thit" && c.sortMode == "popular" && c.search.isBlank()) {
                    c.catalog.groups.filter { group -> group.children.any { id -> c.catalog.ingredients.any { it.id == id } } }.forEach { group ->
                        val groupFoods = group.children.mapNotNull { id -> c.catalog.ingredients.find { it.id == id } }
                        if (groupFoods.isNotEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)) {
                                Text(group.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp)); Divider(Modifier.weight(1f))
                            }
                            groupFoods.forEach { food -> FoodLine(c, food) }
                        }
                    }
                } else if (orderedFoods.isEmpty()) {
                    Text("Không tìm thấy thực phẩm phù hợp.", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 12.dp))
                } else orderedFoods.forEach { FoodLine(c, it) }
            }
        }
        if (c.selectedCategory == "thit") {
            item { LiveBhxSection(c) }
        }
        item {
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Thực phẩm cần tránh", fontWeight = FontWeight.Bold)
                        Text("Món chứa các nguyên liệu này sẽ được bỏ qua", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    PressSurface(onClick = { avoidExpanded = !avoidExpanded }, modifier = Modifier.size(46.dp), shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                        Icon(if (avoidExpanded) Icons.Filled.Tune else Icons.Filled.MoreHoriz, "Mở lựa chọn tránh")
                    }
                }
                if (avoidExpanded) {
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        c.catalog.avoidGroups.keys.forEach { group -> PressChip(group, group in c.avoid) { c.toggleAvoid(group) } }
                    }
                }
            }
        }
    }
}

@Composable
private fun DropdownMenuItemPress(label: String, selected: Boolean, onClick: () -> Unit) {
    PressSurface(onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp), color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = .10f) else MaterialTheme.colorScheme.surface, minHeight = 44.dp) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, modifier = Modifier.weight(1f), fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
            if (selected) Icon(Icons.Filled.Check, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun FoodLine(c: MealController, food: Food) {
    val isSelected = food.id in c.selected
    PressSurface(onClick = { c.toggleFood(food.id) }, modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), shape = RoundedCornerShape(12.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = .09f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = .55f) else MaterialTheme.colorScheme.outlineVariant), minHeight = 48.dp) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.size(22.dp)) {
                if (isSelected) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.padding(4.dp))
            }
            Text(food.name, modifier = Modifier.weight(1f).padding(start = 10.dp), fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium)
            Text(c.money(food.price.toInt()) + "/kg", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun LiveBhxSection(c: MealController) {
    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(color = if (c.liveStatus == "offline") Color(0xFFEF4444) else Color(0xFF10B981), shape = CircleShape, modifier = Modifier.size(9.dp)) {}
            Column(Modifier.weight(1f).padding(start = 8.dp)) {
                Text("Từ Bách Hóa Xanh", fontWeight = FontWeight.Bold)
                Text(when (c.liveStatus) { "loading" -> "Đang tải danh mục…"; "products-loading" -> "Đang tải sản phẩm…"; "offline" -> "Đang ngoại tuyến"; else -> "Giá và sản phẩm trực tuyến" }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            PressSurface(onClick = c::reloadLiveCategories, modifier = Modifier.size(46.dp), shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                Icon(Icons.Filled.Refresh, "Tải lại BHX", tint = MaterialTheme.colorScheme.primary)
            }
        }
        if (c.liveCategories.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                c.liveCategories.forEach { category -> PressChip(category.name, category.id == c.activeBhxCategory) { c.selectLiveCategory(category.id) } }
            }
        }
        if (c.liveStatus == "loading" || (c.liveStatus == "products-loading" && c.liveProducts.isEmpty())) {
            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.Center) { CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp) }
        }
        if (c.liveError.isNotBlank()) Text(c.liveError, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
        if (c.liveProducts.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            c.liveProducts.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                    row.forEach { product -> BhxProductCard(c, product, Modifier.weight(1f)) }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            if (c.liveProducts.size < c.liveTotal) PressChip(if (c.liveStatus == "products-loading") "Đang tải…" else "Xem thêm ${c.liveProducts.size}/${c.liveTotal}", false, Modifier.fillMaxWidth()) {
                c.loadLiveProducts()
            }
        } else if (c.liveStatus == "offline") {
            Text("Mạng chưa kết nối được BHX. Danh sách mẫu phía trên vẫn dùng được.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
        }
    }
}

@Composable
private fun BhxProductCard(c: MealController, product: BhxProduct, modifier: Modifier = Modifier) {
    val picked = product.id in c.pickedBhx
    PressSurface(onClick = { c.toggleBhxPick(product.id) }, modifier = modifier, shape = RoundedCornerShape(12.dp),
        color = if (picked) MaterialTheme.colorScheme.primary.copy(alpha = .10f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (picked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant), minHeight = 86.dp) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(model = product.image, contentDescription = null, modifier = Modifier.size(44.dp).clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.surfaceVariant))
            Column(Modifier.weight(1f).padding(start = 8.dp)) {
                Text(product.name, style = MaterialTheme.typography.labelSmall, maxLines = 2, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(3.dp)); Text(c.money(product.price), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                if (product.unit.isNotBlank()) Text(product.unit, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            if (picked) Icon(Icons.Filled.Check, "Đã chọn", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun ScheduleStep(c: MealController) {
    val weekdays = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 18.dp), contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(top = 6.dp)) {
                Text("Cá nhân hóa thực đơn", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Chọn lịch ăn và mục tiêu năng lượng mỗi ngày.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            SectionCard {
                Text("Năng lượng mục tiêu", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = c.targetKcal.toString(), onValueChange = { c.setKcal(it.filter(Char::isDigit).toIntOrNull() ?: 2000) }, label = { Text("kcal mỗi ngày") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), singleLine = true)
                Text("Có thể thay đổi trong cài đặt sau này.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
            }
        }
        item {
            SectionCard {
                Text("Lịch các bữa trong tuần", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                weekdays.forEachIndexed { day, label ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(label, modifier = Modifier.width(28.dp), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        listOf("sang" to "Sáng", "trua" to "Trưa", "toi" to "Tối").forEach { (slot, title) ->
                            PressChip(title, c.hasMeal(day, slot), Modifier.weight(1f)) { c.toggleSchedule(day, slot) }
                        }
                    }
                }
            }
        }
        item {
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CalendarMonth, null, tint = MaterialTheme.colorScheme.primary)
                    Text("Thực đơn được tạo từ các món đã chọn, ngân sách và lịch ăn của bạn.", modifier = Modifier.padding(start = 10.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainShell(c: MealController, reduceMotion: Boolean) {
    var settingsOpen by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { if (c.liveStatus == "idle") c.loadLiveCategories() }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface, windowInsets = WindowInsets.navigationBars) {
                listOf("planner" to ("Kế hoạch" to Icons.Filled.Home), "grocery" to ("Đi chợ" to Icons.Filled.LocalGroceryStore), "recipes" to ("Món ăn" to Icons.Filled.MenuBook)).forEach { (id, info) ->
                    NavigationBarItem(selected = c.tab == id, onClick = { c.tab = id }, icon = { Icon(info.second, contentDescription = null) }, label = { Text(info.first) }, alwaysShowLabel = true)
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.fillMaxHeight().widthIn(max = 720.dp)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(12.dp), modifier = Modifier.size(38.dp)) {
                        Image(painterResource(R.drawable.brand_logo), null, modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)))
                    }
                    Column(Modifier.weight(1f).padding(start = 9.dp)) {
                        Text("Mâm Cơm", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${c.selected.size} món · ${c.money(c.budget)}/tuần", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    PressSurface(onClick = { settingsOpen = true }, modifier = Modifier.size(46.dp), shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                        Icon(Icons.Filled.Settings, "Cài đặt", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.width(4.dp)); ThemeButton(c)
                }
                if (!reduceMotion) {
                    MaterialFadeThrough(targetState = c.tab) { tab ->
                        when (tab) {
                            "planner" -> PlannerScreen(c)
                            "grocery" -> GroceryScreen(c)
                            else -> RecipeScreen(c)
                        }
                    }
                } else when (c.tab) {
                    "planner" -> PlannerScreen(c)
                    "grocery" -> GroceryScreen(c)
                    else -> RecipeScreen(c)
                }
            }
        }
    }
    if (settingsOpen) {
        AlertDialog(
            onDismissRequest = { settingsOpen = false },
            title = { Text("Cài đặt") },
            text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Ngân sách tuần: ${c.money(c.budget)}")
                OutlinedTextField(value = NumberFormatInput(c.budget), onValueChange = { c.setBudget(it.filter(Char::isDigit).toIntOrNull() ?: 0) }, label = { Text("Ngân sách mới (₫)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                Text("Mục tiêu: ${c.targetKcal} kcal mỗi ngày")
                OutlinedTextField(value = c.targetKcal.toString(), onValueChange = { c.setKcal(it.filter(Char::isDigit).toIntOrNull() ?: 2000) }, label = { Text("kcal mỗi ngày") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
            } },
            confirmButton = { TextButton(onClick = { c.makePlan(); settingsOpen = false }) { Text("Lưu và cập nhật") } }
        )
    }
    c.sheetRecipe?.let { recipe ->
        ModalBottomSheet(onDismissRequest = { c.sheetRecipe = null }, containerColor = MaterialTheme.colorScheme.surface) {
            RecipeDetail(c, recipe)
        }
    }
}

@Composable
private fun PlannerScreen(c: MealController) {
    val dates = List(7) { c.dateForDay(it) }
    val totals = c.plans[c.selectedDay].orEmpty().sumOf { it.kcal }
    val slots = c.plans[c.selectedDay].orEmpty()
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            PressSurface(onClick = { c.moveWeek(-1) }, modifier = Modifier.size(42.dp), shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) { Icon(Icons.Filled.ArrowBack, "Tuần trước") }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("${dates.first().format(DateTimeFormatter.ofPattern("d/M"))} – ${dates.last().format(DateTimeFormatter.ofPattern("d/M"))}", fontWeight = FontWeight.Bold)
                Text("Thực đơn 7 ngày", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            PressSurface(onClick = { c.moveWeek(1) }, modifier = Modifier.size(42.dp), shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) { Icon(Icons.Filled.ArrowForward, "Tuần sau") }
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            dates.forEachIndexed { index, date ->
                val dayNames = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
                PressSurface(onClick = { c.selectedDay = index }, modifier = Modifier.width(48.dp), shape = RoundedCornerShape(13.dp),
                    color = if (c.selectedDay == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    contentColor = if (c.selectedDay == index) Color.White else MaterialTheme.colorScheme.onSurface,
                    border = if (c.selectedDay == index) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), minHeight = 58.dp) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(dayNames[index], style = MaterialTheme.typography.labelSmall)
                        Text(date.dayOfMonth.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { DailySummary(c, totals) }
            if (slots.isEmpty()) item { SectionCard { Text("Chưa có bữa nào được bật cho ngày này.", color = MaterialTheme.colorScheme.onSurfaceVariant) } }
            items(slots, key = { it.slot }) { meal -> MealPlanCard(c, meal) }
            item { Text("Món phù hợp với ngân sách tuần của bạn · ${c.money(slots.sumOf { it.cost })}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

@Composable
private fun DailySummary(c: MealController, kcal: Int) {
    val protein = (c.targetKcal * .18 / 4).toInt()
    val carbs = (c.targetKcal * .57 / 4).toInt()
    val fat = (c.targetKcal * .25 / 9).toInt()
    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Năng lượng hôm nay", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("$kcal / ${c.targetKcal} kcal", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            Text("${(kcal * 100 / c.targetKcal.coerceAtLeast(1)).coerceAtMost(100)}%", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MacroTag("Đạm", "${protein}g", Color(0xFF0284C7), Modifier.weight(1f))
            MacroTag("Carb", "${carbs}g", Amber, Modifier.weight(1f))
            MacroTag("Béo", "${fat}g", Color(0xFFDC4562), Modifier.weight(1f))
        }
    }
}

@Composable
private fun MacroTag(title: String, value: String, tint: Color, modifier: Modifier) {
    Surface(modifier, color = tint.copy(alpha = .10f), shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.padding(9.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = tint)
        }
    }
}

@Composable
private fun MealPlanCard(c: MealController, meal: PlannedMeal) {
    val eaten = "${c.selectedDay}-${meal.slot}" in c.eaten
    val slotTitle = mapOf("sang" to "Bữa sáng", "trua" to "Bữa trưa", "toi" to "Bữa tối")[meal.slot] ?: meal.slot
    Surface(shape = RoundedCornerShape(17.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = MaterialTheme.colorScheme.primary.copy(alpha = .11f), shape = RoundedCornerShape(8.dp)) { Text(slotTitle, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)) }
                Spacer(Modifier.weight(1f))
                Text("${meal.kcal} kcal", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            }
            PressSurface(onClick = { c.sheetRecipe = meal.recipe }, modifier = Modifier.fillMaxWidth().padding(top = 10.dp), shape = RoundedCornerShape(11.dp), color = MaterialTheme.colorScheme.surfaceVariant, minHeight = 54.dp) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(meal.recipe.name, fontWeight = FontWeight.Bold)
                        Text("${meal.recipe.minutes} phút · ${c.money(meal.cost)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Filled.ChevronRight, null, tint = MaterialTheme.colorScheme.primary)
                }
            }
            PressChip(if (eaten) "Đã ăn" else "Đánh dấu đã ăn", eaten, Modifier.fillMaxWidth().padding(top = 8.dp)) { c.toggleEaten(c.selectedDay, meal.slot) }
        }
    }
}

@Composable
private fun GroceryScreen(c: MealController) {
    val groceries = c.grocery().entries.sortedBy { it.key.name }
    val selectedBhxProducts = c.liveProducts.filter { it.id in c.pickedBhx }
    val bought = groceries.count { it.key.id in c.checkedGroceries }
    val total = groceries.sumOf { (food, grams) -> food.price * grams / 1000.0 }.toInt()
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(bottom = 4.dp)) {
                Text("Danh sách đi chợ", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("${groceries.size} nguyên liệu · $bought đã mua · khoảng ${c.money(total)}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                c.catalog.categories.forEach { category ->
                    val count = groceries.count { it.key.category == category.id }
                    PressChip("${category.name} · $count", false) { c.selectedCategory = category.id }
                }
            }
        }
        if (selectedBhxProducts.isNotEmpty()) item {
            SectionCard {
                Text("Sản phẩm BHX đã chọn · ${selectedBhxProducts.size}", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                selectedBhxProducts.forEach { product -> BhxProductCard(c, product, Modifier.fillMaxWidth()) }
            }
        }
        items(groceries, key = { it.key.id }) { (food, grams) ->
            val checked = food.id in c.checkedGroceries
            PressSurface(onClick = { c.toggleChecked(food.id) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = if (checked) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), minHeight = 56.dp) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(7.dp), color = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.size(23.dp)) {
                        if (checked) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.padding(4.dp))
                    }
                    Column(Modifier.weight(1f).padding(start = 10.dp)) {
                        Text(food.name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(if (food.unitGrams > 0) "${(grams / food.unitGrams).let { kotlin.math.round(it * 10) / 10 }} ${food.unit}" else "${grams.toInt()} g", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(c.money((food.price * grams / 1000.0).toInt()), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }
        }
        if (groceries.isEmpty()) item { SectionCard { Text("Danh sách sẽ xuất hiện sau khi bạn tạo kế hoạch tuần.", color = MaterialTheme.colorScheme.onSurfaceVariant) } }
        item { Text("Giá nguyên liệu là mức tham khảo từ bộ dữ liệu mẫu.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

@Composable
private fun RecipeScreen(c: MealController) {
    var onlyFavorites by remember { mutableStateOf(false) }
    val recipes = c.catalog.recipes.filter { recipe ->
        (!onlyFavorites || recipe.id in c.favorites) && (c.searchRecipes.isBlank() || recipe.name.contains(c.searchRecipes, true) || recipe.tags.any { it.contains(c.searchRecipes, true) })
    }
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), contentPadding = PaddingValues(top = 8.dp, bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Món ăn", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("${recipes.size} công thức · nguyên liệu và cách nấu", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            OutlinedTextField(value = c.searchRecipes, onValueChange = { c.searchRecipes = it }, leadingIcon = { Icon(Icons.Filled.Search, null) }, placeholder = { Text("Tìm món ăn") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        }
        item { PressChip(if (onlyFavorites) "Đang xem món đã lưu" else "Món đã lưu", onlyFavorites, Modifier.fillMaxWidth()) { onlyFavorites = !onlyFavorites } }
        items(recipes, key = { it.id }) { recipe ->
            val nutrition = c.nutrition(recipe)
            Surface(shape = RoundedCornerShape(15.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PressSurface(onClick = { c.sheetRecipe = recipe }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(11.dp), color = MaterialTheme.colorScheme.surfaceVariant, minHeight = 58.dp) {
                            Column(Modifier.fillMaxWidth()) {
                                Text(recipe.name, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text("${recipe.minutes} phút · ${nutrition[0].toInt()} kcal · ${c.money(nutrition[4].toInt())}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        PressSurface(onClick = { c.toggleFavorite(recipe.id) }, modifier = Modifier.padding(start = 7.dp).size(48.dp), shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                            Icon(if (recipe.id in c.favorites) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, if (recipe.id in c.favorites) "Bỏ lưu món" else "Lưu món", tint = if (recipe.id in c.favorites) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Row(Modifier.horizontalScroll(rememberScrollState()).padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        recipe.tags.take(3).forEach { tag -> Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = .09f)) { Text(tag, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) } }
                    }
                }
            }
        }
        item {
            if (c.liveCategories.isEmpty()) {
                PressSurface(onClick = c::loadLiveCategories, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(15.dp), color = MaterialTheme.colorScheme.surfaceVariant, minHeight = 52.dp) {
                    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.LocalGroceryStore, null, tint = MaterialTheme.colorScheme.primary); Text("Xem thực phẩm BHX trực tiếp", modifier = Modifier.padding(start = 8.dp), fontWeight = FontWeight.SemiBold) }
                }
            } else LiveBhxSection(c)
        }
        if (recipes.isEmpty()) item { Text("Không tìm thấy món phù hợp.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

@Composable
private fun RecipeDetail(c: MealController, recipe: Recipe) {
    val nutrition = c.nutrition(recipe)
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(recipe.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("${recipe.minutes} phút · ${nutrition[0].toInt()} kcal · ${c.money(nutrition[4].toInt())}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MacroTag("Đạm", "${nutrition[1].toInt()}g", Color(0xFF0284C7), Modifier.weight(1f))
            MacroTag("Carb", "${nutrition[2].toInt()}g", Amber, Modifier.weight(1f))
            MacroTag("Béo", "${nutrition[3].toInt()}g", Color(0xFFDC4562), Modifier.weight(1f))
        }
        Text("Nguyên liệu", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        recipe.ingredients.forEach { (id, grams) ->
            val food = c.catalog.ingredients.find { it.id == id }
            if (food != null) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(food.name, modifier = Modifier.weight(1f))
                Text("${grams.toInt()} g", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Text("Cách làm", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        recipe.steps.forEachIndexed { index, step ->
            Row(verticalAlignment = Alignment.Top) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary.copy(alpha = .12f), modifier = Modifier.size(25.dp)) { Box(contentAlignment = Alignment.Center) { Text("${index + 1}", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold) } }
                Text(step, modifier = Modifier.weight(1f).padding(start = 9.dp))
            }
        }
        PressChip(if (recipe.id in c.favorites) "Đã lưu món" else "Lưu công thức", recipe.id in c.favorites, Modifier.fillMaxWidth()) { c.toggleFavorite(recipe.id) }
    }
}
