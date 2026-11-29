import json, io, os, re, sys

BASE = sys.argv[1] if len(sys.argv) > 1 else os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
MIXDIR = os.path.join(BASE, "src", "main", "java", "com", "fibermc", "essentialcommands", "mixin")
REFP = os.path.join(BASE, "build", "tmp", "refmap.json")
TSRG = os.path.join(BASE, "build", "createMcpToSrg", "output.tsrg")

members = {}
cur = None
for line in open(TSRG, encoding="utf-8").read().splitlines()[1:]:
    if not line.startswith("\t"):
        p = line.split()
        if len(p) >= 2:
            cur = p[0]
            members.setdefault(cur, {})
        continue
    p = line[1:].split()
    if not p:
        continue
    if len(p) >= 3 and p[1].startswith("("):
        members.setdefault(cur, {}).setdefault(("m", p[0]), p[2])
    elif len(p) >= 2 and not p[0].isdigit():
        members.setdefault(cur, {}).setdefault(("f", p[0]), p[1])

ref = json.load(io.open(REFP, encoding="utf-8"))
mappings = ref.setdefault("mappings", {})

RE_MIXIN = re.compile(r"@Mixin\(\{?\s*(\w+)\.class")
RE_SHADOW = re.compile(r"@Shadow[\s\S]{0,200}?([\w.$]+)\s+(\w+)\s*[;(]")
RE_INVOKER = re.compile(r'@Invoker\(\s*"([\w$]+)"')
RE_IMPORT = re.compile(r"^import ([\w.]+);", re.M)

added = 0
unresolved = []
for fn in sorted(os.listdir(MIXDIR)):
    if not fn.endswith(".java"):
        continue
    src = open(os.path.join(MIXDIR, fn), encoding="utf-8").read()
    m = RE_MIXIN.search(src)
    if not m:
        continue
    simple = m.group(1)
    fq = None
    for imp in RE_IMPORT.findall(src):
        if imp.endswith("." + simple):
            fq = imp.replace(".", "/")
            break
    if not fq:
        unresolved.append((fn, "no owner import for " + simple))
        continue
    cls_key = "com/fibermc/essentialcommands/mixin/" + fn[:-5]
    tab = mappings.setdefault(cls_key, {})
    for typ, name in RE_SHADOW.findall(src):
        srg = members.get(fq, {}).get(("f", name))
        if not srg:
            unresolved.append((fn, "field " + name))
            continue
        if name not in tab:
            tab[name] = srg
            added += 1
    for inv in RE_INVOKER.findall(src):
        srg = members.get(fq, {}).get(("m", inv))
        if not srg:
            unresolved.append((fn, "invoker " + inv))
            continue
        existing = tab.get(inv)
        if existing is None or not existing.startswith("("):
            tab[inv] = srg
            added += 1

io.open(REFP, "w", encoding="utf-8").write(json.dumps(ref, indent=2))
print("supplemented:", added)
print("unresolved:", unresolved)
print("classes:", len(mappings), "entries:", sum(len(t) for t in mappings.values()))
