#!/usr/bin/env python3
"""Собирает server/src/main/resources/cities/districts.tsv. Запускать нужно, только чтобы обновить границы районов
или добавить город.

Источник: Overture Maps, слой division_area. Это границы из OpenStreetMap (лицензия ODbL), уже собранные в полигоны.
Скачивать заранее ничего не надо, скрипт читает из открытого хранилища только нужные куски.

Запуск: pip install pyarrow shapely
        python3 scripts/build-districts.py 2026-12-16.0 server/src/main/resources/cities
Номер выпуска берите на docs.overturemaps.org: старые выпуски удаляют.
"""
import os
import sys
from concurrent.futures import ThreadPoolExecutor

import pyarrow.dataset as ds
import pyarrow.fs as fs
import shapely

LANGUAGES = ["en", "ru", "es", "pt", "fr", "de", "it", "pl", "uk", "tr", "nl", "id"]

# Какие деления считать районами, выбрано вручную: в одной стране это округа, в другой кварталы.
# Номер города из cities.tsv, номер его границы в OpenStreetMap, вид деления в Overture, сколько районов ждём.
# Если число не совпало, в OpenStreetMap что-то изменили: проверьте и поправьте его здесь
CITIES = [
    (524901, 102269, "locality", 128),  # Москва
    (498817, 337422, "county", 18),  # Санкт-Петербург
    (1496747, 366544, "locality", 10),  # Новосибирск
    (1486209, 6564910, "locality", 8),  # Екатеринбург
    (551487, 367666, "locality", 7),  # Казань
    (520555, 1752948, "locality", 8),  # Нижний Новгород
    (1508291, 4442556, "locality", 7),  # Челябинск
    (1496153, 3442814, "locality", 5),  # Омск
    (499099, 3368701, "locality", 9),  # Самара
    (501175, 964255, "locality", 8),  # Ростов-на-Дону
    (479561, 398551, "locality", 7),  # Уфа
    (1502026, 1430616, "locality", 7),  # Красноярск
    (472045, 3536492, "locality", 6),  # Воронеж
    (511196, 3437213, "locality", 7),  # Пермь
    (472757, 3374767, "locality", 8),  # Волгоград
    (625144, 59195, "locality", 9),  # Минск
    (703448, 421866, "macrohood", 10),  # Киев
    (706483, 3154746, "macrohood", 9),  # Харьков
    (1526384, 2465058, "county", 8),  # Алма-Ата
    (2950159, 62422, "locality", 12),  # Берлин
    (2867714, 62428, "locality", 25),  # Мюнхен
    (2886242, 62578, "locality", 9),  # Кёльн
    (2988507, 7444, "neighborhood macrohood", 20),  # Париж
    (3128760, 347950, "macrohood", 10),  # Барселона
    (3169070, 41485, "neighborhood", 15),  # Рим
    (745044, 223474, "county", 39),  # Стамбул
    (2800866, 54094, "locality", 19),  # Брюссель
    (5128581, 175905, "locality", 5),  # Нью-Йорк
    (3435910, 3082668, "locality", 15),  # Буэнос-Айрес
    (3530597, 1376330, "county", 16),  # Мехико
    (1642911, 6362934, "localadmin", 44),  # Джакарта
]

# Слова, без которых название понятно: «район Хамовники» в списке районов это просто «Хамовники»
PREFIXES = ("район ", "поселение ", "городской округ ", "внутригородской район ")

# В градусах. Упрощаем границу примерно до 30 метров, точнее всё равно не покажет GPS
TOLERANCE = 0.0003
DIGITS = 4


def open_areas(release):
    proxy = os.environ.get("HTTPS_PROXY")
    store = fs.S3FileSystem(anonymous=True, region="us-west-2", proxy_options=proxy)
    path = f"overturemaps-us-west-2/release/{release}/theme=divisions/type=division_area/"
    return ds.dataset(path, filesystem=store, format="parquet")


def read_around(areas, country, latitude, longitude):
    """Всё, что задевает квадрат вокруг центра города. По bbox хранилище само отбрасывает лишние куски."""
    box = lambda side: ds.field("bbox", side)
    near = (box("xmin") < longitude + 0.9) & (box("xmax") > longitude - 0.9) & (box("ymin") < latitude + 0.6) & (box("ymax") > latitude - 0.6)
    table = areas.to_table(
        columns=["subtype", "names", "geometry", "sources"],
        filter=near & (ds.field("country") == country) & (ds.field("class") == "land"),
    )
    for row in table.to_pylist():
        yield {**row, "id": relation_id(row), "name": row["names"]["primary"], "shape": shapely.make_valid(shapely.from_wkb(row["geometry"]))}


