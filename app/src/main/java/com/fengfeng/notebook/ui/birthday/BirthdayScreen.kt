package com.fengfeng.notebook.ui.birthday

import androidx.compose.foundation.combinedClickable
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.indication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Surface
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fengfeng.notebook.data.ai.VoiceDraft
import com.fengfeng.notebook.data.ai.toEntity
import com.fengfeng.notebook.data.db.BirthdayDao
import com.fengfeng.notebook.data.db.BirthdayEntry
import com.fengfeng.notebook.notification.NotificationService
import com.fengfeng.notebook.data.birthday.BirthdayRefresher
import com.fengfeng.notebook.data.db.SyncState
import com.fengfeng.notebook.sync.SyncEngine
import com.fengfeng.notebook.ui.common.revealOnFirstComposition
import com.fengfeng.notebook.ui.common.AppFeedback
import com.fengfeng.notebook.ui.common.DeletePopup
import com.fengfeng.notebook.ui.common.FilterPrefs
import com.fengfeng.notebook.ui.common.EmptyHint
import com.fengfeng.notebook.ui.common.EmptyState
import com.fengfeng.notebook.ui.common.FormDateRow
import com.fengfeng.notebook.ui.common.GroupCard
import com.fengfeng.notebook.ui.common.GroupHeader
import com.fengfeng.notebook.ui.common.ListRow
import com.fengfeng.notebook.ui.common.ModuleHeader
import com.fengfeng.notebook.ui.common.StatsBarChart
import com.fengfeng.notebook.ui.common.StatsCard
import com.fengfeng.notebook.ui.common.StatCard
import com.fengfeng.notebook.ui.common.statsEmpty
import com.fengfeng.notebook.ui.ledger.CapsuleFab
import com.fengfeng.notebook.ui.ledger.DonutChartSimple
import com.fengfeng.notebook.ui.ledger.MonthPickerSheet
import com.fengfeng.notebook.ui.ledger.TypePickerSheet
import com.fengfeng.notebook.ui.ledger.birthdayDateFilterHeaderLabel
import com.fengfeng.notebook.ui.ledger.birthdayMonthFilterLabel
import com.fengfeng.notebook.ui.ledger.matchesDateFilter
import com.fengfeng.notebook.ui.theme.HeaderGreen
import com.fengfeng.notebook.ui.voice.VoiceDraftViewModel
import com.fengfeng.notebook.ui.common.FormDeleteConfirmDialog
import com.fengfeng.notebook.ui.common.FormSearchSelect
import com.fengfeng.notebook.ui.common.FormDialogFrame
import com.fengfeng.notebook.ui.common.FormTextField
import com.fengfeng.notebook.ui.common.RecordCard
import com.fengfeng.notebook.ui.common.birthdayLabel
import com.fengfeng.notebook.ui.common.daysUntilNextBirthday
import com.fengfeng.notebook.ui.common.datePickerInitialMillis
import com.fengfeng.notebook.ui.common.formatMonthDay
import com.fengfeng.notebook.ui.common.fullDateLabel
import com.fengfeng.notebook.ui.common.localDayFromPicker
import com.fengfeng.notebook.ui.common.startOfDay
import com.fengfeng.notebook.ui.common.startOfMonth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

val BIRTHDAY_TYPES = listOf(BirthdayEntry.LUNAR, BirthdayEntry.SOLAR)

