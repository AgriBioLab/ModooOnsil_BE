# syntax=docker/dockerfile:1

# 1단계: 빌드 (JDK가 있는 이미지에서 jar를 만든다)
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
# 의존성 정의 파일만 먼저 복사해 소스가 바뀌어도 의존성 레이어는 캐시를 재사용한다.
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
RUN chmod +x gradlew && ./gradlew dependencies --no-daemon > /dev/null
COPY src src
# 테스트는 Windows 전용 내장 MariaDB(winx64)를 쓰므로 이미지 빌드에서는 제외한다.
# bootJar 외에 -plain.jar가 함께 생겨도 실행 가능한 jar 하나만 app.jar로 남긴다.
RUN ./gradlew bootJar -x test --no-daemon \
    && find build/libs -name '*.jar' ! -name '*-plain.jar' -exec cp {} app.jar \;

# 2단계: 실행 (JRE만 있는 가벼운 이미지에 jar만 복사)
FROM eclipse-temurin:21-jre
# curl은 docker-compose 헬스체크에서 쓴다.
RUN apt-get update && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*
# root가 아닌 전용 사용자로 실행하고, 업로드 폴더는 미리 만들어 권한을 준다.
RUN groupadd --system app && useradd --system --gid app --home-dir /app app \
    && mkdir -p /app/uploads && chown -R app:app /app
WORKDIR /app
COPY --from=build --chown=app:app /app/app.jar app.jar
USER app
ENV TZ=Asia/Seoul \
    JAVA_OPTS="-XX:MaxRAMPercentage=75.0"
EXPOSE 8881
# exec로 java를 PID 1로 띄워 docker stop 신호를 바로 받게 한다.
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