def choose_districts(rows, whole, subtypes):
    border = whole["shape"]
    inside = [
        r for r in rows
        if r["id"] and r["subtype"] in subtypes.split() and r["name"] != whole["name"] and r["shape"].area < border.area * 0.6
        # Границы города и района иногда расходятся, поэтому хватит и большей части
        and r["shape"].intersection(border).area > r["shape"].area * 0.3
    ]
    chosen = []
    # От больших к маленьким: посёлок внутри района это его часть, а не ещё один район
    for row in sorted(inside, key=lambda r: -r["shape"].area):
        if all(row["shape"].intersection(other["shape"]).area < row["shape"].area * 0.1 for other in chosen):
            chosen.append(row)
    covered = shapely.union_all([r["shape"] for r in chosen]).intersection(border).area / border.area
    return chosen, covered


def relation_id(row):
    """«r1255576@30» это отношение 1255576 в OpenStreetMap. Номер постоянный, поэтому годится для нашей базы.

    У официальных районов граница всегда отношение. Если нет, это посёлок или квартал: None."""
    record = next((s["record_id"] for s in row["sources"] if s["dataset"] == "OpenStreetMap"), "")
    return int(record[1:].split("@")[0]) if record.startswith("r") else None


def short(name):
    for prefix in PREFIXES:
        name = name.removeprefix(prefix)
    return name[0].upper() + name[1:]


def names_of(row, country):
    translations = {k: short(v) for k, v in row["names"]["common"] or [] if k in LANGUAGES}
    if country == "RU":
        translations["ru"] = short(row["name"])
    # Запасное название видят те, чьего языка в списке нет, поэтому латиница лучше местной письменности
    name = translations.pop("en", None) or short(row["name"])
    return name, {k: v for k, v in translations.items() if v != name}


def rings(shape):
    """Все контуры подряд, и внешние, и дырки: сервер считает пересечения луча, ему разница не нужна."""
    polygons = [p for p in shapely.get_parts(shape) if p.geom_type == "Polygon"]
    for ring in (r for p in polygons for r in (p.exterior, *p.interiors)):
        points = [f"{round(x, DIGITS):g} {round(y, DIGITS):g}" for x, y in ring.coords]
        kept = [p for i, p in enumerate(points) if i == 0 or p != points[i - 1]]
        if len(kept) > 3:
            yield ",".join(kept)


def read_centers(folder):
    with open(f"{folder}/cities.tsv", encoding="utf-8") as cities:
        rows = [line.split("\t") for line in cities if not line.startswith("#")]
    return {int(row[0]): (row[1], float(row[2]), float(row[3])) for row in rows}


def main(release, folder):
    areas, centers = open_areas(release), read_centers(folder)
    with ThreadPoolExecutor(4) as pool:
        loaded = list(pool.map(lambda city: list(read_around(areas, *centers[city[0]])), CITIES))
    lines, problems = [], []
    for (city_id, border_id, subtypes, expected), rows in zip(CITIES, loaded):
        whole = max((r for r in rows if r["id"] == border_id), key=lambda r: r["shape"].area)
        chosen, covered = choose_districts(rows, whole, subtypes)
        print(f"{city_id}: районов {len(chosen)}, покрыто {covered:.0%}")
        if len(chosen) != expected or covered < 0.97:
            problems.append(f"{city_id}: ждали {expected}, покрыто {covered:.0%}: " + ", ".join(r["name"] for r in chosen))
        # Упрощаем все районы города сразу, чтобы между соседями не появились щели
        shapes = shapely.coverage_simplify([r["shape"] for r in chosen], TOLERANCE)
        for row, shape in sorted(zip(chosen, shapes), key=lambda pair: pair[0]["name"]):
            name, names = names_of(row, centers[city_id][0])
            translations = ";".join(f"{k}={v}" for k, v in names.items())
            lines.append("\t".join([str(row["id"]), str(city_id), name, translations, "|".join(rings(shape))]))
    if problems:
        sys.exit("\n".join(problems))
    with open(f"{folder}/districts.tsv", "w", encoding="utf-8", newline="\n") as output:
        output.write("# Границы районов: © участники OpenStreetMap, лицензия ODbL 1.0, openstreetmap.org/copyright\n")
        output.write("# номер в OpenStreetMap\tгород\tназвание\tпереводы\tконтуры: долгота широта\n")
        output.write("\n".join(lines) + "\n")


if __name__ == "__main__":
    main(*sys.argv[1:])
