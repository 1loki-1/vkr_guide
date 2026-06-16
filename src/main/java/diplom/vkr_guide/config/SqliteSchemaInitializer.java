package diplom.vkr_guide.config;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;

/**
 * Если файл SQLite новый и таблицы отсутствуют — создаёт схему из schema-reference.sql.
 * Существующая БД не затрагивается.
 */
// @Component отключён: проект подключается к PostgreSQL, а не SQLite.
public class SqliteSchemaInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SqliteSchemaInitializer.class);

    private final DataSource dataSource;

    public SqliteSchemaInitializer(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void run(String... args) throws Exception {
        try (Connection conn = dataSource.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT name FROM sqlite_master WHERE type='table' AND name='Students'")) {
            if (!rs.next()) {
                log.info("Таблицы не найдены — создание схемы из schema-reference.sql");
                ScriptUtils.executeSqlScript(conn, new ClassPathResource("schema-reference.sql"));
            }
        }
    }
}
