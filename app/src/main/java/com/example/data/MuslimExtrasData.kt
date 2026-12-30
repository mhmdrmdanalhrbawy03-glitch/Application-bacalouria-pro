package com.example.data

import android.content.Context
import java.util.Calendar
import kotlin.math.abs

/**
 * Pure-Kotlin Sunni Islamic Inheritance (علم الفرائض) calculator.
 * Covers the primary heirs: Spouse (Husband or 1..4 Wives), Father, Mother, Sons, and Daughters.
 * Handles fixed shares (أصحاب الفروض), residue (العصبات 2:1), and Awl (العول) normalization.
 */
enum class SpouseType(val labelAr: String) {
    NONE("بدون زوج/زوجة"),
    HUSBAND("زوج"),
    WIFE("زوجة / زوجات")
}

data class InheritanceInput(
    val estateAmount: Double,
    val spouseType: SpouseType = SpouseType.NONE,
    val wifeCount: Int = 1,
    val hasFather: Boolean = false,
    val hasMother: Boolean = false,
    val sonsCount: Int = 0,
    val daughtersCount: Int = 0
)

data class HeirShare(
    val heirLabelAr: String,
    val ruleAr: String,
    val fractionLabel: String,
    val totalPercent: Double,
    val totalAmount: Double,
    val perPersonAmount: Double? = null,
    val count: Int = 1
)

data class InheritanceResult(
    val estateAmount: Double,
    val shares: List<HeirShare>,
    val noteAr: String,
    val appliedAwl: Boolean = false,
    val appliedRadd: Boolean = false,
    val unallocatedAmount: Double = 0.0
)

