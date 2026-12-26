package com.prathyasha.prayer.data

/**
 * Phase B structural model for guided devotions.
 *
 * Robin's rule: no invented prayer wording and no copied parish/POC text.
 * These types only describe the *shape* of a devotion (units, slots, counts)
 * so verified parish-form text can be dropped in later without UI changes.
 * Empty text slots must never be shown to users as prayer text; the UI shows
 * the existing short prayer plus an honest "full parish form after
 * verification" notice instead.
 */
enum class DevotionKind { LITANY, CHAPLET, WAY_OF_CROSS, NOVENA, SEVEN_SORROWS }

enum class ParishTextStatus {
    /** Only the existing short/original app text is present. */
    SHORT_FORM_ONLY,

    /** Full parish-form text verified and permitted (future). */
    PARISH_FORM_VERIFIED
}

/** One litany invocation slot. [text] stays null until parish text is permitted. */
data class LitanyInvocation(
    val number: Int,
    val text: LocalizedText? = null,
    val response: LocalizedText? = null
)

/** One chaplet decade slot (large bead + 10 small beads). */
data class ChapletDecade(
    val number: Int,
    val largeBeadText: LocalizedText? = null,
    val smallBeadText: LocalizedText? = null,
    val beadsPerDecade: Int = 10
)

/** One Way of the Cross station slot. */
data class WayStation(
    val number: Int,
    val versicle: LocalizedText? = null,
    val response: LocalizedText? = null,
    val meditation: LocalizedText? = null,
    val prayer: LocalizedText? = null
)

/** One novena day slot. */
data class NovenaDay(
    val day: Int,
    val intention: LocalizedText? = null,
    val text: LocalizedText? = null
)

data class StructuredDevotion(
    val prayerId: String,
    val kind: DevotionKind,
    /** Units the user can step through today (existing short form). */
    val availableUnits: Int,
    /** Units in the full parish form, for honest progress labelling. */
    val parishFormUnits: Int,
    val unitLabel: LocalizedText,
    val textStatus: ParishTextStatus = ParishTextStatus.SHORT_FORM_ONLY,
    val litanyInvocations: List<LitanyInvocation> = emptyList(),
    val chapletDecades: List<ChapletDecade> = emptyList(),
    val wayStations: List<WayStation> = emptyList(),
    val novenaDays: List<NovenaDay> = emptyList()
)

object DevotionRegistry {
    private fun novena(id: String) = StructuredDevotion(
        prayerId = id,
        kind = DevotionKind.NOVENA,
        availableUnits = 9,
        parishFormUnits = 9,
        unitLabel = LocalizedText("ദിവസം", "Day"),
        novenaDays = (1..9).map { NovenaDay(day = it) }
    )

    val devotions: List<StructuredDevotion> = listOf(
        StructuredDevotion(
            prayerId = "marian_litany",
            kind = DevotionKind.LITANY,
            availableUnits = 10,
            parishFormUnits = 54,
            unitLabel = LocalizedText("സ്തുതി", "Invocation"),
            litanyInvocations = (1..54).map { LitanyInvocation(number = it) }
        ),
        StructuredDevotion(
            prayerId = "divine_mercy_short",
            kind = DevotionKind.CHAPLET,
            availableUnits = 5,
            parishFormUnits = 5,
            unitLabel = LocalizedText("ദശകം", "Decade"),
            chapletDecades = (1..5).map { ChapletDecade(number = it) }
        ),
        StructuredDevotion(
            prayerId = "way_of_the_cross",
            kind = DevotionKind.WAY_OF_CROSS,
            availableUnits = 14,
            parishFormUnits = 14,
            unitLabel = LocalizedText("സ്ഥലം", "Station"),
            wayStations = (1..14).map { WayStation(number = it) }
        ),
        StructuredDevotion(
            prayerId = "seven_sorrows",
            kind = DevotionKind.SEVEN_SORROWS,
            availableUnits = 7,
            parishFormUnits = 7,
            unitLabel = LocalizedText("വ്യാകുലം", "Sorrow")
        ),
        novena("novena_perpetual_help"),
        novena("novena_st_jude"),
        novena("lourdes_novena"),
        novena("infant_jesus_novena"),
        novena("divine_mercy_novena"),
        novena("sacred_heart_novena")
    )

    fun forPrayer(id: String): StructuredDevotion? =
        devotions.firstOrNull { it.prayerId == id }
}

