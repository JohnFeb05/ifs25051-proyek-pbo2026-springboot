package org.delcom.ifs25051springbootscicard.adapter.repository.jdbc;

import org.h2.jdbcx.JdbcDataSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import javax.sql.DataSource;
import java.util.UUID;

abstract class JdbcRepositoryTestSupport {
    protected final JdbcTemplate jdbc;

    protected JdbcRepositoryTestSupport() {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE");
        dataSource.setUser("sa");
        dataSource.setPassword("");
        new ResourceDatabasePopulator(new ClassPathResource("schema.sql")).execute(dataSource);
        jdbc = new JdbcTemplate(dataSource);
    }

    protected void insertUser(String id) {
        jdbc.update("INSERT INTO users (id,name,email,password,role,created_at) VALUES (?,?,?,?,?,CURRENT_TIMESTAMP)",
                id, "Test User", id + "@example.test", "hash", "USER");
    }
}