object InheritanceCalculator {
    fun calculate(input: InheritanceInput): InheritanceResult {
        val estate = input.estateAmount.coerceAtLeast(0.0)
        val hasChildren = input.sonsCount > 0 || input.daughtersCount > 0
        val hasSons = input.sonsCount > 0
        val totalChildren = input.sonsCount + input.daughtersCount
        val safeWives = input.wifeCount.coerceIn(1, 4)

        data class RawPart(
            val label: String,
            val rule: String,
            val fractionLabel: String,
            val weight: Double,
            val count: Int = 1,
            val isSpouse: Boolean = false
        )

        val parts = mutableListOf<RawPart>()
        var fixedSum = 0.0

        // 1. Spouse (الزوج / الزوجة)
        when (input.spouseType) {
            SpouseType.HUSBAND -> {
                val share = if (hasChildren) 0.25 else 0.5
                parts.add(
                    RawPart(
                        label = "الزوج",
                        rule = if (hasChildren) "الربع لوجود الفرع الوارث" else "النصف لعدم وجود الفرع الوارث",
                        fractionLabel = if (hasChildren) "1/4" else "1/2",
                        weight = share,
                        isSpouse = true
                    )
                )
                fixedSum += share
            }
            SpouseType.WIFE -> {
                val share = if (hasChildren) 0.125 else 0.25
                parts.add(
                    RawPart(
                        label = if (safeWives > 1) "الزوجات ($safeWives)" else "الزوجة",
                        rule = if (hasChildren) "الثمن لوجود الفرع الوارث" else "الربع لعدم وجود الفرع الوارث",
                        fractionLabel = if (hasChildren) "1/8" else "1/4",
                        weight = share,
                        count = safeWives,
                        isSpouse = true
                    )
                )
                fixedSum += share
            }
            SpouseType.NONE -> Unit
        }

        // 2. Mother (الأم)
        if (input.hasMother) {
            // Standard Umariyyah handling when Spouse + Father + Mother with no children
            val isUmariyyah = !hasChildren && input.hasFather && input.spouseType != SpouseType.NONE
            val (share, frac, rule) = when {
                hasChildren -> Triple(1.0 / 6.0, "1/6", "السدس لوجود الفرع الوارث")
                isUmariyyah -> {
                    val remAfterSpouse = (1.0 - fixedSum).coerceAtLeast(0.0)
                    Triple(remAfterSpouse / 3.0, "ثلث الباقي", "ثلث الباقي (المسألة العمرية)")
                }
                else -> Triple(1.0 / 3.0, "1/3", "الثلث لعدم وجود الفرع الوارث")
            }
            parts.add(RawPart("الأم", rule, frac, share))
            fixedSum += share
        }

        // 3. Father fixed share if children exist
        val fatherGetsFixedSixth = input.hasFather && hasChildren
        if (fatherGetsFixedSixth) {
            val sixth = 1.0 / 6.0
            parts.add(
                RawPart(
                    label = "الأب",
                    rule = if (hasSons) "السدس فرضاً لوجود الابن" else "السدس فرضاً + الباقي تعصيباً إن وُجد",
                    fractionLabel = "1/6",
                    weight = sixth
                )
            )
            fixedSum += sixth
        }

        // 4. Daughters fixed share if no sons
        if (!hasSons && input.daughtersCount > 0) {
            val share = if (input.daughtersCount == 1) 0.5 else (2.0 / 3.0)
            val frac = if (input.daughtersCount == 1) "1/2" else "2/3"
            val label = if (input.daughtersCount == 1) "البنت" else "البنات (${input.daughtersCount})"
            val rule = if (input.daughtersCount == 1) "النصف للواحدة عند عدم وجود ابن" else "الثلثان للتعدد عند عدم وجود ابن"
            parts.add(RawPart(label, rule, frac, share, count = input.daughtersCount))
            fixedSum += share
        }

        // 5. Residue (العصبة) or Awl / Radd
        var appliedAwl = false
        var appliedRadd = false
        val remaining = 1.0 - fixedSum
        val hasResiduaryHeir = hasSons || input.hasFather

        if (remaining > 1e-9) {
            when {
                hasSons -> {
                    val units = input.sonsCount * 2 + input.daughtersCount
                    val sonTotal = remaining * (input.sonsCount * 2.0 / units)
                    val sonLabel = if (input.sonsCount == 1) "الابن" else "الأبناء (${input.sonsCount})"
                    parts.add(
                        RawPart(
                            label = sonLabel,
                            rule = if (input.daughtersCount > 0) "الباقي تعصيباً (للذكر مثل حظ الأنثيين)" else "الباقي تعصيباً بالسوية",
                            fractionLabel = "تعصيباً",
                            weight = sonTotal,
                            count = input.sonsCount
                        )
                    )
                    if (input.daughtersCount > 0) {
                        val daughterTotal = remaining * (input.daughtersCount.toDouble() / units)
                        val dLabel = if (input.daughtersCount == 1) "البنت" else "البنات (${input.daughtersCount})"
                        parts.add(
                            RawPart(
                                label = dLabel,
                                rule = "الباقي تعصيباً بالغير مع الإخوة",
                                fractionLabel = "تعصيباً",
                                weight = daughterTotal,
                                count = input.daughtersCount
                            )
                        )
                    }
                }
                input.hasFather -> {
                    val idx = parts.indexOfFirst { it.label == "الأب" }
                    if (idx >= 0) {
                        val old = parts[idx]
                        parts[idx] = old.copy(
                            weight = old.weight + remaining,
                            fractionLabel = "1/6 + الباقي",
                            rule = "السدس فرضاً + الباقي تعصيباً"
                        )
                    } else {
                        parts.add(
                            RawPart(
                                label = "الأب",
                                rule = "الباقي تعصيباً لعدم وجود الفرع الوارث",
                                fractionLabel = "تعصيباً",
                                weight = remaining
                            )
                        )
                    }
                }
                else -> {
                    // Radd (الرد) to non-spouse fixed heirs when no residuary heir exists
                    val nonSpouseSum = parts.filterNot { it.isSpouse }.sumOf { it.weight }
                    if (nonSpouseSum > 1e-9) {
                        appliedRadd = true
                        for (i in parts.indices) {
                            if (!parts[i].isSpouse) {
                                val bonus = remaining * (parts[i].weight / nonSpouseSum)
                                parts[i] = parts[i].copy(
                                    weight = parts[i].weight + bonus,
                                    rule = "${parts[i].rule} + ردّ الباقي"
                                )
                            }
                        }
                    }
                }
            }
        } else if (fixedSum > 1.0 + 1e-9) {
            // Awl (العول): normalize proportionally so total = 100%
            appliedAwl = true
            for (i in parts.indices) {
                parts[i] = parts[i].copy(weight = parts[i].weight / fixedSum)
            }
        }

        val totalAssignedWeight = parts.sumOf { it.weight }.coerceAtMost(1.0)
        val finalShares = parts.map { p ->
            val amt = estate * p.weight
            val per = if (p.count > 1) amt / p.count else null
            HeirShare(
                heirLabelAr = p.label,
                ruleAr = p.rule,
                fractionLabel = p.fractionLabel,
                totalPercent = (p.weight * 100.0),
                totalAmount = amt,
                perPersonAmount = per,
                count = p.count
            )
        }
        val unallocated = if (abs(1.0 - totalAssignedWeight) > 1e-6 && !hasResiduaryHeir && !appliedRadd) {
            estate * (1.0 - totalAssignedWeight).coerceAtLeast(0.0)
        } else 0.0

        val note = when {
            finalShares.isEmpty() -> "اختر الورثة الموجودين لحساب أنصبتهم الشرعية."
            appliedAwl -> "تم تطبيق مبدأ «العول» لتجاوز مجموع الفروض للواحد الصحيح، فوزّعت التركة بنسبة الأنصبة."
            appliedRadd -> "تم تطبيق مبدأ «الردّ» بإرجاع الباقي إلى أصحاب الفروض غير الزوجين لعدم وجود عاصب."
            unallocated > 0.0 -> "يتبقّى مبلغ لم يُوزَّع لعدم وجود عصبة أو أصحاب فروض غير الزوج/الزوجة (يُحال لولي الأمر أو ذوي الأرحام)."
            totalChildren > 0 && hasSons -> "تم التوزيع على أساس الفروض أولاً ثم الباقي للأبناء والبنات (للذكر مثل حظ الأنثيين)."
            else -> "حساب تقديري وفق أحكام الفرائض الأساسية، ويُستحب مراجعة أهل العلم في الحالات المركّبة."
        }

        return InheritanceResult(
            estateAmount = estate,
            shares = finalShares,
            noteAr = note,
            appliedAwl = appliedAwl,
            appliedRadd = appliedRadd,
            unallocatedAmount = unallocated
        )
    }
}

