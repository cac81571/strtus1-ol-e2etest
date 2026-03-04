# Stage 1: Build WAR with Maven (JDK 8 can compile to Java 6 bytecode)
FROM maven:3.8-eclipse-temurin-8 AS builder
WORKDIR /build

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn package -DskipTests -B
# JaCoCo エージェント（E2E カバレッジ用）
RUN mvn dependency:get -Dartifact=org.jacoco:org.jacoco.agent:0.8.11:jar:runtime -Dtransitive=false -B -q

# Stage 2: Open Liberty runtime
FROM icr.io/appcafe/open-liberty:full-java11-openj9-ubi

# Copy server configuration (from build context)
COPY --chown=1001:0 src/main/liberty/config/server.xml /config/server.xml

# H2 ドライバをサーバー lib に配置（JNDI データソース用）
COPY --from=builder --chown=1001:0 /root/.m2/repository/com/h2database/h2/1.4.200/h2-1.4.200.jar /config/lib/
# JaCoCo エージェント（E2E カバレッジ取得時のみ JAVA_TOOL_OPTIONS で有効化）
COPY --from=builder --chown=1001:0 /root/.m2/repository/org/jacoco/org.jacoco.agent/0.8.11/org.jacoco.agent-0.8.11-runtime.jar /opt/jacoco/jacocoagent.jar

# Copy built WAR
COPY --from=builder --chown=1001:0 /build/target/struts1-sample.war /config/apps/

USER 1001
EXPOSE 9080 9443

RUN configure.sh
