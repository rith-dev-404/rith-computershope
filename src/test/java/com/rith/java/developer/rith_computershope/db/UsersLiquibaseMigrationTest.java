package com.rith.java.developer.rith_computershope.db;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import liquibase.Liquibase;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.ClassLoaderResourceAccessor;

public class UsersLiquibaseMigrationTest {

	@Test
	public void usersChangelogsCreateTableAndSeedUsersOnH2Test() throws Exception {
		//Given
		String url = "jdbc:h2:mem:users_liquibase_test;DB_CLOSE_DELAY=-1";
		BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

		try (Connection conn = DriverManager.getConnection(url, "sa", "")) {
			Database database = DatabaseFactory.getInstance()
					.findCorrectDatabaseImplementation(new JdbcConnection(conn));
			Liquibase liquibase = new Liquibase("db/changelog/test-users-master.yaml",
					new ClassLoaderResourceAccessor(), database);

			//When: run migration twice to verify checksums and preConditions are stable
			liquibase.update();
			liquibase.update();

			//Then
			Map<String, String[]> users = new HashMap<>();
			try (Statement stmt = conn.createStatement();
					ResultSet rs = stmt.executeQuery("SELECT username, role, password, enabled FROM users")) {
				while (rs.next()) {
					users.put(rs.getString("username"),
							new String[] { rs.getString("role"), rs.getString("password"), rs.getString("enabled") });
				}
			}

			assertEquals(3, users.size());
			assertEquals("ADMIN", users.get("admin")[0]);
			assertEquals("STAFF", users.get("staff")[0]);
			assertEquals("SALER", users.get("saler")[0]);

			assertTrue(encoder.matches("admin123", users.get("admin")[1]));
			assertTrue(encoder.matches("staff123", users.get("staff")[1]));
			assertTrue(encoder.matches("saler123", users.get("saler")[1]));
		}
	}

	@Test
	public void masterChangelogParsesAndValidatesTest() throws Exception {
		//Given
		String url = "jdbc:h2:mem:users_master_validate;DB_CLOSE_DELAY=-1";
		try (Connection conn = DriverManager.getConnection(url, "sa", "")) {
			Database database = DatabaseFactory.getInstance()
					.findCorrectDatabaseImplementation(new JdbcConnection(conn));
			Liquibase liquibase = new Liquibase("db/changelog/db.changelog-master.yaml",
					new ClassLoaderResourceAccessor(), database);
			//When + Then: parses all included YAML files (including 018 and 019) and validates structure
			liquibase.validate();
		}
	}
}
