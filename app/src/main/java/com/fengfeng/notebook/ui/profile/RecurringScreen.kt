package com.fengfeng.notebook.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fengfeng.notebook.data.db.LedgerEntry
import com.fengfeng.notebook.data.db.OptionItem
import com.fengfeng.notebook.data.db.OptionKind
import com.fengfeng.notebook.data.db.OptionRepository
import com.fengfeng.notebook.data.db.OptionSeeds
import com.fengfeng.notebook.data.db.RecurringDao
import com.fengfeng.notebook.data.db.RecurringRule
import com.fengfeng.notebook.data.recurring.RecurringManager
import com.fengfeng.notebook.ui.common.FormDateRow
import com.fengfeng.notebook.ui.common.FormDialogFrame
import com.fengfeng.notebook.ui.common.FormSearchSelect
import com.fengfeng.notebook.ui.common.FormTextField
import com.fengfeng.notebook.ui.common.StretchySwitch
import com.fengfeng.notebook.ui.common.filterDecimal2
import com.fengfeng.notebook.ui.ledger.LEDGER_DIRECTION_VALUES
import com.fengfeng.notebook.ui.ledger.LEDGER_PAYMENTS
import com.fengfeng.notebook.ui.theme.AmountExpense
import com.fengfeng.notebook.ui.theme.AmountIncome
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class RecurringViewModel @Inject constructor(
    private val ruleDao: RecurringDao,
    private val manager: RecurringManager,
    private val options: OptionRepository,
) : ViewModel() {
    init {
        viewModelScope.launch { options.ensureSeeded() }
    }

    val rules = ruleDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val categoryItems = options.observe(OptionKind.LEDGER_CATEGORY)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun save(rule: RecurringRule) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val first = if (rule.firstRunAt > 0L) rule.firstRunAt else now
            val next = manager.initialNextRun(first, rule.period, now)
            ruleDao.upsert(
                rule.copy(
                    firstRunAt = first,
                    nextRunAt = next,
                    updatedAt = now,
                    createdAt = if (rule.id == 0L) now else rule.createdAt,
                )
            )
        }
    }

    fun setEnabled(rule: RecurringRule, enabled: Boolean) {
        viewModelScope.launch {
            ruleDao.upsert(rule.copy(enabled = enabled, updatedAt = System.currentTimeMillis()))
        }
    }

    fun delete(rule: RecurringRule) {
        viewModelScope.launch { ruleDao.delete(rule) }
    }
}

private val PERIODS = listOf("DAY" to "每天", "WEEK" to "每周", "MONTH" to "每月", "YEAR" to "每年")

private fun periodLabel(period: String): String =
    PERIODS.firstOrNull { it.first == period }?.second ?: "每月"

private fun formatRunAt(millis: Long): String =
    SimpleDateFormat("yyyy年M月d日 HH:mm", Locale.getDefault()).format(Date(millis))

@Composable
fun RecurringPage(
    createSignal: Int,
    viewModel: RecurringViewModel = hiltViewModel(),
) {
    val rules by viewModel.rules.collectAsState()
    val categoryItems by viewModel.categoryItems.collectAsState()
    var editing by remember { mutableStateOf<RecurringRule?>(null) }
    var creating by remember { mutableStateOf(false) }

    LaunchedEffect(createSignal) {
        if (createSignal > 0) creating = true
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 12.dp, bottom = 32.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
            ) {
                Text(
                    text = "到日子自动记一笔，周期与时间可自由设置。错过的会补记，一次最多补 ${RecurringManager.MAX_CATCH_UP} 期。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
        }
        if (rules.isEmpty()) {
            item {
                Text(
                    text = "还没有周期记账。点右上角「新增」，把房贷、房租、公积金收入这类固定收支交给它。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 16.dp),
                )
            }
        }
        items(rules, key = { it.id }) { rule ->
            RecurringRuleCard(
                rule = rule,
                onToggle = { viewModel.setEnabled(rule, it) },
                onClick = { editing = rule },
            )
        }
    }

    if (creating || editing != null) {
        RecurringEditDialog(
            initial = editing,
            categoryItems = categoryItems,
            onDismiss = { creating = false; editing = null },
            onSave = { viewModel.save(it); creating = false; editing = null },
            onDelete = editing?.let { rule ->
                { viewModel.delete(rule); editing = null }
            },
        )
    }
}

