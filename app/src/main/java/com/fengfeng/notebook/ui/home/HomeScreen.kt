package com.fengfeng.notebook.ui.home

import android.Manifest
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.background
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold

import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fengfeng.notebook.data.ai.AiFailureReporter
import com.fengfeng.notebook.data.ai.AiOptions
import com.fengfeng.notebook.data.ai.AsrClient
import com.fengfeng.notebook.data.ai.LlmClient
import com.fengfeng.notebook.data.ai.ParseOutcome
import com.fengfeng.notebook.data.ai.ParsedEntry
import com.fengfeng.notebook.data.ai.VoiceDraft
import com.fengfeng.notebook.data.ai.VoiceDraftDispatcher
import com.fengfeng.notebook.data.ai.VoiceEntryParser
import com.fengfeng.notebook.data.ai.VoiceEntryRepository
import com.fengfeng.notebook.data.ai.VoicePlan
import com.fengfeng.notebook.data.ai.VoicePlanResolver
import com.fengfeng.notebook.data.config.ConfigRepository
import com.fengfeng.notebook.data.db.BirthdayDao
import com.fengfeng.notebook.data.db.ExerciseDao
import com.fengfeng.notebook.data.db.FishingDao
import com.fengfeng.notebook.data.db.LedgerDao
import com.fengfeng.notebook.data.db.NotificationDao
import com.fengfeng.notebook.data.db.OptionDao
import com.fengfeng.notebook.data.db.OptionKind
import com.fengfeng.notebook.data.db.OptionSeeds
import com.fengfeng.notebook.data.db.SocialDao
import com.fengfeng.notebook.data.db.SyncState
import com.fengfeng.notebook.notification.NotificationService
import com.fengfeng.notebook.sync.SyncEngine
import com.fengfeng.notebook.ui.common.BusyOverlay
import com.fengfeng.notebook.ui.common.SkeletonBar
import com.fengfeng.notebook.ui.common.SkeletonRow
import com.fengfeng.notebook.ui.common.AppFeedback
import com.fengfeng.notebook.ui.common.PermissionHelper
import com.fengfeng.notebook.ui.common.KvRow
import com.fengfeng.notebook.ui.common.BigNumber
import com.fengfeng.notebook.ui.common.GroupCard
import com.fengfeng.notebook.ui.common.GroupHeader
import com.fengfeng.notebook.ui.common.InfoRow
import com.fengfeng.notebook.ui.common.RowDivider
import com.fengfeng.notebook.ui.common.StatCard
import com.fengfeng.notebook.ui.common.MicButtonState
import com.fengfeng.notebook.ui.common.MicRecordButton
import com.fengfeng.notebook.ui.common.voicePressGesture
import com.fengfeng.notebook.ui.theme.HeaderGreen
import com.fengfeng.notebook.ui.theme.moduleHeaderColor
import com.fengfeng.notebook.ui.voice.ReleaseAction
import com.fengfeng.notebook.ui.voice.VoiceRecordOverlay
import com.fengfeng.notebook.ui.voice.WavRecorder
import com.fengfeng.notebook.ui.common.birthdayLabel
import com.fengfeng.notebook.ui.common.daysUntilNextBirthday
import com.fengfeng.notebook.ui.common.money
import com.fengfeng.notebook.ui.common.startOfMonth
import com.fengfeng.notebook.ui.theme.AmountExpense
import com.fengfeng.notebook.ui.theme.AmountIncome
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import androidx.compose.runtime.rememberCoroutineScope
import java.io.File
import javax.inject.Inject

