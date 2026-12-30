package io.github.trafficdex.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource as tr
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private val lime = Color(0xffd2fc75)
private val mint = Color(0xffb4eddf)
private val bg = Color(0xff101917)
private val panel = Color(0xff1d302b)

@Composable
private fun label(p: Profile) =
    tr(
        when (p.type) {
            3,
            4 -> R.string.bike
            6 -> R.string.bus
            7,
            8 -> R.string.truck
            9 -> R.string.trailer
            10 -> R.string.special
            11 -> R.string.tram
            15 -> R.string.lights
            else ->
                when (p.length) {
                    42 -> R.string.compact
                    47,
                    51 -> R.string.van
                    else -> R.string.car
                }
        }
    )

@Composable private fun speed(raw: Int) = tr(R.string.speed, (raw * 0.036).roundToInt())

@Composable
private fun Title(name: String) = Text(name, fontWeight = FontWeight.Bold, fontSize = 23.sp)

@Composable
private fun CardArt(item: Find, count: Int?, modifier: Modifier, select: () -> Unit) {
    val p = item.profile
    Surface(
        modifier.clickable(onClick = select),
        color = if (count == null) mint else panel,
        contentColor = if (count == null) bg else Color.White,
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (count != null) Text("$count ×", color = lime)
            else Text(tr(R.string.sighting, item.id))
            Text(
                item.model ?: label(p),
                fontWeight = FontWeight.Bold,
                fontSize = if (count == null) 26.sp else 17.sp,
            )
            Artwork(p, item.model, Modifier.fillMaxWidth())
            if (p.length != null && p.width != null)
                Text(tr(R.string.measures, p.length / 10.0, p.width / 10.0))
            item.peak?.let { Text(speed(it), fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun Choices(item: Find, pick: (String?) -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Title(tr(R.string.choose))
        Text(tr(R.string.choice_hint))
        item.profile.models.forEach { model ->
            Surface(
                Modifier.fillMaxWidth().clickable { pick(model) },
                shape = RoundedCornerShape(12.dp),
                color = panel,
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Artwork(item.profile, model, Modifier.width(100.dp))
                    Text(model, Modifier.padding(start = 10.dp), fontWeight = FontWeight.Bold)
                }
            }
        }
        Button({ pick(null) }, Modifier.fillMaxWidth()) { Text(tr(R.string.group)) }
    }
}

private val destinationIcons =
    listOf(R.drawable.nav_tour, R.drawable.nav_album, R.drawable.nav_awards, R.drawable.nav_records)

@Composable
private fun DexNavigationBar(tabs: Array<String>, current: Int, navigate: (Int) -> Unit) {
    NavigationBar(containerColor = panel, tonalElevation = 0.dp) {
        tabs.forEachIndexed { index, title ->
            NavigationBarItem(
                selected = current == index,
                onClick = { navigate(index) },
                icon = {
                    Icon(
                        painter = painterResource(destinationIcons[index]),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                    )
                },
                label = { Text(title) },
                colors =
                    NavigationBarItemDefaults.colors(
                        selectedIconColor = bg,
                        selectedTextColor = lime,
                        indicatorColor = lime,
                        unselectedIconColor = mint,
                        unselectedTextColor = Color(0xffc1d0ca),
                    ),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DexScreen(
    link: Link,
    live: Summary,
    connect: (Mode) -> Unit,
    stop: () -> Unit,
    confirm: (Find, String?) -> Unit,
    clear: () -> Unit,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var demo by remember { mutableStateOf<List<Find>?>(null) }
    val state = demo?.let { Summary(it) } ?: live
    var selected by remember { mutableStateOf<Find?>(null) }
    var dialog by remember { mutableIntStateOf(0) }
    val tabs = stringArrayResource(R.array.pages)
    val scope = rememberCoroutineScope()
    val liveScroll = List(tabs.size) { rememberLazyListState() }
    // Demo positions disappear on exit, while real album positions survive tab changes.
    val positions =
        if (demo == null) liveScroll else remember { List(tabs.size) { LazyListState() } }
    val scroll = positions[tab]
    BackHandler(enabled = tab != 0 && selected == null && dialog == 0) { tab = 0 }
    val awards = stringArrayResource(R.array.awards)
    val rules = stringArrayResource(R.array.rules)

    fun choose(item: Find, name: String?) {
        val samples = demo
        if (samples != null) demo = samples.map { if (it.id == item.id) it.confirm(name) else it }
        else confirm(item, name)
        selected = null
    }

    MaterialTheme(
        colorScheme =
            darkColorScheme(
                primary = lime,
                onPrimary = bg,
                background = bg,
                surface = panel,
                onSurface = Color.White,
            )
    ) {
        Scaffold(
            containerColor = bg,
            contentColor = Color.White,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                DexNavigationBar(tabs, tab) { destination ->
                    if (tab == destination) scope.launch { scroll.animateScrollToItem(0) }
                    else tab = destination
                }
            },
        ) { insets ->
            Column(
                Modifier.fillMaxSize()
                    .padding(insets)
                    .consumeWindowInsets(insets)
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Title(tr(R.string.app_name))
                    Spacer(Modifier.weight(1f))
                    if (demo == null) Text(tr(R.string.local), color = lime, fontSize = 12.sp)
                    else
                        TextButton({
                            demo = null
                            tab = 0
                        }) {
                            Text(tr(R.string.exit_demo))
                        }
                }
                if (demo != null) Text(tr(R.string.demo_status), color = mint)
                key(tab, demo != null) {
                    LazyColumn(
                        Modifier.fillMaxSize(),
                        state = scroll,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 14.dp),
                    ) {
                        when (tab) {
                            0 -> {
                                if (demo == null)
                                    item {
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(tr(link.message), fontWeight = FontWeight.Bold)
                                            Text(
                                                tr(R.string.frames, link.frames, link.errors),
                                                color = mint,
                                            )
                                            if (link.busy)
                                                Button(stop, Modifier.fillMaxWidth()) {
                                                    Text(tr(R.string.stop))
                                                }
                                            else {
                                                Row(
                                                    horizontalArrangement =
                                                        Arrangement.spacedBy(10.dp)
                                                ) {
                                                    Button(
                                                        { connect(Mode.BLE) },
                                                        Modifier.weight(1f),
                                                    ) {
                                                        Text(tr(R.string.ble))
                                                    }
                                                    OutlinedButton(
                                                        { connect(Mode.USB) },
                                                        Modifier.weight(1f),
                                                    ) {
                                                        Text(tr(R.string.usb))
                                                    }
                                                }
                                                Row(
                                                    Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                ) {
                                                    TextButton({ dialog = 1 }) {
                                                        Text(tr(R.string.pair))
                                                    }
                                                    TextButton({ demo = Demo.items.take(1) }) {
                                                        Text(tr(R.string.demo))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                val latest = state.finds.firstOrNull()
                                if (latest == null) item { Text(tr(R.string.empty)) }
                                else {
                                    item {
                                        CardArt(latest, null, Modifier.fillMaxWidth()) {
                                            selected = latest
                                        }
                                    }
                                    if (latest.profile.models.isNotEmpty())
                                        item { Choices(latest) { choose(latest, it) } }
                                    if (demo != null)
                                        item {
                                            Button(
                                                {
                                                    val n = state.finds.size
                                                    if (n < Demo.items.size)
                                                        demo = listOf(Demo.items[n]) + state.finds
                                                    else tab = 1
                                                },
                                                Modifier.fillMaxWidth(),
                                            ) {
                                                Text(
                                                    if (state.finds.size < Demo.items.size)
                                                        tr(R.string.next)
                                                    else tabs[1]
                                                )
                                            }
                                        }
                                }
                                item { Text(tr(R.string.sounds), color = Color.LightGray) }
                            }
                            1 -> {
                                item {
                                    Title(tr(R.string.all))
                                    Text(tr(R.string.found, state.finds.size, state.profiles))
                                }
                                items(state.groups.values.chunked(2)) { row ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        row.forEach { group ->
                                            CardArt(
                                                group.first(),
                                                group.size,
                                                Modifier.weight(1f),
                                            ) {
                                                selected = group.first()
                                            }
                                        }
                                        if (row.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                                item { Title(tr(R.string.recent)) }
                                items(state.finds, key = { it.id }) { f ->
                                    Row(
                                        Modifier.fillMaxWidth()
                                            .clickable { selected = f }
                                            .padding(vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Artwork(f.profile, f.model, Modifier.width(74.dp))
                                        Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                                            Text(
                                                f.model ?: label(f.profile),
                                                fontWeight = FontWeight.Bold,
                                            )
                                            Text(tr(R.string.sighting, f.id), color = mint)
                                        }
                                        f.peak?.let { Text(speed(it)) }
                                    }
                                }
                                if (!link.busy && demo == null && state.finds.isNotEmpty())
                                    item { TextButton({ dialog = 2 }) { Text(tr(R.string.clear)) } }
                            }
                            2 -> {
                                item { Title(tr(R.string.badge)) }
                                itemsIndexed(state.progress) { i, (n, target) ->
                                    Surface(shape = RoundedCornerShape(16.dp)) {
                                        Column(
                                            Modifier.fillMaxWidth().padding(18.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Text(
                                                (if (n >= target) "★ " else "☆ ") + awards[i],
                                                color = lime,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 19.sp,
                                            )
                                            Text(rules[i] + " · " + minOf(n, target) + "/" + target)
                                            LinearProgressIndicator(
                                                progress = { minOf(n, target).toFloat() / target },
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                        }
                                    }
                                }
                            }
                            3 -> {
                                item {
                                    Title(tr(R.string.stats))
                                    Text(tr(R.string.found, state.finds.size, state.profiles))
                                }
                                val best = state.rankings.firstOrNull()?.peak
                                if (best != null)
                                    item {
                                        Text(
                                            speed(best),
                                            color = lime,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 40.sp,
                                        )
                                    }
                                items(state.rankings) { f ->
                                    val value = requireNotNull(f.peak)
                                    Text((f.model ?: label(f.profile)) + " · " + speed(value))
                                    LinearProgressIndicator(
                                        progress = { value.toFloat() / maxOf(1, best ?: 0) },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                item { Text(tr(R.string.stats_note)) }
                            }
                        }
                    }
                }
            }
        }
        selected?.let { f ->
            ModalBottomSheet(onDismissRequest = { selected = null }) {
                Column(Modifier.verticalScroll(rememberScrollState()).padding(14.dp)) {
                    CardArt(f, null, Modifier.fillMaxWidth()) {}
                    if (f.profile.models.isNotEmpty()) Choices(f) { choose(f, it) }
                    TextButton({ selected = null }) { Text(tr(R.string.done)) }
                }
            }
        }
        if (dialog != 0)
            AlertDialog(
                onDismissRequest = { dialog = 0 },
                text = { Text(tr(if (dialog == 1) R.string.pair_hint else R.string.confirm)) },
                confirmButton = {
                    TextButton({
                        if (dialog == 1) connect(Mode.PAIR) else clear()
                        dialog = 0
                    }) {
                        Text(tr(if (dialog == 1) R.string.pair else R.string.clear))
                    }
                },
                dismissButton = { TextButton({ dialog = 0 }) { Text(tr(R.string.cancel)) } },
            )
    }
}
