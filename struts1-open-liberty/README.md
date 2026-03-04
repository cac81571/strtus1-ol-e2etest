# Struts 1 TODO アプリ (Open Liberty + Docker)

Struts 1 + **H2 Database (Oracle モード)** の TODO アプリを Maven でビルドし、Docker 上の Open Liberty で動作させる構成です。

## 必要な環境

- Docker および Docker Compose
- （ローカルでビルドする場合）**Java 6 バイトコードでビルドするには JDK 8 が必要**（JDK 9 以降は 1.6 非対応）。Maven 3.6+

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
