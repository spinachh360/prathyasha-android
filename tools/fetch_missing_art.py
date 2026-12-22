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

# Remaining 32 prayers -> descriptive Wikimedia Commons search queries
MISSING = [
    ("sign_of_cross", "thumb_cross_light.jpg", "Velazquez Cristo crucificado", 0.18),
    ("souls_purgatory", "thumb_saints_candle.jpg", "Rubens Crucifixion", 0.20),
    ("memorare", "art_memorare.jpg", "Bouguereau Virgin with Angels", 0.18),
    ("sub_tuum", "art_sub_tuum.jpg", "Raphael Madonna della Seggiola", 0.18),
    ("marian_litany", "art_marian_litany.jpg", "Caravaggio Madonna of the Rosary", 0.22),
    ("angelus", "art_angelus.jpg", "Millet Angelus painting", 0.35),
    ("glory_be", "art_glory_be.jpg", "Rublev Trinity icon", 0.22),
    ("night_prayer", "art_night_prayer.jpg", "Adoration of the Shepherds Honthorst", 0.25),
    ("come_holy_spirit", "art_come_holy_spirit.jpg", "Pentecost Descent Holy Spirit Titian", 0.20),
    ("anima_christi", "art_anima_christi.jpg", "Caravaggio Supper at Emmaus London", 0.25),
    ("student_prayer", "art_student_prayer.jpg", "Christ among the Doctors Durer", 0.25),
    ("work_prayer", "art_work_prayer.jpg", "Joseph the Carpenter Georges de La Tour", 0.25),
    ("married_couples_prayer", "art_married_couples.jpg", "Wedding at Cana Veronese", 0.30),
    ("healing_prayer", "art_healing_prayer.jpg", "Carl Bloch Healing Bethesda", 0.22),
    ("departed_souls", "art_departed_souls.jpg", "Michelangelo Pieta Vatican", 0.20),
    ("overcoming_hardships", "art_overcoming_hardships.jpg", "Storm on the Sea of Galilee Rembrandt", 0.30),
    ("debt_relief", "art_debt_relief.jpg", "Calling of Saint Matthew Caravaggio", 0.25),
    ("financial_security", "art_financial_security.jpg", "Parable of the Lost Coin Fetti", 0.25),
    ("natural_disasters", "art_natural_disasters.jpg", "Christ in the Storm Backhuysen", 0.35),
    ("peace_prayer", "art_peace_prayer.jpg", "Giotto St Francis Sermon to the Birds", 0.22),
    ("reparation_prayer", "art_reparation_prayer.jpg", "Carl Bloch Gethsemane", 0.22),
    ("vocation_prayer", "art_vocation_prayer.jpg", "Raphael Miraculous Draught of Fishes", 0.25),
    ("childless_couples", "art_childless_couples.jpg", "Murillo Holy Family Seville", 0.20),
    ("unborn_children", "art_unborn_children.jpg", "Pontormo Visitation", 0.22),
    ("parents_for_children", "art_parents_for_children.jpg", "Carl Bloch Suffer the Little Children", 0.25),
    ("elderly_prayer", "art_elderly_prayer.jpg", "Rembrandt Simeon Song of Praise", 0.25),
    ("marriage_spouse", "art_marriage_spouse.jpg", "Raphael Marriage of the Virgin", 0.22),
    ("overcoming_hopelessness", "art_overcoming_hopelessness.jpg", "Christus Consolator Carl Bloch", 0.22),
    ("dying_today", "art_dying_today.jpg", "El Greco Burial Count Orgaz", 0.25),
    ("happy_death", "art_happy_death.jpg", "Death of Saint Joseph painting", 0.25),
    ("last_sacraments", "art_last_sacraments.jpg", "Poussin Extreme Unction", 0.25),
    ("tomb_prayer", "art_tomb_prayer.jpg", "Fra Angelico Women at the Tomb", 0.25),
]

