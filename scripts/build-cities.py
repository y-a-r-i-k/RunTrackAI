#!/usr/bin/env python3
"""Собирает server/src/main/resources/cities/cities.tsv. Запускать нужно, только чтобы обновить список городов.

Источники (скачать заранее, все три открытые):
  1. cities15000.json из пакета PyPI geonamescache: города GeoNames от 15 000 жителей, CC BY 4.0
  2. cities.pbf из пакета npm all-the-cities: те же города с типом места. По нему отличаем город от его района
  3. ne_10m_populated_places.dbf с naturalearthdata.com: названия на разных языках, общественное достояние

Запуск: python3 scripts/build-cities.py cities15000.json cities.pbf ne_10m_populated_places.dbf cities.tsv
"""
import difflib
import json
import math
import re
import struct
import sys
from collections import defaultdict

LANGUAGES = ["ru", "es", "pt", "fr", "de", "it", "pl", "uk", "tr", "nl", "id"]
# Районы городов, а также заброшенные и исторические места: своего раздела им не нужно
NOT_CITIES = {"PPLX", "PPLH", "PPLQ", "PPLW"}
RUSSIAN_NAMED = {"RU", "BY", "KZ", "UA", "KG", "UZ", "TJ", "TM", "MD", "AM", "AZ", "GE"}

RUSSIAN = dict(zip("абвгдеёжзийклмнопрстуфхцчшщъыьэюя", [
    "a", "b", "v", "g", "d", "e", "e", "zh", "z", "i", "y", "k", "l", "m", "n", "o", "p", "r", "s", "t", "u", "f",
    "kh", "ts", "ch", "sh", "shch", "", "y", "", "e", "yu", "ya"]))
UKRAINIAN = {**RUSSIAN, "г": "h", "ґ": "g", "є": "ye", "и": "y", "і": "i", "ї": "yi", "й": "y", "'": "", "’": ""}
for letter in "ёъыэ":
    del UKRAINIAN[letter]


def read_feature_codes(path):
    """Файл в формате Protocol Buffers: у каждого города поле 1 это id, поле 7 тип места."""
    data = open(path, "rb").read()
    position = 0

    def number():
        nonlocal position
        result = shift = 0
        while True:
            byte = data[position]
            position += 1
            result |= (byte & 127) << shift
            shift += 7
            if byte < 128:
                return result

    codes = {}
    while position < len(data):
        end = number()
        end += position
        fields = {}
        while position < end:
            tag = number()
            if tag & 7 == 0:
                fields[tag >> 3] = number()
            else:
                length = number()
                fields[tag >> 3] = data[position:position + length].decode()
                position += length
        codes[fields[1] >> 1] = fields.get(7, "")
    return codes


def read_dbf(path):
    data = open(path, "rb").read()
    count, header, row = struct.unpack("<IHH", data[4:12])
    columns, offset = [], 32
    while data[offset] != 13:
        columns.append((data[offset:offset + 11].split(b"\0")[0].decode(), data[offset + 16]))
        offset += 32
    for index in range(count):
        position, record = header + index * row + 1, {}
        for name, length in columns:
            record[name] = data[position:position + length].decode("utf-8", "replace").strip(" \0")
            position += length
        yield record


def plain(name):
    return re.sub(r"[’'ʹ`\s-]", "", name).lower().replace("ë", "e").replace("ye", "e")


# Так пишут не по-русски: Курськ это украинский, Омьскъ старославянский, Череповетс обратный перевод с латиницы
NOT_RUSSIAN = re.compile("ськ|цьк|ець$|[мн]ь[сн]|къ|ъ$|тс$|^мтс|шч|совецк|савецк")


def cyrillic_name(city, alphabet):
    """Язык вариантов названия не указан. Берём тот, чьё чтение ближе всего к латинскому названию."""
    best, best_score = None, 0.8
    for name in city["alternatenames"]:
        letters = name.lower().replace(" ", "").replace("-", "")
        if not name[:1].isupper() or not letters or any(letter not in alphabet for letter in letters):
            continue
        if alphabet is RUSSIAN and NOT_RUSSIAN.search(letters):
            continue
        latin = plain("".join(alphabet[letter] for letter in letters))
        score = difflib.SequenceMatcher(None, latin, plain(city["name"])).ratio()
        # Казан и Казань читаются одинаково: полное написание длиннее. Ё тоже точнее, чем е
        score += 0.001 * len(name) + 0.0005 * ("ё" in letters or "-" in name)
        # Город на Е латиницей начинается с Ye, а на Э просто с E
        # Кузнецк, а не Кузнетск. Но Братск и Иркутск пишутся через «т», поэтому вариант не отбрасываем
        score -= 0.02 * ("тск" in letters)
        score += 0.01 * (letters[0] == "э" and city["name"][0] == "E") + 0.05 * letters.endswith(("ый", "ий"))
        if score > best_score:
            best, best_score = name, score
    return best


