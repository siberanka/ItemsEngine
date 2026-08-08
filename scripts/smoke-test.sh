#!/usr/bin/env bash
set -euo pipefail

platform="${1:?platform is required (paper or folia)}"
minecraft_version="${2:?Minecraft version is required}"
channel="${3:?build channel is required (STABLE or BETA)}"
plugin_jar="${4:?ItemsEngine JAR is required}"
probe_jar="${5:?integration probe JAR is required}"
packet_provider="${6:-builtin}"
craftengine_version_id="${CRAFTENGINE_VERSION_ID:-aINSQrXC}"
placeholderapi_version="${PLACEHOLDERAPI_VERSION:-2.12.3}"
placeholderapi_sha256="${PLACEHOLDERAPI_SHA256:-fde03259f5af6938f3c33eeb4d814000a1adabf1d2304ce14970be81f609a437}"
packetevents_version="${PACKETEVENTS_VERSION:-2.13.0}"
packetevents_sha256="${PACKETEVENTS_SHA256:-6d9ece0d87ee727a79a20b7ffbd432021609c6f52bafcb654fc2d3e9b6f064c5}"
user_agent="ItemsEngine-CI/1.0 (https://github.com/siberanka/ItemsEngine)"
work_dir="$(mktemp -d)"
server_pid=""

cleanup() {
  if [[ -n "$server_pid" ]] && kill -0 "$server_pid" 2>/dev/null; then
    kill "$server_pid" 2>/dev/null || true
  fi
  rm -rf "$work_dir"
}
trap cleanup EXIT

builds_url="https://fill.papermc.io/v3/projects/${platform}/versions/${minecraft_version}/builds"
curl --fail --silent --show-error --location --header "User-Agent: ${user_agent}" \
  "$builds_url" --output "$work_dir/builds.json"
jq --arg channel "$channel" 'first(.[] | select(.channel == $channel))' \
  "$work_dir/builds.json" > "$work_dir/build.json"

server_url="$(jq -er '.downloads["server:default"].url' "$work_dir/build.json")"
server_sha256="$(jq -er '.downloads["server:default"].checksums.sha256' "$work_dir/build.json")"
curl --fail --silent --show-error --location --header "User-Agent: ${user_agent}" \
  "$server_url" --output "$work_dir/server.jar"
echo "${server_sha256}  $work_dir/server.jar" | sha256sum --check --status

curl --fail --silent --show-error --location --header "User-Agent: ${user_agent}" \
  "https://api.modrinth.com/v2/version/${craftengine_version_id}" \
  --output "$work_dir/craftengine.json"
craftengine_url="$(jq -er 'first(.files[] | select(.primary == true)).url // .files[0].url' \
  "$work_dir/craftengine.json")"
craftengine_sha512="$(jq -er 'first(.files[] | select(.primary == true)).hashes.sha512 // .files[0].hashes.sha512' \
  "$work_dir/craftengine.json")"
mkdir -p "$work_dir/plugins"
curl --fail --silent --show-error --location --header "User-Agent: ${user_agent}" \
  "$craftengine_url" --output "$work_dir/plugins/CraftEngine.jar"
echo "${craftengine_sha512}  $work_dir/plugins/CraftEngine.jar" | sha512sum --check --status

curl --fail --silent --show-error --location --header "User-Agent: ${user_agent}" \
  "https://github.com/PlaceholderAPI/PlaceholderAPI/releases/download/${placeholderapi_version}/PlaceholderAPI-${placeholderapi_version}.jar" \
  --output "$work_dir/plugins/PlaceholderAPI.jar"
echo "${placeholderapi_sha256}  $work_dir/plugins/PlaceholderAPI.jar" \
  | sha256sum --check --status

if [[ "$packet_provider" == "external" ]]; then
  curl --fail --silent --show-error --location --header "User-Agent: ${user_agent}" \
    "https://github.com/retrooper/packetevents/releases/download/v${packetevents_version}/packetevents-spigot-${packetevents_version}.jar" \
    --output "$work_dir/plugins/packetevents.jar"
  echo "${packetevents_sha256}  $work_dir/plugins/packetevents.jar" \
    | sha256sum --check --status
elif [[ "$packet_provider" != "builtin" ]]; then
  echo "Unknown PacketEvents provider: ${packet_provider}" >&2
  exit 2
fi

cp "$plugin_jar" "$work_dir/plugins/ItemsEngine.jar"
cp "$probe_jar" "$work_dir/plugins/ItemsEngineProbe.jar"
export ITEMSENGINE_PACKET_PROVIDER="$packet_provider"
printf 'eula=true\n' > "$work_dir/eula.txt"
cat > "$work_dir/server.properties" <<'PROPERTIES'
online-mode=false
server-port=0
view-distance=2
simulation-distance=2
max-players=1
motd=ItemsEngine CI smoke test
PROPERTIES

(
  cd "$work_dir"
  java -Xms512M -Xmx1G -jar server.jar --nogui > server.log 2>&1
) &
server_pid="$!"

for _ in $(seq 1 120); do
  if grep -q 'ITEMSENGINE_PROBE_OK' "$work_dir/server.log" 2>/dev/null; then
    grep -E 'ItemsEngine|ITEMSENGINE_PROBE_OK|Done \(' "$work_dir/server.log"
    exit 0
  fi
  if grep -Eq 'ITEMSENGINE_PROBE_FAILED|Error occurred while enabling ItemsEngine|Could not load.*ItemsEngine' \
      "$work_dir/server.log" 2>/dev/null; then
    cat "$work_dir/server.log"
    exit 1
  fi
  if ! kill -0 "$server_pid" 2>/dev/null; then
    cat "$work_dir/server.log"
    exit 1
  fi
  sleep 1
done

cat "$work_dir/server.log"
echo 'Timed out waiting for ITEMSENGINE_PROBE_OK' >&2
exit 1
