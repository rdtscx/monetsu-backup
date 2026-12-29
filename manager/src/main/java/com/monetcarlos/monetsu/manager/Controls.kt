package com.monetcarlos.monetsu.manager

import android.content.pm.ApplicationInfo
import android.content.res.Configuration
import androidx.annotation.StringRes
import io.github.neoruaa.glasmio.core.*
import io.github.neoruaa.glasmio.glass.GlassEmphasis
import io.github.neoruaa.glasmio.glass.GlasmioToolbarContactRow
import io.github.neoruaa.glasmio.glass.LocalBottomControlContact
import io.github.neoruaa.glasmio.glass.GlasmioBackdropProvider
import io.github.neoruaa.glasmio.glass.render.Backdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.rememberCanvasBackdrop
import io.github.neoruaa.glasmio.icons.SfSymbol
import io.github.neoruaa.glasmio.ui.*
import io.github.neoruaa.glasmio.scaffold.GlasmioProgressIndicator
import io.github.neoruaa.glasmio.scaffold.GlasmioNavigationScrollState
import io.github.neoruaa.glasmio.scaffold.glasmioNavigationScrollHint

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.kyant.capsule.ContinuousRoundedRectangle
import com.kyant.shapes.RoundedRectangle
import com.monetcarlos.monetsu.manager.glass.*
import com.monetcarlos.monetsu.manager.utils.AppIconCache
import kotlinx.coroutines.withContext

@Composable internal fun ink() = colorResource(R.color.ink)
@Composable internal fun muted() = colorResource(R.color.muted)
@Composable internal fun accent(): Color {
    val custom = AccentPreference.Interface.color ?: return colorResource(R.color.link)
    val background = colorResource(R.color.soft)
    return remember(custom, background) { readableColor(custom, background) }
}
@Composable internal fun paper() = colorResource(R.color.surface)
@Composable internal fun canvasColor() = colorResource(R.color.page)
internal val ControlGap = 10.dp
// Match GlasmioOptionRow for custom content inside grouped cards.
internal val ListRowInset: Dp get() = if (useGlassCompatibility) 16.dp else 20.dp
internal val cardShape = RoundedRectangle(26.dp)
internal val optionShape = RoundedRectangle(14.dp)

@Composable
internal fun MonetTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val tint = if (AccentPreference.Interface.color != null) accent()
        else if (dark) Color(0xFF0091FF) else Color(0xFF0088FF)
    val scheme = remember(dark, tint) { glasmioColorScheme(dark, tint) }
    val settings = rememberInterfaceSettings()
    // Resolve a heavier face for all Compose text, including Glasmio labels and
    // editable fields. Never change the activity or the device configuration.
    val resolver = if (settings.boldText) {
        val context = LocalContext.current
        val adjustment = LocalConfiguration.current.fontWeightAdjustment
        remember(context, adjustment) {
            val systemWeight = if (adjustment == Configuration.FONT_WEIGHT_ADJUSTMENT_UNDEFINED) 0 else adjustment
            val config = Configuration().apply { fontWeightAdjustment = systemWeight + 300 }
            createFontFamilyResolver(context.createConfigurationContext(config))
        }
    } else LocalFontFamilyResolver.current
    val diffusion = remember(settings.glass.resolvedGlassDiffusion) {
        mutableFloatStateOf(settings.glass.resolvedGlassDiffusion)
    }
    CompositionLocalProvider(LocalInterfaceSettings provides settings, LocalFontFamilyResolver provides resolver,
        LocalGlassDiffusion provides diffusion) {
        GlasmioTheme(isDark = dark, colorScheme = scheme, appearance = settings.glass) {
            // Scrolling controls must never sample the layer that contains themselves.
            GlasmioBackdropProvider(rememberCanvasBackdrop(canvasColor()), content)
        }
    }
}

