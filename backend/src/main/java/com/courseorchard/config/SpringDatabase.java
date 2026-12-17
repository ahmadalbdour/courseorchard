package com.courseorchard.config;

import com.courseorchard.common.jdbc.Database;
import java.sql.Connection;
import java.util.function.Supplier;
import javax.sql.DataSource;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * The Chapter 6 Database, taking its connections and transactions from Spring: connections from the pool,
 * and the current Spring transaction when there is one. Every Jdbc...Repository keeps working unchanged.
 */
public class SpringDatabase extends Database {

    private final DataSource dataSource;
    private final TransactionTemplate transactions;

    public SpringDatabase(DataSource dataSource, PlatformTransactionManager transactionManager) {
        super("spring:datasource", null, null);
        this.dataSource = dataSource;
        this.transactions = new TransactionTemplate(transactionManager);
    }

    @Override
    protected Connection open() {
        return DataSourceUtils.getConnection(dataSource);       // the transaction's connection, if any
    }

    @Override
    protected void release(Connection connection) {
        DataSourceUtils.releaseConnection(connection, dataSource);
    }

    /** Joins the running Spring transaction, or starts one: the JPA and JDBC repositories share it. */
    @Override
    public <T> T inTransaction(Supplier<T> work) {
        return transactions.execute(status -> work.get());
    }
}
