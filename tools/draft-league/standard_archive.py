"""Rebuild the offline Standard supplement from a pinned MTGJSON-compatible deck export.

Input: https://raw.githubusercontent.com/taw/magic-preconstructed-decks-data/39eeb7ea6cfa5f7c7deb5a4661618536deefc1e1/decks_v2.json
Usage: python3 tools/draft-league/standard_archive.py decks_v2.json
"""
from collections import Counter
import json
from pathlib import Path
import re
import sys

RES = Path(__file__).resolve().parents[2] / "forge-gui/res"
OUT = RES / "precon-archive"


def key(name):
    return re.sub("[^a-z0-9]", "", name.lower().replace("&", "and"))


def include(deck):
    if deck["category"] == "halfdeck":
        return deck["set_code"] == "fdn"
    if deck["category"] != "deck":
        return False
    return (deck["format"] in ("standard", "casual standard")
            or deck["type"] in ("Welcome Deck", "Spellslinger Starter Kit")
            or deck["type"] == "Theme Deck" and deck["set_code"] == "tmt")


def cards(section):
    return [str(c["count"]) + " " + c["name"].split(" // ")[0] for c in section]


def signature(lines):
    counts = Counter()
    for line in lines:
        match = re.match(r"^(\d+) ([^|]+)", line)
        if match:
            counts[key(match[2].split(" // ")[0])] += int(match[1])
    return counts


def starter_examples(catalogue):
    collection = next(d for d in catalogue if d["set_code"] == "fdn" and d["name"] == "Starter Collection")
    supply = Counter()
    for card in collection["cards"]:
        if card["set_code"] == "fdn":
            supply[card["name"]] += card["count"]
    examples = []
    for path in sorted(OUT.glob("FDN-starter-*.dck")):
        lines = path.read_text(encoding="utf-8").splitlines()
        name = next(line[5:] for line in lines if line.startswith("Name="))
        counts = Counter()
        for line in lines[lines.index("[Main]") + 1:]:
            count, card = line.split(" ", 1)
            assert card.endswith("|FDN"), line
            counts[card.removesuffix("|FDN")] += int(count)
        assert sum(counts.values()) == 60 and not counts - supply, path
        examples.append("\t".join([collection["release_date"], "FDN", "Foundations", name,
                                   path.name, "60", "0", "Starter Collection example"]))
    assert len(examples) == 10
    return examples


def generate(source):
    existing = {}
    contents = {}
    for path in sorted((RES / "quest/precons").glob("*.dck")):
        text = path.read_text(encoding="utf-8-sig", errors="replace")
        name = re.search("^Name=(.*)", text, re.M | re.I)[1].strip()
        code = re.search("^Set=(.*)", text, re.M | re.I)[1].strip()
        sections = re.split(r"(?im)^\[(?:main|sideboard)\]", text)
        contents[name] = [signature(part.splitlines()) for part in (sections[1:] + [""])[:2]]
        aliases = [name, name.split(" - Challenger")[0], name.removesuffix(" Precon")]
        if code in ("M19", "THB"):
            aliases.append(name.split(",")[0].split(" of ")[0])
        for alias in aliases:
            existing[key(alias)] = name

    OUT.mkdir(exist_ok=True)
    catalogue = json.loads(source.read_text(encoding="utf-8"))
    index = starter_examples(catalogue)
    other = []
    used = set()
    for deck in filter(include, catalogue):
        code = {"nem": "NMS", "con": "CFX"}.get(deck["set_code"], deck["set_code"].upper())
        product = deck["set_name"]
        kind = deck["type"]
        date = deck["release_date"]
        title = deck["name"].removesuffix(" - Basic Deck")
        size = sum(c["count"] for c in deck["cards"])
        if code == "FDN":
            kind = "Beginner Box"
            product = "Foundations Beginner Box"
        name = existing.get(key(title))
        filename = "-"
        if not name or name in used:
            suffix = f" · {size} cards" if size < 60 else ""
            name = f"{title} [{code} · {kind}{suffix}]"
        if contents.get(name) != [signature(cards(deck[k])) for k in ("cards", "sideboard")]:
            filename = code + "-" + key(title) + ".dck"
            lines = ["[metadata]", "Name=" + name, "Set=" + code, "[Main]", *cards(deck["cards"])]
            if deck["sideboard"]:
                lines += ["[Sideboard]", *cards(deck["sideboard"])]
            (OUT / filename).write_text("\n".join(lines) + "\n", encoding="utf-8")
        assert name not in used, name
        used.add(name)
        target = other if kind == "Beginner Box" else index
        target.append("\t".join([date, code, product, name, filename, str(size),
                                str(sum(c["count"] for c in deck["sideboard"])), deck["source"] or "-"]))
    (OUT / "other.tsv").write_text("\n".join(sorted(other)) + "\n", encoding="utf-8")
    (OUT / "standard.tsv").write_text("\n".join(sorted(index)) + "\n", encoding="utf-8")


if __name__ == "__main__":
    generate(Path(sys.argv[1]))
