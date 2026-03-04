#!/usr/bin/env bash
# E2E カバレッジの JaCoCo レポートを Docker 内で生成する（WSL の /mnt/c 上で EOFException が出る場合に使用）
# カバレッジを正確にするため、可能なら「実行中コンテナからコピーした WAR」のクラスを使う（事前に copy-war-from-container.sh を実行すること）
#
# 「Classes do not match」の WARNING について:
# jacoco.exec と WAR/クラスは「同じ起動中のコンテナ」で取得した組み合わせでないと一致しません。
# テスト実行せずにこのスクリプトだけ実行すると、古い exec と別タイミングの WAR が混ざり WARNING が出ます。
# 正しい手順: コンテナ up → E2E 実行 → ./copy-war-from-container.sh → ./dump-jacoco.sh → このスクリプト（順番を守る）
set -e
cd "$(dirname "$0")"

echo "[1/4] Checking coverage/jacoco.exec..."
if [ ! -f coverage/jacoco.exec ]; then
  echo "Error: coverage/jacoco.exec not found. Run E2E with coverage, then ./dump-jacoco.sh (tcpserver mode)."
  exit 1
fi
echo "  OK ($(wc -c < coverage/jacoco.exec) bytes)"

# 実行中アプリと同一クラスでレポートする: コンテナからコピーした WAR または app-classes があればそれを使う
USE_WAR_CLASSES=''
MVN_GOALS='compile jacoco:report'
if [ -f target/struts1-sample-from-app.war ]; then
  echo "[2/4] Using classes from target/struts1-sample-from-app.war (must be from same container run as jacoco.exec)"
  # ホスト側の target/classes を先に削除（マウント経由で古いクラスが残ると match しない）
  rm -rf target/classes target/war-extract
  # jar は JDK 同梱のため unzip 不要
  USE_WAR_CLASSES='rm -rf /workspace/target/classes /workspace/target/war-extract && mkdir -p /workspace/target/classes /workspace/target/war-extract && ( cd /workspace/target/war-extract && jar xf /workspace/target/struts1-sample-from-app.war WEB-INF/classes && cp -r WEB-INF/classes/. /workspace/target/classes/ ) && rm -rf /workspace/target/war-extract && '
  MVN_GOALS='jacoco:report'
elif [ -d target/app-classes ]; then
  echo "[2/4] Using classes from target/app-classes (copied from container)"
  rm -rf target/classes
  USE_WAR_CLASSES='rm -rf /workspace/target/classes && cp -r /workspace/target/app-classes /workspace/target/classes && '
  MVN_GOALS='jacoco:report'
else
  echo "[2/4] No WAR/app-classes found. Will compile in container (coverage may be inaccurate for TodoDAO etc.)"
fi

echo "[3/4] Running Maven in Docker (maven:3.8-eclipse-temurin-8)..."
# WAR あり: 展開したクラスのみ使って jacoco:report のみ実行（コンパイルしない）。WAR 無し: Java 8 で compile してから report。
docker run --rm \
  -v "$(pwd)":/workspace \
  -w /workspace \
  maven:3.8-eclipse-temurin-8 \
  sh -c "cp /workspace/coverage/jacoco.exec /tmp/jacoco.exec && ${USE_WAR_CLASSES}mvn ${MVN_GOALS} -Djacoco.dataFile=/tmp/jacoco.exec"

echo "[4/4] Done."
if [ -z "$USE_WAR_CLASSES" ]; then
  echo "Tip: For accurate coverage (e.g. TodoDAO 0% -> correct %), run ./copy-war-from-container.sh before 'docker compose down', then run this script again. See README."
else
  echo "Tip: 'Classes do not match' は、jacoco.exec と WAR が別の実行で取れたときに出ます。テスト実行後に、同じコンテナで copy-war → dump してからこのスクリプトを実行してください。"
fi
echo "Report: target/site/jacoco/index.html"
