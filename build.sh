#!/bin/sh
#
# Builds the whole app with the tools in the Android SDK and nothing else: no Gradle, no libraries,
# nothing to download. It takes a few seconds.
#
#   ./build.sh
#       out/noadsflashlight-1.0.0.apk         the app, with the donation button
#       out/noadsflashlight-1.0.0.aab         the same, as the bundle that Google Play wants
#       out/noadsflashlight-1.0.0-share.apk   with "Pass it on" instead, for stores that don't accept
#       out/noadsflashlight-1.0.0-share.aab   a link to a donation page
#
# Needs ANDROID_HOME (with a build-tools and platforms;android-36), JDK 17 and Python 3.
#
# With no key it signs with a throwaway one, which is fine for trying things out. For a release:
#
#   KEYSTORE=release.jks KEY_ALIAS=noads STORE_PASS=... ./build.sh
#
set -eu
cd "$(dirname "$0")"

MIN=9
TARGET=36
PACKAGE=io.github.pacifaist.noadsflashlight
CODE=$(sed -n 's/^versionCode=//p' version.properties)
NAME=$(sed -n 's/^versionName=//p' version.properties)

SDK=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}
[ -n "$SDK" ] || { echo "Set ANDROID_HOME to your Android SDK." >&2; exit 1; }
TOOLS=$(ls -d "$SDK"/build-tools/* | sort -V | tail -1)
ANDROID=$SDK/platforms/android-$TARGET/android.jar
[ -f "$ANDROID" ] || { echo "Missing: sdkmanager 'platforms;android-$TARGET'" >&2; exit 1; }

JDK=${JAVA_HOME:+$JAVA_HOME/bin/}

rm -rf out/work
mkdir -p out/work

if [ -z "${KEYSTORE:-}" ]; then
    KEYSTORE=out/throwaway.jks KEY_ALIAS=throwaway STORE_PASS=throwaway
    [ -f $KEYSTORE ] || "${JDK}keytool" -genkeypair -keystore $KEYSTORE -alias $KEY_ALIAS -storepass $STORE_PASS \
        -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Throwaway" 2>/dev/null
fi
export STORE_PASS

SRC=app/src
for EDITION in donate share; do
    W=out/work/$EDITION
    mkdir -p $W/gen $W/classes $W/dex
    case $EDITION in
        donate) OUT=out/noadsflashlight-$NAME VERSION=$CODE ;;
        share) OUT=out/noadsflashlight-$NAME-share VERSION=$((CODE + 1)) ;;  # so that it can take over in a store
    esac

    # Resources.
    "$TOOLS/aapt2" compile --dir $SRC/main/res -o $W/res.zip
    sed "s/<manifest /<manifest package=\"$PACKAGE\" /" $SRC/main/AndroidManifest.xml > $W/AndroidManifest.xml
    link() {
        "$TOOLS/aapt2" link -I "$ANDROID" --manifest $W/AndroidManifest.xml -A $SRC/main/assets \
            --min-sdk-version $MIN --target-sdk-version $TARGET --version-code "$VERSION" --version-name "$NAME" \
            --no-auto-version "$@" $W/res.zip
    }
    link --java $W/gen -o $W/resources.apk

    # Code.
    find $SRC/main/java $SRC/$EDITION/java $W/gen -name '*.java' | sort > $W/sources
    "${JDK}javac" -nowarn -Xlint:-options -encoding UTF-8 -source 8 -target 8 -bootclasspath "$ANDROID" -d $W/classes @$W/sources
    # The numbers in R are already inside the code that uses them, so R itself can stay at home.
    find $W/classes -name '*.class' ! -name 'R.class' ! -name 'R$*.class' | sort > $W/compiled
    "$TOOLS/d8" --release --min-api $MIN --lib "$ANDROID" --output $W/dex @$W/compiled

    # Package, align, sign. v1 is for Android 6 and older, v2 and v3 for everything after that.
    touch -t 198001010000 $W/dex/classes.dex
    cp $W/resources.apk $W/unaligned.apk
    (cd $W/dex && zip -q -X -9 ../unaligned.apk classes.dex)
    "$TOOLS/zipalign" -f -z 4 $W/unaligned.apk $W/aligned.apk
    "$TOOLS/apksigner" sign --ks "$KEYSTORE" --ks-key-alias "$KEY_ALIAS" --ks-pass env:STORE_PASS \
        --min-sdk-version $MIN --v1-signing-enabled true --v2-signing-enabled true --v3-signing-enabled true \
        --v4-signing-enabled false --out $OUT.apk $W/aligned.apk

    # The bundle for Google Play.
    link --proto-format -o $W/proto.apk
    python3 tools/bundle.py $W/proto.apk $W/dex/classes.dex $W/unsigned.aab
    cp $W/unsigned.aab $OUT.aab
    "${JDK}jarsigner" -keystore "$KEYSTORE" -storepass:env STORE_PASS -sigalg SHA256withRSA -digestalg SHA-256 \
        $OUT.aab "$KEY_ALIAS" > /dev/null
done

ls -l out/noadsflashlight-"$NAME"*