def distance_km(a, b):
    x = math.radians(a["longitude"] - b["longitude"]) * math.cos(math.radians(a["latitude"]))
    return 6371 * math.hypot(x, math.radians(a["latitude"] - b["latitude"]))


def choose_cities(cities, codes):
    neighbours = defaultdict(list)
    for city in cities:
        neighbours[round(city["latitude"]), round(city["longitude"])].append(city)

    def is_district(city, code):
        """Район большого города часто записан как отдельное место. Узнаём его по соседству с городом."""
        row, column = round(city["latitude"]), round(city["longitude"])
        around = (n for r in range(row - 1, row + 2) for c in range(column - 1, column + 2) for n in neighbours[r, c])
        # У новых записей типа нет, к ним строже. Для остальных радиус зависит от размера: у Москвы около 14 км
        return any(
            n["population"] > 5 * city["population"]
            and distance_km(city, n) < (math.sqrt(n["population"] / 50_000) if code else 15)
            for n in around
        )

    for city in cities:
        code = codes.get(city["geonameid"])
        # PPL это просто населённый пункт. Центры районов и областей имеют другой код, их не трогаем
        if code not in NOT_CITIES and not (code in (None, "PPL") and is_district(city, code)):
            yield city


def main(cities_path, codes_path, names_path, output_path):
    codes = read_feature_codes(codes_path)
    translations = {row["GEONAMESID"].split(".")[0]: row for row in read_dbf(names_path)}
    cities = list(choose_cities(list(json.load(open(cities_path, encoding="utf-8")).values()), codes))

    centers, rows, same_name = {}, [], defaultdict(list)
    for city in sorted(cities, key=lambda c: -c["population"]):
        if codes.get(city["geonameid"]) in ("PPLA", "PPLC"):
            centers.setdefault((city["countrycode"], city["admin1code"]), city["geonameid"])
        translated = translations.get(str(city["geonameid"]), {})
        name = translated.get("NAME_EN") or city["name"].replace("’", "")
        names = {language: translated.get("NAME_" + language.upper()) for language in LANGUAGES}
        if city["countrycode"] in RUSSIAN_NAMED:
            # Мягкий знак латиницей: Kazan’. В обычном тексте его не ставят
            names = {k: v if k == "uk" or not v else re.sub("[’´ʹ`']", "", v) for k, v in names.items()}
            names["ru"] = names["ru"] or cyrillic_name(city, RUSSIAN)
        if city["countrycode"] == "UA":
            names["uk"] = names["uk"] or cyrillic_name(city, UKRAINIAN)
        shown_names = {name, names["ru"]} - {None}
        # Один город иногда записан дважды, с разным числом жителей. Первым идёт тот, где жителей больше
        if any(distance_km(city, other) < 30 for shown in shown_names for other in same_name[city["countrycode"], shown]):
            continue
        rows.append((city, name, {language: value for language, value in names.items() if value and value != name}))
        for shown in shown_names:
            same_name[city["countrycode"], shown].append(city)

    with open(output_path, "w", encoding="utf-8", newline="\n") as output:
        output.write("# id\tстрана\tширота\tдолгота\tжителей\tцентр региона, если есть тёзка\tназвание\tпереводы\n")
        for city, name, names in rows:
            has_namesake = any(len(same_name[city["countrycode"], shown]) > 1 for shown in {name, names.get("ru", name)})
            center = centers.get((city["countrycode"], city["admin1code"])) if has_namesake else None
            output.write("\t".join([
                str(city["geonameid"]), city["countrycode"], f"{city['latitude']:.4f}", f"{city['longitude']:.4f}",
                str(city["population"]), str(center or ""), name, ";".join(f"{k}={v}" for k, v in names.items()),
            ]) + "\n")


if __name__ == "__main__":
    main(*sys.argv[1:])
