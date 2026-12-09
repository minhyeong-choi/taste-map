# ===== 1단계: 빌드 =====
FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace

# (1) 의존성 관련 파일만 먼저 복사 → 의존성 다운로드
#     소스만 바뀌었을 때는 이 레이어가 캐시돼서 다운로드를 다시 안 해요.
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
RUN chmod +x gradlew && ./gradlew dependencies --no-daemon > /dev/null

# (2) 소스 복사 → 실행 가능한 jar 만들기
#     테스트는 GitHub Actions 에서 따로 돌리니까 여기선 건너뛰어요(-x test).
COPY src src
RUN ./gradlew bootJar -x test --no-daemon

# ===== 2단계: 실행 =====
FROM eclipse-temurin:25-jre
WORKDIR /app

# root 가 아닌 전용 사용자로 실행 (보안 기본기)
RUN groupadd --system app && useradd --system --gid app app \
    && mkdir -p /app/uploads && chown app:app /app/uploads

COPY --from=build /workspace/build/libs/*.jar app.jar

USER app

# 사진 저장 폴더 (application.yml 의 file.upload-dir 이 이 값을 읽어요)
ENV FILE_UPLOAD_DIR=/app/uploads
# 컨테이너 메모리 한도의 75% 까지 힙으로 사용
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]