/** Life-need groupings (UX rule: by need, not only theology terms). */
data class LifeNeed(
    val key: String,
    val title: LocalizedText,
    val prayerIds: Set<String>
)

object LifeNeeds {
    val all: List<LifeNeed> = listOf(
        LifeNeed(
            "dead", LocalizedText("മരിച്ചവർക്കായി", "For the Dead"),
            setOf("departed_souls", "souls_purgatory", "dying_today", "happy_death", "last_sacraments", "tomb_prayer")
        ),
        LifeNeed(
            "sick", LocalizedText("രോഗികൾക്കായി", "For the Sick"),
            setOf("healing_prayer", "st_alphonsa", "st_sebastian", "lourdes_novena", "last_sacraments")
        ),
        LifeNeed(
            "family", LocalizedText("കുടുംബത്തിനായി", "For Family"),
            setOf("family_prayer", "married_couples_prayer", "parents_for_children", "childless_couples", "unborn_children", "elderly_prayer", "sacred_heart_consecration")
        ),
        LifeNeed(
            "daily_life", LocalizedText("പഠനം • ജോലി • യാത്ര", "Study • Work • Travel"),
            setOf("student_prayer", "work_prayer", "travel_prayer", "gulf_expats_prayer", "marriage_spouse")
        ),
        LifeNeed(
            "trouble", LocalizedText("പ്രയാസങ്ങളിൽ", "In Trouble"),
            setOf("prayer_of_hope", "overcoming_hardships", "overcoming_hopelessness", "debt_relief", "financial_security", "undoer_of_knots", "novena_st_jude")
        )
    )
}

/**
 * Search synonyms users actually say/type (Malayalam, English, Manglish).
 * Maps a typed word to extra match terms; matching itself stays on
 * title/subtitle/tags so no prayer text is fabricated.
 */
object PrayerSearch {
    private val synonyms: Map<String, List<String>> = mapOf(
        "dead" to listOf("departed", "souls", "purgatory", "മരിച്ച"),
        "death" to listOf("departed", "happy death", "dying"),
        "മരണം" to listOf("departed", "dying", "മരിച്ച"),
        "മരിച്ചവർ" to listOf("departed", "souls"),
        "funeral" to listOf("departed", "tomb"),
        "sick" to listOf("healing", "രോഗ"),
        "രോഗം" to listOf("healing", "രോഗ"),
        "hospital" to listOf("healing", "sick"),
        "exam" to listOf("student", "പരീക്ഷ"),
        "പരീക്ഷ" to listOf("student", "exam"),
        "job" to listOf("work", "ജോലി"),
        "ജോലി" to listOf("work", "job"),
        "travel" to listOf("journey", "യാത്ര"),
        "യാത്ര" to listOf("travel", "journey"),
        "japamala" to listOf("rosary", "ജപമാല"),
        "rosary" to listOf("ജപമാല", "mary"),
        "luthi" to listOf("litany", "ലുത്തിനിയ"),
        "ലുത്തിനിയ" to listOf("litany", "luthi"),
        "novena" to listOf("novena", "നൊവേന"),
        "നൊവേന" to listOf("novena"),
        "amma" to listOf("mary", "mother", "മാതാവ്"),
        "മാതാവ്" to listOf("mary", "mother"),
        "kurishu" to listOf("cross", "കുരിശ്"),
        "കുരിശ്" to listOf("cross"),
        "karuna" to listOf("mercy", "കരുണ"),
        "കരുണ" to listOf("mercy"),
        "gulf" to listOf("pravasi", "expat", "abroad"),
        "pravasi" to listOf("gulf", "expat"),
        "money" to listOf("debt", "financial"),
        "കടം" to listOf("debt")
    )

    fun matches(prayer: Prayer, rawQuery: String): Boolean {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return true
        val haystacks = listOf(
            prayer.title.ml, prayer.title.en,
            prayer.subtitle.ml, prayer.subtitle.en,
            prayer.category.title.ml, prayer.category.title.en
        ) + prayer.tags
        if (haystacks.any { it.lowercase().contains(q) }) return true
        val expanded = synonyms.entries
            .filter { (key, _) -> q.contains(key) || (q.length >= 2 && key.contains(q)) }
            .flatMap { it.value }
        return expanded.any { term ->
            haystacks.any { it.lowercase().contains(term.lowercase()) }
        }
    }
}