# Fallbacks if exact title query is busy or returns no hits
def wp_search(query):
    url = (
        "https://en.wikipedia.org/w/api.php?action=query&generator=search"
        "&gsrsearch=" + urllib.parse.quote(query)
        + "&gsrlimit=3&prop=pageimages&piprop=thumbnail&pithumbsize=500&format=json"
    )
    req = urllib.request.Request(url, headers=HEADERS)
    with urllib.request.urlopen(req, timeout=20) as r:
        data = json.loads(r.read().decode("utf-8"))
    pages = list(data.get("query", {}).get("pages", {}).values())
    pages.sort(key=lambda p: p.get("index", 99))
    for p in pages:
        th = p.get("thumbnail", {})
        if th.get("source"):
            return p.get("title", query), th["source"]
    return None, None

def commons_search(query):
    url = (
        "https://commons.wikimedia.org/w/api.php?action=query&generator=search"
        "&gsrnamespace=6&gsrsearch=" + urllib.parse.quote(query)
        + "&gsrlimit=4&prop=imageinfo&iiprop=url|size|extmetadata&iiurlwidth=480&format=json"
    )
    req = urllib.request.Request(url, headers=HEADERS)
    with urllib.request.urlopen(req, timeout=20) as r:
        data = json.loads(r.read().decode("utf-8"))
    pages = list(data.get("query", {}).get("pages", {}).values())
    pages.sort(key=lambda p: p.get("index", 99))
    for p in pages:
        title = p.get("title", "")
        if not any(title.lower().endswith(ext) for ext in (".jpg", ".jpeg", ".png")):
            continue
        ii = p.get("imageinfo", [{}])[0]
        u = ii.get("thumburl") or ii.get("url")
        if u:
            lic = ii.get("extmetadata", {}).get("LicenseShortName", {}).get("value", "Public Domain / Wikimedia Commons")
            return title, u, lic
    return None, None, None

def download_crop(img_url, out_path, bias_y=0.22):
    req = urllib.request.Request(img_url, headers=HEADERS)
    with urllib.request.urlopen(req, timeout=30) as r:
        data = r.read()
    im = Image.open(BytesIO(data)).convert("RGB")
    im = ImageOps.fit(im, (280, 280), method=Image.Resampling.LANCZOS, centering=(0.5, bias_y))
    im.save(out_path, "JPEG", quality=86, optimize=True)

def main():
    used_urls = set()
    credits_lines = []
    ok = 0
    failed = []

    for pid, dst_name, query, bias_y in MISSING:
        title, img_url, lic = None, None, "Public Domain / Wikimedia"
        try:
            t, u, l = commons_search(query)
            if u and u not in used_urls:
                title, img_url, lic = t, u, l
        except Exception:
            pass

        if not img_url:
            try:
                t, u = wp_search(query)
                if u and u not in used_urls:
                    title, img_url, lic = f"Wikipedia: {t}", u, "Public Domain / Wikimedia"
            except Exception as e:
                print(f"Search err {pid}: {e}")

        if img_url:
            try:
                download_crop(img_url, os.path.join(OUT_DIR, dst_name), bias_y)
                used_urls.add(img_url)
                credits_lines.append(f"| `{pid}` | `{dst_name}` | `{title}` | {lic} |")
                ok += 1
                print(f"OK   {pid} -> {dst_name} ({title})")
            except Exception as e:
                failed.append((pid, query, str(e)))
                print(f"FAIL {pid}: {e}")
        else:
            failed.append((pid, query, "No URL found"))
            print(f"MISS {pid}: {query}")
        time.sleep(0.35)

    with open(CREDITS_PATH, "a", encoding="utf-8") as f:
        f.write("\n".join(credits_lines) + "\n")

    print(f"\nREMAINING BATCH: {ok} OK, {len(failed)} failed")
    for x in failed:
        print("FAILED:", x)

if __name__ == "__main__":
    main()
