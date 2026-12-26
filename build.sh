#!/bin/sh
# DM 2.1 (com.tachibana.downloader) — офлайн-сборка из восстановленных исходников.
# Нужно: JDK 21, Android build-tools (aapt2/d8/zipalign/apksigner), android.jar.
# Интернет не нужен: библиотеки в cplibs/, байткод библиотек — в dexlib/.
#
# dex-раскладка APK:
#   classes.dex  — наши классы (скомпилированы из src/ -> classes.jar -> d8)
#   classes2.dex — оригинальный classes.dex (только библиотеки)
#   classes3.dex — оригинальный classes2.dex
#   classes4.dex — оригинальный classes3.dex, из которого вырезаны те классы,
#                  что мы компилируем сами (иначе дубли)
#
# ВАЖНО (stage5-fix-acra): из библиотечного dex вырезается ровно то, что попало в
# наш classes.dex. Поэтому классы библиотек (в частности org/acra/**) НЕЛЬЗЯ
# подменять заглушками: заглушка вырежет настоящий класс и приложение упадёт с
# NoSuchMethodError. Наш код компилируется против настоящих jar из cplibs/
# (ACRA 5.9.7 — версия, согласованная с dexlib/classes3.dex, 181/181 классов).
# stubs/ содержит только то, чего нет в cplibs (2 интерфейса androidx), и
# проверяется шагом 3c.
#
# Пути берутся из окружения (BT, AJ, KS, JAVA_HOME) либо угадываются:
#   macOS (Mac mini, сборка идёт здесь): $HOME/tools/android-sdk, $HOME/tools/jdk-21,
#       keystore — ./keystore/dm-debug.keystore (SHA-256 7584343b…bf1d)
#   Linux (VPS, старый путь): /opt/android-sdk, /root/.android/debug.keystore
set -e
PROJ=$(cd "$(dirname "$0")" && pwd)
cd "$PROJ"

if [ -z "$JAVA_HOME" ]; then
  for j in "$HOME/tools/jdk-21/Contents/Home" "$HOME/tools/jdk-21" /usr/lib/jvm/java-21-openjdk-arm64; do
    [ -x "$j/bin/javac" ] && JAVA_HOME=$j && break
  done
fi
[ -n "$JAVA_HOME" ] && PATH="$JAVA_HOME/bin:$PATH" && export JAVA_HOME PATH

if [ -z "$SDK" ]; then
  for s in "$HOME/tools/android-sdk" "$HOME/android-sdk" /opt/android-sdk; do
    [ -d "$s/build-tools" ] && SDK=$s && break
  done
fi
BT=${BT:-$SDK/build-tools/36.0.0}
AJ=${AJ:-$SDK/platforms/android-36/android.jar}
if [ -z "$KS" ]; then
  for k in "$PROJ/keystore/dm-debug.keystore" "$HOME/.android/debug.keystore" /root/.android/debug.keystore; do
    [ -f "$k" ] && KS=$k && break
  done
fi
OUT=out
rm -rf $OUT && mkdir -p $OUT/classes $OUT/gen $OUT/dex

echo "== java:  $JAVA_HOME"; java -version 2>&1 | head -2
echo "== bt:    $BT"; echo "== jar:   $AJ"; echo "== ks:    $KS"

# 1. Ресурсы: compile + link с сохранением исходных resource id (stable-ids)
$BT/aapt2 compile --dir res -o $OUT/res.zip
$BT/aapt2 link -I $AJ --manifest AndroidManifest.xml --java $OUT/gen \
  --min-sdk-version 21 --target-sdk-version 36 \
  --version-code 22 --version-name 2.2.3 \
  --stable-ids stable-ids.txt --emit-ids $OUT/emitted-ids.txt \
  -o $OUT/base.apk $OUT/res.zip

# 2. Компиляция кода форка (com.tachibana.*) + мелких встроенных библиотек
#    Заглушки org/acra/** запрещены: компилируем против настоящих jar ACRA.
if [ -d stubs/org/acra ]; then
  echo "!! stubs/org/acra на месте — заглушки ACRA вырежут настоящие классы, стоп" >&2
  exit 1
fi
if [ "$(ls cplibs | grep -c '^acra-core-')" != "1" ]; then
  echo "!! в cplibs должна быть ровно одна версия acra-core, стоп" >&2
  exit 1
