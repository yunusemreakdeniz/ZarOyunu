package io.github.yunusemreakdeniz.zaroyunu

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ZarApp() }
    }
}

private enum class Screen { HOME, FREE, SETUP, RACE }

@Composable
fun ZarApp() {
    val dark = isSystemInDarkTheme()
    val scheme = if (dark) {
        darkColorScheme(primary = Color(0xFFFFB74D), background = Color(0xFF101018), surface = Color(0xFF101018))
    } else {
        lightColorScheme(primary = Color(0xFFE65100), background = Color(0xFFFFF8F0), surface = Color(0xFFFFF8F0))
    }
    MaterialTheme(colorScheme = scheme) {
        Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
            var screen by rememberSaveable { mutableStateOf(Screen.HOME) }
            var race by remember { mutableStateOf<DiceRace?>(null) }
            BackHandler(enabled = screen != Screen.HOME) {
                screen = if (screen == Screen.RACE) Screen.SETUP else Screen.HOME
            }
            Box(Modifier.systemBarsPadding()) {
                when (screen) {
                    Screen.HOME -> HomeScreen(onFree = { screen = Screen.FREE }, onRace = { screen = Screen.SETUP })
                    Screen.FREE -> FreeScreen(onBack = { screen = Screen.HOME })
                    Screen.SETUP -> SetupScreen(onBack = { screen = Screen.HOME }, onStart = { race = it; screen = Screen.RACE })
                    Screen.RACE -> race?.let { start -> RaceScreen(start, onBack = { screen = Screen.SETUP }) }
                        ?: run { screen = Screen.SETUP }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(onFree: () -> Unit, onRace: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Die(5, Color(DICE_COLORS[0]), 0, size = 72.dp)
            Die(3, Color(DICE_COLORS[1]), 0, size = 72.dp)
            Die(6, Color(DICE_COLORS[2]), 0, size = 72.dp)
        }
        Spacer(Modifier.height(24.dp))
        Text(stringResource(R.string.app_name), fontSize = 40.sp, fontWeight = FontWeight.Black)
        Text(
            stringResource(R.string.tagline),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(36.dp))
        ModeCard(Icons.Filled.Casino, Color(DICE_COLORS[1]), R.string.mode_free, R.string.mode_free_body, onFree)
        Spacer(Modifier.height(14.dp))
        ModeCard(Icons.Filled.Groups, Color(DICE_COLORS[0]), R.string.mode_race, R.string.mode_race_body, onRace)
    }
}

@Composable
private fun ModeCard(icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, title: Int, body: Int, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(22.dp), color = color, contentColor = Color.White, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(40.dp))
            Column {
                Text(stringResource(title), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(body), style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f))
            }
        }
    }
}

@Composable
private fun TopBar(title: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(8.dp)) {
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back)) }
        Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}

// ---- Free rolling ------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FreeScreen(onBack: () -> Unit) {
    var dice by remember { mutableStateOf(FreeDice()) }
    var rollKey by remember { mutableIntStateOf(0) }
    val haptics = LocalHapticFeedback.current
    fun roll() {
        dice = dice.roll()
        rollKey++
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }
    ShakeToRoll(enabled = true) { roll() }
    Column(Modifier.fillMaxSize()) {
        TopBar(stringResource(R.string.mode_free), onBack)
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                dice.faces.forEachIndexed { i, face ->
                    Die(
                        value = face,
                        color = Color(DICE_COLORS[i % DICE_COLORS.size]),
                        rollKey = rollKey,
                        size = if (dice.faces.size <= 2) 120.dp else 92.dp,
                        held = i in dice.held,
                        onClick = { dice = dice.toggleHold(i) },
                    )
                }
            }
            Spacer(Modifier.height(28.dp))
            Text(stringResource(R.string.total, dice.sum), fontSize = 34.sp, fontWeight = FontWeight.Black)
            Text(stringResource(R.string.hold_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (dice.history.size > 1) {
                Spacer(Modifier.height(14.dp))
                Text(
                    dice.history.drop(1).joinToString("   ") { it.sum().toString() },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(stringResource(R.string.dice_count), modifier = Modifier.weight(1f))
            Stepper(dice.faces.size, 1..6) { dice = dice.withCount(it) }
        }
        Button(
            onClick = ::roll,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth().padding(20.dp).height(64.dp),
        ) { Text(stringResource(R.string.roll), fontSize = 22.sp, fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun Stepper(value: Int, range: IntRange, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { onChange(value - 1) }, enabled = value > range.first) { Icon(Icons.Filled.Remove, contentDescription = stringResource(R.string.less)) }
        Text("$value", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(32.dp), textAlign = TextAlign.Center)
        IconButton(onClick = { onChange(value + 1) }, enabled = value < range.last) { Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.more)) }
    }
}

// ---- Race setup ---------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SetupScreen(onBack: () -> Unit, onStart: (DiceRace) -> Unit) {
    val defaultName = stringResource(R.string.player_n)
    val names = remember { mutableStateListOf(defaultName.format(1), defaultName.format(2)) }
    var vsBot by rememberSaveable { mutableStateOf(true) }
    var target by rememberSaveable { mutableIntStateOf(100) }
    var diceCount by rememberSaveable { mutableIntStateOf(2) }
    val botName = stringResource(R.string.computer)
    Column(Modifier.fillMaxSize()) {
        TopBar(stringResource(R.string.mode_race), onBack)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(stringResource(R.string.rules), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.players), fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Stepper(names.size, 1..6) { n ->
                    while (names.size < n) names.add(defaultName.format(names.size + 1))
                    while (names.size > n) names.removeAt(names.lastIndex)
                }
            }
            names.forEachIndexed { i, name ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(28.dp).background(Color(DICE_COLORS[i]), CircleShape))
                    OutlinedTextField(value = name, onValueChange = { names[i] = it.take(16) }, singleLine = true, modifier = Modifier.weight(1f))
                }
            }
            if (names.size == 1) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.vs_computer), fontWeight = FontWeight.Bold)
                        Text(
                            stringResource(if (vsBot) R.string.vs_computer_on else R.string.vs_computer_off),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(checked = vsBot, onCheckedChange = { vsBot = it })
                }
            }
            Text(stringResource(R.string.target), fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(50, 100, 200).forEach { t -> FilterChip(selected = target == t, onClick = { target = t }, label = { Text("$t") }) }
            }
            Text(stringResource(R.string.dice_per_roll), fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1, 2).forEach { d -> FilterChip(selected = diceCount == d, onClick = { diceCount = d }, label = { Text(stringResource(if (d == 1) R.string.one_die else R.string.two_dice)) }) }
            }
        }
        Button(
            onClick = {
                val players = names.mapIndexed { i, n -> Player(n.ifBlank { defaultName.format(i + 1) }, DICE_COLORS[i]) }.toMutableList()
                if (players.size == 1 && vsBot) players += Player(botName, DICE_COLORS[1], isBot = true)
                onStart(DiceRace(players = players, target = target, diceCount = diceCount))
            },
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth().padding(20.dp).height(60.dp),
        ) { Text(stringResource(R.string.start), fontSize = 20.sp, fontWeight = FontWeight.Bold) }
    }
}