/**
 * Persistent tracker for missed obligatory prayers (قضاء الصلوات) and missed Ramadan fasting days.
 */
data class MissedWorshipState(
    val fajr: Int = 0,
    val dhuhr: Int = 0,
    val asr: Int = 0,
    val maghrib: Int = 0,
    val isha: Int = 0,
    val fastingDays: Int = 0,
    val completedPrayersTotal: Int = 0,
    val completedFastingTotal: Int = 0
) {
    val totalPendingPrayers: Int get() = fajr + dhuhr + asr + maghrib + isha
}

object MissedWorshipPrefs {
    private const val PREFS = "noor_missed_worship_prefs"

    fun load(context: Context): MissedWorshipState {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return MissedWorshipState(
            fajr = p.getInt("fajr", 0).coerceAtLeast(0),
            dhuhr = p.getInt("dhuhr", 0).coerceAtLeast(0),
            asr = p.getInt("asr", 0).coerceAtLeast(0),
            maghrib = p.getInt("maghrib", 0).coerceAtLeast(0),
            isha = p.getInt("isha", 0).coerceAtLeast(0),
            fastingDays = p.getInt("fasting", 0).coerceAtLeast(0),
            completedPrayersTotal = p.getInt("done_prayers", 0).coerceAtLeast(0),
            completedFastingTotal = p.getInt("done_fasting", 0).coerceAtLeast(0)
        )
    }

    fun save(context: Context, state: MissedWorshipState): MissedWorshipState {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt("fajr", state.fajr.coerceAtLeast(0))
            .putInt("dhuhr", state.dhuhr.coerceAtLeast(0))
            .putInt("asr", state.asr.coerceAtLeast(0))
            .putInt("maghrib", state.maghrib.coerceAtLeast(0))
            .putInt("isha", state.isha.coerceAtLeast(0))
            .putInt("fasting", state.fastingDays.coerceAtLeast(0))
            .putInt("done_prayers", state.completedPrayersTotal.coerceAtLeast(0))
            .putInt("done_fasting", state.completedFastingTotal.coerceAtLeast(0))
            .apply()
        return load(context)
    }
}

