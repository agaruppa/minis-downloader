#!/usr/bin/env python3
"""Проверка пересечений классов: наш classes.dex vs библиотечные dex.

Дефект, который ловит скрипт: класс, скомпилированный нами (из src/ или stubs/),
попадает в наш classes.dex и одновременно есть в библиотечном dexlib-деке.
build.sh вырезает такой класс из библиотечного dex, поэтому в APK остаётся
наша версия. Если наша версия — заглушка/урезанная, получаем NoSuchMethodError.

Разрешённые (намеренные) перекрытия — ALLOW_PREFIX / ALLOW_EXACT.
org/acra/** — запрещены всегда (их компилировать нельзя, см. stage5-fix-acra).
"""
import re
import subprocess
import sys

ALLOW_PREFIX = (
    "com/tachibana/",      # форк приложения, наши исходники
    "net/cachapa/",        # встроенные библиотеки форка (исходники в src/)
    "net/yslibrary/",
    "com/anthonynsimon/",  # url-парсер форка (исходники в src/)
)
# заглушки для javac; API совпадает с библиотечными классами (проверено dexdump)
ALLOW_EXACT = {
    "androidx/databinding/DataBindingComponent",
    "androidx/viewbinding/ViewBinding",
}
DENY_PREFIX = ("org/acra/",)


def dex_classes(dexdump, path):
    out = subprocess.run([dexdump, path], capture_output=True).stdout.decode("utf-8", "replace")
    return set(re.findall(r"Class descriptor\s+:\s+'L([^;]+);'", out))


def main():
    args = sys.argv[1:]
    dexdump = args[0]
    our_dex = args[1]
    lib_dexes = args[2:]
    if not lib_dexes:
        print("usage: check_dex_overlap.py <dexdump> <our.dex> <lib.dex>...")
        return 2

    our = dex_classes(dexdump, our_dex)
    print(f"our dex {our_dex}: {len(our)} classes")

    bad = []
    allowed = []
    total_overlap = 0
    for lib in lib_dexes:
        libc = dex_classes(dexdump, lib)
        inter = sorted(our & libc)
        total_overlap += len(inter)
        print(f"  vs {lib} ({len(libc)} classes): overlap {len(inter)}")
        for c in inter:
            if any(c.startswith(p) for p in DENY_PREFIX):
                bad.append((c, lib, "DENY: класс из запрещённого пакета"))
            elif c in ALLOW_EXACT or any(c.startswith(p) for p in ALLOW_PREFIX):
                allowed.append((c, lib))
            else:
                bad.append((c, lib, "неожиданное перекрытие — не в allow-списке"))

    # отдельная проверка: в нашем dex вообще нет org/acra/**
    acra_ours = sorted(c for c in our if c.startswith("org/acra/"))
    if acra_ours:
        for c in acra_ours:
            bad.append((c, "our.dex", "DENY: org/acra в нашем classes.dex"))

    print(f"overlap total: {total_overlap}, allowed: {len(allowed)}, bad: {len(bad)}")
    if bad:
        print("FAIL:")
        for c, lib, why in bad:
            print(f"  {c}  [{lib}]  {why}")
        return 1
    print("OK: перекрытий вне allow-списка нет, org/acra/** в нашем dex отсутствует")
    return 0


if __name__ == "__main__":
    sys.exit(main())
