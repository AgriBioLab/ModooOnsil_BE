package kr.swdl.modooonsil.support;

import ch.vorburger.mariadb4j.DB;
import ch.vorburger.mariadb4j.DBConfigurationBuilder;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Map;

/**
 * 모든 테스트가 .env의 DB 대신 내장 MariaDB를 쓰게 한다.
 * 테스트 실행마다 schema.sql과 fixtures.sql로 새로 만들므로 공용 DB의 데이터에 영향을 주거나 받지 않는다.
 * META-INF/spring.factories에 등록되어 있다.
 */
public class EmbeddedMariaDbInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {
    private static final String DATABASE = "modooonsil_test";
    private static final String TEST_JWT_SECRET = "test-only-jwt-secret-".repeat(4);

    @Override
    public void initialize(ConfigurableApplicationContext context) {
        context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("embeddedMariaDb", Map.of(
                "spring.datasource.driver-class-name", "org.mariadb.jdbc.Driver",
                "spring.datasource.url", EmbeddedDatabase.URL,
                "spring.datasource.username", "root",
                "spring.datasource.password", "",
                "jwt.secret-key", TEST_JWT_SECRET)));
    }

    /** 컨텍스트가 여러 개여도 DB는 테스트 JVM당 한 번만 띄운다. 종료는 MariaDB4j의 shutdown hook이 처리한다. */
    private static final class EmbeddedDatabase {
        private static final String URL = start();

        private static String start() {
            try {
                DBConfigurationBuilder config = DBConfigurationBuilder.newBuilder()
                        .setPort(0)
                        .addArg("--bind-address=127.0.0.1")
                        .addArg("--character-set-server=utf8mb4");
                DB db = DB.newEmbeddedDB(config.build());
                db.start();
                db.createDB(DATABASE);

                String url = "jdbc:mariadb://127.0.0.1:%d/%s".formatted(db.getConfiguration().getPort(), DATABASE);
                try (Connection connection = DriverManager.getConnection(url, "root", "")) {
                    runScript(connection, ".github/sql/schema.sql");
                    runScript(connection, ".github/sql/fixtures.sql");
                }
                return url;
            } catch (Exception e) {
                throw new IllegalStateException("테스트용 내장 MariaDB를 준비하지 못했습니다.", e);
            }
        }

        private static void runScript(Connection connection, String path) {
            ScriptUtils.executeSqlScript(connection,
                    new EncodedResource(new FileSystemResource(path), StandardCharsets.UTF_8));
        }
    }
}