@Composable
internal fun MonetScreen(content: @Composable () -> Unit) = MonetTheme {
    GlasmioTextSelectionHost(
        labels = GlasmioTextSelectionLabels(
            cut = stringResource(android.R.string.cut),
            copy = stringResource(android.R.string.copy),
            paste = stringResource(android.R.string.paste),
            selectAll = stringResource(android.R.string.selectAll),
            autofill = stringResource(android.R.string.autofill),
            more = stringResource(R.string.ms_details),
            expanded = stringResource(R.string.ms_hide_details),
            collapsed = stringResource(R.string.ms_details),
        ),
    ) {
        LiftedControlHost(Modifier.fillMaxSize()) {
            DialogPageHost(content)
            if (LocalInterfaceSettings.current.fps) FrameCounter()
        }
    }
}

@Composable internal fun Label(value: String, size: Int = 16, color: Color = ink(),
    weight: FontWeight = FontWeight.Normal, modifier: Modifier = Modifier, lines: Int = Int.MAX_VALUE) =
    BasicText(value, modifier, style = TextStyle(color = color, fontSize = size.sp, lineHeight = (size * 1.36f).sp,
        fontWeight = weight), maxLines = lines, overflow = TextOverflow.Ellipsis)

/** Only the final loading row uses the space left by measured headers and filters. */
internal fun appListArrangement(centerLoadingRow: Boolean, gap: Dp = 12.dp): Arrangement.Vertical {
    val regular = Arrangement.spacedBy(gap)
    if (!centerLoadingRow) return regular
    return object : Arrangement.Vertical by regular {
        override fun Density.arrange(totalSize: Int, sizes: IntArray, outPositions: IntArray) {
            with(regular) { arrange(totalSize, sizes, outPositions) }
            if (sizes.isEmpty()) return
            val last = sizes.lastIndex
            val start = if (last == 0) 0 else outPositions[last - 1] + sizes[last - 1]
            outPositions[last] = maxOf(outPositions[last], (start + totalSize - sizes[last]) / 2)
        }
    }
}

@Composable
internal fun AppListProgress(modifier: Modifier = Modifier, @StringRes message: Int = R.string.ms_loading_apps) {
    Row(
        modifier.fillMaxWidth().padding(vertical = 4.dp).semantics(mergeDescendants = true) {
            progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
        },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
        GlasmioProgressIndicator(color = muted(), size = 20.dp)
        Description(stringResource(message))
    }
}

@Composable internal fun Glyph(name: String, color: Color = ink(), side: Int = 23) {
    val context = LocalContext.current
    val glyph = remember(context,name) { StudioUi.Glyph(context, name, color.toArgb()) }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(Modifier.size(side.dp)) {
        glyph.tint(color.toArgb())
        glyph.drawAt(drawContext.canvas.nativeCanvas, size.width, size.height, rtl)
    }
}

@Composable internal fun Tile(icon: String, color: Color) {
    Box(Modifier.size(36.dp).background(Brush.verticalGradient(listOf(lerp(color, Color.White, .19f),color)),
        RoundedCornerShape(11.dp)), contentAlignment = Alignment.Center) { Glyph(icon,Color.White,21) }
}

@Composable
internal fun AppRowIcon(app: ApplicationInfo, placeholderColor: Color) {
    val context = LocalContext.current.applicationContext
    val icon by produceState<ImageBitmap?>(null, app.uid, app.packageName, app.sourceDir) {
        value = withContext(AppIconCache.dispatcher()) {
            runCatching {
                AppIconCache.getOrLoadBitmap(context, app, app.uid / 100000, 120)?.asImageBitmap()
            }.getOrNull()
        }
    }
    Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
        val bitmap = icon
        if (bitmap != null) {
            Image(bitmap, contentDescription = null, modifier = Modifier.fillMaxSize())
        } else {
            Tile("app_grid", placeholderColor)
        }
    }
}

@Composable
private fun groupAndActionFill(): Color {
    val base = if (GlasmioTheme.colors.isDark) Color(0xFF4A4953) else Color(0xFFD5D5DC)
    return if (LocalGlassAppearance.current.usesBackdrop) base.copy(alpha = .73f) else base
}