@Composable
private fun RecurringRuleCard(
    rule: RecurringRule,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
) {
    val amountColor = when (rule.direction) {
        "收入" -> AmountIncome
        "支出" -> AmountExpense
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val badgeText = if (rule.enabled) "正在运行" else "已停用"
    val primary = MaterialTheme.colorScheme.primary

    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = primary.copy(alpha = 0.12f),
                    modifier = Modifier.size(38.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = when (rule.direction) {
                                "收入" -> "收"
                                "支出" -> "支"
                                else -> "账"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = rule.title.ifBlank { "未命名" },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(2.dp))
                    val sub = buildList {
                        add(periodLabel(rule.period))
                        add(rule.direction)
                        if (rule.category.isNotBlank()) add(rule.category)
                        if (rule.payment.isNotBlank()) add(rule.payment)
                    }.joinToString(" · ")
                    Text(
                        text = sub,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "¥%.2f".format(rule.amount),
                    style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.SemiBold,
                    color = amountColor,
                )
            }

            Spacer(Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (rule.enabled && rule.nextRunAt > 0) {
                                "将于 ${formatRunAt(rule.nextRunAt)} 再次添加"
                            } else {
                                "已停用，开启后会按周期继续记账"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (rule.enabled) primary.copy(alpha = 0.12f) else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            },
                        ) {
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (rule.enabled) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        StretchySwitch(checked = rule.enabled, onCheckedChange = onToggle)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "已自动记录 ${rule.runCount} 笔 · 永久有效",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun RecurringEditDialog(
    initial: RecurringRule?,
    categoryItems: List<OptionItem>,
    onDismiss: () -> Unit,
    onSave: (RecurringRule) -> Unit,
    onDelete: (() -> Unit)?,
) {
    val now = remember { System.currentTimeMillis() }
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var direction by remember { mutableStateOf(initial?.direction ?: "支出") }
    var amount by remember {
        mutableStateOf(initial?.amount?.takeIf { it > 0 }?.let { "%.2f".format(it) } ?: "")
    }
    var category by remember { mutableStateOf(initial?.category ?: "") }
    var payment by remember { mutableStateOf(initial?.payment ?: "") }
    var note by remember { mutableStateOf(initial?.note ?: "") }
    var period by remember { mutableStateOf(initial?.period ?: "MONTH") }
    var date by remember {
        mutableStateOf(initial?.firstRunAt ?: defaultFirstRun(now))
    }
    val initialCal = remember(initial) {
        Calendar.getInstance().apply {
            timeInMillis = initial?.firstRunAt ?: now
        }
    }
    var hour by remember { mutableStateOf(initialCal.get(Calendar.HOUR_OF_DAY)) }
    var minute by remember { mutableStateOf(initialCal.get(Calendar.MINUTE) / 5 * 5) }

    val usage = when (direction) {
        "收入" -> "入账"
        "不计入" -> "不计入收支"
        else -> "支出"
    }
    val categories = remember(categoryItems, usage) {
        categoryItems
            .filter { OptionSeeds.normalizeUsage(it.usageType) == usage }
            .map { it.name }
    }
    if (category.isBlank() && categories.isNotEmpty()) category = categories.first()

    FormDialogFrame(
        title = if (initial == null) "新增周期记账" else "编辑周期记账",
        onDismiss = onDismiss,
        onSave = {
            val base = Calendar.getInstance().apply {
                timeInMillis = date
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            onSave(
                (initial ?: RecurringRule()).copy(
                    title = title.trim(),
                    direction = direction,
                    amount = amount.toDoubleOrNull() ?: 0.0,
                    category = category.ifBlank { "其他" },
                    payment = payment,
                    note = note.trim(),
                    period = period,
                    firstRunAt = base,
                )
            )
        },
        onDelete = onDelete,
    ) {
        FormTextField("名称", title, { title = it }, placeholder = "如 房贷、房租、公积金收入")
        Spacer(Modifier.height(8.dp))
        FormSearchSelect("收支", LEDGER_DIRECTION_VALUES, direction, {
            direction = it
            category = ""
        })
        Spacer(Modifier.height(8.dp))
        FormTextField(
            label = "金额（元）",
            value = amount,
            number = true,
            onValueChange = { amount = filterDecimal2(it) },
        )
        Spacer(Modifier.height(8.dp))
        FormSearchSelect(
            label = "分类",
            options = categories,
            selected = category,
            onSelect = { category = it },
            allowAdd = true,
        )
        Spacer(Modifier.height(8.dp))
        FormSearchSelect(
            label = "支付方式（可不填）",
            options = LEDGER_PAYMENTS,
            selected = payment,
            onSelect = { payment = it },
            allowClear = true,
        )
        Spacer(Modifier.height(8.dp))
        Text("周期", style = MaterialTheme.typography.labelMedium)
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PERIODS.forEach { (key, label) ->
                val selected = period == key
                Surface(
                    onClick = { period = key },
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        FormDateRow("首次日期", date, { date = it })
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                FormSearchSelect(
                    label = "时",
                    options = (0..23).map { "%02d".format(it) },
                    selected = "%02d".format(hour),
                    onSelect = { hour = it.toIntOrNull() ?: hour },
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                FormSearchSelect(
                    label = "分",
                    options = (0..55 step 5).map { "%02d".format(it) },
                    selected = "%02d".format(minute),
                    onSelect = { minute = it.toIntOrNull() ?: minute },
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        FormTextField("备注", note, { note = it }, placeholder = "可不填")
    }
}

private fun defaultFirstRun(now: Long): Long = now