fi
find src/com/tachibana src/net/cachapa src/net/yslibrary src/com/anthonynsimon stubs \
  -name '*.java' > $OUT/files.txt
CP="$AJ:$(ls cplibs/*.jar | tr '\n' ':')"
javac -nowarn -encoding UTF-8 -source 8 -target 8 \
  -bootclasspath $AJ -cp "$CP" -d $OUT/classes @$OUT/files.txt

# 3. dex: наш classes.dex
(cd $OUT/classes && jar cf ../classes.jar .)
$BT/d8 --min-api 21 --lib $AJ --output $OUT/dex $OUT/classes.jar

# 3a. d8 (--min-api 21) кладёт в наш dex синтетический API-model outline класс
#     com/anthonynsimon/url/URL$$ExternalSyntheticApiModelOutline0 — имя совпадает
#     с одноимённым классом библиотечного dexlib/classes.dex, наш попадает в
#     ourclasses.txt и библиотечный вырезается. Наша версия содержит 11 методов,
#     библиотечная — 100, на которые ссылаются material/androidx.work/guava
#     (131 ссылка) → NoSuchMethodError в рантайме (тот же класс дефектов, что ACRA).
#     Поэтому подменяем наш класс объединённой версией из overlay/ (100 библиотечных
#     методов + 11 наших). overlay получен baksmali обеих версий и слиянием методов.
OUTLINE='URL$$ExternalSyntheticApiModelOutline0'
OVERLAY="overlay/com/anthonynsimon/url/$OUTLINE.smali"
if [ -f "$OVERLAY" ]; then
  rm -rf $OUT/sm_our
  java -jar tools/baksmali-2.5.2.jar d $OUT/dex/classes.dex -o $OUT/sm_our
  cp "$OVERLAY" "$OUT/sm_our/com/anthonynsimon/url/$OUTLINE.smali"
  java -jar tools/smali-2.5.2.jar a $OUT/sm_our -o $OUT/dex/classes.dex
  rm -rf $OUT/sm_our
  echo "== classes.dex: outline-класс $OUTLINE заменён объединённой версией из overlay/"
else
  echo "!! нет $OVERLAY — наш урезанный outline класс вырежет библиотечный, стоп" >&2
  exit 1
fi

# 3b. библиотечные dex из оригинала; из classes3.dex вырезаем классы,
#     которые компилируем сами (иначе d8/ART получат дубли определений).
#     smali 2.5.2 пишет dex недетерминированно (порядок обхода хэш-карт), поэтому
#     готовый classes4.dex закреплён в prebuilt/ вместе с отпечатком списка наших
#     классов (prebuilt/classes4.dex.stamp). Если список классов не менялся —
#     берём prebuilt (сборка байт-в-байт по dex). Изменился — пересобираем smali'ем
#     и обновляем prebuilt + stamp (содержимое то же, байты могут отличаться).
cp dexlib/classes.dex  $OUT/dex/classes2.dex
cp dexlib/classes2.dex $OUT/dex/classes3.dex
if command -v sha256sum >/dev/null 2>&1; then SHA="sha256sum"; else SHA="shasum -a 256"; fi
(cd $OUT/classes && find . -name '*.class' | sed 's#^\./##; s#\.class$##') | LC_ALL=C sort > $OUT/ourclasses.txt

# 3c. Общая проверка на класс дефектов «заглушка вырезает библиотечный класс»:
#     пересечение нашего classes.dex с библиотечными dexlib-деками должно быть
#     только в allow-списке (форк + 2 интерфейса androidx); org/acra/** — запрещён.
if [ ! -x "$BT/dexdump" ] || ! command -v python3 >/dev/null 2>&1; then
  echo "!! нет dexdump или python3 — проверка пересечений классов невозможна, стоп" >&2
  exit 1
fi
python3 tools/check_dex_overlap.py "$BT/dexdump" $OUT/dex/classes.dex \
  dexlib/classes.dex dexlib/classes2.dex dexlib/classes3.dex
# 3d. Проверка, что библиотечный код, ссылающийся на общие с нами классы,
#     находит у нас все нужные методы/поля (заглушка/урезанная версия = FAIL).
python3 tools/verify_shared_overlap.py "$BT/dexdump" $OUT/dex/classes.dex \
  dexlib/classes.dex dexlib/classes2.dex dexlib/classes3.dex