@HiltViewModel
class BirthdayViewModel @Inject constructor(
    private val dao: BirthdayDao,
    private val refresher: BirthdayRefresher,
    private val syncer: SyncEngine,
    private val notifications: NotificationService,
) : ViewModel() {

    val items = dao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()

    private val _updating = MutableStateFlow(false)
    val updating = _updating.asStateFlow()

    fun save(entry: BirthdayEntry, isNew: Boolean) {
        viewModelScope.launch {
            val refreshed = refresher.refresh(entry).copy(
                syncState = if (entry.remoteId == null) SyncState.PENDING else SyncState.DIRTY,
                updatedAt = System.currentTimeMillis(),
                lastError = null,
            )
            dao.upsert(refreshed)
            // 静默同步；只有农历换算失败这种需要用户处理的情况才提示
            if (refreshed.isLunar && refreshed.updatedFlag == BirthdayEntry.NO) {
                _message.value = "农历换算失败，可点「重新换算」重试"
            }
        }
    }

    fun previewLocal(entry: BirthdayEntry): BirthdayEntry = refresher.previewLocal(entry)

    suspend fun preview(entry: BirthdayEntry): BirthdayEntry = refresher.refresh(entry, force = true)

    /** @param onlyFailed 只重试上次换算失败的记录 */
    fun updateLunarBirthdays(onlyFailed: Boolean = false) {
        if (_updating.value) return
        viewModelScope.launch {
            _updating.value = true
            _message.value = if (onlyFailed) "正在更新未完成的生日…" else "正在更新全部生日…"
            val result = refresher.refreshBirthdays(onlyFailed)
            _message.value = when {
                result.total == 0 -> if (onlyFailed) {
                    "没有「是否已更新 = 否」的记录"
                } else {
                    "没有生日需要更新"
                }
                result.failed == 0 -> "已更新 ${result.success} 个生日"
                else -> "更新完成：${result.success} 个成功，${result.failed} 个失败"
            }
            if (result.failed > 0) {
                val names = result.failedNames.take(8).joinToString("、")
                val more = if (result.failedNames.size > 8) {
                    " 等 ${result.failedNames.size} 条"
                } else {
                    ""
                }
                runCatching {
                    notifications.record(
                        title = "农历生日换算失败",
                        message = "本次有 ${result.failed} 条换算失败：$names$more。" +
                            "可在生日页点「一键更新 → 更新失败记录」重试。",
                        isError = true,
                    )
                }
            }
            _updating.value = false
        }
    }

    /** 手动重试农历换算 */
    fun retry(entry: BirthdayEntry) {
        viewModelScope.launch {
            _message.value = "正在换算…"
            val updated = refresher.retry(entry)
            _message.value = if (updated.updatedFlag == BirthdayEntry.YES) {
                "换算成功：${formatMonthDay(updated.thisYearSolar ?: 0)}"
            } else {
                "换算失败，稍后再试"
            }
        }
    }

    fun remove(entry: BirthdayEntry, deleteRemote: Boolean) {
        viewModelScope.launch {
            if (entry.remoteId == null) {
                dao.deleteById(entry.id)
            } else {
                dao.markDeleted(entry.id, deleteRemote = deleteRemote)
            }
            _message.value = if (deleteRemote) "已删除（含云端）" else "已删除（仅本地）"
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BirthdayScreen(viewModel: BirthdayViewModel = hiltViewModel()) {
    val items by viewModel.items.collectAsState()
    val message by viewModel.message.collectAsState()
    val updating by viewModel.updating.collectAsState()

    var editing by remember { mutableStateOf<BirthdayEntry?>(null) }
    var deleting by remember { mutableStateOf<BirthdayEntry?>(null) }
    var creating by remember { mutableStateOf(false) }
    var keepAdding by remember { mutableStateOf(false) }
    var voiceDraft by remember { mutableStateOf<BirthdayEntry?>(null) }
    val draftViewModel: VoiceDraftViewModel = hiltViewModel()
    val voiceDraftState by draftViewModel.draft.collectAsState()
    LaunchedEffect(voiceDraftState) {
        val draft = voiceDraftState
        if (draft is VoiceDraft.Birthday) {
            voiceDraft = draft.entry.toEntity()
            creating = true
            draftViewModel.consume()
        }
    }
    var formKey by remember { mutableStateOf(0) }
    var tab by remember { mutableIntStateOf(0) }
    var showUpdateMenu by remember { mutableStateOf(false) }
    val filterContext = LocalContext.current
    val filterPrefs = remember(filterContext) { FilterPrefs(filterContext) }
    val savedFilter = remember { filterPrefs.date(FilterPrefs.BIRTHDAY) }
    var monthStart by remember {
        mutableStateOf<Long?>(savedFilter?.first)
    }
    var customStart by remember { mutableStateOf(savedFilter?.second) }
    var customEnd by remember { mutableStateOf(savedFilter?.third) }
    var showMonthPicker by remember { mutableStateOf(false) }


    var typeFilter by remember { mutableStateOf(filterPrefs.type(FilterPrefs.BIRTHDAY)) }
    fun applyDateFilter(month: Long?, start: Long?, end: Long?) {
        monthStart = month
        customStart = start
        customEnd = end
        filterPrefs.saveDate(FilterPrefs.BIRTHDAY, month, start, end)
    }

    fun applyTypeFilter(value: String?) {
        typeFilter = value
        filterPrefs.saveType(FilterPrefs.BIRTHDAY, value)
    }
    var showTypePicker by remember { mutableStateOf(false) }
    var upcomingExpanded by remember { mutableStateOf(false) }
    LaunchedEffect(message) {
        if (message != null) {
            delay(2200)
            viewModel.clearMessage()
        }
    }

    // 生日按公历生日月份或自由日期区间过滤
    val selectedMonth = monthStart?.let {
        Calendar.getInstance().apply { timeInMillis = it }.get(Calendar.MONTH)
    }
    val monthItems = if (customStart != null && customEnd != null) {
        items.filter { entry ->
            val date = entry.thisYearSolar ?: return@filter false
            matchesDateFilter(date, null, customStart, customEnd)
        }
    } else if (selectedMonth == null) {
        items
    } else {
        items.filter { entry ->
            val date = entry.thisYearSolar ?: return@filter false
            Calendar.getInstance().apply { timeInMillis = date }.get(Calendar.MONTH) == selectedMonth
        }
    }
    val periodLabel = birthdayDateFilterHeaderLabel(monthStart, customStart, customEnd)

    // 按"距离下一次生日"排序，最近的在最上面；农历待换算的沉底
    val sorted = monthItems.sortedBy { daysUntilNextBirthday(it.thisYearSolar) }
    val visibleItems = monthItems.filter { typeFilter == null || it.calendarType == typeFilter }
    val visibleSorted = visibleItems.sortedBy { daysUntilNextBirthday(it.thisYearSolar) }
    val soon = sorted.count { daysUntilNextBirthday(it.thisYearSolar) <= 30 }

    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        com.fengfeng.notebook.ui.common.TabReselect.events.collect {
            listState.animateScrollToItem(0)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 96.dp),
            ) {
                item(key = "header") {
                    ModuleHeader(
                        title = "生日记录",
                        summary = "共 ${items.size} 人 · 最近 30 天内 $soon 人",
                        tab = tab,
                        onTabChange = { tab = it },
                        monthLabel = periodLabel,
                        onMonthClick = { showMonthPicker = true },
                        filterLabel = typeFilter ?: "全部类型",
                        onFilterClick = { showTypePicker = true },
                        showFilter = tab == 0,
                    )
                }

                if (tab == 1) {
                    birthdayStatsItems(
                        all = items,
                        sorted = sorted,
                        upcomingExpanded = upcomingExpanded,
                        onToggleUpcoming = { upcomingExpanded = !upcomingExpanded },
                    )
                } else if (visibleSorted.isEmpty()) {
                    item {
                        EmptyState(
                            icon = Icons.Outlined.Cake,
                            title = "当前筛选下还没有生日",
                            description = "点左下角「添加生日」开始",
                        )
                    }
                } else {
                    item(key = "list") {
                        GroupCard(
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .revealOnFirstComposition(),
                        ) {
                            visibleSorted.forEachIndexed { index, entry ->
                                BirthdayListRow(
                                    entry = entry,
                                    showDivider = index != visibleSorted.lastIndex,
                                    onClick = { editing = entry },
                                    onDelete = { deleting = entry },
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 16.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CapsuleFab(
                    text = "添加生日",
                    scrollAlpha = if (listState.isScrollInProgress) 0.35f else 1f,
                    onClick = { creating = true },
                )
                Spacer(Modifier.width(8.dp))
                CapsuleFab(
                    text = if (updating) "更新中…" else "一键更新",
                    scrollAlpha = if (listState.isScrollInProgress) 0.35f else 1f,
                    tint = if (updating) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    icon = Icons.Outlined.Refresh,
                    onClick = { showUpdateMenu = true },
                )
            }

            if (showUpdateMenu) {
                AlertDialog(
                    onDismissRequest = { showUpdateMenu = false },
                    title = { Text("更新农历生日") },
                    text = {
                        Text(
                            "全量更新：重新计算所有生日（不管「是否已更新」是是还是否）。\n" +
                                "部分更新：只处理「是否已更新」为「否」的记录。"
                        )
                    },
                    confirmButton = {},
                    dismissButton = {
                        Row {
                            TextButton(onClick = { showUpdateMenu = false }) { Text("取消") }
                            TextButton(onClick = {
                                showUpdateMenu = false
                                viewModel.updateLunarBirthdays(onlyFailed = true)
                            }) { Text("部分更新") }
                            TextButton(onClick = {
                                showUpdateMenu = false
                                viewModel.updateLunarBirthdays(onlyFailed = false)
                            }) { Text("全量更新") }
                        }
                    },
                )
            }

            AppFeedback(message = message, onDismiss = viewModel::clearMessage)
        }
    }

    if (creating) {
        key(formKey) {
            BirthdayEditDialog(
                initial = voiceDraft,
                previewLocal = viewModel::previewLocal,
                preview = viewModel::preview,
                continueAdding = keepAdding,
                onContinueAddingChange = { keepAdding = it },
                onDismiss = { creating = false; keepAdding = false; voiceDraft = null },
                onSave = {
                    viewModel.save(it, isNew = true)
                    voiceDraft = null
                    if (keepAdding) formKey++ else creating = false
                },
            )
        }
    }

    editing?.let { entry ->
        BirthdayEditDialog(
            initial = entry,
            previewLocal = viewModel::previewLocal,
            preview = viewModel::preview,
            onDismiss = { editing = null },
            onSave = {
                viewModel.save(it, isNew = false)
                editing = null
            },
            onDelete = {
                editing = null
                deleting = entry
            },
        )
    }

    deleting?.let { entry ->
        FormDeleteConfirmDialog(
            syncedToCloud = entry.remoteId != null,
            onDismiss = { deleting = null },
            onConfirm = { deleteRemote ->
                viewModel.remove(entry, deleteRemote)
                deleting = null
            },
        )
    }

    if (showMonthPicker) {
        MonthPickerSheet(
            currentMonthStart = monthStart,
            availableMonths = items.mapNotNull { it.thisYearSolar },
            customStart = customStart,
            customEnd = customEnd,
            onDismiss = { showMonthPicker = false },
            onPick = {
                applyDateFilter(it, null, null)
                showMonthPicker = false
            },
            onPickRange = { start, end ->
                applyDateFilter(null, start, end)
                showMonthPicker = false
            },
            onPickAll = {
                applyDateFilter(null, null, null)
                showMonthPicker = false
            },
            showYear = false,
        )
    }

    if (showTypePicker) {
        TypePickerSheet(
            title = "请选择生日类型",
            options = listOf("公历", "农历"),
            selected = typeFilter,
            onDismiss = { showTypePicker = false },
            onPick = {
                applyTypeFilter(it)
                showTypePicker = false
            },
        )
    }
}

private fun LazyListScope.birthdayStatsItems(
    all: List<BirthdayEntry>,
    sorted: List<BirthdayEntry>,
    upcomingExpanded: Boolean,
    onToggleUpcoming: () -> Unit,
) {
    if (all.isEmpty()) {
        statsEmpty("还没有生日记录")
        return
    }

    val lunarCount = all.count { it.calendarType == BirthdayEntry.LUNAR }
    val solarCount = all.count { it.calendarType == BirthdayEntry.SOLAR }
    val soonCount = sorted.count { daysUntilNextBirthday(it.thisYearSolar) <= 30 }
    val thisMonthCount = all.count {
        val date = it.thisYearSolar ?: it.birthDate
        val cal = Calendar.getInstance().apply { timeInMillis = date }
        cal.get(Calendar.MONTH) == Calendar.getInstance().get(Calendar.MONTH)
    }

    item(key = "birthday_stats_summary") {
        GroupCard(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(modifier = Modifier.padding(12.dp)) {
                StatCard("总人数", "${all.size}", modifier = Modifier.weight(1f))
                StatCard("农历", "$lunarCount", modifier = Modifier.weight(1f))
                StatCard("本月", "$thisMonthCount", modifier = Modifier.weight(1f))
                StatCard("30天内", "$soonCount", modifier = Modifier.weight(1f))
            }
        }
    }

    item(key = "birthday_stats_type") {
        GroupHeader("日历类型构成")
        StatsCard {
            val typeData = listOf(
                "农历" to lunarCount.toDouble(),
                "公历" to solarCount.toDouble(),
            ).filter { it.second > 0 }
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                DonutChartSimple(typeData, all.size.toDouble(), isExpense = true)
                Text(
                    text = "共 ${all.size} 人",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
            }
            BirthdayRankRow(
                name = "农历",
                value = "$lunarCount 人",
                ratio = if (all.isEmpty()) 0f else lunarCount.toFloat() / all.size,
                showDivider = true,
            )
            BirthdayRankRow(
                name = "公历",
                value = "$solarCount 人",
                ratio = if (all.isEmpty()) 0f else solarCount.toFloat() / all.size,
                showDivider = false,
            )
        }
    }

    val monthCounts = IntArray(12)
    all.forEach {
        val cal = Calendar.getInstance().apply { timeInMillis = it.birthDate }
        monthCounts[cal.get(Calendar.MONTH)]++
    }
    item(key = "birthday_stats_month") {
        GroupHeader("出生月份分布")
        StatsCard {
            StatsBarChart(
                values = monthCounts.map { it.toDouble() },
                accent = HeaderGreen,
                label = { "${it + 1}月" },
                valueText = { "${it.toInt()}" },
                // 固定 12 个月：一屏显示、不显示 Y 轴、柱顶写数量、月份斜排
                showValuesAlways = true,
                showYAxis = false,
                fitWidth = true,
                rotateLabels = true,
            )
        }
    }

    val upcoming = sorted.filter { daysUntilNextBirthday(it.thisYearSolar) <= 30 }
    item(key = "birthday_stats_upcoming") {
        GroupHeader("未来 30 天")
        StatsCard {
            if (upcoming.isEmpty()) {
                Text(
                    text = "未来 30 天没有生日",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            } else {
                val shownUpcoming = if (upcomingExpanded) upcoming else upcoming.take(5)
                shownUpcoming.forEachIndexed { index, entry ->
                    val days = daysUntilNextBirthday(entry.thisYearSolar)
                    BirthdayRankRow(
                        name = "${entry.name} · ${birthdayLabel(entry.thisYearSolar)}",
                        value = if (days == 0) "今天" else "${days}天后",
                        ratio = 1f - (days.coerceAtLeast(0).coerceAtMost(30).toFloat() / 30f),
                        showDivider = index != shownUpcoming.lastIndex,
                    )
                }
                if (upcoming.size > 5) {
                    TextButton(
                        onClick = onToggleUpcoming,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    ) {
                        Text(
                            text = if (upcomingExpanded) "收起 ↑" else "展开更多 ↓",
                            style = MaterialTheme.typography.bodySmall,
                            color = HeaderGreen,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun BirthdayRankRow(
    name: String,
    value: String,
    ratio: Float,
    showDivider: Boolean,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(HeaderGreen.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Cake,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = HeaderGreen,
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
                maxLines = 1,
            )
            Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .weight(2f)
                    .height(8.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant, CircleShape),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(ratio.coerceIn(0.02f, 1f))
                        .height(8.dp)
                        .background(HeaderGreen, CircleShape),
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = HeaderGreen,
            )
        }
        if (showDivider) {
            androidx.compose.material3.HorizontalDivider(
                modifier = Modifier.padding(start = 16.dp),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BirthdayEditDialog(
    initial: BirthdayEntry?,
    previewLocal: (BirthdayEntry) -> BirthdayEntry,
    preview: suspend (BirthdayEntry) -> BirthdayEntry,
    onDismiss: () -> Unit,
    onSave: (BirthdayEntry) -> Unit,
    onDelete: (() -> Unit)? = null,
    continueAdding: Boolean? = null,
    onContinueAddingChange: ((Boolean) -> Unit)? = null,
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var calendarType by remember { mutableStateOf(initial?.calendarType ?: BirthdayEntry.SOLAR) }
    var birthDate by remember { mutableStateOf(initial?.birthDate?.takeIf { it != 0L } ?: 0L) }
    var thisYearBirthday by remember { mutableStateOf(initial?.thisYearBirthday) }
    var thisYearSolar by remember { mutableStateOf(initial?.thisYearSolar) }
    var age by remember { mutableStateOf(initial?.age) }
    var ageText by remember { mutableStateOf(initial?.age?.toString() ?: "") }
    var thisYearBirthdayText by remember {
        mutableStateOf(initial?.thisYearBirthday?.let(::fullDateLabel) ?: "")
    }
    var thisYearSolarText by remember {
        mutableStateOf(initial?.thisYearSolar?.let(::fullDateLabel) ?: "")
    }
    var updatedFlagText by remember { mutableStateOf(initial?.updatedFlag ?: BirthdayEntry.NO) }
    var updatedFlag by remember { mutableStateOf(initial?.updatedFlag ?: BirthdayEntry.NO) }
    var derivedYear by remember { mutableStateOf(initial?.derivedYear ?: 0) }
    var idCard by remember { mutableStateOf(initial?.idCard ?: "") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var address by remember { mutableStateOf(initial?.address ?: "") }
    var note by remember { mutableStateOf(initial?.note ?: "") }
    var calculating by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun currentEntry(): BirthdayEntry = (initial ?: BirthdayEntry()).copy(
        name = name.trim(),
        calendarType = calendarType,
        birthDate = birthDate,
        thisYearBirthday = thisYearBirthday,
        thisYearSolar = thisYearSolar,
        updatedFlag = updatedFlag,
        derivedYear = derivedYear,
        age = age,
        idCard = idCard.trim(),
        phone = phone.trim(),
        address = address.trim(),
        note = note.trim(),
    )

    fun syncComputedTexts(source: BirthdayEntry) {
        ageText = source.age?.toString() ?: ""
        thisYearBirthdayText = source.thisYearBirthday?.let(::fullDateLabel) ?: ""
        thisYearSolarText = source.thisYearSolar?.let(::fullDateLabel) ?: ""
    }

    fun onDateSelected(millis: Long) {
        birthDate = millis
        val local = previewLocal(currentEntry())
        thisYearBirthday = local.thisYearBirthday
        thisYearSolar = local.thisYearSolar
        updatedFlag = local.updatedFlag
        age = local.age
        derivedYear = local.derivedYear
        syncComputedTexts(local)
        calculating = true
        scope.launch {
            try {
                val result = preview(local)
                thisYearBirthday = result.thisYearBirthday
                thisYearSolar = result.thisYearSolar
                updatedFlag = result.updatedFlag
                age = result.age
                derivedYear = result.derivedYear
                syncComputedTexts(result)
                if (result.updatedFlag == BirthdayEntry.NO) {
                    error = "农历换算失败，请稍后重新选择日期"
                }
            } catch (e: Exception) {
                updatedFlag = BirthdayEntry.NO
                error = "农历换算失败：${e.message ?: "请稍后重试"}"
            } finally {
                calculating = false
            }
        }
    }

    FormDialogFrame(
        title = if (initial == null) "添加生日" else "编辑生日",
        onDismiss = onDismiss,
        onSave = {
            if (name.isBlank()) {
                error = "请填写「姓名」"
                return@FormDialogFrame
            }
            if (birthDate == 0L) {
                error = "请选择「出生日期」"
                return@FormDialogFrame
            }
            onSave(currentEntry())
        },
        onDelete = onDelete,
        continueAdding = continueAdding,
        onContinueAddingChange = onContinueAddingChange,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BIRTHDAY_TYPES.forEach { value ->
                    val selected = calendarType == value
                    Surface(
                        onClick = {
                            if (calendarType != value) {
                                calendarType = value
                                if (birthDate != 0L) onDateSelected(birthDate)
                            }
                        },
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = value,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            Row(
                modifier = Modifier.clickable { showDatePicker = true },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "出生日期",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (birthDate != 0L) fullDateLabel(birthDate) else "请选择",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowDown,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("姓名") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = ageText,
                onValueChange = {
                    ageText = it.filter { ch -> ch.isDigit() }
                    age = ageText.toIntOrNull()
                },
                label = { Text("年龄") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = thisYearBirthdayText,
                onValueChange = {
                    thisYearBirthdayText = it
                    thisYearBirthday = parseLooseDate(it)
                },
                label = { Text("今年生日") },
                placeholder = { Text("yyyy-MM-dd") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = thisYearSolarText,
                onValueChange = {
                    thisYearSolarText = it
                    thisYearSolar = parseLooseDate(it)
                },
                label = { Text("今年公历生日") },
                placeholder = { Text("yyyy-MM-dd") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "是否已更新",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.weight(1f))
            listOf(BirthdayEntry.YES, BirthdayEntry.NO).forEach { value ->
                val selected = updatedFlagText == value
                Surface(
                    onClick = { updatedFlagText = value; updatedFlag = value },
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.padding(start = 8.dp),
                ) {
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        FormTextField("身份证号码", idCard, { idCard = it }, placeholder = "可不填")
        Spacer(Modifier.height(8.dp))
        FormTextField("手机号码", phone, { phone = it }, placeholder = "可不填")
        Spacer(Modifier.height(8.dp))
        FormTextField("地址", address, { address = it }, placeholder = "可不填")
        Spacer(Modifier.height(8.dp))
        FormTextField("备注", note, { note = it }, placeholder = "可不填")
    }

    if (showDatePicker) {
        val defaultBirthMillis = remember {
            Calendar.getInstance().apply { add(Calendar.YEAR, -25) }.timeInMillis
        }
        val state = rememberDatePickerState(
            initialSelectedDateMillis = datePickerInitialMillis(
                birthDate.takeIf { it != 0L } ?: defaultBirthMillis
            ),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { onDateSelected(localDayFromPicker(it)) }
                    showDatePicker = false
                }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("取消") }
            },
        ) {
            DatePicker(state = state)
        }
    }

    error?.let { message ->
        AlertDialog(
            onDismissRequest = { error = null },
            title = { Text("提示") },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = { error = null }) { Text("确定") } },
        )
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun BirthdayListRow(
    entry: BirthdayEntry,
    showDivider: Boolean,
    onClick: () -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    var menuOpen by remember { mutableStateOf(false) }
    var pressPoint by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    val interactionSource = remember {
        androidx.compose.foundation.interaction.MutableInteractionSource()
    }
    val density = androidx.compose.ui.platform.LocalDensity.current
    val days = daysUntilNextBirthday(entry.thisYearSolar)
    val soon = days in 0..7

    Box(modifier = Modifier.fillMaxWidth()) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .indication(
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
            )
            .pointerInput(onDelete) {
                detectTapGestures(
                    onTap = { onClick() },
                    onLongPress = { offset ->
                        if (onDelete != null) {
                            pressPoint = offset
                            menuOpen = true
                        }
                    },
                )
            }
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                        CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Cake,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = entry.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.width(6.dp))
                    BirthdayTypeBadge(entry.calendarType)
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "出生日期 " + if (entry.birthDate != 0L) {
                        fullDateLabel(entry.birthDate)
                    } else {
                        "—"
                    },
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val festival = entry.thisYearSolar?.let { millis ->
                    val cal = java.util.Calendar.getInstance().apply { timeInMillis = millis }
                    com.fengfeng.notebook.data.birthday.LunarConverter.festivalLabel(
                        cal.get(java.util.Calendar.YEAR),
                        cal.get(java.util.Calendar.MONTH) + 1,
                        cal.get(java.util.Calendar.DAY_OF_MONTH),
                    )
                }.orEmpty()
                Text(
                    text = "今年生日 " + (entry.thisYearSolar?.let(::fullDateLabel) ?: "待换算") +
                        if (festival.isNotBlank()) " · $festival" else "",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(horizontalAlignment = Alignment.End) {
                // 重点是这个即将到来的生日是「多少岁」，不是当前年龄
                Text(
                    text = "距离 " + (entry.age?.let { "${it + 1}" } ?: "—") + " 岁",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(1.dp))
                if (days == Int.MAX_VALUE) {
                    Text(
                        text = "待换算",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "还有",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 2.dp),
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = days.toString(),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFeatureSettings = "tnum",
                            ),
                            fontWeight = FontWeight.SemiBold,
                            color = if (soon) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = "天",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 2.dp),
                        )
                    }
                }
            }
        }
        if (showDivider) {
            Spacer(Modifier.height(12.dp))
            androidx.compose.material3.HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            )
        }
    }

    if (onDelete != null) {
        Box(
            modifier = Modifier.offset(
                x = with(density) { pressPoint.x.toDp() },
                y = with(density) { pressPoint.y.toDp() },
            ),
        ) {
            if (menuOpen) {
                DeletePopup(
                    onDismiss = { menuOpen = false },
                    onDelete = {
                        menuOpen = false
                        onDelete()
                    },
                )
            }
        }
    }
    }
}

/** 公历 / 农历小标签，样式与其它列表徽标一致 */
@Composable
private fun BirthdayTypeBadge(text: String) {
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
        )
    }
}

@Composable
private fun ReadOnlyField(
    label: String,
    value: String,
    calculating: Boolean,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = {},
        label = { Text(label) },
        readOnly = true,
        enabled = false,
        singleLine = true,
        trailingIcon = if (calculating) {
            {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                )
            }
        } else {
            null
        },
        modifier = modifier,
    )
}

private fun monthDayLabel(millis: Long?): String =
    if (millis == null || millis <= 0) {
        ""
    } else {
        SimpleDateFormat("M月d日", Locale.getDefault()).format(Date(millis))
    }

/** 表单里手填的日期：支持 yyyy-MM-dd / yyyy/M/d，解析失败返回 null */
private fun parseLooseDate(text: String): Long? {
    val value = text.trim()
    if (value.isEmpty()) return null
    for (pattern in listOf("yyyy-MM-dd", "yyyy/M/d", "yyyy-M-d", "yyyy年M月d日")) {
        val millis = runCatching {
            java.text.SimpleDateFormat(pattern, Locale.getDefault())
                .apply { isLenient = false }
                .parse(value)
                ?.time
        }.getOrNull()
        if (millis != null) return millis
    }
    return null
}
