package com.example.ui.preview

import androidx.compose.runtime.Immutable

@Immutable
enum class PreviewBlockKind(val label: String) {
    MEAL("Meal"),
    MOVEMENT("Movement"),
    SEHRI("Sehri"),
    IFTAR("Iftar"),
}

@Immutable
data class PreviewMealSwap(
    val id: String,
    val title: String,
    val portionNote: String,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val fiberG: Int,
    val note: String,
)

@Immutable
data class PreviewMacroBreakdown(
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val fiberG: Int,
)

@Immutable
data class PreviewTimelineItem(
    val id: String,
    val timeLabel: String,
    val title: String,
    val subtitle: String,
    val contextTag: String,
    val kind: PreviewBlockKind,
    val calories: Int? = null,
    val durationMins: Int? = null,
    val environment: String? = null,
    val heritageTag: String? = null,
    val portionDetails: List<String> = emptyList(),
    val macros: PreviewMacroBreakdown? = null,
    val editorialWhy: String = "",
    val swaps: List<PreviewMealSwap> = emptyList(),
    val ramadanSlotLabel: String? = null,
)

@Immutable
enum class TrendRange(val label: String, val days: Int) {
    SEVEN_DAYS("7D", 7),
    THIRTY_DAYS("30D", 30),
    NINETY_DAYS("90D", 90),
}

@Immutable
data class RhythmMetricCardData(
    val id: String,
    val title: String,
    val value: String,
    val unit: String,
    val trendLabel: String,
    val isPositive: Boolean,
    val referenceContext: String,
    val seriesByRange: Map<TrendRange, List<Float>>,
    val barMode: Boolean = false,
)

@Immutable
data class AdvisorBriefCardData(
    val id: String,
    val category: String,
    val title: String,
    val body: String,
    val footNote: String,
)

object VitaraPreviewData {
    const val CITY_LABEL = "Washington, DC"
    const val WEATHER_TEMP_F = 64
    const val WEATHER_CONDITION = "Partly cloudy"
    const val DAILY_DATE_LABEL = "Tuesday, April 21"
    const val DAILY_BRIEF_BODY =
        "Your energy peaks around 11:00 AM and 6:00 PM. With 64°F and light breeze this evening in DC, we paired indoor yoga late morning with a 30-minute walk before dinner."

    const val HYDRATION_GOAL_ML = 2500
    const val HYDRATION_INITIAL_ML = 1400

