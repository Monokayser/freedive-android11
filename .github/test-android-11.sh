#!/usr/bin/env bash
# Runs on the disposable emulator in CI. Never run this on a personal phone.
set -uo pipefail
test "${GITHUB_ACTIONS:-}" = true || exit 1
# Android 11 uses the older property name.
test "$(adb shell getprop ro.kernel.qemu)" = 1 || { echo "::error::Not an emulator"; exit 1; }
test "$(adb shell getprop ro.build.version.sdk)" = 30 || exit 1
mkdir -p results
failed=0
runner=androidx.test.runner.AndroidJUnitRunner

adb shell wm density 280
timeout 150 bash .github/prepare-emulator.sh
adb shell settings put global hide_error_dialogs 1
adb shell settings put secure show_ime_with_hard_keyboard 1
adb logcat -c
adb logcat -G 8M
adb logcat -v threadtime "*:I" > results/device.log &

for apk in build/outputs/apk/{control,assistant,typed}/debug/*.apk build/outputs/apk/androidTest/{control,assistant}/debug/*.apk
do
    adb install "$apk" || failed=1
done

# These two also fail in the original project on Android 12.
known='ControlPanelTest#aClippedSearchPreviewCannotAuthorizeRun PipJourneyTest#aNativeQueryChecksTheRealResultsAndRetiresPreviousScreenData'

# Print the tests in a report that have one of these result codes: 0 passed, -3 and -4 skipped, 1 started.
tests() {
    awk -v codes=" $2 " '
        { sub(/\r$/, "") }
        /^INSTRUMENTATION_STATUS: class=/ { sub(/.*class=/, ""); class = $0 }
        /^INSTRUMENTATION_STATUS: test=/ { sub(/.*test=/, ""); test = $0 }
        /^INSTRUMENTATION_STATUS_CODE: / && index(codes, " " $2 " ") { print class "#" test }
    ' "$1" | sort -u
}

instrument() {
    # A stuck test must fail instead of holding the emulator.
    timeout "$1" adb shell am instrument -w -r "${@:3}" < /dev/null > "$2"
}

# Android 11 shares one lock between UI Automator and an accessibility service in the same process.
# The two can block each other for five seconds, so repeat a failed test alone and report it.
suite() {
    local name=$1 package=$2 report test attempt passed
    shift 2
    instrument 60s "results/$name-list.txt" -e log true "$@" "$package/$runner"
    instrument 20m "results/$name.log" "$@" "$package/$runner"
    tests "results/$name-list.txt" "0 1" > results/expected.txt
    test -s results/expected.txt || { echo "::error::$name has no tests"; failed=1; return; }
    tests "results/$name.log" "-3 -4" | sed "s/^/Skipped /"
    tests "results/$name.log" "0 -3 -4" > results/passed.txt
    echo "$name: $(tests "results/$name.log" 0 | wc -l) of $(wc -l < results/expected.txt) passed at first"
    for test in $(comm -23 results/expected.txt results/passed.txt)
    do
        passed=
        for attempt in 1 2 3
        do
            test "$package" != dev.freedive.control.test || test -z "${connected:-}" || connect
            report="results/$name-${test#*#}-$attempt.log"
            instrument 4m "$report" -e controlVoice true -e class "$test" "$package/$runner"
            if test "$(tests "$report" 0)" = "$test"
            then
                passed=1
                echo "::notice::$test passed alone on attempt $attempt"
                break
            fi
        done
        test -z "$passed" || continue
        if [[ " $known " == *" ${test#dev.freedive.} "* ]]
        then
            echo "::warning::$test fails here and in the original project"
        else
            echo "::error::$test failed"
            failed=1
        fi
    done
}

adb shell am start -W -n dev.freedive.control/dev.freedive.ControlActivity
sleep 3
adb exec-out screencap -p > results/app.png

group=${1:?Choose a group from android-11.yml}
if test "$group" = app
then
    suite assistant dev.freedive.assistant.test -e class dev.freedive.RecognitionRelayTest,dev.freedive.AssistantSetupTest,dev.freedive.GuideLayoutTest,dev.freedive.MicrophonePermissionTest,dev.freedive.VoiceStopTest
    suite settings dev.freedive.control.test -e class dev.freedive.ModelSettingsTest,dev.freedive.PipEntryTest,dev.freedive.PipHomeTest,dev.freedive.LiveSettingsTest,dev.freedive.PlannerTransportTest,dev.freedive.HomeLayoutTest
fi

connected=1
# Android 11 never recovers a service whose app is killed while it connects, so wait for each connection.
connect() {
    adb shell settings delete secure enabled_accessibility_services > /dev/null
    sleep 1
    adb shell settings put secure enabled_accessibility_services dev.freedive.control/dev.freedive.ControlService
    adb shell settings put secure accessibility_enabled 1
    for _ in {1..30}
    do
        adb shell dumpsys accessibility | grep -q 'Bound services:{Service\[label=Freedive Control' && return
        sleep 1
    done
    echo "::error::Freedive Control did not connect"
    failed=1
}
adb shell pm grant dev.freedive.control android.permission.RECORD_AUDIO
shard=
case "$group" in
    app) tests="CursorWindowTest" ;;
    gestures) tests="AgentGestureTest CursorWindowTest PipInkGuardTest" ;;
    panel) tests="ControlPanelTest EditorInputTest" ;;
    voice-*) tests="ControlVoiceTest" shard="-e numShards 4 -e shardIndex ${group#*-}" ;;
    journey-*) tests="PipJourneyTest" shard="-e numShards 3 -e shardIndex ${group#*-}" ;;
    *) exit 1 ;;
esac
for name in $tests
do
    connect
    suite "$name" dev.freedive.control.test -e controlVoice true $shard -e class "dev.freedive.$name"
done
adb exec-out screencap -p > results/end.png

if grep -A3 'FATAL EXCEPTION' results/device.log | grep -q 'dev.freedive'
then
    echo "::error::Freedive crashed"
    grep -A25 'FATAL EXCEPTION' results/device.log | head -80
    failed=1
fi
exit "$failed"
