#!/usr/bin/env bash
# Boots one version's dedicated server headlessly and checks that it reaches
# "Done" with no deathnote errors or recipe parse failures in the log.
# Usage:
#   scripts/smoke.sh <version> [build-dir]
#   scripts/smoke.sh 1.12.2 legacy
set -u

if [ -z "${JAVA_HOME:-}" ]; then
    for d in /usr/lib/jvm/*25* /usr/lib/jvm/* /opt/homebrew/opt/openjdk@25/libexec/openjdk.jdk/Contents/Home /opt/java/openjdk; do
        if [ -x "${d}/bin/java" ]; then
            JAVA_HOME="${d}"
            export JAVA_HOME
            break
        fi
    done
fi
if ! command -v java >/dev/null 2>&1 && [ -z "${JAVA_HOME:-}" ]; then
    echo "JAVA_HOME is not set and no java found on PATH. Install a JDK 25+ or set JAVA_HOME." >&2
    exit 1
fi

version="${1:?usage: smoke.sh <version> [build-dir]}"
dir="${2:-.}"
cd "${dir}" || exit 1

for run_dir in run "versions/${version}/run"; do
    mkdir -p "${run_dir}"
    if [ ! -f "${run_dir}/eula.txt" ]; then
        printf 'eula=true\n' > "${run_dir}/eula.txt"
    fi
done

log="server-smoke-${version}.log"
./gradlew ":${version}:runServer" --console=plain >"${log}" 2>&1 &
pid=$!

booted=0
for _ in $(seq 1 60); do
    sleep 5
    if grep -q 'Done (' "${log}" 2>/dev/null; then
        booted=1
        break
    fi
    if grep -q 'BUILD FAILED\|Minecraft has crashed\|Mod resolution failed' "${log}" 2>/dev/null; then
        break
    fi
    if ! kill -0 "${pid}" 2>/dev/null; then
        break
    fi
done

kill "${pid}" 2>/dev/null || true
sleep 2
pkill -f KnotServer 2>/dev/null || true

fail=""
if [ "${booted}" -ne 1 ]; then
    fail="never reached Done"
fi
if grep -E '\(deathnote\)[^ ]* (ERROR|Exception)' "${log}" >/dev/null 2>&1; then
    fail="${fail} deathnote error in log;"
fi
if grep -q 'Parsing error loading recipe deathnote' "${log}" 2>/dev/null; then
    fail="${fail} recipe parse error;"
fi
if grep -q 'Could not execute entrypoint' "${log}" 2>/dev/null; then
    fail="${fail} entrypoint crash;"
fi

if [ -n "${fail}" ]; then
    echo "FAIL ${version} (${dir}): ${fail}"
    tail -n 30 "${log}"
    exit 1
fi
echo "PASS ${version} (${dir})"