data class ManasikStep(
    val number: Int,
    val titleAr: String,
    val subtitleAr: String,
    val detailsAr: String,
    val duaAr: String? = null
)

object HajjUmrahCatalog {
    const val TALBIYAH_AR = "لَبَّيْكَ اللَّهُمَّ لَبَّيْكَ، لَبَّيْكَ لَا شَرِيكَ لَكَ لَبَّيْكَ، إِنَّ الْحَمْدَ وَالنِّعْمَةَ لَكَ وَالْمُلْكَ، لَا شَرِيكَ لَكَ"

    val umrahSteps: List<ManasikStep> = listOf(
        ManasikStep(
            1,
            "الإحرام من الميقات",
            "نية العمرة والتلبية",
            "يُستحب الاغتسال والتطيّب في البدن قبل الإحرام، ثم لبس الإزار والرداء للرجل ولبس المرأة ملابسها الساترة دون نقاب أو قفازين، وعقد نية العمرة بالقلب واللسان.",
            "لَبَّيْكَ اللَّهُمَّ عُمْرَةً — ثم الإكثار من التلبية حتى بدء الطواف."
        ),
        ManasikStep(
            2,
            "الطواف بالبيت العتيق (7 أشواط)",
            "من الحجر الأسود إلى الحجر الأسود",
            "اجعل الكعبة عن يسارك، وابدأ كل شوط من محاذاة الحجر الأسود بالإشارة أو الاستلام مع قول «الله أكبر»، وأكثر من الذكر والدعاء والقرآن، ويُسنّ الاضطباع والرَّمل في الأشواط الثلاثة الأولى للرجل.",
            "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ (بين الركن اليماني والحجر الأسود)."
        ),
        ManasikStep(
            3,
            "الصلاة خلف المقام وماء زمزم",
            "ركعتا الطواف",
            "بعد إتمام الأشواط السبعة صلِّ ركعتين خلف مقام إبراهيم أو في أي موضع في الحرم، يُسنّ قراءة «الكافرون» في الأولى و«الإخلاص» في الثانية، ثم اشرب من ماء زمزم وتضلّع منه مع الدعاء."
        ),
        ManasikStep(
            4,
            "السعي بين الصفا والمروة (7 أشواط)",
            "من الصفا إلى المروة ذهاباً وإياباً",
            "الذهاب من الصفا إلى المروة شوط، والرجوع من المروة إلى الصفا شوط. ويُسنّ للرجال الإسراع بين العَلَمَين الأخضرين، والدعاء والذكر طوال السعي.",
            "إِنَّ الصَّفَا وَالْمَرْوَةَ مِن شَعَائِرِ اللَّهِ — لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ."
        ),
        ManasikStep(
            5,
            "الحلق أو التقصير",
            "التحلّل من العمرة",
            "يحلق الرجل شعر رأسه أو يقصّر منه بالتساوي (والحلق أفضل)، وتقصّر المرأة قدر أنملة من أطراف شعرها. وبذلك تتم عمرتك المباركة، تقبّل الله منك!"
        )
    )

