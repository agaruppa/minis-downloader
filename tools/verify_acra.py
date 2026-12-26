#!/usr/bin/env python3
"""Проверка готового APK: ACRA целиком в библиотечном dex, в нашем dex её нет,
все обращения к org/acra/** из нашего кода разрешаются в dex.

usage: verify_acra.py <apk> <dexdump> <acra-jar>...
"""
import os
import re
import subprocess
import sys
import tempfile
import zipfile

CLS_RE = re.compile(r"^\s*Class descriptor\s+:\s+'L([^;]+);'")
ACC_RE = re.compile(r"^\s*(?:Access flags|access)\s+:\s+0x([0-9a-f]+)\s*(.*)$")
SUPER_RE = re.compile(r"^\s*Superclass\s+:\s+'L([^;]+);'")
IFACE_RE = re.compile(r"^\s+#\d+\s+:\s+'L([^;]+);'")


def parse_dex(dexdump, path):
    out = subprocess.run([dexdump, path], capture_output=True).stdout.decode("utf-8", "replace")
    classes = {}
    cur = None
    section = None
    name = None
    last_key = None
    for line in out.splitlines():
        m = CLS_RE.match(line)
        if m:
            cur = {"name": m.group(1), "methods": {}, "fields": set(), "super": None,
                   "ifaces": [], "acc": 0, "accstr": ""}
            classes[m.group(1)] = cur
            section = None
            last_key = None
            continue
        if cur is None:
            continue
        m = ACC_RE.match(line)
        if m:
            if section is None:  # access-флаг самого класса (первый после descriptor)
                cur["acc"] = int(m.group(1), 16)
                cur["accstr"] = m.group(2).strip()
            elif section == "methods" and last_key is not None:
                cur["methods"][last_key][1] = int(m.group(1), 16)
            continue
        m = SUPER_RE.match(line)
        if m:
            cur["super"] = m.group(1)
            continue
        if re.match(r"^\s*Interfaces\b", line):
            section = "ifaces"
            continue
        if re.match(r"^\s*Static fields\b", line):
            section = "fields"
            continue
        if re.match(r"^\s*Instance fields\b", line):
            section = "fields"
            continue
        if re.match(r"^\s*Direct methods\b", line):
            section = "methods"
            continue
        if re.match(r"^\s*Virtual methods\b", line):
            section = "methods"
            continue
        if section == "ifaces":
            m = IFACE_RE.match(line)
            if m:
                cur["ifaces"].append(m.group(1))
            continue
        m = re.match(r"^\s*name\s+:\s+'(.*)'$", line)
        if m:
            name = m.group(1)
            continue
        m = re.match(r"^\s*type\s+:\s+'(.*)'$", line)
        if m:
            typ = m.group(1)
            if section == "fields" and name:
                cur["fields"].add((name, typ))
            elif section == "methods" and name:
                cur["methods"][(name, typ)] = [False, 0]  # [has_code, access]
                last_key = (name, typ)
            name = None
            continue
        if section == "methods" and re.match(r"^\s*code\s+[-:]", line):
            if last_key is not None and last_key in cur["methods"]:
                cur["methods"][last_key][0] = "(none)" not in line
            continue
    return classes


def find_member(classes, cls, name, typ, kind):
    """Ищет член в классе и его предках внутри ACRA.
    Возвращает (owner, has_code, inherited_outside):
      owner=None, inherited_outside=True — член не найден в ACRA-классах,
      но цепочка выходит за пределы ACRA (значит унаследован от фреймворка)."""
    seen = set()
    stack = [cls]
    outside = False
    while stack:
        c = stack.pop()
        if c in seen:
            continue
        seen.add(c)
        if c not in classes:
            outside = True
            continue
        rec = classes[c]
        if kind == "method":
            if (name, typ) in rec["methods"]:
                return c, rec["methods"][(name, typ)], False
        else:
            if (name, typ) in rec["fields"]:
                return c, True, False
        if rec["super"]:
            stack.append(rec["super"])
        stack.extend(rec["ifaces"])
    return None, None, outside


