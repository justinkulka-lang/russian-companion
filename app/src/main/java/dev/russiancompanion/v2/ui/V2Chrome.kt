package dev.russiancompanion.v2.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.PaddingValues
import dev.russiancompanion.v2.curriculum.V2Letter

/** Horizontal inset inside every scroll clip so the first glyph is not shaved off. */
internal val V2ContentInset = 24.dp

internal val LocalV2PersistenceStatus = staticCompositionLocalOf { "" }

@Composable
internal fun V2Scaffold(
    title: String,
    tab: V2Tab?,
    onTab: (V2Tab) -> Unit,
    onBack: (() -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    contentModifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    V2AdaptiveScaffold(title, tab, onTab, onBack, footer) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = V2ContentInset, vertical = 12.dp)
                .then(contentModifier)
                .semantics { testTag = "v2-content" },
        ) {
            val persistenceStatus = LocalV2PersistenceStatus.current
            if (persistenceStatus.isNotEmpty()) {
                Text(
                    persistenceStatus,
                    modifier = Modifier.semantics { testTag = "v2-persistence-state" },
                )
                Spacer(Modifier.height(8.dp))
            }
            content()
        }
    }
}

@Composable
internal fun V2LazyScaffold(
    title: String,
    tab: V2Tab?,
    onTab: (V2Tab) -> Unit,
    onBack: (() -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    content: LazyListScope.() -> Unit,
) {
    V2AdaptiveScaffold(title, tab, onTab, onBack, footer) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().semantics { testTag = "v2-content" },
            contentPadding = PaddingValues(horizontal = V2ContentInset, vertical = 8.dp),
            content = content,
        )
    }
}

@Composable
private fun V2AdaptiveScaffold(
    title: String,
    tab: V2Tab?,
    onTab: (V2Tab) -> Unit,
    onBack: (() -> Unit)?,
    footer: (@Composable () -> Unit)?,
    content: @Composable () -> Unit,
) {
    BoxWithConstraints(
        Modifier.fillMaxSize()
            // Own safe drawing and keyboard insets once; child bars keep zero insets.
            .windowInsetsPadding(WindowInsets.safeDrawing.union(WindowInsets.ime)),
    ) {
        val expanded = maxWidth >= 600.dp
        Scaffold(
            modifier = Modifier.fillMaxSize().semantics { testTag = "v2-scaffold" },
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = { V2TopBar(title = title, onBack = onBack) },
            bottomBar = {
                Column(Modifier.padding(horizontal = V2ContentInset)) {
                    footer?.invoke()
                    if (tab != null && !expanded) V2BottomBar(tab = tab, onTab = onTab)
                }
            },
        ) { padding ->
            Row(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
                if (tab != null && expanded) V2ExpandedNavigation(tab, onTab)
                Box(Modifier.weight(1f), contentAlignment = Alignment.TopCenter) {
                    Box(Modifier.widthIn(max = 840.dp).fillMaxWidth()) { content() }
                }
            }
        }
    }
}

@Composable
private fun V2ExpandedNavigation(tab: V2Tab, onTab: (V2Tab) -> Unit) {
    NavigationRail(
        modifier = Modifier.semantics { testTag = "v2-navigation-rail" },
        containerColor = MaterialTheme.colorScheme.surface,
        windowInsets = WindowInsets(0, 0, 0, 0),
    ) {
        V2Tab.entries.forEach { destination ->
            NavigationRailItem(
                selected = destination == tab,
                onClick = { onTab(destination) },
                icon = { Icon(destination.icon, contentDescription = null) },
                label = { Text(destination.label) },
                modifier = Modifier.heightIn(min = 48.dp).semantics { role = Role.Tab },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun V2TopBar(title: String, onBack: (() -> Unit)?) {
    CenterAlignedTopAppBar(
        modifier = Modifier.padding(horizontal = V2ContentInset),
        windowInsets = WindowInsets(0, 0, 0, 0),
        title = {
            V2LearnerText(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() },
            )
        },
        navigationIcon = {
            if (onBack != null) {
                TextButton(
                    onClick = onBack,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .padding(start = 4.dp)
                        .semantics { testTag = "v2-back" },
                ) { Text("Back") }
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
        ),
    )
}

@Composable
internal fun V2BottomBar(tab: V2Tab, onTab: (V2Tab) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = scheme.onPrimaryContainer,
        selectedTextColor = scheme.primary,
        indicatorColor = scheme.primaryContainer,
        unselectedIconColor = scheme.onSurfaceVariant,
        unselectedTextColor = scheme.onSurfaceVariant,
    )
    NavigationBar(
        modifier = Modifier.semantics { testTag = "v2-bottom-nav" },
        containerColor = MaterialTheme.colorScheme.surface,
        windowInsets = WindowInsets(0, 0, 0, 0),
    ) {
        V2Tab.entries.forEach { destination ->
            NavigationBarItem(
                colors = itemColors,
                selected = destination == tab,
                onClick = { onTab(destination) },
                icon = { Icon(destination.icon, contentDescription = null) },
                label = { Text(destination.label) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .semantics {
                        role = Role.Tab
                        stateDescription = if (destination == tab) "Selected" else "Not selected"
                    },
            )
        }
    }
}

private val V2Tab.label: String
    get() = when (this) {
        V2Tab.TODAY -> "Today"
        V2Tab.COURSE -> "Course"
        V2Tab.PRACTICE -> "Practice"
        V2Tab.REFERENCE -> "Reference"
        V2Tab.PROGRESS -> "Progress"
    }

@Composable
internal fun V2PrimaryButton(text: String, onClick: () -> Unit, enabled: Boolean = true, tag: String? = null) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .then(if (tag != null) Modifier.semantics { testTag = tag } else Modifier),
    ) { V2LearnerText(text) }
}

@Composable
internal fun V2SecondaryButton(text: String, onClick: () -> Unit, enabled: Boolean = true, tag: String? = null, description: String? = null) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .then(if (tag != null) Modifier.semantics { testTag = tag } else Modifier)
            .then(if (description != null) Modifier.semantics { contentDescription = description } else Modifier),
    ) { V2LearnerText(text) }
}