data class HomeStats(
    val monthExpense: Double = 0.0,
    val monthIncome: Double = 0.0,
    val exerciseCount: Int = 0,
    val exerciseMinutes: Int = 0,
    val socialSent: Double = 0.0,
    val socialReceived: Double = 0.0,
    val fishingWeightJin: Double = 0.0,
    val nextBirthdayName: String = "",
    val nextBirthdayDays: Int = -1,
    val nextBirthdayText: String = "",
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    ledger: LedgerDao,
    exercise: ExerciseDao,
    social: SocialDao,
    fishing: FishingDao,
    birthday: BirthdayDao,
    private val config: ConfigRepository,
    private val engine: SyncEngine,
    notificationDao: NotificationDao,
    private val notifications: NotificationService,
    private val optionDao: OptionDao,
    private val asrClient: AsrClient,
    private val llmClient: LlmClient,
    private val voiceRepository: VoiceEntryRepository,
    private val draftDispatcher: VoiceDraftDispatcher,
    private val aiReporter: AiFailureReporter,
) : ViewModel() {

    val userName: StateFlow<String> = config.userName
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    val lastSyncAt: StateFlow<Long> = config.lastSyncAt
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    val unreadCount: StateFlow<Int> = notificationDao.observeUnreadCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val stats: StateFlow<HomeStats?> = combine(
        ledger.observeAll(),
        exercise.observeAll(),
        social.observeAll(),
        fishing.observeAll(),
        birthday.observeAll(),
    ) { ledgers, exercises, socials, fishings, birthdays ->
        val monthStart = startOfMonth()
        val monthLedgers = ledgers.filter { it.date >= monthStart }
        val monthExercises = exercises.filter { it.date >= monthStart }
        val monthSocials = socials.filter { it.date >= monthStart }
        val monthFishings = fishings.filter { it.date >= monthStart }

        // 农历还没换算出来的先不参与「下一个生日」
        val next = birthdays
            .filter { it.thisYearSolar != null }
            .minByOrNull { daysUntilNextBirthday(it.thisYearSolar) }

        HomeStats(
            monthExpense = monthLedgers.filter {
                it.direction == com.fengfeng.notebook.data.db.LedgerDirection.EXPENSE
            }.sumOf { it.amount },
            monthIncome = monthLedgers.filter {
                it.direction == com.fengfeng.notebook.data.db.LedgerDirection.INCOME
            }.sumOf { it.amount },
            exerciseCount = monthExercises.size,
            exerciseMinutes = monthExercises.sumOf { it.durationMin },
            socialSent = monthSocials.filter { it.direction == "送出" }.sumOf { it.amount },
            socialReceived = monthSocials.filter { it.direction == "收到" }.sumOf { it.amount },
            fishingWeightJin = monthFishings.sumOf { it.weightJin ?: 0.0 },
            nextBirthdayName = next?.name ?: "",
            nextBirthdayDays = next?.let { daysUntilNextBirthday(it.thisYearSolar) } ?: -1,
            nextBirthdayText = next?.let { birthdayLabel(it.thisYearSolar) } ?: "",
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** 待同步条数：含勾选「同时删云端」后等待同步的删除记录 */
    val pendingSync: StateFlow<Int> = combine(
        ledger.observePendingCount(),
        exercise.observePendingCount(),
        social.observePendingCount(),
        fishing.observePendingCount(),
        birthday.observePendingCount(),
    ) { a, b, c, d, e -> a + b + c + d + e }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    private val _syncing = MutableStateFlow(false)
    val syncing = _syncing.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()

    private val _voiceBusy = MutableStateFlow(false)
    val voiceBusy = _voiceBusy.asStateFlow()

    private val _voiceText = MutableStateFlow<String?>(null)
    val voiceText = _voiceText.asStateFlow()

    private val _voiceTarget = MutableStateFlow<String?>(null)
    val voiceTarget = _voiceTarget.asStateFlow()

    val aiConfig: StateFlow<com.fengfeng.notebook.data.ai.AiConfig> = config.aiConfig
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), com.fengfeng.notebook.data.ai.AiConfig())

    fun syncNow() {
        if (_syncing.value) return
        viewModelScope.launch {
            _syncing.value = true
            try {
                // 兜底超时：网络卡住时不要一直转圈
                val report = withTimeoutOrNull(600_000) {
                    engine.syncToCloud(checkStructure = true)
                }
                    ?: com.fengfeng.notebook.sync.SyncReport(
                        fatalError = "同步超时（10 分钟），检查网络或表结构后再试"
                    )
                _message.value = report.summary()
                if (report.fatalError != null || report.failed > 0) {
                    notifications.record(
                        title = "同步失败",
                        message = report.summary(),
                        isError = true,
                    )
                }
            } catch (e: Exception) {
                val detail = e.message ?: "同步失败"
                _message.value = detail
                notifications.record("同步失败", detail, isError = true)
            } finally {
                _syncing.value = false
            }
        }
    }

    private var streamSession: com.fengfeng.notebook.data.ai.AsrStreamSession? = null
    val liveText = MutableStateFlow("")

    /** 开始录音时调用：仅流式模式才连服务端 */
    fun startStreaming() {
        liveText.value = ""
        viewModelScope.launch {
            val cfg = config.aiConfigNow()
            if (cfg.asrMode != com.fengfeng.notebook.data.ai.AsrMode.STREAM.name) return@launch
            if (cfg.asrApiKey.isBlank()) return@launch
            streamSession = asrClient.openStream(cfg) { text -> liveText.value = text }
        }
    }

    fun feedStream(bytes: ByteArray) {
        streamSession?.feed(bytes)
    }

    fun cancelStreaming() {
        streamSession?.cancel()
        streamSession = null
        liveText.value = ""
    }

    /** 收尾并等最多 1.5 秒拿最终文本 */
    private suspend fun awaitStreamText(): String? {
        val session = streamSession ?: return null
        streamSession = null
        session.finish()
        val text = withTimeoutOrNull(1500) {
            while (session.finalText.isBlank() && session.error == null) {
                kotlinx.coroutines.delay(80)
            }
            session.finalText.ifBlank { session.latestText }
        } ?: session.latestText
        liveText.value = ""
        return text.takeIf { it.isNotBlank() }
    }

    fun handleVoice(audio: File, action: ReleaseAction) {
        if (action == ReleaseAction.CANCEL) return
        viewModelScope.launch {
            _voiceBusy.value = true
            try {
                val cfg = config.aiConfigNow()
                if (cfg.asrApiKey.isBlank() || cfg.llmApiKey.isBlank() || cfg.modelId.isBlank()) {
                    reportFailure("请先在「我的 → AI配置」中填写语音识别和模型配置")
                    return@launch
                }
                val streamed = awaitStreamText()
                if (streamed != null) {
                    if (action == ReleaseAction.TRANSCRIBE) _voiceText.value = streamed
                    else parseAndApply(streamed, cfg)
                    return@launch
                }
                val recognized = asrClient.recognize(audio, cfg)
                if (recognized.isFailure) {
                    reportFailure(recognized.exceptionOrNull()?.message ?: "语音识别失败")
                    return@launch
                }
                val text = recognized.getOrThrow()
                if (action == ReleaseAction.TRANSCRIBE) {
                    _voiceText.value = text
                } else {
                    parseAndApply(text, cfg)
                }
            } finally {
                audio.delete()
                _voiceBusy.value = false
            }
        }
    }

    fun submitVoiceText(text: String) {
        _voiceText.value = null
        viewModelScope.launch {
            _voiceBusy.value = true
            parseAndApply(text, config.aiConfigNow())
            _voiceBusy.value = false
        }
    }

    fun dismissVoiceText() {
        _voiceText.value = null
    }

    fun consumeVoiceTarget() {
        _voiceTarget.value = null
    }

    private suspend fun parseAndApply(text: String, cfg: com.fengfeng.notebook.data.ai.AiConfig) {
        val ledgerCategories = optionDao.enabled(OptionKind.LEDGER_CATEGORY)
        val options = AiOptions(
            ledgerCategories = ledgerCategories.map { it.name },
            ledgerExpenseCategories = ledgerCategories
                .filter { OptionSeeds.normalizeUsage(it.usageType) == "支出" }
                .map { it.name },
            ledgerIncomeCategories = ledgerCategories
                .filter { OptionSeeds.normalizeUsage(it.usageType) == "入账" }
                .map { it.name },
            ledgerOtherCategories = ledgerCategories
                .filter { OptionSeeds.normalizeUsage(it.usageType) == "不计入收支" }
                .map { it.name },
            exerciseTypes = optionDao.enabled(OptionKind.EXERCISE_TYPE).map { it.name },
            exerciseUnits = config.exerciseUnits.first(),
            fishSpecies = optionDao.enabled(OptionKind.FISH_SPECIES).map { it.name },
        )
        val completion = llmClient.complete(text, cfg, options)
        if (completion.isFailure) {
            reportFailure(completion.exceptionOrNull()?.message ?: "大模型解析失败")
            return
        }
        val raw = completion.getOrThrow()
        Log.d("VoiceDraft", "llm raw=$raw")
        when (val outcome = VoiceEntryParser.parse(raw, options, text)) {
            is ParseOutcome.Failure -> reportFailure(outcome.message)
            is ParseOutcome.Partial -> {
                outcome.failures.forEach { reportFailure(it) }
                applyEntries(outcome.entries)
            }
            is ParseOutcome.Success -> applyEntries(outcome.entries)
        }
    }

    private suspend fun applyEntries(entries: List<ParsedEntry>) {
        if (entries.isEmpty()) return
        when (val plan = VoicePlanResolver.resolve(entries)) {
            is VoicePlan.Single -> {
                Log.d(
                    "VoiceDraft",
                    "single entry=${plan.entry::class.simpleName} " +
                        "category=${(plan.entry as? ParsedEntry.Ledger)?.category} " +
                        "type=${(plan.entry as? ParsedEntry.Exercise)?.type} " +
                        "species=${(plan.entry as? ParsedEntry.Fishing)?.species} " +
                        "calendar=${(plan.entry as? ParsedEntry.Birthday)?.calendarType}",
                )
                draftDispatcher.emit(VoiceDraft.from(plan.entry))
                _voiceTarget.value = routeOf(plan.entry)
            }
            is VoicePlan.Multi -> {
                val summary = voiceRepository.save(plan.entries)
                val counts = plan.entries.groupingBy { labelOf(it) }.eachCount()
                val detail = counts.entries.joinToString("，") { (name, count) -> "新增$name ${count}条" }
                _message.value = if (summary.failed > 0) {
                    "$detail，失败 ${summary.failed} 条"
                } else {
                    detail
                }
            }
        }
    }

    private fun routeOf(entry: ParsedEntry): String = when (entry) {
        is ParsedEntry.Ledger -> "ledger"
        is ParsedEntry.Exercise -> "exercise"
        is ParsedEntry.Social -> "social"
        is ParsedEntry.Fishing -> "fishing"
        is ParsedEntry.Birthday -> "birthday"
    }

    private fun labelOf(entry: ParsedEntry): String = when (entry) {
        is ParsedEntry.Ledger -> "记账"
        is ParsedEntry.Exercise -> "运动"
        is ParsedEntry.Social -> "人情"
        is ParsedEntry.Fishing -> "钓鱼"
        is ParsedEntry.Birthday -> "生日"
    }

    fun reportVoiceError(message: String) {
        viewModelScope.launch { reportFailure(message) }
    }

    /** 麦克风未配置 AI 时的提示，弹出对话框让用户去配置 */
    private val _aiNotice = MutableStateFlow<String?>(null)
    val aiNotice = _aiNotice.asStateFlow()

    fun showAiNotice(message: String) {
        _aiNotice.value = message
    }

    fun dismissAiNotice() {
        _aiNotice.value = null
    }

    private suspend fun reportFailure(message: String) {
        _message.value = "语音录入失败"
        aiReporter.report("语音录入失败", message)
    }

    fun clearMessage() {
        _message.value = null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenProfile: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenVoiceTarget: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val statsState by viewModel.stats.collectAsState()
    val stats = statsState ?: HomeStats()
    val statsLoading = statsState == null
    val pendingSync by viewModel.pendingSync.collectAsState()
    val name by viewModel.userName.collectAsState()
    val lastSyncAt by viewModel.lastSyncAt.collectAsState()
    val syncing by viewModel.syncing.collectAsState()
    val unreadCount by viewModel.unreadCount.collectAsState()
    val message by viewModel.message.collectAsState()
    val liveText by viewModel.liveText.collectAsState()
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    var showCalendar by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        com.fengfeng.notebook.ui.common.TabReselect.events.collect {
            listState.animateScrollToItem(0)
            viewModel.syncNow()
        }
    }
    val voiceBusy by viewModel.voiceBusy.collectAsState()
    val voiceText by viewModel.voiceText.collectAsState()
    val voiceTarget by viewModel.voiceTarget.collectAsState()
    val aiConfig by viewModel.aiConfig.collectAsState()
    val aiNotice by viewModel.aiNotice.collectAsState()

    val context = LocalContext.current
    val recorder = remember { WavRecorder(context) }
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    var recording by remember { mutableStateOf(false) }
    var voiceAmplitude by remember { mutableFloatStateOf(0f) }
    var editingVoice by remember { mutableStateOf(false) }
    var voiceEditText by remember { mutableStateOf("") }
    var dragX by remember { mutableStateOf(0f) }
    var hasRecordPermission by remember {
        mutableStateOf(PermissionHelper.hasRecordAudio(context))
    }
    androidx.activity.compose.BackHandler(enabled = editingVoice) {
        editingVoice = false
        voiceEditText = ""
    }

    LaunchedEffect(voiceText) {
        voiceText?.let {
            voiceEditText = it
            editingVoice = true
            viewModel.dismissVoiceText()
        }
    }

    LaunchedEffect(recording) {
        while (recording) {
            voiceAmplitude = recorder.amplitude
            kotlinx.coroutines.delay(60)
        }
        if (!recording) voiceAmplitude = 0f
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasRecordPermission = granted || PermissionHelper.hasRecordAudio(context)
        if (!hasRecordPermission) {
            viewModel.reportVoiceError("需要录音权限才能使用语音录入，请在系统设置中开启")
        }
    }

    LaunchedEffect(voiceTarget) {
        val target = voiceTarget
        if (target != null) {
            onOpenVoiceTarget(target)
            viewModel.consumeVoiceTarget()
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
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
            item(key = "header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(moduleHeaderColor())
                        .padding(start = 16.dp, end = 8.dp, top = 16.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (name.isBlank()) "日常记" else "你好，$name",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(6.dp))
                        val homeWarm = androidx.compose.runtime.remember {
                            com.fengfeng.notebook.ui.common.ModuleWarmLines.randomFor("首页")
                        }
                        Text(
                            text = homeWarm,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(onClick = { viewModel.syncNow() }, enabled = !syncing) {
                        Icon(
                            Icons.Filled.Refresh,
                            contentDescription = "同步",
                            tint = Color.White,
                        )
                    }
                    IconButton(onClick = onOpenNotifications) {
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge { Text(unreadCount.toString()) }
                                }
                            },
                        ) {
                            Icon(
                                Icons.Filled.Notifications,
                                contentDescription = "通知中心",
                                tint = Color.White,
                            )
                        }
                    }
                    IconButton(onClick = onOpenProfile) {
                        Icon(
                            Icons.Filled.Person,
                            contentDescription = "我的",
                            tint = Color.White,
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.padding(start = 16.dp, end = 12.dp, top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (statsLoading) {
                        SkeletonBar(width = 96.dp, height = 26.dp)
                        Spacer(Modifier.width(16.dp))
                        SkeletonBar(width = 96.dp, height = 26.dp)
                        Spacer(Modifier.weight(1f))
                    } else {
                        val expenseText = "¥${money(stats.monthExpense)}"
                        val incomeText = "¥${money(stats.monthIncome)}"
                        val longest = maxOf(expenseText.length, incomeText.length)
                        val moneySize = when {
                            longest >= 10 -> 17.sp
                            longest >= 9 -> 19.sp
                            longest >= 8 -> 21.sp
                            else -> 24.sp
                        }
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            BigNumber(
                                value = expenseText,
                                label = "本月支出",
                                color = AmountExpense,
                                valueFontSize = moneySize,
                            )
                            BigNumber(
                                value = incomeText,
                                label = "本月收入",
                                color = AmountIncome,
                                valueFontSize = moneySize,
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    TodayCalendarCard(onClick = { showCalendar = true })
                }
            }

            item { GroupHeader("本月概览") }

            item {
                GroupCard(modifier = Modifier.padding(horizontal = 12.dp)) {
                    if (statsLoading) {
                        repeat(4) { index ->
                            if (index > 0) RowDivider()
                            SkeletonRow()
                        }
                    } else {
                        InfoRow("运动", "${stats.exerciseCount} 次 · ${stats.exerciseMinutes} 分钟")
                        RowDivider()
                        InfoRow(
                            label = "人情送出",
                            value = "¥${money(stats.socialSent)}",
                            valueColor = AmountExpense,
                        )
                        RowDivider()
                        InfoRow(
                            label = "人情收到",
                            value = "¥${money(stats.socialReceived)}",
                            valueColor = AmountIncome,
                        )
                        RowDivider()
                        InfoRow("钓鱼", "${money(stats.fishingWeightJin)} 斤")
                    }
                }
            }

            item { GroupHeader("下一个生日") }

            item {
                GroupCard(modifier = Modifier.padding(horizontal = 12.dp)) {
                    if (statsLoading) {
                        SkeletonRow()
                        RowDivider()
                        SkeletonRow()
                    } else if (stats.nextBirthdayName.isBlank()) {
                        InfoRow("还没有记录生日", "—")
                    } else {
                        InfoRow(stats.nextBirthdayName, stats.nextBirthdayText)
                        RowDivider()
                        InfoRow(
                            label = "倒计时",
                            value = if (stats.nextBirthdayDays == 0) {
                                "就是今天"
                            } else {
                                "还有 ${stats.nextBirthdayDays} 天"
                            },
                        )
                    }
                }
            }

            item { GroupHeader("同步") }

            item {
                GroupCard(modifier = Modifier.padding(horizontal = 12.dp)) {
                    InfoRow("待同步", "$pendingSync 条")
                    RowDivider()
                    InfoRow(
                        label = "上次同步",
                        value = if (lastSyncAt <= 0) {
                            "还没同步过"
                        } else {
                            java.text.SimpleDateFormat(
                                "MM-dd HH:mm",
                                java.util.Locale.getDefault(),
                            ).format(java.util.Date(lastSyncAt))
                        },
                    )
                }
            }
            }

            val aiReady = aiConfig.asrApiKey.isNotBlank() &&
                aiConfig.llmApiKey.isNotBlank() &&
                aiConfig.modelId.isNotBlank()
            val noticeAiRequired = {
                viewModel.showAiNotice(
                    "语音录入需要先配置语音识别和大模型。请到「我的 → AI配置」填写 " +
                        "ASR API Key、大模型 API Key 和模型 ID，保存后再回到首页使用。"
                )
            }
            // 整个胶囊按钮都能按住说话，话筒只是左侧的图标
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp, vertical = 10.dp)
                    .fillMaxWidth()
                    .height(56.dp)
                    .then(
                        if (aiReady) {
                            Modifier.voicePressGesture(
                                enabled = true,
                                onPressStart = {
                                    if (!PermissionHelper.hasRecordAudio(context)) {
                                        viewModel.reportVoiceError(
                                            "需要录音权限才能使用语音录入，请在系统设置中开启"
                                        )
                                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    } else {
                                        recording = true
                                        dragX = 0f
                                        voiceAmplitude = 0f
                                        viewModel.startStreaming()
                                        recorder.onChunk = { chunk -> viewModel.feedStream(chunk) }
                                        recorder.start()
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                },
                                onDrag = { dragX = it },
                                onRelease = { action ->
                                    recording = false
                                    haptics.performHapticFeedback(
                                        if (action == ReleaseAction.CANCEL) {
                                            HapticFeedbackType.LongPress
                                        } else {
                                            HapticFeedbackType.TextHandleMove
                                        }
                                    )
                                    recorder.onChunk = null
                                    if (action == ReleaseAction.CANCEL) viewModel.cancelStreaming()
                                    val file = recorder.stop()
                                    if (file != null && action != ReleaseAction.CANCEL) {
                                        viewModel.handleVoice(file, action)
                                    } else {
                                        file?.delete()
                                    }
                                    dragX = 0f
                                },
                            )
                        } else {
                            Modifier.clickable { noticeAiRequired() }
                        }
                    ),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        MicRecordButton(
                            state = when {
                                recording -> MicButtonState.ACTIVE
                                aiReady -> MicButtonState.IDLE
                                else -> MicButtonState.DISABLED
                            },
                            modifier = Modifier.size(24.dp),
                            gestureEnabled = false,
                            ringSize = 40.dp,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (recording) "正在录音…" else "按住说话",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (aiReady) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (aiReady) {
                                "松手发送，左右滑动可取消或编辑"
                            } else {
                                "需要先在「我的 → AI 配置」开启"
                            },
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            BusyOverlay(
                active = syncing || voiceBusy,
                text = if (syncing) "正在同步…" else "正在识别并解析语音…",
            )
            if (recording || editingVoice) {
                VoiceRecordOverlay(
                    dragX = if (editingVoice) 0f else dragX,
                    amplitude = voiceAmplitude,
                    liveText = if (editingVoice) "" else liveText,
                    editing = editingVoice,
                    editText = voiceEditText,
                    onEditTextChange = { voiceEditText = it },
                    onSend = {
                        viewModel.submitVoiceText(voiceEditText)
                        editingVoice = false
                        voiceEditText = ""
                    },
                    onCancel = {
                        editingVoice = false
                        voiceEditText = ""
                    },
                )
            }
            if (showCalendar) {
                com.fengfeng.notebook.ui.common.CalendarDialog(
                    onDismiss = { showCalendar = false },
                )
            }
            AppFeedback(message = message, onDismiss = viewModel::clearMessage)

            aiNotice?.let { notice ->
                AlertDialog(
                    onDismissRequest = viewModel::dismissAiNotice,
                    title = { Text("语音录入暂不可用") },
                    text = { Text(notice) },
                    confirmButton = {
                        TextButton(onClick = viewModel::dismissAiNotice) { Text("知道了") }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                viewModel.dismissAiNotice()
                                onOpenProfile()
                            }
                        ) { Text("去配置") }
                    },
                )
            }
        }
    }
}