    val hajjDays: List<ManasikStep> = listOf(
        ManasikStep(
            8,
            "اليوم الثامن: يوم التروية",
            "الإحرام والتوجّه إلى منى",
            "يُحرم المتمتع بالحج من مكانه في مكة (ويبقى المفرد والقارن على إحرامهما)، ثم يتوجّه الحجاج إلى منى ويصلّون الظهر والعصر والمغرب والعشاء قصراً للرباعية دون جمع، ويبيتون فيها ليلة التاسع."
        ),
        ManasikStep(
            9,
            "اليوم التاسع: يوم عرفة (الركن الأعظم)",
            "الوقوف بعرفة حتى الغروب",
            "«الحج عرفة»؛ يتوجّه الحجاج بعد شروق الشمس إلى عرفة، ويصلّون الظهر والعصر جمعاً وقصراً، ويتفرغون للدعاء والذكر والتضرّع إلى غروب الشمس، ثم ينفرون إلى مزدلفة بسكينة.",
            "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ."
        ),
        ManasikStep(
            10,
            "ليلة المزدلفة ويوم النحر",
            "رمي جمرة العقبة • الهدي • الحلق • طواف الإفاضة",
            "يصلّي الحجاج المغرب والعشاء جمعاً وقصراً في مزدلفة ويبيتون فيها. وفي صباح العاشر يرمون جمرة العقبة الكبرى بسبع حصيات، ثم ينحرون الهدي، ثم يحلقون أو يقصّرون (التحلل الأصغر)، ثم يؤدون طواف الإفاضة وسعي الحج (التحلل الأكبر)."
        ),
        ManasikStep(
            11,
            "أيام التشريق (11 و12 و13 ذي الحجة)",
            "المبيت بمنى ورمي الجمرات الثلاث",
            "يبيت الحاج في منى، ويرمي الجمرات الثلاث بعد الزوال بالترتيب: الصغرى، ثم الوسطى، ثم الكبرى بسبع حصيات لكل منها مع التكبير والدعاء بعد الصغرى والوسطى. ويجوز التعجّل في اليوم الثاني عشر قبل الغروب."
        ),
        ManasikStep(
            12,
            "طواف الوداع",
            "آخر عهد الحاج بالبيت",
            "إذا أراد الحاج السفر والعودة إلى بلده يطوف بالبيت سبعة أشواط ليكون آخر عهده بالبيت الحرام، ويُسقط طواف الوداع عن الحائض والنفساء."
        )
    )
}

data class CuratedDua(
    val id: String,
    val categoryAr: String,
    val titleAr: String,
    val textAr: String,
    val sourceAr: String
)

object QuranicDuasCatalog {
    val categories = listOf("الكل", "أدعية قرآنية", "الفرج والرزق", "الوالدين والذرية", "الشفاء والسكينة", "الهداية والعلم")

    val all: List<CuratedDua> = listOf(
        CuratedDua(
            "d1", "أدعية قرآنية", "خيري الدنيا والآخرة",
            "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            "سورة البقرة: 201"
        ),
        CuratedDua(
            "d2", "أدعية قرآنية", "الثبات على الهداية",
            "رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِن لَّدُنكَ رَحْمَةً ۚ إِنَّكَ أَنتَ الْوَهَّابُ",
            "سورة آل عمران: 8"
        ),
        CuratedDua(
            "d3", "أدعية قرآنية", "التسبيح وتفريج الكرب",
            "لَّا إِلَٰهَ إِلَّا أَنتَ سُبْحَانَكَ إِنِّي كُنتُ مِنَ الظَّالِمِينَ",
            "سورة الأنبياء: 87"
        ),
        CuratedDua(
            "d4", "أدعية قرآنية", "انشراح الصدر وتيسير الأمر",
            "رَبِّ اشْرَحْ لِي صَدْرِي * وَيَسِّرْ لِي أَمْرِي * وَاحْلُلْ عُقْدَةً مِّن لِّسَانِي * يَفْقَهُوا قَوْلِي",
            "سورة طه: 25–28"
        ),
        CuratedDua(
            "d5", "الوالدين والذرية", "دعاء صلاح الذرية",
            "رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا",
            "سورة الفرقان: 74"
        ),
        CuratedDua(
            "d6", "الوالدين والذرية", "الرحمة للوالدين",
            "رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا",
            "سورة الإسراء: 24"
        ),
        CuratedDua(
            "d7", "الوالدين والذرية", "إقامة الصلاة",
            "رَبِّ اجْعَلْنِي مُقِيمَ الصَّلَاةِ وَمِن ذُرِّيَّتِي ۚ رَبَّنَا وَتَقَبَّلْ دُعَاءِ",
            "سورة إبراهيم: 40"
        ),
        CuratedDua(
            "d8", "الفرج والرزق", "الحلال الطيب والبركة",
            "اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ، وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ",
            "رواه الترمذي"
        ),
        CuratedDua(
            "d9", "الفرج والرزق", "سؤال الخير كله",
            "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا",
            "رواه ابن ماجه"
        ),
        CuratedDua(
            "d10", "الفرج والرزق", "كفاية الهم والدين",
            "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ، وَالْعَجْزِ وَالْكَسَلِ، وَالْبُخْلِ وَالْجُبْنِ، وَضَلَعِ الدَّيْنِ وَغَلَبَةِ الرِّجَالِ",
            "صحيح البخاري"
        ),
        CuratedDua(
            "d11", "الشفاء والسكينة", "دعاء الشفاء التام",
            "اللَّهُمَّ رَبَّ النَّاسِ، أَذْهِبِ الْبَاسَ، اشْفِهِ وَأَنْتَ الشَّافِي، لَا شِفَاءَ إِلَّا شِفَاؤُكَ، شِفَاءً لَا يُغَادِرُ سَقَمًا",
            "متفق عليه"
        ),
        CuratedDua(
            "d12", "الشفاء والسكينة", "دعاء العافية",
            "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي الدُّنْيَا وَالْآخِرَةِ",
            "رواه أبو داود وابن ماجه"
        ),
        CuratedDua(
            "d13", "الهداية والعلم", "الزيادة في العلم",
            "رَّبِّ زِدْنِي عِلْمًا",
            "سورة طه: 114"
        ),
        CuratedDua(
            "d14", "الهداية والعلم", "الهدى والتقى والعفاف",
            "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْهُدَى وَالتُّقَى وَالْعَفَافَ وَالْغِنَى",
            "صحيح مسلم"
        ),
        CuratedDua(
            "d15", "الهداية والعلم", "يا مقلب القلوب",
            "يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ",
            "رواه الترمذي"
        ),
        CuratedDua(
            "d16", "الفرج والرزق", "اللهم إني أسألك من فضلك",
            "رَبِّ إِنِّي لِمَا أَنزَلْتَ إِلَيَّ مِنْ خَيْرٍ فَقِيرٌ",
            "سورة القصص: 24"
        )
    )
}

