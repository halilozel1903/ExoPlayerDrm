#!/usr/bin/env bash
source "$(dirname "$0")/lib.sh"

launch
# The first seconds of the movie are black.
sleep 45
shot widevine "WIDEVINE · GOOGLE TEST"

adb shell input swipe 500 2000 500 1100 600
sleep 2
shot events "Keys loaded"

adb shell input swipe 500 1100 500 2100 300
sleep 1
tap "Your own Widevine stream"
shot missing "MISSING LICENSE URL"
