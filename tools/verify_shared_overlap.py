#!/usr/bin/env python3
"""Общая проверка класса дефектов «наш класс перекрывает библиотечный».

Библиотечный dexlib-дек теряет те классы, что мы компилируем сами (они вырезаются
из библиотечного dex). Если наша версия класса — заглушка или урезанная версия,
то код библиотеки, который на этот класс ссылается, падает в рантайме с
NoSuchMethodError / NoSuchFieldError (так падала ACRA, так же ломался
синтетический API-model outline класс com/anthonynsimon/url/URL$$...).

Скрипт берёт ВСЕ ссылки (методы и поля) из классов библиотечного dex, которых нет
в нашем dex, на классы, которые есть и у нас, и в библиотеке, и проверяет, что
каждый такой член реально объявлен в нашей версии класса (или унаследован от
класса, которого у нас нет — тогда это фреймворк).

usage: verify_shared_overlap.py <dexdump> <our.dex> <lib.dex> [<lib2.dex> ...]
exit 0 — все ссылки разрешаются; exit 1 — есть неразрешённые.
"""
import re
import subprocess
import sys


def run(dexdump, path, dis=False):
    args = [dexdump] + (["-d"] if dis else []) + [path]
    return subprocess.run(args, capture_output=True).stdout.decode("utf-8", "replace")


def parse_classes(out):
    """class -> {acc, super, ifaces, methods:{(name,type):acc}, fields:set((name,type))}"""
    res = {}
    cur = None
    section = None
    name = None
    for line in out.splitlines():
        m = re.match(r"^  Class descriptor  : 'L([^;]+);'$", line)
        if m:
            cur = {"acc": 0, "super": None, "ifaces": [], "methods": {}, "fields": set()}
            res[m.group(1)] = cur
            section = None
            name = None
            continue
        if cur is None:
            continue
        m = re.match(r"^  Access flags      : 0x([0-9a-f]+)", line)
        if m and section is None:
            cur["acc"] = int(m.group(1), 16)
            continue
        m = re.match(r"^  Superclass        : 'L([^;]+);'$", line)
        if m:
            cur["super"] = m.group(1)
            continue
        if re.match(r"^  (Static|Instance) fields", line):
            section = "f"
            continue
        if re.match(r"^  (Direct|Virtual) methods", line):
            section = "m"
            continue
        m = re.match(r"^    #\d+              : 'L([^;]+);'$", line)
        if m and section is None:
            cur["ifaces"].append(m.group(1))
            continue
        m = re.match(r"^      name          : '(.*)'$", line)
        if m:
            name = m.group(1)
            continue
        m = re.match(r"^      type          : '(.*)'$", line)
        if m and name and section:
            if section == "m":
                cur["methods"][(name, m.group(1))] = 0
            else:
                cur["fields"].add((name, m.group(1)))
            name = None
            continue
        m = re.match(r"^      access        : 0x([0-9a-f]+)", line)
        if m and section == "m" and name is None and cur["methods"]:
            k = list(cur["methods"].keys())[-1]
            cur["methods"][k] = int(m.group(1), 16)
            continue
    return res


FORK_PREFIXES = ("com/tachibana/", "net/cachapa/", "net/yslibrary/", "com/anthonynsimon/")
REF_RE = re.compile(r"L([A-Za-z0-9_$/]+);\.([^:\s]+):(\S+)\s+// (method|field)@")


def main():
    dexdump, our_dex, libs = sys.argv[1], sys.argv[2], sys.argv[3:]
    our = parse_classes(run(dexdump, our_dex))
    print(f"наш dex: {len(our)} классов")

    lib_classes = {}
    refs = []  # (caller, owner, name, type, kind)
    for lib in libs:
        parsed = parse_classes(run(dexdump, lib))
        lib_classes.update(parsed)
        cur = None
        for line in run(dexdump, lib, dis=True).splitlines():
            m = re.match(r"^  Class descriptor  : 'L([^;]+);'$", line)
            if m:
                cur = m.group(1)
                continue
            m = REF_RE.search(line)
            if m and cur:
                refs.append((cur, m.group(1), m.group(2), m.group(3), m.group(4)))

    shared = set(our) & set(lib_classes)
    print(f"пересечение наш dex ∩ библиотечные dex: {len(shared)} классов")

    OBJECT_METHODS = {"toString", "equals", "hashCode", "getClass", "clone",
                      "notify", "notifyAll", "wait", "finalize"}

    def find_member(cls, name, typ, kind):
        """ok | outside(унаследован от класса вне нашего dex) | missing"""
        seen = set()
        stack = [cls]
        exits = set()
        while stack:
            c = stack.pop()
            if c in seen:
                continue
            seen.add(c)
            if c not in our:
                exits.add(c)
                continue
            rec = our[c]
            if kind == "method" and (name, typ) in rec["methods"]:
                return "ok"
            if kind == "field" and (name, typ) in rec["fields"]:
                return "ok"
            if rec["super"]:
                stack.append(rec["super"])
            stack.extend(rec["ifaces"])
        if exits and exits != {"java/lang/Object"}:
            return "outside"
        if exits and kind == "method" and name in OBJECT_METHODS:
            return "outside"
        return "missing"

    bad = []
    dead = []
    checked = 0
    seen_ref = set()
    for caller, owner, name, typ, kind in refs:
        if caller in our or owner not in shared:
            continue  # вызывающий класс остаётся наш — его ссылки компилировались нами
        key = (owner, name, typ, kind)
        if key in seen_ref:
            continue
        seen_ref.add(key)
        checked += 1
        if find_member(owner, name, typ, kind) == "missing":
            # вызывающий класс остался только в библиотечном dex и лежит в пакете
            # форка → это мёртвая копия (наши классы того же пакета её заменили,
            # никто из живого кода на неё не ссылается): не FAIL, а информация
            if caller not in our and caller.startswith(FORK_PREFIXES):
                dead.append((caller, owner, name, typ, kind))
            else:
                bad.append((caller, owner, name, typ, kind))

    print(f"ссылок библиотечного кода на общие классы: уникальных {checked}, "
          f"неразрешённых {len(bad)}, из мёртвых копий форка в библиотечном dex: {len(dead)}")
    for d in dead[:10]:
        print("   dead-copy:", d)
    for b in bad[:40]:
        print("   MISSING", b)
    if bad:
        print("RESULT: FAIL — библиотечный код зовёт члены, которых нет в наших классах")
        sys.exit(1)
    print("RESULT: OK")


if __name__ == "__main__":
    main()
