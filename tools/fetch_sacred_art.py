import json
import os
import time
import urllib.parse
import urllib.request
from io import BytesIO
from PIL import Image, ImageOps

OUT_DIR = "/home/antigravity/Prathyasha/app/src/main/res/drawable-nodpi"
CREDITS_PATH = "/home/antigravity/Prathyasha/ART_CREDITS.md"
HEADERS = {"User-Agent": "PrathyashaPrayerApp/1.0 (https://github.com/spinachh360/prathyasha-android)"}

# Exact verified or canonical Wikimedia Commons File: titles (ALL unique!)
# Format: (prayer_id, drawable_name, wikimedia_file_title, portrait_bias_y)
ARTWORKS = [
    # Flagship Church-recognized icons & saints
    ("sacred_heart_consecration", "thumb_sacred_heart.jpg", "File:Batoni_sacred_heart.jpg", 0.16),
    ("hail_mary", "thumb_marian.jpg", "File:Fra_Angelico_-_The_Annunciation_-_WGA00555.jpg", 0.25),
    ("sign_of_cross", "thumb_cross_light.jpg", "File:Velázquez_-_Cristo_crucificado.jpg", 0.18),
    ("st_joseph", "thumb_saint_joseph.jpg", "File:Guido_Reni_-_Saint_Joseph_and_the_Christ_Child_-_Google_Art_Project.jpg", 0.18),
    ("family_prayer", "thumb_holy_family.jpg", "File:Sagrada_Familia_del_pajarito_(Murillo).jpg", 0.22),
    ("souls_purgatory", "thumb_saints_candle.jpg", "File:Rubens_-_Christ_on_the_Cross.jpg", 0.20),
    ("morning_offering", "thumb_bible_light.jpg", "File:Gerrit_van_Honthorst_-_Christ_in_the_Garden_of_Gethsemane_(The_Agony_in_the_Garden).jpg", 0.25),

    # Saints (from user screenshots + Kerala saints)
    ("st_sebastian", "art_st_sebastian.jpg", "File:Guido_Reni_-_St._Sebastian_-_55.112_-_Rhode_Island_School_of_Design_Museum.jpg", 0.15),
    ("st_george", "art_st_george.jpg", "File:Raphael_-_Saint_George_and_the_Dragon_-_Google_Art_Project.jpg", 0.20),
    ("st_benedict", "art_st_benedict.jpg", "File:Memling,_Trittico_di_Benedetto_Portinari,_San_Benedetto.jpg", 0.18),
    ("st_martin_de_porres", "art_st_martin.jpg", "File:Martin_de_Porres_San_Pedro_Lima.jpg", 0.15),
    ("st_alphonsa", "art_st_alphonsa.jpg", "File:Tomb_of_Saint_Alphonsa.jpg", 0.35),
    ("st_euphrasia", "art_st_euphrasia.jpg", "File:Euphrasia_Eluvathingal1.JPG", 0.20),
    ("st_chavara", "art_st_chavara.jpg", "File:Saint_Kuriakose_Elias_Chavara.jpg", 0.15),
    ("novena_st_jude", "art_st_jude.jpg", "File:Anthonis_van_Dyck_088.jpg", 0.15),
    ("novena_st_anthony", "art_st_anthony.jpg", "File:San_Antonio_de_Padua_con_el_Niño_Jesús_-_Murillo.jpg", 0.18),
    ("st_michael", "art_st_michael.jpg", "File:GuidoReni_MichaelDefeatsSatan.jpg", 0.15),
    ("guardian_angel", "art_guardian_angel.jpg", "File:Guardian_Angel_by_H_Zabateri_Lindbergh_01.jpg", 0.20),

    # Marian & Novenas (classic Church-recognized icons)
    ("novena_perpetual_help", "art_perpetual_help.jpg", "File:Perpetual_help_original_icon.jpg", 0.18),
    ("undoer_of_knots", "art_undoer_of_knots.jpg", "File:Mary-Untier-of-Knots-1.jpg", 0.18),
    ("lourdes_novena", "art_lourdes_novena.jpg", "File:France-002009_-_Our_Lady_of_Lourdes_(15774765182).jpg", 0.18),
    ("infant_jesus_novena", "art_infant_jesus_novena.jpg", "File:Child_Jesus_of_Prague_(original_statue).jpg", 0.18),
    ("immaculate_conception", "art_immaculate_conception.jpg", "File:Bartolomé_Esteban_Perez_Murillo_021.jpg", 0.15),
    ("seven_sorrows", "art_seven_sorrows.jpg", "File:Carlo_Dolci_-_Mater_Dolorosa_-_Google_Art_Project.jpg", 0.15),
    ("our_lady_of_tears", "art_our_lady_of_tears.jpg", "File:Carlo_Dolci_Mater_dolorosa.jpg", 0.15),
    ("fatima_prayer", "art_fatima_prayer.jpg", "File:First_Sculpture_of_Our_Lady_of_Fatima.jpg", 0.18),
    ("divine_mercy_novena", "art_divine_mercy_novena.jpg", "File:Kazimirowski_Eugeniusz,_Divine_Mercy,_1934.jpg", 0.15),
    ("divine_mercy_short", "art_divine_mercy_short.jpg", "File:Divine_Mercy.jpg", 0.15),
    ("sacred_heart_novena", "art_sacred_heart_novena.jpg", "File:SacredHeartBatoni.jpg", 0.15),
    ("hail_holy_queen", "art_hail_holy_queen.jpg", "File:Sassoferrato_Madonna.jpg", 0.18),
    ("memorare", "art_memorare.jpg", "File:William-Adolphe_Bouguereau_(1825-1905)_-_The_Virgin_with_Angels_(1881).jpg", 0.20),
    ("sub_tuum", "art_sub_tuum.jpg", "File:Madonna_della_Seggiola.jpg", 0.18),
    ("marian_litany", "art_marian_litany.jpg", "File:Madonna_of_the_Rosary_by_Caravaggio.jpg", 0.22),
    ("angelus", "art_angelus.jpg", "File:Jean-François_Millet_-_L'Angélus_-_Google_Art_Project.jpg", 0.35),

    # Essential & Daily Catholic Masterworks
    ("our_father", "art_our_father.jpg", "File:Michelangelo_-_Creation_of_Adam_(cropped).jpg", 0.35),
    ("glory_be", "art_glory_be.jpg", "File:Andrei_Rublev_Trinity.jpg", 0.22),
    ("creed", "art_creed.jpg", "File:Transfiguration_Raphael.jpg", 0.20),
    ("meal_prayer", "art_meal_prayer.jpg", "File:The_Last_Supper_-_Leonardo_Da_Vinci_-_High_Resolution_32x16.jpg", 0.30),
    ("night_prayer", "art_night_prayer.jpg", "File:Gerrit_van_Honthorst_-_Adoration_of_the_Shepherds_(1622).jpg", 0.25),
    ("come_holy_spirit", "art_come_holy_spirit.jpg", "File:Titian_-_Descent_of_the_Holy_Spirit_-_WGA22845.jpg", 0.20),
    ("way_of_the_cross", "art_way_of_the_cross.jpg", "File:Peter_Paul_Rubens_-_Kruisdraging.jpg", 0.25),
    ("anima_christi", "art_anima_christi.jpg", "File:Caravaggio_-_The_Supper_at_Emmaus_-_National_Gallery,_London.jpg", 0.25),
    ("student_prayer", "art_student_prayer.jpg", "File:Albrecht_Dürer_-_Christ_among_the_Doctors_-_Google_Art_Project.jpg", 0.25),
    ("travel_prayer", "art_travel_prayer.jpg", "File:The_Return_of_the_Holy_Family_from_Egypt_(Bartolomé_Esteban_Murillo)_-_Nationalmuseum_-_21281FXD.jpg", 0.25),
    ("work_prayer", "art_work_prayer.jpg", "File:Joseph_the_Carpenter_by_Georges_de_La_Tour.jpg", 0.25),
    ("married_couples_prayer", "art_married_couples.jpg", "File:Wedding_at_Cana_Veronese.jpg", 0.30),

    # Healing & Comfort
    ("healing_prayer", "art_healing_prayer.jpg", "File:Bloch_Healing_of_the_Paralytic.jpg", 0.22),
    ("prayer_of_hope", "art_prayer_of_hope.jpg", "File:Carl_Heinrich_Bloch_-_The_Resurrection.jpg", 0.20),
    ("act_of_contrition", "art_act_of_contrition.jpg", "File:Rembrandt_Harmensz._van_Rijn_-_The_Return_of_the_Prodigal_Son.jpg", 0.22),
    ("departed_souls", "art_departed_souls.jpg", "File:Michelangelo's_Pietà_5450_cut_out_black.jpg", 0.20),

    # Life & Special Intentions
    ("overcoming_hardships", "art_overcoming_hardships.jpg", "File:Rembrandt_-_The_Storm_on_the_Sea_of_Galilee_-_Google_Art_Project.jpg", 0.30),
    ("debt_relief", "art_debt_relief.jpg", "File:Caravaggio_-_The_Calling_of_Saint_Matthew.jpg", 0.25),
    ("financial_security", "art_financial_security.jpg", "File:Domenico_Fetti_-_The_Parable_of_the_Lost_Coin.jpg", 0.25),
    ("natural_disasters", "art_natural_disasters.jpg", "File:Christ_in_the_Storm_on_the_Lake_of_Galilee_by_Ludolf_Backhuysen.jpg", 0.35),
    ("peace_prayer", "art_peace_prayer.jpg", "File:Giotto_di_Bondone_-_Legend_of_St_Francis_-_15._Sermon_to_the_Birds_-_WGA09134.jpg", 0.22),
    ("reparation_prayer", "art_reparation_prayer.jpg", "File:Carl_Bloch_-_Gethsemane.jpg", 0.22),
    ("vocation_prayer", "art_vocation_prayer.jpg", "File:Raphael_-_The_Miraculous_Draught_of_Fishes.jpg", 0.25),
    ("childless_couples", "art_childless_couples.jpg", "File:Bartolomé_Esteban_Murillo_-_The_Holy_Family_(The_Seville_Virgin)_-_WGA16379.jpg", 0.20),
    ("unborn_children", "art_unborn_children.jpg", "File:Pontormo_-_Visitation_(Carmignano).jpg", 0.22),
    ("parents_for_children", "art_parents_for_children.jpg", "File:Carl_Bloch_-_Suffer_the_Little_Children.jpg", 0.25),
    ("elderly_prayer", "art_elderly_prayer.jpg", "File:Rembrandt_-_Simeon's_song_of_praise.jpg", 0.25),
    ("marriage_spouse", "art_marriage_spouse.jpg", "File:Raphael_-_The_Marriage_of_the_Virgin_-_WGA18619.jpg", 0.22),
    ("chastity_prayer", "art_chastity_prayer.jpg", "File:Bartolomé_Esteban_Murillo_-_La_Inmaculada_Concepción_del_espejo.jpg", 0.18),
    ("generational_healing", "art_generational_healing.jpg", "File:Bartolomé_Esteban_Perez_Murillo_-_The_Holy_Family_-_WGA16371.jpg", 0.22),
    ("overcoming_hopelessness", "art_overcoming_hopelessness.jpg", "File:Carl_Bloch_-_Consolator.jpg", 0.22),

    # Happy Death & Tomb
    ("dying_today", "art_dying_today.jpg", "File:El_Greco_-_The_Burial_of_the_Count_of_Orgaz.jpg", 0.25),
    ("happy_death", "art_happy_death.jpg", "File:Death_of_Saint_Joseph.jpg", 0.25),
    ("last_sacraments", "art_last_sacraments.jpg", "File:Nicolas_Poussin_-_Extreme_Unction.jpg", 0.25),
    ("tomb_prayer", "art_tomb_prayer.jpg", "File:Fra_Angelico_-_The_Women_at_the_Tomb_-_WGA00575.jpg", 0.25),
]

