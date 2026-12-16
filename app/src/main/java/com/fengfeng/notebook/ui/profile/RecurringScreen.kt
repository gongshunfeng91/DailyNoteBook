package com.fengfeng.notebook.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fengfeng.notebook.data.db.LedgerDao
import com.fengfeng.notebook.data.db.LedgerEntry
import com.fengfeng.notebook.data.db.OptionItem
import com.fengfeng.notebook.data.db.OptionKind
import com.fengfeng.notebook.data.db.OptionRepository
import com.fengfeng.notebook.data.db.RecurringDao
import com.fengfeng.notebook.data.db.RecurringRule
import com.fengfeng.notebook.data.recurring.RecurringManager
import com.fengfeng.notebook.ui.common.FormSearchSelect
import com.fengfeng.notebook.ui.ledger.LedgerEntrySheet
import com.fengfeng.notebook.ui.theme.AmountExpense
import com.fengfeng.notebook.ui.theme.AmountIncome
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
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
    private val ledgerDao: LedgerDao,
) : ViewModel() {
    init {
        viewModelScope.launch { options.ensureSeeded() }
    }

    val rules = ruleDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val categoryItems = options.observe(OptionKind.LEDGER_CATEGORY)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addCategory(name: String, usage: String?, iconKey: String = "") {
        viewModelScope.launch { options.add(OptionKind.LEDGER_CATEGORY, name, usage, iconKey) }
    }

    fun renameCategory(item: OptionItem, newName: String, usage: String?, iconKey: String? = null) {
        viewModelScope.launch { options.rename(item, newName, usage, iconKey) }
    }

    fun deleteCategory(item: OptionItem) {
        viewModelScope.launch {
            if (item.name != "其他") {
                ledgerDao.replaceCategory(item.name, "其他")
            }
            options.disable(item)
        }
    }

    fun reorderCategories(items: List<OptionItem>) {
        viewModelScope.launch { options.reorder(items) }
    }

    suspend fun saveWithBackfill(rule: RecurringRule, startFrom: Long) {
        manager.saveRuleWithBackfill(rule, startFrom)
    }

    fun managerOccurrences(first: Long, period: String, now: Long): List<Long> =
        manager.dueOccurrences(first, period, now)

    fun managerAdvance(from: Long, period: String): Long = manager.advance(from, period)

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

private fun formatDay(millis: Long): String =
    SimpleDateFormat("yyyy年M月d日", Locale.getDefault()).format(Date(millis))

private data class PendingSave(
    val rule: RecurringRule,
    val startFrom: Long,
    val occurrences: List<Long>,
)

@Composable
fun RecurringPage(
    createSignal: Int,
    viewModel: RecurringViewModel = hiltViewModel(),
) {
    val rules by viewModel.rules.collectAsState()
    val categoryItems by viewModel.categoryItems.collectAsState()
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<RecurringRule?>(null) }
    var creating by remember { mutableStateOf(false) }
    var pendingSave by remember { mutableStateOf<PendingSave?>(null) }
    var pendingDelete by remember { mutableStateOf<RecurringRule?>(null) }

    LaunchedEffect(createSignal) {
        if (createSignal > 0) creating = true
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
    ) {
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
        val rule = editing
        val now = remember { System.currentTimeMillis() }
        val initialEntry = remember(rule?.id, creating) {
            rule?.let {
                LedgerEntry(
                    date = it.firstRunAt,
                    direction = it.direction,
                    amount = it.amount,
                    category = it.category,
                    detail = it.title,
                    payment = it.payment,
                    note = it.note,
                )
            }
        }
        val initialCal = remember(rule?.id, creating) {
            Calendar.getInstance().apply {
                timeInMillis = rule?.firstRunAt ?: System.currentTimeMillis()
            }
        }
        var period by remember(rule?.id, creating) { mutableStateOf(rule?.period ?: "MONTH") }
        var hour by remember(rule?.id, creating) {
            mutableStateOf(initialCal.get(Calendar.HOUR_OF_DAY))
        }
        var minute by remember(rule?.id, creating) {
            mutableStateOf(initialCal.get(Calendar.MINUTE) / 5 * 5)
        }

        LedgerEntrySheet(
            categories = categoryItems.map { it.name },
            categoryItems = categoryItems,
            onAddCategory = viewModel::addCategory,
            onRenameCategory = viewModel::renameCategory,
            onDeleteCategory = viewModel::deleteCategory,
            onReorderCategories = viewModel::reorderCategories,
            initial = initialEntry,
            onDelete = rule?.let { { pendingDelete = it } },
            onDismiss = { creating = false; editing = null },
            onSave = { entry, _ ->
                val dateCal = Calendar.getInstance().apply {
                    timeInMillis = entry.date
                    set(Calendar.HOUR_OF_DAY, hour)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val firstRunAt = dateCal.timeInMillis
                val candidate = (rule ?: RecurringRule()).copy(
                    title = entry.detail.trim().ifBlank { "未命名" },
                    direction = entry.direction,
                    amount = entry.amount,
                    category = entry.category,
                    payment = entry.payment,
                    note = entry.note,
                    period = period,
                    firstRunAt = firstRunAt,
                )
                val startFrom = rule?.lastRunAt
                    ?.let { viewModel.managerAdvance(it, period) }
                    ?: firstRunAt
                val occurrences = viewModel.managerOccurrences(startFrom, period, now)
                if (occurrences.isEmpty()) {
                    scope.launch {
                        viewModel.saveWithBackfill(candidate, startFrom)
                        creating = false
                        editing = null
                    }
                } else {
                    pendingSave = PendingSave(candidate, startFrom, occurrences)
                }
            },
            titleOverride = if (rule == null) "新增周期记账" else "编辑周期记账",
            saveText = "保存",
            showContinueAdding = false,
            dateBelow = true,
            extraContent = {
                Column(modifier = Modifier.padding(top = 4.dp)) {
                    Text(
                        text = "周期设置",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(modifier = Modifier.weight(1f)) {
                            FormSearchSelect(
                                label = "执行时间（时）",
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
                }
            },
        )
    }

    pendingSave?.let { pending ->
        val count = pending.occurrences.size
        val shown = pending.occurrences.take(8).joinToString("、") { formatDay(it) }
        val tail = if (count > 8) " 等 $count 次" else ""
        AlertDialog(
            onDismissRequest = { pendingSave = null },
            title = { Text("将补记 $count 条记录") },
            text = {
                Column {
                    Text(
                        text = "${pending.rule.direction} · ${pending.rule.title.ifBlank { "未命名" }} · ¥%.2f".format(pending.rule.amount),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "从首次日期到今天之间，以下记录会一起补上：\n$shown$tail",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val p = pending
                    pendingSave = null
                    scope.launch {
                        viewModel.saveWithBackfill(p.rule, p.startFrom)
                        creating = false
                        editing = null
                    }
                }) { Text("确认补记") }
            },
            dismissButton = {
                TextButton(onClick = { pendingSave = null }) { Text("取消") }
            },
        )
    }

    pendingDelete?.let { rule ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("删除周期记账？") },
            text = {
                Text("「${rule.title.ifBlank { "未命名" }}」删除后不会再自动记账，已经生成的记录不受影响。")
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingDelete = null
                    viewModel.delete(rule)
                    creating = false
                    editing = null
                }) { Text("删除", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("取消") }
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
                        com.fengfeng.notebook.ui.common.StretchySwitch(
                            checked = rule.enabled,
                            onCheckedChange = onToggle,
                        )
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