STAMP=$(cat $OUT/ourclasses.txt | $SHA | cut -d' ' -f1)
if [ -f prebuilt/classes4.dex ] && [ -f prebuilt/classes4.dex.stamp ] && \
   [ "$(cat prebuilt/classes4.dex.stamp)" = "$STAMP" ]; then
  cp prebuilt/classes4.dex $OUT/dex/classes4.dex
  echo "== classes4.dex: prebuilt (stamp $STAMP)"
elif [ -f tools/baksmali-2.5.2.jar ]; then
  echo "== classes4.dex: пересборка smali (stamp $STAMP) — байты недетерминированы"
  rm -rf $OUT/sm
  java -jar tools/baksmali-2.5.2.jar d dexlib/classes3.dex -o $OUT/sm
  while read c; do rm -f "$OUT/sm/$c.smali"; done < $OUT/ourclasses.txt
  find $OUT/sm -type d -empty -delete
  java -jar tools/smali-2.5.2.jar a $OUT/sm -o $OUT/dex/classes4.dex
  rm -rf $OUT/sm
  mkdir -p prebuilt && cp $OUT/dex/classes4.dex prebuilt/classes4.dex && \
    echo "$STAMP" > prebuilt/classes4.dex.stamp
else
  echo "!! нет ни prebuilt/classes4.dex с нужным stamp, ни tools/baksmali — стоп" >&2
  exit 1
fi

# 4. Сборка APK: ресурсы (base.apk) + dex + assets/META-INF из оригинала
cp $OUT/base.apk $OUT/unsigned.apk
if command -v zip >/dev/null 2>&1; then
  (cd $OUT/dex && zip -q -X ../unsigned.apk classes.dex classes2.dex classes3.dex classes4.dex)
  (cd apkdata && zip -q -X -r ../$OUT/unsigned.apk assets)
  (cd apkdata && zip -q -X -r ../$OUT/unsigned.apk META-INF \
    -x "META-INF/CERT.*" "META-INF/*.SF" "META-INF/MANIFEST.MF")
else
  python3 - "$OUT/unsigned.apk" "$OUT/dex" "apkdata" << "PYZIP"
import os, sys, zipfile, fnmatch
apk_path, dex_dir, apkdata_dir = sys.argv[1], sys.argv[2], sys.argv[3]
excl = ("META-INF/CERT.*", "META-INF/*.SF", "META-INF/MANIFEST.MF")
with zipfile.ZipFile(apk_path, "a", zipfile.ZIP_DEFLATED) as z:
    for name in ("classes.dex", "classes2.dex", "classes3.dex", "classes4.dex"):
        z.write(os.path.join(dex_dir, name), name)
    for sub in ("assets", "META-INF"):
        base = os.path.join(apkdata_dir, sub)
        if not os.path.isdir(base):
            continue
        for root, _, files in os.walk(base):
            for fn in sorted(files):
                full = os.path.join(root, fn)
                rel = os.path.relpath(full, apkdata_dir).replace(os.sep, "/")
                if any(fnmatch.fnmatch(rel, pat) for pat in excl):
                    continue
                z.write(full, rel)
PYZIP
fi
$BT/zipalign -p -f 4 $OUT/unsigned.apk $OUT/aligned.apk
$BT/apksigner sign --ks $KS --ks-pass pass:android --key-pass pass:android \
  --ks-key-alias androiddebugkey --v1-signing-enabled true --v2-signing-enabled true \
  --out $OUT/DM-2.2.3.apk $OUT/aligned.apk
$BT/apksigner verify --print-certs $OUT/DM-2.2.3.apk | head -5
ls -l $OUT/DM-2.2.3.apk

# 5. Проверка готового APK: в нашем classes.dex нет org/acra/**, библиотечный dex
#    содержит ACRA целиком (включая CoreConfiguration.getSharedPreferencesName),
#    все обращения нашего кода к org/acra/** разрешаются в dex.
python3 tools/verify_acra.py $OUT/DM-2.2.3.apk "$BT/dexdump" \
  cplibs/acra-core-5.9.7-classes.jar cplibs/acra-dialog-5.9.7-classes.jar \
  cplibs/acra-mail-5.9.7-classes.jar

echo "OK: $OUT/DM-2.2.3.apk"
