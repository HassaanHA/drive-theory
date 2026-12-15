#!/usr/bin/env python3
"""Download the road-sign images listed in content/<country>/signs.tsv from Wikimedia Commons.

Only files whose Commons licence is "Public domain" or "CC0" are accepted; anything else stops
the run so no image with attribution/share-alike terms slips into the app by accident.

Usage:  python3 -I tools/fetch_sign_images.py se
Writes: composeApp/src/commonMain/composeResources/files/signs/<country>/<code>.png
        content/<country>/IMAGE_CREDITS.md
"""
import json
import pathlib
import sys
import time
import urllib.parse
import urllib.request

ROOT = pathlib.Path(__file__).resolve().parent.parent
PREFIX = {"se": "Sweden_road_sign_", "dk": "Denmark_road_sign_", "fi": "Finland_road_sign_"}
ALLOWED = {"Public domain", "CC0"}
UA = {"User-Agent": "DriveTheoryContentBuilder/0.1 (offline study app; contact via project owner)"}
WIDTH = 256


def read_catalogue(country):
    rows = []
    for line in (ROOT / "content" / country / "signs.tsv").read_text(encoding="utf-8").splitlines():
        if not line.strip() or line.startswith("#"):
            continue
        cols = line.split("\t")
        rows.append((cols[0], cols[1]))
    return rows


def commons_info(titles):
    q = {
        "action": "query", "format": "json", "prop": "imageinfo",
        "titles": "|".join(titles), "iiprop": "url|extmetadata",
        "iiurlwidth": str(WIDTH), "iiextmetadatafilter": "LicenseShortName",
    }
    req = urllib.request.Request("https://commons.wikimedia.org/w/api.php",
                                 data=urllib.parse.urlencode(q).encode(), headers=UA)
    data = json.load(urllib.request.urlopen(req))
    out = {}
    for page in data["query"]["pages"].values():
        if "imageinfo" not in page:
            raise SystemExit(f"Missing on Commons: {page['title']}")
        ii = page["imageinfo"][0]
        out[page["title"]] = (ii["thumburl"], ii["descriptionurl"],
                              ii["extmetadata"]["LicenseShortName"]["value"])
    return out


def main():
    country = sys.argv[1]
    rows = read_catalogue(country)
    out_dir = ROOT / "composeApp/src/commonMain/composeResources/files/signs" / country
    out_dir.mkdir(parents=True, exist_ok=True)
    credits = ["# Image credits", "",
               "All sign images come from Wikimedia Commons and are public domain (official road signs) or CC0.",
               "", "| Code | Commons file | Licence |", "|---|---|---|"]
    for i in range(0, len(rows), 40):
        batch = rows[i:i + 40]
        titles = [f"File:{PREFIX[country]}{f}.svg".replace("_", " ") for _, f in batch]
        info = commons_info(titles)
        for (code, f), title in zip(batch, titles):
            thumb, page, lic = info[title]
            if lic not in ALLOWED:
                raise SystemExit(f"{title}: licence '{lic}' is not allowed")
            target = out_dir / f"{code}.png"
            if not target.exists():
                req = urllib.request.Request(thumb, headers=UA)
                target.write_bytes(urllib.request.urlopen(req).read())
                time.sleep(0.2)
            credits.append(f"| {code} | [{title[5:]}]({page}) | {lic} |")
    (ROOT / "content" / country / "IMAGE_CREDITS.md").write_text("\n".join(credits) + "\n", encoding="utf-8")
    print(f"{len(rows)} images ready in {out_dir}")


if __name__ == "__main__":
    main()