    val timelineItems: List<PreviewTimelineItem> = listOf(
        PreviewTimelineItem(
            id = "breakfast_poha",
            timeLabel = "9:00 AM",
            title = "Poha",
            subtitle = "Peanuts, green chilli, curry leaves",
            contextTag = "South Asian · Breakfast",
            kind = PreviewBlockKind.MEAL,
            calories = 340,
            heritageTag = "South Asian",
            portionDetails = listOf(
                "1½ bowls flattened rice poha",
                "1 tbsp roasted peanuts",
                "Half lime squeezed fresh",
            ),
            macros = PreviewMacroBreakdown(proteinG = 9, carbsG = 52, fatG = 11, fiberG = 6),
            editorialWhy = "Light, easy-to-digest carbohydrates aligned with your 8:30 AM wake window—avoids a mid-morning slump before your peak focus block.",
            swaps = listOf(
                PreviewMealSwap(
                    id = "swap_upma",
                    title = "Rava Upma with peas & ginger",
                    portionNote = "1½ katori · 1 tsp ghee",
                    calories = 330,
                    proteinG = 10,
                    carbsG = 50,
                    fatG = 10,
                    fiberG = 5,
                    note = "Warm savory swap from the same breakfast pantry.",
                ),
                PreviewMealSwap(
                    id = "swap_chilla",
                    title = "Besan Chilla with mint chutney",
                    portionNote = "2 medium chillas · 2 tbsp chutney",
                    calories = 355,
                    proteinG = 17,
                    carbsG = 40,
                    fatG = 13,
                    fiberG = 7,
                    note = "Higher protein option if you prefer steadier late-morning energy.",
                ),
            ),
        ),
        PreviewTimelineItem(
            id = "movement_yoga",
            timeLabel = "11:00 AM",
            title = "25-min Yoga Flow",
            subtitle = "Indoor mobility & breathwork",
            contextTag = "Peak energy window",
            kind = PreviewBlockKind.MOVEMENT,
            durationMins = 25,
            environment = "Indoor",
            editorialWhy = "Scheduled near your first natural energy crest to mobilize hips and upper back while late-morning breeze stays cool outside.",
        ),
        PreviewTimelineItem(
            id = "lunch_dal",
            timeLabel = "1:30 PM",
            title = "Dal Makhani",
            subtitle = "Brown rice, cucumber raita",
            contextTag = "South Asian · Lunch",
            kind = PreviewBlockKind.MEAL,
            calories = 520,
            heritageTag = "South Asian",
            portionDetails = listOf(
                "1 katori slow-simmered dal makhani",
                "¾ cup cooked brown basmati rice",
                "½ katori cucumber & cumin raita",
            ),
            macros = PreviewMacroBreakdown(proteinG = 19, carbsG = 66, fatG = 18, fiberG = 11),
            editorialWhy = "Whole black urad lentils and brown rice deliver steady afternoon fuel with 11 g fiber, balanced by cooling probiotic dahi.",
            swaps = listOf(
                PreviewMealSwap(
                    id = "swap_rajma",
                    title = "Rajma Chawal & kachumber",
                    portionNote = "1 katori rajma · ¾ cup rice",
                    calories = 505,
                    proteinG = 18,
                    carbsG = 71,
                    fatG = 14,
                    fiberG = 12,
                    note = "Lower saturated fat while keeping the same comforting texture.",
                ),
                PreviewMealSwap(
                    id = "swap_chana",
                    title = "Chana Masala with 2 phulkas",
                    portionNote = "1 katori chickpeas · 2 whole-wheat phulkas",
                    calories = 490,
                    proteinG = 20,
                    carbsG = 68,
                    fatG = 13,
                    fiberG = 13,
                    note = "Quick weekday assembly with chickpea fiber.",
                ),
            ),
        ),
        PreviewTimelineItem(
            id = "movement_walk",
            timeLabel = "6:30 PM",
            title = "30-min Evening Walk",
            subtitle = "64°F outdoors · Partly cloudy",
            contextTag = "64°F outdoors",
            kind = PreviewBlockKind.MOVEMENT,
            durationMins = 30,
            environment = "Outdoor",
            editorialWhy = "Washington, DC cools cleanly to 64°F around sunset with low humidity—ideal for an easy outdoor loop supporting glucose regulation and evening wind-down.",
        ),
        PreviewTimelineItem(
            id = "dinner_sabzi",
            timeLabel = "8:00 PM",
            title = "Aloo Methi Sabzi",
            subtitle = "2 rotis, small bowl of dahi",
            contextTag = "South Asian · Dinner",
            kind = PreviewBlockKind.MEAL,
            calories = 460,
            heritageTag = "South Asian",
            portionDetails = listOf(
                "1 katori aloo methi dry sabzi",
                "2 whole-wheat rotis (thin, lightly brushed)",
                "½ small bowl plain dahi",
            ),
            macros = PreviewMacroBreakdown(proteinG = 14, carbsG = 62, fatG = 15, fiberG = 9),
            editorialWhy = "Fenugreek leaves add gentle bitterness and fiber to slow digestion, timed 3 hours before your 11:15 PM target bedtime.",
            swaps = listOf(
                PreviewMealSwap(
                    id = "swap_moong",
                    title = "Moong Dal Tadka, 2 rotis & bhindi",
                    portionNote = "1 katori yellow dal · 2 rotis · ½ katori okra",
                    calories = 445,
                    proteinG = 18,
                    carbsG = 60,
                    fatG = 12,
                    fiberG = 10,
                    note = "Extra light dinner option for earlier sleep.",
                ),
                PreviewMealSwap(
                    id = "swap_palak",
                    title = "Palak Paneer (light cream) & 1½ rotis",
                    portionNote = "1 katori spinach-paneer · 1½ rotis",
                    calories = 475,
                    proteinG = 23,
                    carbsG = 42,
                    fatG = 22,
                    fiberG = 7,
                    note = "Higher calcium and protein for muscle recovery after yoga.",
                ),
            ),
        ),
    )