// ---- The race --------------------------------------------------------------------------

@Composable
private fun RaceScreen(start: DiceRace, onBack: () -> Unit) {
    var game by remember(start) { mutableStateOf(start) }
    var rollKey by remember { mutableIntStateOf(0) }
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current
    fun roll() {
        game = game.roll()
        rollKey++
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }
    // The computer plays its turn on its own, a beat at a time so it can be followed.
    LaunchedEffect(game.current, game.turnPoints, game.winner, game.players.size) {
        if (game.winner == null && game.player.isBot) {
            delay(900)
            if (game.botShouldBank() && game.turnPoints > 0) game = game.bank() else roll()
        }
    }
    val humanTurn = game.winner == null && !game.player.isBot
    ShakeToRoll(enabled = humanTurn) { roll() }
    val accent by animateColorAsState(Color(game.player.color), label = "turn colour")

    Column(Modifier.fillMaxSize()) {
        TopBar(stringResource(R.string.mode_race), onBack)
        // Scoreboard: everyone's saved total, the current player highlighted.
        Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            game.players.forEachIndexed { i, p ->
                val active = i == game.current && game.winner == null
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (active) Color(p.color).copy(alpha = 0.16f) else Color.Transparent, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Box(Modifier.size(14.dp).background(Color(p.color), CircleShape))
                    Text(p.name, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal, modifier = Modifier.padding(start = 10.dp).weight(1f))
                    if (game.winner == i) Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = Color(0xFFFFB300))
                    Text("${p.total} / ${game.target}", fontWeight = FontWeight.Bold)
                }
            }
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            val winner = game.winner
            if (winner != null) {
                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(96.dp))
                Text(stringResource(R.string.winner, game.players[winner].name), fontSize = 30.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                if (game.solo) {
                    val best = remember(winner) { saveBest(context, game) }
                    Text(stringResource(R.string.solo_turns, game.turns, best), textAlign = TextAlign.Center)
                }
                Spacer(Modifier.height(20.dp))
                FilledTonalButton(onClick = {
                    game = start.copy(players = start.players.map { it.copy(total = 0) })
                    rollKey = 0
                }) { Text(stringResource(R.string.play_again)) }
                return@Column
            }
            Text(stringResource(R.string.turn_of, game.player.name), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = accent)
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                val faces = game.lastRoll.ifEmpty { List(game.diceCount) { 6 } }
                faces.forEachIndexed { i, f -> Die(f, if (game.diceCount == 1) accent else Color(DICE_COLORS[(game.current + i) % DICE_COLORS.size]), rollKey, size = 112.dp) }
            }
            Spacer(Modifier.height(18.dp))
            val message = when (game.outcome) {
                RollOutcome.BUST -> stringResource(R.string.bust)
                RollOutcome.WIPED -> stringResource(R.string.wiped)
                else -> stringResource(R.string.turn_points, game.turnPoints)
            }
            Text(message, fontSize = 20.sp, textAlign = TextAlign.Center)
            if (game.solo) Text(stringResource(R.string.turn_count, game.turns), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (game.winner == null) {
            Row(Modifier.padding(20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { game = game.bank() },
                    enabled = humanTurn && game.turnPoints > 0,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.weight(1f).height(64.dp),
                ) { Text(stringResource(R.string.bank), fontSize = 18.sp, fontWeight = FontWeight.Bold) }
                Button(
                    onClick = ::roll,
                    enabled = humanTurn,
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.weight(1.4f).height(64.dp),
                ) { Text(stringResource(R.string.roll), fontSize = 22.sp, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

/** Solo record: fewest turns to reach each target. Returns the best so far. */
private fun saveBest(context: Context, game: DiceRace): Int {
    val prefs = context.getSharedPreferences("zar", Context.MODE_PRIVATE)
    val key = "best_${game.target}_${game.diceCount}"
    val best = prefs.getInt(key, Int.MAX_VALUE).coerceAtMost(game.turns)
    prefs.edit().putInt(key, best).apply()
    return best
}