def main():
    apk, dexdump = sys.argv[1], sys.argv[2]
    acra_jars = sys.argv[3:]
    tmp = tempfile.mkdtemp(prefix="dexverify")
    with zipfile.ZipFile(apk) as z:
        dexnames = sorted(n for n in z.namelist() if re.match(r"^classes\d*\.dex$", n))
        for n in dexnames:
            with open(os.path.join(tmp, n), "wb") as f:
                f.write(z.read(n))
    print("dex in APK:", dexnames)

    allc = {}
    per = {}
    for n in dexnames:
        c = parse_dex(dexdump, os.path.join(tmp, n))
        per[n] = c
        allc.update(c)
        print(f"  {n}: {len(c)} classes, org/acra: {sum(1 for k in c if k.startswith('org/acra/'))}")

    ok = True
    ours = per.get("classes.dex", {})
    acra_ours = sorted(k for k in ours if k.startswith("org/acra/"))
    print(f"\n[1] org/acra/** в нашем classes.dex: {len(acra_ours)}")
    if acra_ours:
        ok = False
        print("    FAIL:", acra_ours[:10])

    acra_dex = [n for n in dexnames if n != "classes.dex"
                and any(k.startswith("org/acra/") for k in per[n])]
    print(f"[2] dex с ACRA: {acra_dex}")
    acra_classes = {}
    for n in acra_dex:
        acra_classes.update({k: v for k, v in per[n].items() if k.startswith("org/acra/")})
    print(f"    классов org/acra в APK: {len(acra_classes)}")

    # все классы ACRA из jar-ов должны быть в APK
    for jar in acra_jars:
        with zipfile.ZipFile(jar) as z:
            jarcls = {n[:-6] for n in z.namelist() if n.endswith(".class") and n.startswith("org/acra/")}
        missing = sorted(jarcls - set(acra_classes))
        print(f"[3] {os.path.basename(jar)}: {len(jarcls)} классов, отсутствуют в APK: {len(missing)}")
        if missing:
            ok = False
            print("    ", missing[:10])

    # CoreConfiguration: не интерфейс, метод getSharedPreferencesName с кодом
    cc = acra_classes.get("org/acra/config/CoreConfiguration")
    print("\n[4] org/acra/config/CoreConfiguration:")
    if not cc:
        ok = False
        print("    FAIL: класса нет в APK")
    else:
        is_iface = bool(cc["acc"] & 0x0200)
        print(f"    access flags: 0x{cc['acc']:x} ({cc['accstr']}) interface={is_iface}")
        print(f"    super: {cc['super']} ifaces: {cc['ifaces']}")
        print(f"    методов всего: {len(cc['methods'])}")
        hit = [(n, t) for (n, t) in cc["methods"] if n == "getSharedPreferencesName"]
        print(f"    getSharedPreferencesName: {hit}")
        for n, t in hit:
            print(f"      type={t} has_code={cc['methods'][(n, t)][0]} access=0x{cc['methods'][(n, t)][1]:x}")
        if is_iface or not hit or not any(cc["methods"][(n, t)][0] for n, t in hit):
            ok = False
            print("    FAIL: заглушка/интерфейс/нет кода")

    # все ссылки на org/acra/** из нашего кода разрешаются
    print("\n[5] ссылки нашего classes.dex на org/acra/** :")
    out = subprocess.run([dexdump, "-d", os.path.join(tmp, "classes.dex")],
                         capture_output=True).stdout.decode("utf-8", "replace")
    refs = set()
    for m in re.finditer(r"L(org/acra/[A-Za-z0-9_/$]+);\.([A-Za-z0-9_<>$]+):(\([^)]*\)\S+|\S+)", out):
        refs.add((m.group(1), m.group(2), m.group(3)))
    for m in re.finditer(r"type@\d+\s*//\s*type@\d+", out):
        pass
    # поля: sget-object ..., Lorg/acra/X;.FIELD:Ltype;  — покрыто общим regexp выше
    bad = []
    inherited = []
    for cls, nm, typ in sorted(refs):
        kind = "method" if typ.startswith("(") else "field"
        owner, extra, outside = find_member(acra_classes, cls, nm, typ, kind)
        if owner is None:
            if outside:
                inherited.append((cls, nm, typ))
            else:
                bad.append((cls, nm, typ))
        else:
            if kind == "method":
                has_code, macc = extra[0], extra[1]
                owner_rec = acra_classes[owner]
                owner_iface = bool(owner_rec["acc"] & 0x0200)
                if not has_code and not owner_iface and not (macc & 0x0400):
                    bad.append((cls, nm, typ + " [объявлен в классе, но без кода]"))
    print(f"    уникальных ссылок: {len(refs)}, неразрешённых: {len(bad)}, "
          f"унаследованных от фреймворка: {len(inherited)}")
    for i in inherited:
        print("    inherited:", i)
    for b in bad:
        print("    FAIL:", b)
    if bad:
        ok = False
    # также new-instance типы org/acra/**
    types = set(re.findall(r"L(org/acra/[A-Za-z0-9_/$]+);", out))
    miss_t = sorted(t for t in types if t not in acra_classes)
    print(f"    типов org/acra упомянуто: {len(types)}, нет в APK: {len(miss_t)} {miss_t[:5]}")
    if miss_t:
        ok = False

    print("\nRESULT:", "OK" if ok else "FAIL")
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main())