@Composable internal fun Block(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    if (useGlassCompatibility) return ClassicBlock(modifier, content)
    val dialog = LocalDialogContent.current
    val colors = GlasmioTheme.colors
    val fill = if (dialog) groupAndActionFill() else colors.elevatedBackground
    val surface = if (dialog) fill.copy(alpha = 1f) else fill
    // A fixed light gray disappears on the translucent sheet. Blend with the actual group.
    val separator = when {
        !dialog -> colors.separator
        colors.isDark -> Color.White.copy(alpha = .23f)
        else -> Color(0xFF303038).copy(alpha = .20f)
    }
    CompositionLocalProvider(
        LocalGlassColors provides colors.copy(elevatedBackground = surface, separator = separator),
        LocalGroupedListBackgroundAlpha provides if (dialog) fill.alpha else 1f,
    ) {
        GlasmioGroupedList(modifier) {
            GlasmioBackdropProvider(rememberCanvasBackdrop(surface)) {
                Column(Modifier.fillMaxWidth().hdrOptionFill(LocalGlassHdr.current), content = content)
            }
        }
    }
}

/** Group descriptions share the content inset of the rows and separators. */
@Composable
internal fun Description(
    text: String, modifier: Modifier = Modifier, color: Color = muted(), lines: Int = Int.MAX_VALUE,
) = Label(text, 14, color, modifier = modifier, lines = lines)

@Composable
internal fun OptionNote(text: String) {
    Description(text, Modifier.fillMaxWidth().padding(horizontal = ListRowInset))
}

@Composable internal fun Rule() {
    if (useGlassCompatibility) return ClassicRule()
    Box(Modifier.fillMaxWidth().height(1.dp)
        .glasmioGroupedListSeparator(GlasmioTheme.colors.separator, horizontalInset = ListRowInset))
}