def api_get_info(titles):
    url = (
        "https://commons.wikimedia.org/w/api.php?action=query&titles="
        + urllib.parse.quote("|".join(titles), safe="|:")
        + "&prop=imageinfo&iiprop=url|size|extmetadata&iiurlwidth=480&format=json"
    )
    req = urllib.request.Request(url, headers=HEADERS)
    with urllib.request.urlopen(req, timeout=25) as r:
        return json.loads(r.read().decode("utf-8"))

def download_crop(img_url, out_path, bias_y=0.22):
    req = urllib.request.Request(img_url, headers=HEADERS)
    with urllib.request.urlopen(req, timeout=30) as r:
        data = r.read()
    im = Image.open(BytesIO(data)).convert("RGB")
    im = ImageOps.fit(im, (280, 280), method=Image.Resampling.LANCZOS, centering=(0.5, bias_y))
    im.save(out_path, "JPEG", quality=86, optimize=True)

def main():
    info_map = {}
    # Batch query 15 titles at a time
    for i in range(0, len(ARTWORKS), 15):
        batch = [a[2] for a in ARTWORKS[i:i+15]]
        try:
            res = api_get_info(batch)
            for page in res.get("query", {}).get("pages", {}).values():
                if "imageinfo" in page:
                    title = page.get("title", "").replace(" ", "_")
                    info_map[title] = page["imageinfo"][0]
                    info_map[page.get("title", "")] = page["imageinfo"][0]
        except Exception as e:
            print(f"Batch {i} API error: {e}")
        time.sleep(0.4)

    ok = []
    missing = []
    credits = [
        "# Sacred Art Credits & Licenses",
        "",
        "All real sacred artworks used in **Prathyasha (പ്രത്യാശ)** are classic Catholic paintings, icons, and photographs sourced from **Wikimedia Commons** (Public Domain or Creative Commons).",
        "",
        "| Prayer ID | File | Source Title | License |",
        "| :--- | :--- | :--- | :--- |",
    ]

    for pid, dst_name, title, bias_y in ARTWORKS:
        info = info_map.get(title) or info_map.get(title.replace("_", " "))
        if not info:
            missing.append((pid, dst_name, title))
            continue
        url = info.get("thumburl") or info.get("url")
        if not url:
            missing.append((pid, dst_name, title))
            continue
        out_path = os.path.join(OUT_DIR, dst_name)
        try:
            download_crop(url, out_path, bias_y)
            ext = info.get("extmetadata", {})
            lic = ext.get("LicenseShortName", {}).get("value", "Public Domain / Wikimedia Commons")
            credits.append(f"| `{pid}` | `{dst_name}` | `{title}` | {lic} |")
            ok.append(pid)
            print(f"OK   {pid} -> {dst_name}")
        except Exception as e:
            missing.append((pid, dst_name, title))
            print(f"FAIL {pid} ({title}): {e}")
        time.sleep(0.15)

    with open(CREDITS_PATH, "w", encoding="utf-8") as f:
        f.write("\n".join(credits) + "\n")

    print(f"\nSUMMARY: {len(ok)} downloaded OK, {len(missing)} missing")
    for m in missing:
        print("MISSING:", m)

if __name__ == "__main__":
    main()
