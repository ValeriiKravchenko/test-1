#!/usr/bin/env bash
# Checks that the tools required for this project are available.
set -u

status=0

check() {
  local name="$1"; shift
  if "$@" >/dev/null 2>&1; then
    echo "OK    $name"
  else
    echo "FAIL  $name"
    status=1
  fi
}

check "git" git --version
check "java" java -version
check "docker client" docker --version
check "docker daemon (is Docker running?)" docker info
check "docker compose" docker compose version

if command -v java >/dev/null 2>&1; then
  java_major=$(java -version 2>&1 | awk -F '[".]' '/version/ {print $2; exit}')
  if [ "$java_major" = "21" ]; then
    echo "OK    java major version is 21"
  else
    echo "WARN  java major version is '$java_major', expected 21"
    status=1
  fi
fi

case "$(pwd)" in
  /mnt/*) echo "WARN  project is on the Windows filesystem (/mnt/...); move it into the WSL home directory" ; status=1 ;;
  *) echo "OK    project is on the Linux filesystem" ;;
esac

echo
if [ "$status" -eq 0 ]; then echo "All checks passed."; else echo "Some checks failed."; fi
exit "$status"
