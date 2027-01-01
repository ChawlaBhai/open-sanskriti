#!/usr/bin/env python3
"""Pack data/ into the app's assets. Stops when a text does not pass check.py."""
import json, pathlib, shutil, sys
sys.path.insert(0, str(pathlib.Path(__file__).parent))
from check import check, files
ROOT = pathlib.Path(__file__).resolve().parents[1]; OUT = ROOT / "app/src/main/assets"
shutil.rmtree(OUT, ignore_errors=True); (OUT / "t").mkdir(parents=True)
META = ("id","kind","god","also","title","title_en","alt","lang","author","rank","about","about_en","when","days","festivals","jaap","moment","mood","samagri")
bad = {f.stem: e for f in files() if (e := check(f)[0])}
if bad: sys.exit("\n".join(f"{k}: {v}" for k, v in bad.items()))
index, search = [], []
for f in files():
    d = json.loads(f.read_text()); secs = d["sections"]
    m = {k: d[k] for k in META if d.get(k) not in (None, "", [])}
    m["n"] = len(secs); m["len"] = sum(len(l) for s in secs for l in s.get("lines", []))
    if any(s.get("meaning") for s in secs): m["m"] = 1
    m["src"] = list(dict.fromkeys(s["name"] for s in d["sources"]))[:3]
    if d["checked"] == "one-source": m["one"] = 1
    index.append(m)
    search.append(d["id"] + "\t" + " ".join(l for s in secs for l in [*s.get("lines", []), s.get("title", "")]).replace("\n", " "))
    dump = lambda o: json.dumps(o, ensure_ascii=False, separators=(",", ":"))
    (OUT / "t" / f"{d['id']}.json").write_text(dump(secs))
dump = lambda o: json.dumps(o, ensure_ascii=False, separators=(",", ":"))
(OUT / "index.json").write_text(dump(index)); (OUT / "search.tsv").write_text("\n".join(search))
for n in ("gods", "days", "festivals", "vrats"): (OUT / f"{n}.json").write_text(dump(json.loads((ROOT / "data/lists" / f"{n}.json").read_text())))
print(f"packed {len(index)} texts")