    val ramadanTimelineItems: List<PreviewTimelineItem> = listOf(
        PreviewTimelineItem(
            id = "ramadan_sehri",
            timeLabel = "4:55 AM",
            title = "Sehri · Masala Oats & Boiled Eggs",
            subtitle = "Dates, chia water, warm spiced oats",
            contextTag = "Pre-dawn fasting meal",
            kind = PreviewBlockKind.SEHRI,
            calories = 480,
            heritageTag = "South Asian",
            ramadanSlotLabel = "Sehri",
            portionDetails = listOf(
                "1 large bowl oats cooked with ginger & peas",
                "2 soft-boiled eggs (or paneer bhurji)",
                "2 dates + 500 mL water",
            ),
            macros = PreviewMacroBreakdown(proteinG = 22, carbsG = 58, fatG = 16, fiberG = 9),
            editorialWhy = "Slow-release soluble fiber and protein carry hydration and steady focus through the fasting hours without heavy salt.",
            swaps = listOf(
                PreviewMealSwap(
                    id = "swap_sehri_paratha",
                    title = "Multigrain Paratha with dahi & almonds",
                    portionNote = "1 stuffed paratha · 1 katori curd · 8 almonds",
                    calories = 490,
                    proteinG = 18,
                    carbsG = 54,
                    fatG = 21,
                    fiberG = 8,
                    note = "Traditional comforting Sehri option with sustained fats.",
                ),
            ),
        ),
        timelineItems[1], // 11:00 AM Yoga Flow
        PreviewTimelineItem(
            id = "ramadan_iftar",
            timeLabel = "7:48 PM",
            title = "Iftar · Dates, Chana Chaat & Shorba",
            subtitle = "Followed by Dal Makhani & brown rice",
            contextTag = "Sunset breaking-fast slot",
            kind = PreviewBlockKind.IFTAR,
            calories = 590,
            heritageTag = "South Asian",
            ramadanSlotLabel = "Iftar",
            portionDetails = listOf(
                "2 Medjool dates & warm lentil shorba",
                "¾ katori black chana chaat",
                "½ katori Dal Makhani + ½ cup rice",
            ),
            macros = PreviewMacroBreakdown(proteinG = 24, carbsG = 84, fatG = 16, fiberG = 14),
            editorialWhy = "Gentle hydration and natural sugars break the fast calmly before moving into whole lentils and fiber.",
        ),
    )

