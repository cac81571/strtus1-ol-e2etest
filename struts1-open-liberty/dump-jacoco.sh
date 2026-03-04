#!/usr/bin/env bash
# JaCoCo tcpserver から実行データを取得し coverage/jacoco.exec に保存する。
# 公式 jacococli.jar の dump コマンドを使用（tcpserver は専用プロトコルが必要なため）。
# コンテナ起動中に実行すること（docker compose -f docker-compose.yml -f docker-compose.coverage.yml up した状態で）。
#
# 使い方:
#   ./dump-jacoco.sh              … 現在の実行データを coverage/jacoco.exec に保存
#   ./dump-jacoco.sh clear        … エージェント側の実行データをクリア（次の dump で「クリア後だけ」のデータが取れる）
#   ./dump-jacoco.sh 127.0.0.1 6300 coverage/jacoco.exec  … ホスト・ポート・出力先を指定
set -e
cd "$(dirname "$0")"

CLEAR_MODE=
if [ "${1:-}" = "clear" ]; then
  CLEAR_MODE=1
  shift
fi

HOST="${1:-127.0.0.1}"
PORT="${2:-6300}"
OUT="${3:-coverage/jacoco.exec}"
JACOCO_CLI_VERSION="0.8.11"
JACOCO_JAR="target/jacococli-${JACOCO_CLI_VERSION}-nodeps.jar"
JAR_URL="https://repo1.maven.org/maven2/org/jacoco/org.jacoco.cli/${JACOCO_CLI_VERSION}/org.jacoco.cli-${JACOCO_CLI_VERSION}-nodeps.jar"

mkdir -p "$(dirname "$OUT")" target

if [ ! -f "$JACOCO_JAR" ]; then
  echo "Downloading jacococli ${JACOCO_CLI_VERSION}..."
  if command -v curl >/dev/null 2>&1; then
    curl -sL -o "$JACOCO_JAR" "$JAR_URL"
  elif command -v wget >/dev/null 2>&1; then
    wget -q -O "$JACOCO_JAR" "$JAR_URL"
  else
    echo "Error: curl or wget required to download jacococli.jar"
    exit 1
  fi
fi

if [ -n "$CLEAR_MODE" ]; then
  echo "Clearing JaCoCo execution data on agent (${HOST}:${PORT})..."
  TMP_OUT="target/jacoco-clear-tmp.exec"
  java -jar "$JACOCO_JAR" dump --address "$HOST" --port "$PORT" --destfile "$TMP_OUT" --reset --quiet 2>/dev/null || true
  rm -f "$TMP_OUT"
  echo "JaCoCo execution data cleared."
  echo "Next dump will contain only data from after this point (e.g. run E2E then ./dump-jacoco.sh)."
else
  echo "Dumping JaCoCo exec from ${HOST}:${PORT} to ${OUT}..."
  rm -f "$OUT"
  java -jar "$JACOCO_JAR" dump --address "$HOST" --port "$PORT" --destfile "$OUT"
  echo "Done. $(wc -c < "$OUT" 2>/dev/null || echo 0) bytes written."
fi
