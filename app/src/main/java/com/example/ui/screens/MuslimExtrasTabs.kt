package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HajjUmrahCatalog
import com.example.data.InheritanceCalculator
import com.example.data.InheritanceInput
import com.example.data.MissedWorshipPrefs
import com.example.data.QuranicDuasCatalog
import com.example.data.SpouseType
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.Sapphire800
import com.example.ui.theme.Sapphire900
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.Teal600
import java.text.NumberFormat
import java.util.Locale

private fun shareTextExtra(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    runCatching { context.startActivity(Intent.createChooser(intent, "مشاركة")) }
}

private fun copyTextExtra(context: Context, label: String, text: String, onFeedback: (String) -> Unit) {
    val cm = context.getSystemService(ClipboardManager::class.java)
    cm?.setPrimaryClip(ClipData.newPlainText(label, text))
    onFeedback("تم نسخ النص بنجاح.")
}

@Composable
fun InheritanceCalculatorTab() {
    val context = LocalContext.current
    var estateText by remember { mutableStateOf("100000") }
    var spouseType by remember { mutableStateOf(SpouseType.NONE) }
    var wifeCount by remember { mutableIntStateOf(1) }
    var hasFather by remember { mutableStateOf(false) }
    var hasMother by remember { mutableStateOf(true) }
    var sonsCount by remember { mutableIntStateOf(1) }
    var daughtersCount by remember { mutableIntStateOf(1) }

    val fmt = remember { NumberFormat.getNumberInstance(Locale.US).apply { maximumFractionDigits = 2 } }
    val result = remember(estateText, spouseType, wifeCount, hasFather, hasMother, sonsCount, daughtersCount) {
        InheritanceCalculator.calculate(
            InheritanceInput(
                estateAmount = estateText.toDoubleOrNull() ?: 0.0,
                spouseType = spouseType,
                wifeCount = wifeCount,
                hasFather = hasFather,
                hasMother = hasMother,
                sonsCount = sonsCount,
                daughtersCount = daughtersCount
            )
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 820.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(22.dp), color = Sapphire900, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Balance, contentDescription = null, tint = Amber500, modifier = Modifier.size(32.dp))
                    Text("حاسبة المواريث الشرعية", fontFamily = AmiriFontFamily, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Amber500)
                    Text("توزيع تقديري للتركة وفق أحكام الفروض والتعصيب والعول والرد", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.82f), textAlign = TextAlign.Center)
                }
            }
        }

        item {
            OutlinedTextField(
                value = estateText,
                onValueChange = { raw -> estateText = raw.filter { it.isDigit() || it == '.' } },
                label = { Text("إجمالي قيمة التركة (بالعملة المحلية)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("inheritance_estate_input")
            )
        }

        item {
            Text("الزوج / الزوجة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SpouseType.entries.forEach { st ->
                    val sel = spouseType == st
                    FilterChip(
                        selected = sel,
                        onClick = { spouseType = st },
                        label = { Text(st.labelAr, fontWeight = FontWeight.Bold, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Sapphire900, selectedLabelColor = Amber500),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    )
                }
            }
            if (spouseType == SpouseType.WIFE) {
                Spacer(modifier = Modifier.height(6.dp))
                StepperRow("عدد الزوجات", wifeCount, 1..4) { wifeCount = it }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("وجود الأب على قيد الحياة", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Switch(checked = hasFather, onCheckedChange = { hasFather = it })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("وجود الأم على قيد الحياة", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Switch(checked = hasMother, onCheckedChange = { hasMother = it })
                    }
                }
            }
        }

        item { StepperRow("عدد الأبناء الذكور", sonsCount, 0..12) { sonsCount = it } }
        item { StepperRow("عدد البنات الإناث", daughtersCount, 0..12) { daughtersCount = it } }

        items(result.shares) { share ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, Amber600.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(share.heirLabelAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Surface(shape = RoundedCornerShape(50), color = Amber500.copy(alpha = 0.16f)) {
                            Text(share.fractionLabel, style = MaterialTheme.typography.labelSmall, color = Amber600, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                    }
                    Text(share.ruleAr, style = MaterialTheme.typography.labelSmall, color = Teal600)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("النصيب: ${fmt.format(share.totalAmount)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("${fmt.format(share.totalPercent)}%", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Amber600)
                    }
                    share.perPersonAmount?.let { per ->
                        Text("نصيب الفرد الواحد: ${fmt.format(per)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item {
            Surface(shape = RoundedCornerShape(14.dp), color = Sapphire800.copy(alpha = 0.08f), modifier = Modifier.fillMaxWidth()) {
                Text(
                    result.noteAr,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (result.shares.isNotEmpty()) {
            item {
                Button(
                    onClick = {
                        val summary = buildString {
                            appendLine("توزيع الميراث الشرعي (قيمة التركة: ${fmt.format(result.estateAmount)}):")
                            result.shares.forEach {
                                appendLine("• ${it.heirLabelAr} (${it.fractionLabel}): ${fmt.format(it.totalAmount)} (${fmt.format(it.totalPercent)}%)")
                            }
                            appendLine("— تطبيق نور القرآن")
                        }
                        shareTextExtra(context, summary)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Sapphire900, contentColor = Amber500),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("مشاركة ملخص القسمة", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun FidyahKaffarahTab() {
    val context = LocalContext.current
    var familyCount by remember { mutableIntStateOf(4) }
    var fitrPerPersonText by remember { mutableStateOf("45") }
    var missedFastDays by remember { mutableIntStateOf(1) }
    var mealCostText by remember { mutableStateOf("60") }

    val fitrUnit = fitrPerPersonText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 45.0
    val mealCost = mealCostText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 60.0
    val totalFitr = familyCount * fitrUnit
    val totalFitrKg = familyCount * 2.5
    val totalFidyah = missedFastDays * mealCost
    val totalKaffarahYameen = 10 * mealCost
    val fmt = remember { NumberFormat.getNumberInstance(Locale.US).apply { maximumFractionDigits = 2 } }

    LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 820.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(22.dp), color = Sapphire900, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.VolunteerActivism, contentDescription = null, tint = Amber500, modifier = Modifier.size(32.dp))
                    Text("زكاة الفطر والفدية والكفارة", fontFamily = AmiriFontFamily, fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Amber500)
                    Text("احسب صدقاتك الواجبة بدقة وفق عدد الأفراد أو الأيام وقيمة الإطعام في بلدك", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.82f), textAlign = TextAlign.Center)
                }
            }
        }

        // Zakat al-Fitr
        item {
            Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, Amber600.copy(alpha = 0.45f)), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("زكاة الفطر (صاع من قوت البلد)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    StepperRow("عدد أفراد الأسرة", familyCount, 1..25) { familyCount = it }
                    OutlinedTextField(
                        value = fitrPerPersonText,
                        onValueChange = { raw -> fitrPerPersonText = raw.filter { it.isDigit() || it == '.' } },
                        label = { Text("القيمة النقدية للفرد الواحد") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("الإجمالي النقدي: ${fmt.format(totalFitr)} • أو ما يعادل ${fmt.format(totalFitrKg)} كجم من غالب قوت البلد", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Teal600)
                }
            }
        }

        // Fidyah
        item {
            Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, Teal600.copy(alpha = 0.45f)), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("فدية الصيام (إطعام مسكين لكل يوم)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    StepperRow("عدد الأيام", missedFastDays, 1..30) { missedFastDays = it }
                    OutlinedTextField(
                        value = mealCostText,
                        onValueChange = { raw -> mealCostText = raw.filter { it.isDigit() || it == '.' } },
                        label = { Text("تكلفة إطعام مسكين واحد (وجبة متوسطة)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("إجمالي الفدية: ${fmt.format(totalFidyah)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Amber600)
                }
            }
        }

        // Kaffarat al-Yameen
        item {
            Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("كفارة اليمين", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("إطعام 10 مساكين أو كسوتهم أو تحرير رقبة، فإن لم يجد فصيام 3 أيام.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("تكلفة إطعام 10 مساكين: ${fmt.format(totalKaffarahYameen)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = SuccessGreen)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = {
                            shareTextExtra(
                                context,
                                "ملخص الحساب الشرعي:\n• زكاة الفطر ($familyCount أفراد): ${fmt.format(totalFitr)}\n• فدية الصيام ($missedFastDays أيام): ${fmt.format(totalFidyah)}\n• كفارة اليمين (10 مساكين): ${fmt.format(totalKaffarahYameen)}\n— تطبيق نور القرآن"
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("مشاركة الحسبة", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun MissedWorshipTrackerTab(onFeedback: (String) -> Unit = {}) {
    val context = LocalContext.current
    var state by remember(context) { mutableStateOf(MissedWorshipPrefs.load(context)) }

    fun update(next: com.example.data.MissedWorshipState) {
        state = MissedWorshipPrefs.save(context, next)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 820.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(22.dp), color = Sapphire900, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Amber500, modifier = Modifier.size(32.dp))
                    Text("متتبع قضاء الصلوات والصيام", fontFamily = AmiriFontFamily, fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Amber500)
                    Text(
                        "المتبقي: ${state.totalPendingPrayers} صلاة • ${state.fastingDays} يوم صيام  |  المُنجَز: ${state.completedPrayersTotal} صلاة",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        item {
            MissedItemRow("الفجر", state.fajr, onAdd = { update(state.copy(fajr = state.fajr + 1)) }, onDone = {
                if (state.fajr > 0) update(state.copy(fajr = state.fajr - 1, completedPrayersTotal = state.completedPrayersTotal + 1))
            })
        }
        item {
            MissedItemRow("الظهر", state.dhuhr, onAdd = { update(state.copy(dhuhr = state.dhuhr + 1)) }, onDone = {
                if (state.dhuhr > 0) update(state.copy(dhuhr = state.dhuhr - 1, completedPrayersTotal = state.completedPrayersTotal + 1))
            })
        }
        item {
            MissedItemRow("العصر", state.asr, onAdd = { update(state.copy(asr = state.asr + 1)) }, onDone = {
                if (state.asr > 0) update(state.copy(asr = state.asr - 1, completedPrayersTotal = state.completedPrayersTotal + 1))
            })
        }
        item {
            MissedItemRow("المغرب", state.maghrib, onAdd = { update(state.copy(maghrib = state.maghrib + 1)) }, onDone = {
                if (state.maghrib > 0) update(state.copy(maghrib = state.maghrib - 1, completedPrayersTotal = state.completedPrayersTotal + 1))
            })
        }
        item {
            MissedItemRow("العشاء", state.isha, onAdd = { update(state.copy(isha = state.isha + 1)) }, onDone = {
                if (state.isha > 0) update(state.copy(isha = state.isha - 1, completedPrayersTotal = state.completedPrayersTotal + 1))
            })
        }
        item {
            MissedItemRow("أيام صيام رمضان", state.fastingDays, onAdd = { update(state.copy(fastingDays = state.fastingDays + 1)) }, onDone = {
                if (state.fastingDays > 0) update(state.copy(fastingDays = state.fastingDays - 1, completedFastingTotal = state.completedFastingTotal + 1))
            })
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        update(
                            state.copy(
                                fajr = state.fajr + 1, dhuhr = state.dhuhr + 1,
                                asr = state.asr + 1, maghrib = state.maghrib + 1, isha = state.isha + 1
                            )
                        )
                        onFeedback("تمت إضافة يوم كامل (5 صلوات).")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Sapphire900, contentColor = Amber500),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Text("+ يوم كامل", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        update(com.example.data.MissedWorshipState())
                        onFeedback("تم تصفير سجل القضاء.")
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تصفير الكل", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun MissedItemRow(label: String, count: Int, onAdd: () -> Unit, onDone: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("المتبقي: $count", style = MaterialTheme.typography.labelSmall, color = Teal600)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onDone, enabled = count > 0) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = "تم القضاء", tint = if (count > 0) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
                }
                IconButton(onClick = onAdd) {
                    Icon(Icons.Rounded.Add, contentDescription = "إضافة", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun HajjAndUmrahTab(onFeedback: (String) -> Unit = {}) {
    val context = LocalContext.current
    var mode by remember { mutableIntStateOf(0) } // 0 = العمرة, 1 = الحج
    var tawafLap by remember { mutableIntStateOf(0) }
    var saiLap by remember { mutableIntStateOf(0) }
    val steps = if (mode == 0) HajjUmrahCatalog.umrahSteps else HajjUmrahCatalog.hajjDays

    LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 820.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(22.dp), color = Sapphire900, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Mosque, contentDescription = null, tint = Amber500, modifier = Modifier.size(32.dp))
                    Text("دليل ومناسك الحج والعمرة", fontFamily = AmiriFontFamily, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Amber500)
                    Text(HajjUmrahCatalog.TALBIYAH_AR, fontFamily = AmiriFontFamily, fontSize = 18.sp, color = Color.White, textAlign = TextAlign.Center)
                }
            }
        }

        // Interactive 7-Round Tawaf & Sa'i Counters
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                LapCounterCard("عداد الطواف", tawafLap, Modifier.weight(1f), onIncrement = {
                    tawafLap = if (tawafLap < 7) tawafLap + 1 else 7
                    if (tawafLap == 7) onFeedback("تقبّل الله طوافك! أتممت 7 أشواط.")
                }, onReset = { tawafLap = 0 })
                LapCounterCard("عداد السعي", saiLap, Modifier.weight(1f), onIncrement = {
                    saiLap = if (saiLap < 7) saiLap + 1 else 7
                    if (saiLap == 7) onFeedback("تقبّل الله سعيك! أتممت 7 أشواط.")
                }, onReset = { saiLap = 0 })
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(0 to "خطوات العمرة", 1 to "مناسك الحج بالأيام").forEach { (idx, label) ->
                    FilterChip(
                        selected = mode == idx,
                        onClick = { mode = idx },
                        label = { Text(label, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Sapphire900, selectedLabelColor = Amber500),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    )
                }
            }
        }

        items(steps) { step ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier.size(36.dp).clip(CircleShape).background(Amber500.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${step.number}", fontWeight = FontWeight.Bold, color = Amber600)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(step.titleAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(step.subtitleAr, style = MaterialTheme.typography.labelSmall, color = Teal600)
                        }
                        IconButton(onClick = {
                            shareTextExtra(context, "${step.titleAr}\n${step.detailsAr}${step.duaAr?.let { "\nالدعاء: $it" }.orEmpty()}\n— نور القرآن")
                        }) {
                            Icon(Icons.Rounded.Share, contentDescription = "مشاركة الخطوة", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Text(step.detailsAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    step.duaAr?.let { dua ->
                        Surface(shape = RoundedCornerShape(12.dp), color = Sapphire900.copy(alpha = 0.06f), modifier = Modifier.fillMaxWidth()) {
                            Text(dua, fontFamily = AmiriFontFamily, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center, modifier = Modifier.padding(10.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LapCounterCard(title: String, count: Int, modifier: Modifier = Modifier, onIncrement: () -> Unit, onReset: () -> Unit) {
    Surface(
        onClick = onIncrement,
        shape = RoundedCornerShape(18.dp),
        color = if (count >= 7) SuccessGreen.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, if (count >= 7) SuccessGreen else Amber600.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("$count / 7", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = if (count >= 7) SuccessGreen else Amber600)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (count >= 7) "مكتمل" else "اضغط للعد", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                IconButton(onClick = onReset) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "تصفير", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun QuranicDuasTab(onFeedback: (String) -> Unit = {}) {
    val context = LocalContext.current
    var category by remember { mutableStateOf("الكل") }
    var query by remember { mutableStateOf("") }

    val filtered = remember(category, query) {
        QuranicDuasCatalog.all.filter { dua ->
            (category == "الكل" || dua.categoryAr == category) &&
                (query.isBlank() || dua.titleAr.contains(query, true) || dua.textAr.contains(query, true))
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 820.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                placeholder = { Text("ابحث في جوامع الدعاء...") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(QuranicDuasCatalog.categories) { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Sapphire900, selectedLabelColor = Amber500)
                    )
                }
            }
        }
        items(filtered, key = { it.id }) { dua ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, Amber600.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(dua.titleAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("${dua.categoryAr} • ${dua.sourceAr}", style = MaterialTheme.typography.labelSmall, color = Teal600)
                        }
                        Row {
                            IconButton(onClick = { copyTextExtra(context, dua.titleAr, "${dua.textAr}\n(${dua.sourceAr})", onFeedback) }) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ الدعاء", tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { shareTextExtra(context, "${dua.titleAr}\n\n${dua.textAr}\n(${dua.sourceAr})\n\n— تطبيق نور القرآن") }) {
                                Icon(Icons.Rounded.Share, contentDescription = "مشاركة الدعاء", tint = Amber600)
                            }
                        }
                    }
                    Text(
                        text = dua.textAr,
                        fontFamily = AmiriFontFamily,
                        fontSize = 22.sp,
                        lineHeight = 36.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun StepperRow(label: String, value: Int, range: IntRange, onValueChange: (Int) -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onValueChange((value - 1).coerceIn(range)) }, enabled = value > range.first) {
                    Icon(Icons.Rounded.Remove, contentDescription = "إنقاص")
                }
                Text("$value", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Amber600, modifier = Modifier.padding(horizontal = 8.dp))
                IconButton(onClick = { onValueChange((value + 1).coerceIn(range)) }, enabled = value < range.last) {
                    Icon(Icons.Rounded.Add, contentDescription = "زيادة")
                }
            }
        }
    }
}
