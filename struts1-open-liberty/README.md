# Struts 1 TODO アプリ (Open Liberty + Docker)

Struts 1 + **H2 Database (Oracle モード)** の TODO アプリを Maven でビルドし、Docker 上の Open Liberty で動作させる構成です。

## 必要な環境

- Docker および Docker Compose
- （ローカルでビルドする場合）**Java 6 バイトコードでビルドするには JDK 8 が必要**（JDK 9 以降は 1.6 非対応）。Maven 3.6+
- **JaCoCo レポート生成**（`mvn jacoco:report`）は **JDK 8 以上**で実行すればよい（Java 6 は不要。プラグインと Maven が動く環境であれば、Java 8/11/17 などで可）。

## 使い方

### Docker Compose で起動（推奨）

```bash
docker compose up --build
```

起動後、ブラウザで以下にアクセスします。

- **アプリ**: http://localhost:9080/
- TODO 一覧が表示されます。フォームから追加・削除ができます。

### Docker のみで起動

```bash
# イメージビルド
docker build -t struts1-openliberty .

# コンテナ実行
docker run -p 9080:9080 -p 9443:9443 struts1-openliberty
```

### ローカルで Maven ビルドのみ

```bash
mvn clean package
# target/struts1-sample.war が生成されます
```

## 構成

| パス | 説明 |
|------|------|
| `src/main/java/com/example/todo/` | Todo エンティティ、TodoDAO（H2 Oracle モード） |
| `src/main/java/com/example/struts/` | ActionForm（TodoForm）、Action（List/Add/Delete） |
| `src/main/java/com/example/listener/` | DB 初期化リスナー（テーブル作成） |
| `src/main/webapp/` | JSP、WEB-INF（web.xml, struts-config.xml） |
| `src/main/liberty/config/server.xml` | Open Liberty のサーバー設定 |
| `Dockerfile` | マルチステージビルド（Maven → Open Liberty） |

## 技術スタック

- **Framework**: Apache Struts 1.3.10
- **DB**: H2 Database 1.4.200（**Oracle 互換モード**、メモリ DB）
- **Runtime**: Open Liberty (full-java11-openj9-ubi)
- **Build**: Maven 3.8, Java 6 互換（source/target 1.6）

## DB について（JNDI データソース）

- **Open Liberty** の `server.xml` で H2 (Oracle モード) のデータソースを定義しています。
- **JNDI 名**: `jdbc/TodoDS`（アプリからは `java:comp/env/jdbc/TodoDS` で参照）
- H2 ドライバ JAR はサーバーの `/config/lib/` に配置し、WAR には含めません。
- テーブルはアプリ起動時に自動作成されます（`DbInitListener`）。
- メモリ DBのため、サーバー再起動でデータは消えます。

## SQL ログ（datasource-proxy）

- **datasource-proxy**（JDBCProxy）で JNDI データソースをラップし、実行 SQL を標準出力に出力しています。
- **フォーマット**: カスタム `InlinedSqlLogEntryCreator` で「パラメータ埋め込み」の 1 行 SQL にしています（マイグレーション比較向け）。例: `insert into todo (title, done) values ('買い物', 0)`
- 設定: `TodoDAO` で `SystemOutQueryLoggingListener` に `InlinedSqlLogEntryCreator` をセットし、`ProxyDataSourceBuilder.create(real).listener(listener).build()` で有効化。

## E2E テスト時のアプリカバレッジ取得

Playwright などで E2E テストを実行しつつ、**Struts1 アプリ側のコードカバレッジ**を JaCoCo で取得する手順です。JaCoCo は **tcpserver モード**（ポート 6300）で動作し、**コンテナ起動中のまま**実行データを取得します。

### 1. カバレッジ用にコンテナを起動

```bash
docker compose -f docker-compose.yml -f docker-compose.coverage.yml up --build -d
```

起動オプション: `JAVA_TOOL_OPTIONS=-javaagent:/opt/jacoco/jacocoagent.jar=output=tcpserver,address=*,port=6300,includes=*`、ポート 6300 を公開。

**（任意）E2E だけのカバレッジにしたい場合**: サーバー起動〜デプロイ分を除外するには、テスト実行の直前にエージェント側の実行データをクリアします。

```bash
./dump-jacoco.sh clear
```

このあと E2E を実行し、続けて `./dump-jacoco.sh` すると、クリア後〜ダンプ前の実行分だけが `coverage/jacoco.exec` に入ります。

### 2. E2E テストを実行

別プロジェクト（例: struts1-playwright-java）で、`http://localhost:9080` に対してテストを実行します。

```bash
cd ../struts1-playwright-java/struts1-playwright-java
mvn test
```

### 3. 同一のコンテナから「WAR」と「実行データ」を取得（順序を守ること）

レポートで「Classes do not match」を防ぐため、**同じ起動中のコンテナ**から **WAR と jacoco.exec の両方**を取得してください。イメージを再ビルドしたりコンテナを差し替えたあとで、古い WAR のままレポートすると不一致になります。