@Composable
private fun TodayCalendarCard(onClick: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val cal = remember { java.util.Calendar.getInstance() }
    val year = cal.get(java.util.Calendar.YEAR)
    val month = cal.get(java.util.Calendar.MONTH) + 1
    val day = cal.get(java.util.Calendar.DAY_OF_MONTH)
    val info = remember { com.fengfeng.notebook.data.birthday.LunarConverter.dayInfo(year, month, day) }
    val art = remember { com.fengfeng.notebook.data.birthday.CalendarArt.forDate(year, month, day) }
    val dark = androidx.compose.foundation.isSystemInDarkTheme()

    val cardColor = if (dark) Color(0xFF221E19) else Color(0xFFFFFCF5)
    val cardLine = if (dark) Color.White.copy(alpha = 0.08f) else Color(0xFFE8DEC9)
    val ink = if (dark) Color(0xFFF3EDDF) else Color(0xFF211E19)
    val muted = if (dark) Color(0xFFA69D8C) else Color(0xFF6C6457)
    val zodiacAlpha = if (dark) 0.12f else 0.085f
    val sceneAlpha = if (dark) 0.16f else 0.30f
    val weekShort = info.weekday.replace("星期", "周")

    fun resId(name: String): Int =
        context.resources.getIdentifier(name, "drawable", context.packageName)

    Surface(
        onClick = onClick,
        modifier = Modifier
            .width(110.dp)
            .height(76.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = listOf(
                    "${year}年${month}月${day}日",
                    info.weekday,
                    "农历${info.lunarText}",
                    art.sceneKey?.let { "" } ?: "",
                ).filter { it.isNotBlank() }.joinToString(" ")
            },
        shape = RoundedCornerShape(12.dp),
        color = cardColor,
        border = androidx.compose.foundation.BorderStroke(1.dp, cardLine),
        shadowElevation = if (dark) 0.dp else 2.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(12.dp)),
        ) {
            // 底纹：节气/节假日用插画，普通日用当年生肖线描
            val sceneKey = art.sceneKey
            if (sceneKey != null) {
                val id = remember(sceneKey) { resId("scene_$sceneKey") }
                if (id != 0) {
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.res.painterResource(id),
                        contentDescription = null,
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(sceneAlpha),
                    )
                }
            } else {
                val zodiacKey = art.zodiacKey
                if (zodiacKey != null) {
                    val id = remember(zodiacKey) { resId("ic_zodiac_$zodiacKey") }
                    if (id != 0) {
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.res.painterResource(id),
                            contentDescription = null,
                            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(ink),
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(68.dp)
                                .alpha(zodiacAlpha),
                        )
                    }
                }
            }

            // 顶行：年月 + 星期
            Text(
                text = "${year}年${month}月",
                style = androidx.compose.ui.text.TextStyle(
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.1.sp,
                ),
                color = muted,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 8.dp, top = 6.dp),
            )
            Text(
                text = weekShort,
                style = androidx.compose.ui.text.TextStyle(
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.2.sp,
                ),
                color = ink,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 8.dp, top = 6.dp),
            )

            // 主体行：大号日 + 右侧竖列（朱印 + 农历）
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 9.dp, end = 2.dp, top = 16.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = day.toString(),
                    style = androidx.compose.ui.text.TextStyle(
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                        fontSize = 36.sp,
                        lineHeight = 36.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.5).sp,
                        fontFeatureSettings = "tnum",
                    ),
                    color = ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(min = 40.dp),
                )
                Spacer(Modifier.width(3.dp))
                Column(
                    modifier = Modifier
                        .width(41.dp)
                        .height(50.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = if (art.sealKey != null) {
                        Arrangement.SpaceBetween
                    } else {
                        Arrangement.Bottom
                    },
                ) {
                    val sealKey = art.sealKey
                    if (sealKey != null) {
                        val id = remember(sealKey) { resId("seal_$sealKey") }
                        if (id != 0) {
                            androidx.compose.foundation.Image(
                                painter = androidx.compose.ui.res.painterResource(id),
                                contentDescription = null,
                                modifier = Modifier
                                    .align(Alignment.Start)
                                    .padding(start = 1.dp, top = 6.dp)
                                    .size(width = 13.dp, height = 19.dp)
                                    .rotate(2f),
                            )
                        } else {
                            Spacer(Modifier.height(22.dp))
                        }
                    }
                    Text(
                        text = info.lunarText,
                        style = androidx.compose.ui.text.TextStyle(
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.sp,
                        ),
                        color = muted,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(bottom = 1.dp),
                    )
                }
            }
        }
    }
}