    val rhythmMetrics: List<RhythmMetricCardData> = listOf(
        RhythmMetricCardData(
            id = "sleep",
            title = "Sleep Rhythm",
            value = "7h 24m",
            unit = "avg / night",
            trendLabel = "+18 min vs prior",
            isPositive = true,
            referenceContext = "Consistent 11:15 PM–6:40 AM midpoint (7–8 h adult target).",
            seriesByRange = mapOf(
                TrendRange.SEVEN_DAYS to listOf(6.8f, 7.2f, 7.5f, 7.1f, 7.8f, 7.6f, 7.4f),
                TrendRange.THIRTY_DAYS to listOf(6.9f, 7.1f, 6.7f, 7.3f, 7.4f, 7.2f, 7.6f, 7.4f, 7.5f, 7.3f),
                TrendRange.NINETY_DAYS to listOf(6.5f, 6.8f, 7.0f, 6.9f, 7.2f, 7.1f, 7.3f, 7.5f, 7.4f, 7.4f),
            ),
            barMode = true,
        ),
        RhythmMetricCardData(
            id = "energy",
            title = "Energy Peaks",
            value = "11 AM · 6 PM",
            unit = "peak windows",
            trendLabel = "Steady across 6 of 7 days",
            isPositive = true,
            referenceContext = "Matched to your Intermediate chronotype wake/sleep pattern.",
            seriesByRange = mapOf(
                TrendRange.SEVEN_DAYS to listOf(0.55f, 0.88f, 0.72f, 0.60f, 0.82f, 0.68f, 0.40f),
                TrendRange.THIRTY_DAYS to listOf(0.50f, 0.78f, 0.85f, 0.66f, 0.58f, 0.80f, 0.76f, 0.62f, 0.48f, 0.35f),
                TrendRange.NINETY_DAYS to listOf(0.52f, 0.75f, 0.82f, 0.68f, 0.62f, 0.79f, 0.78f, 0.60f, 0.45f, 0.32f),
            ),
            barMode = false,
        ),
        RhythmMetricCardData(
            id = "movement",
            title = "Daily Movement",
            value = "54",
            unit = "min active / day",
            trendLabel = "+9 min vs goal",
            isPositive = true,
            referenceContext = "Includes indoor yoga & sunset walks (45 min daily reference).",
            seriesByRange = mapOf(
                TrendRange.SEVEN_DAYS to listOf(42f, 55f, 48f, 60f, 50f, 62f, 55f),
                TrendRange.THIRTY_DAYS to listOf(38f, 44f, 50f, 47f, 52f, 56f, 51f, 58f, 53f, 54f),
                TrendRange.NINETY_DAYS to listOf(35f, 40f, 42f, 46f, 48f, 50f, 52f, 55f, 53f, 54f),
            ),
            barMode = true,
        ),
        RhythmMetricCardData(
            id = "metabolic",
            title = "Metabolic Context",
            value = "3h 10m",
            unit = "dinner-to-sleep gap",
            trendLabel = "Within 2.5–3.5 h window",
            isPositive = true,
            referenceContext = "Post-meal evening walks paired with fiber-rich dinners (not medical advice).",
            seriesByRange = mapOf(
                TrendRange.SEVEN_DAYS to listOf(2.8f, 3.1f, 3.0f, 3.4f, 3.2f, 2.9f, 3.2f),
                TrendRange.THIRTY_DAYS to listOf(2.5f, 2.8f, 2.9f, 3.1f, 3.0f, 3.2f, 3.3f, 3.1f, 3.0f, 3.2f),
                TrendRange.NINETY_DAYS to listOf(2.4f, 2.6f, 2.8f, 2.9f, 3.0f, 3.1f, 3.1f, 3.2f, 3.1f, 3.2f),
            ),
            barMode = false,
        ),
    )

    val advisorBriefs: List<AdvisorBriefCardData> = listOf(
        AdvisorBriefCardData(
            id = "brief_evening",
            category = "Weather & Pacing",
            title = "Evening light & walk timing in DC",
            body = "Temperatures dip to 64°F around 6:30 PM with clear visibility. Shifting your 30-minute walk right before dinner helps settle afternoon cortisol without rushing bedtime.",
            footNote = "Washington, DC · Sunset 7:50 PM",
        ),
        AdvisorBriefCardData(
            id = "brief_culture",
            category = "Cultural Nutrition",
            title = "Balancing South Asian staples gently",
            body = "Your meals pair whole urad lentils, fenugreek leaves, and cooling dahi in familiar household portions—katoris and rotis—rather than stripping out heritage flavors.",
            footNote = "1,320 kcal planned · 42 g protein · 26 g fiber",
        ),
        AdvisorBriefCardData(
            id = "brief_rhythm",
            category = "Body Rhythm",
            title = "Honoring a later morning start",
            body = "Your first meal lands at 9:00 AM and peak movement at 11:00 AM. You never need a 6:00 AM alarm to stay consistent; steadier spacing matters more than early clocks.",
            footNote = "Intermediate chronotype · 8:30 AM wake",
        ),
    )
}
