package com.courseorchard.common.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.courseorchard.common.TransactionRunner;
import com.courseorchard.user.model.Email;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.model.User;
import com.courseorchard.user.persistence.JdbcUserRepository;
import org.junit.jupiter.api.Test;

class TransactionTest {

    private final Database database = TestDatabase.create();
    private final JdbcUserRepository users = new JdbcUserRepository(new Jdbc(database));
    private final TransactionRunner transactions = new JdbcTransactionRunner(database);

    @Test
    void everythingIsSavedWhenTheWorkSucceeds() {
        transactions.inTransaction(() -> {
            users.save(new User("Sara Fox", new Email("sara@example.com"), Role.STUDENT));
            users.save(new User("Oliver Scott", new Email("oliver@example.com"), Role.STUDENT));
        });
        assertEquals(2, users.findAll().size());
    }

    @Test
    void nothingIsSavedWhenTheWorkFailsHalfway() {
        assertThrows(IllegalStateException.class, () -> transactions.inTransaction(() -> {
            users.save(new User("Sara Fox", new Email("sara@example.com"), Role.STUDENT));
            throw new IllegalStateException("crash after the first insert");
        }));
        assertTrue(users.findAll().isEmpty());              // the first insert was rolled back
    }
}
