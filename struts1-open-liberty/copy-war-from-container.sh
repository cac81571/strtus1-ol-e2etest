#!/usr/bin/env bash
# カバレッジ用 Compose で動いているコンテナから、実際に動いている WAR/クラスをコピーする。
# 「3. コンテナを停止」の前に実行すること。copy → dump の順で取得すると「Classes do not match」を防げる。
set -e
cd "$(dirname "$0")"
CONTAINER=$(docker compose -f docker-compose.yml -f docker-compose.coverage.yml ps -q struts1-app 2>/dev/null || true)
if [ -z "$CONTAINER" ]; then
  echo "Error: struts1-app container is not running. Start with docker compose -f docker-compose.yml -f docker-compose.coverage.yml up -d"
  exit 1
fi
mkdir -p target

# Open Liberty の配置: WAR ファイル or 展開先（apps/ 直下 or apps/expanded/）を順に試す
if docker cp "$CONTAINER:/config/apps/struts1-sample.war" target/struts1-sample-from-app.war 2>/dev/null; then
  echo "Copied WAR (file) to target/struts1-sample-from-app.war"
elif docker cp "$CONTAINER:/config/apps/struts1-sample.war/WEB-INF/classes" target/app-classes 2>/dev/null; then
  echo "Copied WEB-INF/classes (expanded in-place) to target/app-classes"
elif docker cp "$CONTAINER:/config/apps/expanded/struts1-sample.war/WEB-INF/classes" target/app-classes 2>/dev/null; then
  echo "Copied WEB-INF/classes (expanded dir) to target/app-classes"
else
  echo "Error: Could not find WAR or classes. Tried:"
  echo "  - /config/apps/struts1-sample.war (file)"
  echo "  - /config/apps/struts1-sample.war/WEB-INF/classes"
  echo "  - /config/apps/expanded/struts1-sample.war/WEB-INF/classes"
  echo "To see actual paths in container: docker exec $CONTAINER find /config -name 'TodoDAO.class' 2>/dev/null"
  exit 1
fi
