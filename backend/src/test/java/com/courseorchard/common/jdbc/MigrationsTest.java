package com.courseorchard.common.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class MigrationsTest {

    @Test
    void runsEveryScriptOnceAndRemembersIt() {
        Database database = TestDatabase.create();          // runs V1..V5

        List<String> second = Migrations.migrate(database);  // nothing left to do

        assertEquals(List.of(), second);
        assertEquals(Migrations.SCRIPTS.size(), new Jdbc(database).queryOne("SELECT COUNT(*) FROM schema_history",
                rs -> rs.getInt(1)).orElseThrow());
    }
}