```bash
cd ../struts1_open_liberty
# 3a. 先に WAR（またはクラス）をコピー
./copy-war-from-container.sh
# 3b. 続けて実行データをダンプ（同じコンテナのまま）
./dump-jacoco.sh
```

- `target/struts1-sample-from-app.war` または `target/app-classes` にクラスが入る。
- `coverage/jacoco.exec` に実行データが入る。スクリプトは**公式 JaCoCo CLI**（jacococli.jar の `dump`）を使用。**JDK 7 以上**が必要。

### 4. コンテナを停止（任意）

```bash
docker compose -f docker-compose.yml -f docker-compose.coverage.yml down
```

### 5. レポート生成

#### 推奨: Docker 内でレポート生成（WSL で EOFException が出る場合）

Windows マウント（`/mnt/c/...`）上で Maven が exec を読むと EOFException になることがあるため、**レポート生成だけ Docker 内で実行**する方法を使います。

```bash
# スクリプト実行（coverage/jacoco.exec が存在すること）
chmod +x report-coverage.sh
./report-coverage.sh
```

または手動で（WAR と同じ Java 8 イメージでコンパイルすること）:

```bash
docker run --rm -v "$(pwd)":/workspace -w /workspace maven:3.8-eclipse-temurin-8 \
  sh -c 'cp /workspace/coverage/jacoco.exec /tmp/jacoco.exec && mvn -q compile jacoco:report -Djacoco.dataFile=/tmp/jacoco.exec'
```

レポート: `target/site/jacoco/index.html` をブラウザで開きます。

#### ローカルでレポート生成（プロジェクトが Linux ネイティブのとき）

プロジェクトが `~/` や `/home/` 配下など Linux ネイティブなパスにある場合は、そのまま Maven で問題ないことが多いです。

```bash
mvn compile
mvn jacoco:report -Djacoco.dataFile=./coverage/jacoco.exec
```

#### トラブルシューティング

- **jacoco.exec が空（0 バイト）**: コンテナが tcpserver で起動しているか確認（ポート 6300 が公開されているか）。E2E 実行後に `./dump-jacoco.sh` を実行しているか。コンテナは起動したままダンプすること。
- **jacoco.exec が途中で壊れている（EOFException など）**: WSL などでファイル I/O の問題がある場合は、**Docker 内でレポート生成**（`./report-coverage.sh`）を使う。また `dump-jacoco.sh` で nc が失敗している場合は 取得データが不正な場合（5 bytes など）: tcpserver は専用プロトコルが必要。`./dump-jacoco.sh` が公式 jacococli.jar を使うようになっているか確認する。手動なら `java -jar target/jacococli-0.8.11-nodeps.jar dump --address 127.0.0.1 --port 6300 --destfile coverage/jacoco.exec`（初回はスクリプトで jar を取得しておく）を試す。
- **「Classes do not match with execution data」の WARNING**: (1) **同じ起動中のコンテナ**で `./copy-war-from-container.sh` → `./dump-jacoco.sh` の順で取得し、`./report-coverage.sh` を実行する。report-coverage.sh は実行前に `target/classes` を削除してから WAR を展開する。(2) それでも出る場合、**イメージをやり直す**: `docker compose -f docker-compose.yml -f docker-compose.coverage.yml down` → `docker compose -f docker-compose.yml -f docker-compose.coverage.yml build --no-cache` → `up -d` → E2E → copy-war → dump → report。コンテナ内のクラス配置確認: `docker exec $(docker compose -f docker-compose.yml -f docker-compose.coverage.yml ps -q struts1-app) find /config -name "TodoDAO.class" 2>/dev/null`。(3) **クラス ID の一致確認**: exec に記録されているクラス ID と、レポートに使うクラスファイルの ID が一致している必要がある。`java -jar target/jacococli-0.8.11-nodeps.jar execinfo coverage/jacoco.exec` で exec 側の ID（例: `2e982a848df11a51`）、`java -jar target/jacococli-0.8.11-nodeps.jar classinfo target/classes/com/example/todo/TodoDAO.class` でクラス側の ID（例: `0x3ed20fcbb76bcd78`）を確認できる。**ID が違う** = 別ビルドのクラスを使っているので、コンテナからコピーした WAR/classes でレポートすること。
- **TodoDAO などが 0% のまま**: レポートで使うクラスと、コンテナで実行したクラスが一致していない。**`./copy-war-from-container.sh` を実行**し、`target/struts1-sample-from-app.war` または `target/app-classes` を用意してから `./report-coverage.sh` でレポート生成すること。
- **WSL で `/mnt/c` 配下のプロジェクト**: ホストの Maven では解消しない場合があるため、上記の **Docker 内でレポート生成**（`report-coverage.sh` または `docker run ...`）を使ってください。
