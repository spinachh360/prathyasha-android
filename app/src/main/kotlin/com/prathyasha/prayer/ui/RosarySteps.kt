package com.prathyasha.prayer.ui

import com.prathyasha.prayer.data.LocalizedText

internal data class RosaryStepItem(
    val sectionLabel: LocalizedText,
    val beadLabel: LocalizedText,
    val prayerId: String,
    val decadeNumber: Int = 0, // 0 = Opening/Closing, 1..5 = Decade
    val beadInDecade: Int = 0  // 1..10 for Hail Mary beads
)

internal fun buildRosarySteps(): List<RosaryStepItem> {
    val steps = mutableListOf<RosaryStepItem>()
    steps.add(RosaryStepItem(LocalizedText("ആരംഭം", "Opening"), LocalizedText("കുരിശടയാളം", "Sign of the Cross"), "sign_of_cross"))
    steps.add(RosaryStepItem(LocalizedText("ആരംഭം", "Opening"), LocalizedText("വിശ്വാസപ്രമാണം", "Apostles' Creed"), "creed"))
    steps.add(RosaryStepItem(LocalizedText("ആരംഭം", "Opening"), LocalizedText("സ്വർഗ്ഗസ്ഥനായ പിതാവേ", "Our Father"), "our_father"))
    for (i in 1..3) {
        steps.add(
            RosaryStepItem(
                LocalizedText("ആരംഭം", "Opening"),
                LocalizedText("നന്മ നിറഞ്ഞ മറിയമേ ($i/3)", "Hail Mary ($i/3)"),
                "hail_mary"
            )
        )
    }
    steps.add(RosaryStepItem(LocalizedText("ആരംഭം", "Opening"), LocalizedText("ത്രിത്വസ്തുതി", "Glory Be"), "glory_be"))

    for (decade in 1..5) {
        val label = LocalizedText("രഹസ്യം $decade", "Decade $decade")
        steps.add(RosaryStepItem(label, LocalizedText("സ്വർഗ്ഗസ്ഥനായ പിതാവേ", "Our Father"), "our_father", decade, 0))
        for (bead in 1..10) {
            steps.add(
                RosaryStepItem(
                    label,
                    LocalizedText("നന്മ നിറഞ്ഞ മറിയമേ ($bead/10)", "Hail Mary ($bead/10)"),
                    "hail_mary",
                    decade,
                    bead
                )
            )
        }
        steps.add(RosaryStepItem(label, LocalizedText("ത്രിത്വസ്തുതി", "Glory Be"), "glory_be", decade, 10))
        steps.add(RosaryStepItem(label, LocalizedText("ഫാത്തിമ ജപം", "Fatima Prayer"), "fatima_prayer", decade, 10))
    }

    steps.add(RosaryStepItem(LocalizedText("സമാപനം", "Closing"), LocalizedText("പരിശുദ്ധ രാജ്ഞീ", "Hail, Holy Queen"), "hail_holy_queen"))
    steps.add(RosaryStepItem(LocalizedText("സമാപനം", "Closing"), LocalizedText("കുരിശടയാളം", "Sign of the Cross"), "sign_of_cross"))
    return steps
}