@Composable
internal fun V2Card(
    title: String,
    body: String,
    status: String? = null,
    onClick: (() -> Unit)? = null,
    tag: String? = null,
) {
    Card(
        onClick = onClick ?: {},
        enabled = onClick != null,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            disabledContainerColor = MaterialTheme.colorScheme.surface,
            disabledContentColor = MaterialTheme.colorScheme.onSurface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .then(if (tag != null) Modifier.semantics { testTag = tag } else Modifier),
    ) {
        Column(Modifier.padding(16.dp)) {
            V2LearnerText(title, style = MaterialTheme.typography.titleMedium)
            if (status != null) {
                Text(
                    status,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics { stateDescription = status },
                )
            }
            Spacer(Modifier.height(6.dp))
            V2LearnerText(body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
internal fun V2UnitRow(
    number: Int,
    topic: String,
    state: String,
    progress: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .semantics { testTag = "v2-unit-row-$number" },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = number.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.semantics { heading() },
                )
            }
            Column(Modifier.weight(1f)) {
                V2LearnerText("Unit $number · $topic", style = MaterialTheme.typography.titleSmall)
                Text(
                    "$state · $progress",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics { stateDescription = state },
                )
            }
        }
    }
}

@Composable
internal fun V2LetterTile(
    letter: V2Letter,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    Surface(
        onClick = onClick ?: {},
        enabled = onClick != null,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        modifier = Modifier
            .widthIn(min = 64.dp)
            .heightIn(min = 72.dp)
            .semantics {
                testTag = "v2-letter-${letter.uppercase}"
                if (onClick != null) this.selected = selected
            },
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            V2LearnerText(letter.uppercase, style = MaterialTheme.typography.headlineMedium)
            V2LearnerText(letter.lowercase, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun V2LetterBoard(
    letters: List<V2Letter>,
    selectedId: String? = null,
    onSelect: ((V2Letter) -> Unit)? = null,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { testTag = "v2-letter-board" },
    ) {
        letters.forEach { letter ->
            V2LetterTile(
                letter = letter,
                selected = letter.id == selectedId,
                onClick = onSelect?.let { handler -> { handler(letter) } },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun V2PrintPairGrid(letters: List<V2Letter>) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { testTag = "v2-print-pair-grid" },
    ) {
        letters.forEach { letter ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                V2LearnerText(
                    "${letter.uppercase}  ${letter.lowercase}",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
internal fun V2ConfusableRow(cyrillic: String, latin: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .semantics { testTag = "v2-confusable-$cyrillic" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
            V2LearnerText(
                cyrillic,
                style = MaterialTheme.typography.displaySmall,
                modifier = Modifier.padding(start = 4.dp),
            )
        Text("is not", style = MaterialTheme.typography.bodyLarge)
        Text(latin, style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
internal fun V2Status(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(vertical = 4.dp).semantics { stateDescription = text },
    )
}

/** Design refresh (12/12/2026): one count on the Today dashboard. */
internal data class V2Stat(val label: String, val value: Int)

/** A row of count tiles (two per line on a phone, four on a wide screen). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun V2StatRow(stats: List<V2Stat>) {
    BoxWithConstraints(Modifier.fillMaxWidth().semantics { testTag = "v2-today-stats" }) {
        val perLine = if (maxWidth >= 560.dp) stats.size.coerceAtLeast(1) else 2
        val gap = 8.dp
        val tileWidth = (maxWidth - gap * (perLine - 1)) / perLine
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalArrangement = Arrangement.spacedBy(gap),
            modifier = Modifier.fillMaxWidth(),
        ) {
            stats.forEach { stat ->
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (stat.value > 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (stat.value > 0) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(tileWidth).semantics(mergeDescendants = true) {},
                ) {
                    Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Text(stat.value.toString(), style = MaterialTheme.typography.headlineSmall)
                        Text(stat.label, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

/** A thin bar for "x of y" progress, with the count spelled out for TalkBack. */
@Composable
internal fun V2ProgressLine(done: Int, total: Int, modifier: Modifier = Modifier) {
    if (total <= 0) return
    LinearProgressIndicator(
        progress = { (done.toFloat() / total).coerceIn(0f, 1f) },
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .semantics { stateDescription = "$done of $total" },
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        strokeCap = androidx.compose.ui.graphics.StrokeCap.Round,
    )
}

/** Unit progress on Today: sessions recorded out of the unit's sessions. */
@Composable
internal fun V2UnitProgressBar(recorded: Int, sessions: Int) {
    if (sessions <= 0) return
    V2ProgressLine(recorded, sessions, Modifier.padding(vertical = 4.dp))
}
