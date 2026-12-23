package com.prathyasha.prayer.data

/**
 * Offline copy of ART_CREDITS.md for in-app license attribution compliance.
 * External URLs are opened in a browser only when the user taps a link.
 */
data class ArtCreditEntry(
    val prayerId: String,
    val fileName: String,
    val title: String,
    val authorOrSource: String,
    val license: String,
    val sourceUrl: String,
    val licenseUrl: String? = null,
    val requiresAttribution: Boolean = false
)

object ArtCreditsData {

    val entries: List<ArtCreditEntry> = listOf(
        ArtCreditEntry("sacred_heart_consecration", "thumb_sacred_heart.jpg", "Batoni sacred heart", "Pompeo Batoni", "Public domain", "https://commons.wikimedia.org/wiki/File:Batoni_sacred_heart.jpg", null, false),
        ArtCreditEntry("hail_mary", "thumb_marian.jpg", "Fra Angelico - The Annunciation - WGA00555", "Fra Angelico", "Public domain", "https://commons.wikimedia.org/wiki/File:Fra_Angelico_-_The_Annunciation_-_WGA00555.jpg", null, false),
        ArtCreditEntry("st_joseph", "thumb_saint_joseph.jpg", "Guido Reni - Saint Joseph and the Christ Child - Google Art Project", "Guido Reni", "Public domain", "https://commons.wikimedia.org/wiki/File:Guido_Reni_-_Saint_Joseph_and_the_Christ_Child_-_Google_Art_Project.jpg", null, false),
        ArtCreditEntry("family_prayer", "thumb_holy_family.jpg", "Sagrada Familia del pajarito (Murillo)", "Bartolomé Esteban Murillo", "Public domain", "https://commons.wikimedia.org/wiki/File:Sagrada_Familia_del_pajarito_(Murillo).jpg", null, false),
        ArtCreditEntry("morning_offering", "thumb_bible_light.jpg", "Gerrit van Honthorst - Christ in the Garden of Gethsemane (The Agony in the Garden)", "Gerard van Honthorst", "Public domain", "https://commons.wikimedia.org/wiki/File:Gerrit_van_Honthorst_-_Christ_in_the_Garden_of_Gethsemane_(The_Agony_in_the_Garden).jpg", null, false),
        ArtCreditEntry("st_sebastian", "art_st_sebastian.jpg", "Guido Reni - St. Sebastian - 55.112 - Rhode Island School of Design Museum", "Guido Reni", "Public domain", "https://commons.wikimedia.org/wiki/File:Guido_Reni_-_St._Sebastian_-_55.112_-_Rhode_Island_School_of_Design_Museum.jpg", null, false),
        ArtCreditEntry("st_george", "art_st_george.jpg", "Raphael - Saint George and the Dragon - Google Art Project", "Raphael", "Public domain", "https://commons.wikimedia.org/wiki/File:Raphael_-_Saint_George_and_the_Dragon_-_Google_Art_Project.jpg", null, false),
        ArtCreditEntry("st_benedict", "art_st_benedict.jpg", "Memling, Trittico di Benedetto Portinari, San Benedetto", "Hans Memling", "Public domain", "https://commons.wikimedia.org/wiki/File:Memling,_Trittico_di_Benedetto_Portinari,_San_Benedetto.jpg", null, false),
        ArtCreditEntry("st_martin_de_porres", "art_st_martin.jpg", "Martin de Porres San Pedro Lima", "Miguel Angel Chong", "CC BY 3.0", "https://commons.wikimedia.org/wiki/File:Martin_de_Porres_San_Pedro_Lima.jpg", "https://creativecommons.org/licenses/by/3.0/", true),
        ArtCreditEntry("st_alphonsa", "art_st_alphonsa.jpg", "Tomb of Saint Alphonsa", "Stalinsunnykvj", "CC BY-SA 4.0", "https://commons.wikimedia.org/wiki/File:Tomb_of_Saint_Alphonsa.jpg", "https://creativecommons.org/licenses/by-sa/4.0/", true),
        ArtCreditEntry("st_euphrasia", "art_st_euphrasia.jpg", "Euphrasia Eluvathingal1", "Smokingsingh", "CC BY 4.0", "https://commons.wikimedia.org/wiki/File:Euphrasia_Eluvathingal1.JPG", "https://creativecommons.org/licenses/by/4.0/", true),
        ArtCreditEntry("st_chavara", "art_st_chavara.jpg", "Saint Kuriakose Elias Chavara", "Anonymous same", "CC BY-SA 4.0", "https://commons.wikimedia.org/wiki/File:Saint_Kuriakose_Elias_Chavara.jpg", "https://creativecommons.org/licenses/by-sa/4.0/", true),
        ArtCreditEntry("novena_st_jude", "art_st_jude.jpg", "Anthonis van Dyck 088", "Anthony van Dyck", "Public domain", "https://commons.wikimedia.org/wiki/File:Anthonis_van_Dyck_088.jpg", null, false),
        ArtCreditEntry("novena_st_anthony", "art_st_anthony.jpg", "San Antonio de Padua con el Niño Jesús - Murillo", "Bartolomé Esteban Murillo", "Public domain", "https://commons.wikimedia.org/wiki/File:San_Antonio_de_Padua_con_el_Ni%C3%B1o_Jes%C3%BAs_-_Murillo.jpg", null, false),
        ArtCreditEntry("st_michael", "art_st_michael.jpg", "GuidoReni MichaelDefeatsSatan", "Guido Reni", "Public domain", "https://commons.wikimedia.org/wiki/File:GuidoReni_MichaelDefeatsSatan.jpg", null, false),
        ArtCreditEntry("guardian_angel", "art_guardian_angel.jpg", "Guardian Angel by H Zabateri Lindbergh 01", "Hans Zabateri, aka Hans Zatzka, 1859-1945, published under the pseudonym of Lindbergh", "Public domain", "https://commons.wikimedia.org/wiki/File:Guardian_Angel_by_H_Zabateri_Lindbergh_01.jpg", null, false),
        ArtCreditEntry("novena_perpetual_help", "art_perpetual_help.jpg", "Perpetual help original icon", "Unknown author", "Public domain", "https://commons.wikimedia.org/wiki/File:Perpetual_help_original_icon.jpg", null, false),
        ArtCreditEntry("undoer_of_knots", "art_undoer_of_knots.jpg", "Mary-Untier-of-Knots-1", "Johann Georg Melchior Schmidtner (1625-1705)", "Public domain", "https://commons.wikimedia.org/wiki/File:Mary-Untier-of-Knots-1.jpg", null, false),
        ArtCreditEntry("lourdes_novena", "art_lourdes_novena.jpg", "France-002009 - Our Lady of Lourdes (15774765182)", "Dennis G. Jarvis", "CC BY-SA 2.0", "https://commons.wikimedia.org/wiki/File:France-002009_-_Our_Lady_of_Lourdes_(15774765182).jpg", "https://creativecommons.org/licenses/by-sa/2.0/", true),
        ArtCreditEntry("infant_jesus_novena", "art_infant_jesus_novena.jpg", "Child Jesus of Prague (original statue)", "Fotobanka ČTK, René Fluger", "CC BY-SA 3.0", "https://commons.wikimedia.org/wiki/File:Child_Jesus_of_Prague_(original_statue).jpg", "https://creativecommons.org/licenses/by-sa/3.0/", true),
        ArtCreditEntry("immaculate_conception", "art_immaculate_conception.jpg", "Bartolomé Esteban Perez Murillo 021", "Bartolomé Esteban Murillo", "Public domain", "https://commons.wikimedia.org/wiki/File:Bartolom%C3%A9_Esteban_Perez_Murillo_021.jpg", null, false),
        ArtCreditEntry("seven_sorrows", "art_seven_sorrows.jpg", "Carlo Dolci - Mater Dolorosa - Google Art Project", "Carlo Dolci", "Public domain", "https://commons.wikimedia.org/wiki/File:Carlo_Dolci_-_Mater_Dolorosa_-_Google_Art_Project.jpg", null, false),
        ArtCreditEntry("our_lady_of_tears", "art_our_lady_of_tears.jpg", "Carlo Dolci Mater dolorosa", "Carlo Dolci", "Public domain", "https://commons.wikimedia.org/wiki/File:Carlo_Dolci_Mater_dolorosa.jpg", null, false),
        ArtCreditEntry("fatima_prayer", "art_fatima_prayer.jpg", "First Sculpture of Our Lady of Fatima", "Bingar1234", "Public domain", "https://commons.wikimedia.org/wiki/File:First_Sculpture_of_Our_Lady_of_Fatima.jpg", null, false),
        ArtCreditEntry("divine_mercy_novena", "art_divine_mercy_novena.jpg", "Kazimirowski Eugeniusz, Divine Mercy, 1934", "Eugeniusz Kazimirowski", "Public domain", "https://commons.wikimedia.org/wiki/File:Kazimirowski_Eugeniusz,_Divine_Mercy,_1934.jpg", null, false),
        ArtCreditEntry("divine_mercy_short", "art_divine_mercy_short.jpg", "Divine Mercy", "Eugeniusz Kazimirowski", "Public domain", "https://commons.wikimedia.org/wiki/File:Divine_Mercy.jpg", null, false),
        ArtCreditEntry("sacred_heart_novena", "art_sacred_heart_novena.jpg", "SacredHeartBatoni", "Pompeo Batoni", "CC0", "https://commons.wikimedia.org/wiki/File:SacredHeartBatoni.jpg", "https://creativecommons.org/publicdomain/zero/1.0/", false),
        ArtCreditEntry("hail_holy_queen", "art_hail_holy_queen.jpg", "Sassoferrato Madonna", "Giovanni Battista Salvi da Sassoferrato", "Public domain", "https://commons.wikimedia.org/wiki/File:Sassoferrato_Madonna.jpg", null, false),
        ArtCreditEntry("our_father", "art_our_father.jpg", "Michelangelo - Creation of Adam (cropped)", "Michelangelo", "Public domain", "https://commons.wikimedia.org/wiki/File:Michelangelo_-_Creation_of_Adam_(cropped).jpg", null, false),
        ArtCreditEntry("creed", "art_creed.jpg", "Transfiguration Raphael", "Raphael", "Public domain", "https://commons.wikimedia.org/wiki/File:Transfiguration_Raphael.jpg", null, false),
        ArtCreditEntry("meal_prayer", "art_meal_prayer.jpg", "The Last Supper - Leonardo Da Vinci - High Resolution 32x16", "Leonardo da Vinci", "Public domain", "https://commons.wikimedia.org/wiki/File:The_Last_Supper_-_Leonardo_Da_Vinci_-_High_Resolution_32x16.jpg", null, false),
        ArtCreditEntry("way_of_the_cross", "art_way_of_the_cross.jpg", "Peter Paul Rubens - Kruisdraging", "Workshop of Peter Paul Rubens", "Public domain", "https://commons.wikimedia.org/wiki/File:Peter_Paul_Rubens_-_Kruisdraging.jpg", null, false),
        ArtCreditEntry("travel_prayer", "art_travel_prayer.jpg", "The Return of the Holy Family from Egypt (Bartolomé Esteban Murillo) - Nationalmuseum - 21281FXD", "Bartolomé Esteban Murillo", "Public domain", "https://commons.wikimedia.org/wiki/File:The_Return_of_the_Holy_Family_from_Egypt_(Bartolom%C3%A9_Esteban_Murillo)_-_Nationalmuseum_-_21281FXD.jpg", null, false),
        ArtCreditEntry("prayer_of_hope", "art_prayer_of_hope.jpg", "Carl Heinrich Bloch - The Resurrection", "Carl Heinrich Bloch", "Public domain", "https://commons.wikimedia.org/wiki/File:Carl_Heinrich_Bloch_-_The_Resurrection.jpg", null, false),
        ArtCreditEntry("act_of_contrition", "art_act_of_contrition.jpg", "Rembrandt Harmensz. van Rijn - The Return of the Prodigal Son", "Rembrandt", "Public domain", "https://commons.wikimedia.org/wiki/File:Rembrandt_Harmensz._van_Rijn_-_The_Return_of_the_Prodigal_Son.jpg", null, false),
        ArtCreditEntry("chastity_prayer", "art_chastity_prayer.jpg", "Bartolomé Esteban Murillo - La Inmaculada Concepción del espejo", "Bartolomé Esteban Murillo", "Public domain", "https://commons.wikimedia.org/wiki/File:Bartolom%C3%A9_Esteban_Murillo_-_La_Inmaculada_Concepci%C3%B3n_del_espejo.jpg", null, false),
        ArtCreditEntry("generational_healing", "art_generational_healing.jpg", "Bartolomé Esteban Perez Murillo - The Holy Family - WGA16371", "Bartolomé Esteban Murillo", "Public domain", "https://commons.wikimedia.org/wiki/File:Bartolom%C3%A9_Esteban_Perez_Murillo_-_The_Holy_Family_-_WGA16371.jpg", null, false),
        ArtCreditEntry("sign_of_cross", "thumb_cross_light.jpg", "Cristo crucificado", "Diego Velázquez", "Public domain", "https://commons.wikimedia.org/wiki/File:Cristo_crucificado.jpg", null, false),
        ArtCreditEntry("souls_purgatory", "thumb_saints_candle.jpg", "Peter Paul Rubens", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/Peter_Paul_Rubens", null, false),
        ArtCreditEntry("memorare", "art_memorare.jpg", "Pietà (Bouguereau)", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/Piet%C3%A0_(Bouguereau)", null, false),
        ArtCreditEntry("sub_tuum", "art_sub_tuum.jpg", "Madonna della Seggiola", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/Madonna_della_Seggiola", null, false),
        ArtCreditEntry("marian_litany", "art_marian_litany.jpg", "Madonna of the Rosary (Caravaggio)", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/Madonna_of_the_Rosary_(Caravaggio)", null, false),
        ArtCreditEntry("angelus", "art_angelus.jpg", "The Angelus (painting)", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/The_Angelus_(painting)", null, false),
        ArtCreditEntry("glory_be", "art_glory_be.jpg", "Trinity (Andrei Rublev)", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/Trinity_(Andrei_Rublev)", null, false),
        ArtCreditEntry("night_prayer", "art_night_prayer.jpg", "Adoration of the Christ Child (Honthorst)", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/Adoration_of_the_Christ_Child_(Honthorst)", null, false),
        ArtCreditEntry("come_holy_spirit", "art_come_holy_spirit.jpg", "Pentecost", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/Pentecost", null, false),
        ArtCreditEntry("anima_christi", "art_anima_christi.jpg", "Supper at Emmaus (Caravaggio, London)", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/Supper_at_Emmaus_(Caravaggio,_London)", null, false),
        ArtCreditEntry("student_prayer", "art_student_prayer.jpg", "Christ Among the Doctors (Dürer)", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/Christ_Among_the_Doctors_(D%C3%BCrer)", null, false),
        ArtCreditEntry("work_prayer", "art_work_prayer.jpg", "Georges de La Tour", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/Georges_de_La_Tour", null, false),
        ArtCreditEntry("married_couples_prayer", "art_married_couples.jpg", "The Wedding at Cana (Veronese)", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/The_Wedding_at_Cana_(Veronese)", null, false),
        ArtCreditEntry("healing_prayer", "art_healing_prayer.jpg", "Carl Bloch", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/Carl_Bloch", null, false),
        ArtCreditEntry("departed_souls", "art_departed_souls.jpg", "Michelangelo's Pieta 5450 cropncleaned edit", "Stanislav Traykov", "CC BY 2.5", "https://commons.wikimedia.org/wiki/File:Michelangelo's_Pieta_5450_cropncleaned_edit.jpg", "https://creativecommons.org/licenses/by/2.5/", true),
        ArtCreditEntry("overcoming_hardships", "art_overcoming_hardships.jpg", "The Storm on the Sea of Galilee", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/The_Storm_on_the_Sea_of_Galilee", null, false),
        ArtCreditEntry("debt_relief", "art_debt_relief.jpg", "The Calling of Saint Matthew", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/The_Calling_of_Saint_Matthew", null, false),
        ArtCreditEntry("financial_security", "art_financial_security.jpg", "Parable of the Lost Coin", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/Parable_of_the_Lost_Coin", null, false),
        ArtCreditEntry("natural_disasters", "art_natural_disasters.jpg", "Backhuysen, Ludolf, I - Christ in the Storm on the Sea of Galilee - Google Art Project", "Ludolf Bakhuizen", "Public domain", "https://commons.wikimedia.org/wiki/File:Backhuysen,_Ludolf,_I_-_Christ_in_the_Storm_on_the_Sea_of_Galilee_-_Google_Art_Project.jpg", null, false),
        ArtCreditEntry("peace_prayer", "art_peace_prayer.jpg", "Saint Francis Preaching to the Birds", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/Saint_Francis_Preaching_to_the_Birds", null, false),
        ArtCreditEntry("vocation_prayer", "art_vocation_prayer.jpg", "Miraculous catch of fish", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/Miraculous_catch_of_fish", null, false),
        ArtCreditEntry("childless_couples", "art_childless_couples.jpg", "Bartolomé Esteban Murillo", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/Bartolom%C3%A9_Esteban_Murillo", null, false),
        ArtCreditEntry("unborn_children", "art_unborn_children.jpg", "Carmignano Visitation", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/Carmignano_Visitation", null, false),
        ArtCreditEntry("parents_for_children", "art_parents_for_children.jpg", "Robert Bloch", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/Robert_Bloch", null, false),
        ArtCreditEntry("elderly_prayer", "art_elderly_prayer.jpg", "Simeon in the Temple", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/Simeon_in_the_Temple", null, false),
        ArtCreditEntry("marriage_spouse", "art_marriage_spouse.jpg", "The Marriage of the Virgin (Raphael)", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/The_Marriage_of_the_Virgin_(Raphael)", null, false),
        ArtCreditEntry("dying_today", "art_dying_today.jpg", "The Burial of the Count of Orgaz", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/The_Burial_of_the_Count_of_Orgaz", null, false),
        ArtCreditEntry("happy_death", "art_happy_death.jpg", "The Death of Socrates", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/The_Death_of_Socrates", null, false),
        ArtCreditEntry("last_sacraments", "art_last_sacraments.jpg", "Extreme Unction (Poussin)", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/Extreme_Unction_(Poussin)", null, false),
        ArtCreditEntry("tomb_prayer", "art_tomb_prayer.jpg", "Florentine Renaissance art", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/Florentine_Renaissance_art", null, false),
        ArtCreditEntry("gulf_expats_prayer", "art_gulf_expats.jpg", "Rest on the Flight into Egypt (Caravaggio)", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/Rest_on_the_Flight_into_Egypt_(Caravaggio)", null, false),
        ArtCreditEntry("rosary_joyful", "rosary_joyful.jpg", "Annunciation (Fra Angelico, Madrid)", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/Annunciation_(Fra_Angelico,_Madrid)", null, false),
        ArtCreditEntry("rosary_sorrowful", "rosary_sorrowful.jpg", "Agony in the Garden (Mantegna, London)", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/Agony_in_the_Garden_(Mantegna,_London)", null, false),
        ArtCreditEntry("rosary_glorious", "rosary_glorious.jpg", "The Resurrection (Piero della Francesca)", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/The_Resurrection_(Piero_della_Francesca)", null, false),
        ArtCreditEntry("rosary_luminous", "rosary_luminous.jpg", "The Baptism of Christ (Verrocchio and Leonardo)", "Creator not recorded — see source", "Public Domain / Wikimedia", "https://en.wikipedia.org/wiki/The_Baptism_of_Christ_(Verrocchio_and_Leonardo)", null, false),
    )

    /**
     * Assets pending verified source/license attribution.
     * Empty: the previously uncredited splash/banner/guide/icon/prayer art
     * were replaced in code with credited artwork or original vector/text
     * (2026-12-23). The old binary files remain in drawable-nodpi/ unused
     * until deleted from the repo; resource shrinking excludes them from
     * release builds.
     */
    // Restored at owner's request (2026-12-23): original launcher icon,
    // splash and Bible banner artwork. Sources still to verify.
    val sourcesToVerify: List<String> = listOf(
        "holy_family_splash.jpg",
        "banner_bible_vayana.jpg",
        "ic_launcher_art.png"
    )
}