@Composable
internal fun <T> FilterOptions(
    options: List<T>, selected: T, label: @Composable (T) -> String,
    scrollState: ScrollState = rememberScrollState(), onSelect: (T) -> Unit,
) {
    // Keep the viewport stationary at a real content offset. A short row may
    // have very little overflow; stretching past it looks like a reset on release.
    Row(Modifier.fillMaxWidth().swipeBackExcluded()
        .horizontalScroll(scrollState, overscrollEffect = null)
        .padding(horizontal = 4.dp, vertical = 4.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(ControlGap)) {
        options.forEach { option ->
            key(option) {
                val active = option == selected
                val tone = if (active) ButtonTone.Primary else ButtonTone.Secondary
                MonetButton(
                    onClick = { onSelect(option) }, tone = tone,
                    modifier = Modifier.semantics { this.selected = active },
                    size = GlasmioButtonSize.Medium,
                ) {
                    Label(label(option), 14, tone.labelColor(), FontWeight.SemiBold, lines = 1)
                }
            }
        }
    }
}

@Composable
internal fun <T> SegmentedOptions(
    options: List<T>, selection: T, label: @Composable (T) -> String, onSelect: (T) -> Unit,
) {
    if (useGlassCompatibility) return ClassicSegmentedOptions(options, selection, label, onSelect)
    if (options.isEmpty()) return
    val labels = options.map { it to label(it) }
    GlasmioSegmentedControl(
        items = labels, selected = selection, onSelected = onSelect, modifier = Modifier.fillMaxWidth().swipeBackExcluded(),
        height = 44.dp, deferSelection = true,
    ) { option, active ->
        BasicText(labels.first { it.first == option }.second,
            style = TextStyle(color = ink(), fontSize = 13.sp, lineHeight = 16.sp,
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                textAlign = TextAlign.Center), maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

/** Share one header material and contact contour without changing the filter hit targets. */
@Composable
internal fun GlassFilterRow(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    if (useGlassCompatibility) return Row(modifier, Arrangement.spacedBy(ControlGap), Alignment.CenterVertically, content)
    GlasmioToolbarContactRow(modifier, horizontalArrangement = Arrangement.spacedBy(ControlGap), content = content)
}

@Composable
internal fun StatusFilterButton(label: String, active: Boolean, description: String? = null, onClick: () -> Unit) {
    if (useGlassCompatibility) return ClassicStatusFilterButton(label, active, description, onClick)
    val color = if (active) accent() else ink()
    MonetButton(
        onClick = onClick,
        modifier = Modifier.widthIn(max = 160.dp).semantics {
            if (description != null) contentDescription = description
        },
        size = GlasmioButtonSize.Medium,
    ) {
        Label(label, 13, color, FontWeight.SemiBold, Modifier.weight(1f, fill = false), lines = 2)
        Glyph("chevron_down", color, 14)
    }
}

@Composable
internal fun <T> ChoiceOptions(
    options: List<T>, selected: T, label: @Composable (T) -> String, onSelect: (T) -> Unit,
) {
    if (useGlassCompatibility) return ClassicChoiceOptions(options, selected, label, onSelect)
    Block(Modifier.selectableGroup()) {
        options.forEachIndexed { index, option ->
            val active = option == selected
            GlasmioListRow(
                titleContent = { GlasmioListRowText(label(option), Modifier.fillMaxWidth(), maxLines = 2) },
                modifier = Modifier.selectable(active, role = Role.RadioButton) { onSelect(option) },
                showTopSeparator = index > 0,
                trailing = { if (active) Glyph("check", accent(), 20) },
            )
        }
    }
}

@Composable
internal fun Line(
    title: String, detail: String = "", leading: (@Composable () -> Unit)? = null,
    value: String? = null, trailing: (@Composable () -> Unit)? = null, click: (() -> Unit)? = null,
) {
    if (useGlassCompatibility) return ClassicLine(title, detail, leading, value, trailing, click)
    val secondary: (@Composable () -> Unit)? = if (detail.isBlank() && value.isNullOrBlank()) null else {
        {
            if (detail.isNotBlank()) Description(detail, Modifier.fillMaxWidth())
            if (!value.isNullOrBlank()) Label(value, 12, accent(), modifier = Modifier.padding(top = 3.dp))
        }
    }
    GlasmioListRow(
        titleContent = { GlasmioListRowText(title, Modifier.fillMaxWidth(), maxLines = 2) },
        subtitleContent = secondary, leading = leading, trailing = trailing, onClick = click, showTopSeparator = false,
    )
}

@Composable
internal fun PreferenceFlag(
    key: String,
    defaultValue: Boolean,
    @StringRes title: Int,
    @StringRes hint: Int,
    onChanged: () -> Unit = {},
) {
    val preferences = MonetSUSettings.getPreferences()
    var enabled by remember(key) { mutableStateOf(preferences.getBoolean(key, defaultValue)) }
    PreferenceSwitch(title, hint, enabled) { value ->
        preferences.edit().putBoolean(key, value).apply()
        enabled = value
        onChanged()
    }
}

@Composable
internal fun PreferenceSwitch(@StringRes title: Int, @StringRes hint: Int, checked: Boolean, toggle: (Boolean) -> Unit) {
    val label = stringResource(title)
    Line(label, stringResource(hint), trailing = {
        Box(Modifier.padding(start = 10.dp)) { Switch(checked, label, toggle = toggle) }
    })
}

private val inputShape = ContinuousRoundedRectangle(20.dp)

@Composable
private fun inputFill(): Color {
    val base = if (GlasmioTheme.colors.isDark) Color(0xFF35353B) else Color(0xFFF0F0F4)
    return if (LocalDialogContent.current && LocalGlassAppearance.current.usesBackdrop)
        base.copy(alpha = .95f) else base
}

// An input nested in a white card must not inherit the card's white/HDR fill.
@Composable
internal fun InputFrame(content: @Composable () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val dark = GlasmioTheme.colors.isDark
    val inputShape = if (useGlassCompatibility) RoundedRectangle(12.dp) else inputShape
    val fill = if (useGlassCompatibility) colorResource(R.color.soft) else inputFill()
    val outline = if (focused) accent() else if (dark) Color(0x30FFFFFF) else Color(0x20343440)
    // Keep the resting stroke one physical pixel thick even on high-density screens.
    Box(Modifier.fillMaxWidth().background(fill, inputShape)
        .border(if (focused) .5.dp else Dp.Hairline, outline, inputShape)
        .onFocusChanged { focused = it.hasFocus }) {
        // InputFrame owns the outline. GlasmioTextField otherwise draws an inset
        // list separator across the top, between the two curved corners.
        CompositionLocalProvider(LocalGlassColors provides GlasmioTheme.colors.copy(separator = Color.Transparent)) {
            content()
        }
    }
}

internal enum class ButtonTone { Glass, Secondary, Neutral, Primary, Destructive, DestructivePrimary }

@Composable
internal fun ButtonTone.labelColor() = when (this) {
    ButtonTone.Primary, ButtonTone.DestructivePrimary -> Color.White
    ButtonTone.Destructive -> if (useGlassCompatibility) Color.White else if (GlasmioTheme.colors.isDark) Color(0xFFFF7375) else Color(0xFFCA2028)
    ButtonTone.Secondary -> accent()
    ButtonTone.Glass -> ink()
    ButtonTone.Neutral -> if (useGlassCompatibility) accent() else ink()
}

/** Keep the original MonetSU action palette on the Glasmio press surface. */
@Composable
internal fun actionFill(tone: ButtonTone): Color? = when (tone) {
    ButtonTone.Glass -> null
    ButtonTone.DestructivePrimary -> Color(0xFFD82330)
    ButtonTone.Neutral, ButtonTone.Secondary, ButtonTone.Destructive -> groupAndActionFill()
    ButtonTone.Primary -> {
        val custom = AccentPreference.Interface.color
        if (custom == null) colorResource(R.color.primary_button)
        else remember(custom) { readableColor(custom, Color.White) }
    }
}

@Composable
internal fun MonetButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tone: ButtonTone = ButtonTone.Glass,
    size: GlasmioButtonSize? = null,
    content: @Composable RowScope.() -> Unit,
) {
    if (useGlassCompatibility) return ClassicButton(
        onClick, modifier, enabled, tone, size == GlasmioButtonSize.Medium, content,
    )
    val fill = actionFill(tone)
    val prominent = tone == ButtonTone.Primary || tone == ButtonTone.DestructivePrimary
    val destructive = tone == ButtonTone.Destructive || tone == ButtonTone.DestructivePrimary
    GlasmioButton(
        onClick = onClick, modifier = modifier.swipeBackExcluded(), enabled = enabled, size = size,
        emphasis = if (prominent) GlassEmphasis.Prominent else GlassEmphasis.Regular,
        navigationSurfaceColor = fill, navigationSurfaceAlphaMultiplier = if (fill == null) 1.25f else 1f,
        sampleBackdrop = fill == null, destructive = destructive, content = content,
    )
}

@Composable internal fun Action(text: String, modifier: Modifier = Modifier, primary: Boolean = false,
    danger: Boolean = false, click: () -> Unit) {
    val tone = when {
        danger && primary -> ButtonTone.DestructivePrimary
        danger -> ButtonTone.Destructive
        primary -> ButtonTone.Primary
        else -> ButtonTone.Secondary
    }
    TextAction(text, modifier, tone, primary || danger, click)
}

@Composable
internal fun ToolAction(text: String, click: () -> Unit) =
    TextAction(text, Modifier.fillMaxWidth(), ButtonTone.Neutral, false, click)

@Composable
internal fun DismissAction(text: String = stringResource(R.string.ms_close), click: () -> Unit) =
    TextAction(text, Modifier.fillMaxWidth(), ButtonTone.Primary, true, click)

@Composable
private fun TextAction(text: String, modifier: Modifier, tone: ButtonTone, bold: Boolean, click: () -> Unit) {
    MonetButton(onClick = click, modifier = modifier, tone = tone) {
        BasicText(text, style = TextStyle(color = tone.labelColor(), fontSize = 16.sp, lineHeight = 20.sp,
            textAlign = TextAlign.Center, fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Medium),
            maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun Switch(
    value: Boolean, title: String, optimistic: Boolean = true,
    pendingChecked: Boolean? = null, toggle: (Boolean) -> Unit,
) {
    if (useGlassCompatibility) return ClassicSwitch(pendingChecked ?: value, title, optimistic, toggle)
    val view = LocalView.current
    GlasmioSwitch(
        checked = value, modifier = Modifier.swipeBackExcluded().semantics { contentDescription = title },
        onTintColor = trackColor(),
        optimistic = optimistic,
        pendingChecked = pendingChecked,
        onCheckedChange = { next ->
            if (next != value) {
                view.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK)
                toggle(next)
            }
        },
    )
}

internal const val HIDDEN_DOCK_TABS_KEY = "hidden_dock_tabs"

internal enum class DockTab(val page: Int, val label: Int, val icon: String) {
    HOME(0, R.string.ms_home, "home"),
    APPS(1, R.string.ms_apps, "app_grid"),
    PLUGINS(3, R.string.ms_tools_addons_tab, "plug"),
    TERMINAL(4, R.string.ms_tools_terminal, "code"),
    SETTINGS(2, R.string.ms_settings, "gear"),
}

@Composable
internal fun BoxScope.PageDock(
    tab: Int,
    hidden: Set<String>,
    backdrop: Backdrop,
    scroll: GlasmioNavigationScrollState,
    bottom: Dp,
    choose: (Int) -> Unit,
) {
    val tabs = remember(hidden) { DockTab.entries.filter { it == DockTab.SETTINGS || it.name !in hidden } }
    Dock(tab, tabs, choose, backdrop, scroll,
        Modifier.align(Alignment.BottomCenter).glasmioNavigationScrollHint(scroll.scrollHintProgress)
            .padding(bottom = bottom + 12.dp)
            .widthIn(max = (tabs.size * 79).coerceAtLeast(96).dp)
            .fillMaxWidth(.94f))
}

@Composable private fun Dock(tab: Int, tabs: List<DockTab>, choose: (Int) -> Unit, back: Backdrop,
    scroll: GlasmioNavigationScrollState, modifier: Modifier) {
    if (tabs.isEmpty()) return
    if (GlassCompatibility.legacyDock) {
        val compact by remember(scroll) { derivedStateOf { scroll.compactProgress.value >= .5f } }
        val selected = tabs.firstOrNull { it.page == tab }
        if (compact && selected != null) {
            Box(modifier, contentAlignment = Alignment.Center) {
                ClassicPageHeaderIconButton(stringResource(selected.label), selected.icon, scroll::expand)
            }
        } else ClassicDock(tab, tabs, choose, back.classicBackdrop(), modifier)
        return
    }
    GlasmioNavigationBar(
        items = tabs.map { GlasmioTabItem(it.page, stringResource(it.label), SfSymbol(it.icon)) },
        selectedKey = tab,
        onSelected = { if (it != tab) choose(it) },
        onExpand = scroll::expand,
        compactProgress = scroll.compactProgress,
        compactSize = CompactBottomControlSize,
        modifier = modifier.swipeBackExcluded(),
        backdrop = back,
    )
}

@Composable
internal fun PageBackButton(back: () -> Unit) {
    PageHeaderIconButton(stringResource(R.string.ms_back), "back", back)
}

@Composable
internal fun RefreshIconButton(onClick: () -> Unit) {
    PageHeaderIconButton(stringResource(R.string.ms_refresh), "refresh", onClick)
}

@Composable
internal fun PageHeaderIconButton(label: String, icon: String, onClick: () -> Unit) {
    if (useGlassCompatibility) return ClassicPageHeaderIconButton(label, icon, onClick, hdrForeground = icon == "back")
    if (LocalBottomControlContact.current == null) {
        GlasmioToolbarContactRow { HeaderIcon(label, icon, onClick) }
    } else HeaderIcon(label, icon, onClick)
}

@Composable
private fun HeaderIcon(label: String, icon: String, onClick: () -> Unit) {
    val symbol = when (icon) {
        "back", "refresh", "close", "filter", "search" -> "header_$icon"
        else -> icon
    }
    GlasmioIconButton(
        onClick = onClick,
        modifier = Modifier.size(48.dp).swipeBackExcluded().padding(2.dp).semantics { contentDescription = label },
    ) { Glyph(symbol, if (GlasmioTheme.colors.isDark) Color.White else Color.Black, 22) }
}

@Composable
internal fun PageTitleBar(title: String, back: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ControlGap),
    ) {
        PageBackButton(back)
        Label(title, 26, weight = FontWeight.Bold, modifier = Modifier.weight(1f), lines = 2)
    }
}

@Composable
internal fun Page(title: String, back: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    ScrollViewport(header = { PageTitleBar(title, back) }) { top, bottom ->
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(start = 18.dp, top = top, end = 18.dp, bottom = bottom),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = content,
        )
    }
}