data class DailySunnah(
    val titleAr: String,
    val descriptionAr: String,
    val referenceAr: String
)

object DailySunnahCatalog {
    val items: List<DailySunnah> = listOf(
        DailySunnah("إفشاء السلام", "سلّم على من عرفت ومن لم تعرف؛ ففيها المحبة والبركة والأجر العظيم.", "متفق عليه"),
        DailySunnah("البدء باليمين", "كان النبي ﷺ يحب التيمن في تنعّله وترجّله وطهوره وفي شأنه كله.", "متفق عليه"),
        DailySunnah("صلاة الضحى", "ركعتان في الضحى تجزئان عن صدقات جميع مفاصل الجسد في ذلك اليوم.", "صحيح مسلم"),
        DailySunnah("التبسم في وجه أخيك", "تبسمك في وجه أخيك صدقة، ويدخل السرور على قلب المسلم.", "رواه الترمذي"),
        DailySunnah("الشرب جالساً على ثلاث", "يُستحب الشرب جالساً مع التسمية والتنفس خارج الإناء ثلاث مرات ثم حمد الله.", "صحيح مسلم"),
        DailySunnah("الوتر قبل النوم", "أوتر ولو بركعة؛ فاجعلوا آخر صلاتكم بالليل وتراً.", "متفق عليه"),
        DailySunnah("قراءة آية الكرسي بعد الصلاة", "من قرأها دبر كل صلاة مكتوبة لم يمنعه من دخول الجنة إلا أن يموت.", "النسائي وابن السني"),
        DailySunnah("السواك عند كل وضوء", "لولا أن أشقّ على أمتي لأمرتهم بالسواك عند كل صلاة.", "متفق عليه"),
        DailySunnah("إماطة الأذى عن الطريق", "إبعاد كل ما يؤذي الناس عن الطريق صدقة جارية سهلة ويسيرة.", "صحيح مسلم"),
        DailySunnah("الاستغفار في كل حين", "قال ﷺ: إني لأستغفر الله وأتوب إليه في اليوم أكثر من سبعين مرة.", "صحيح البخاري")
    )

    fun sunnahOfDay(nowMillis: Long = System.currentTimeMillis()): DailySunnah {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val day = cal.get(Calendar.DAY_OF_YEAR)
        return items[day % items.size]
    }
}
