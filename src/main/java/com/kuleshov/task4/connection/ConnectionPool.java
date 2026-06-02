package com.kuleshov.task4.connection;

import com.kuleshov.task4.exception.DaoException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public enum ConnectionPool {
    INSTANCE;

    private final Logger logger = LogManager.getLogger(ConnectionPool.class);
    private final BlockingQueue<Connection> freeConnections;
    private final BlockingQueue<Connection> givenAwayConnections;
    private final List<Connection> standardConnections;

    ConnectionPool() {
        Properties properties = new Properties();
        String fileName = "database.properties";

        try (InputStream input = ConnectionPool.class.getClassLoader().getResourceAsStream(fileName)) {
            if (input == null) {
                logger.fatal("Database configuration file missing");
                throw new RuntimeException("Database configuration file missing");
            }
            properties.load(input);

            Class.forName("com.mysql.cj.jdbc.Driver");

            String url = properties.getProperty("db.url");
            String user = properties.getProperty("db.user");
            String password = properties.getProperty("db.password");
            int poolSize = Integer.parseInt(properties.getProperty("db.poolSize", "10"));

            freeConnections = new LinkedBlockingQueue<>(poolSize);
            givenAwayConnections = new LinkedBlockingQueue<>(poolSize);
            standardConnections = new ArrayList<>(poolSize);

            for (int i = 0; i < poolSize; i++) {
                Connection rawConnection = DriverManager.getConnection(url, user, password);
                standardConnections.add(rawConnection);
                Connection proxyConnection = createProxyConnection(rawConnection);
                freeConnections.offer(proxyConnection);
            }
            logger.info("Connection pool initialized with size: " + poolSize);

        } catch (IOException | ClassNotFoundException | SQLException e) {
            logger.fatal("Pool initialization failed", e);
            throw new ExceptionInInitializerError("Pool initialization failed: " + e.getMessage());
        }
    }

    public static ConnectionPool getInstance() {
        return INSTANCE;
    }

    public Connection getConnection() throws DaoException {
        try {
            Connection connection = freeConnections.take();
            givenAwayConnections.put(connection);
            return connection;
        } catch (InterruptedException e) {
            logger.error("Acquiring connection interrupted", e);
            Thread.currentThread().interrupt();
            throw new DaoException("Acquiring connection interrupted", e);
        }
    }

    public void releaseConnection(Connection connection) {
        if (connection != null && givenAwayConnections.remove(connection)) {
            freeConnections.offer(connection);
        } else {
            logger.error("Invalid connection release attempt");
        }
    }

    public void destroyPool() {
        freeConnections.clear();
        givenAwayConnections.clear();
        for (Connection rawConnection : standardConnections) {
            try {
                if (rawConnection != null && !rawConnection.isClosed()) {
                    rawConnection.close();
                }
            } catch (SQLException e) {
                logger.error("Error closing physical database connection", e);
            }
        }
        standardConnections.clear();
        logger.info("Connection pool destroyed successfully");
    }

    private Connection createProxyConnection(Connection rawConnection) {
        return (Connection) Proxy.newProxyInstance(
                ConnectionPool.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    if ("close".equals(method.getName())) {
                        releaseConnection((Connection) proxy);
                        return null;
                    }
                    if ("isClosed".equals(method.getName())) {
                        return rawConnection.isClosed();
                    }
                    if ("equals".equals(method.getName())) {
                        if (args == null || args.length == 0 || args[0] == null) {
                            return false;
                        }
                        return proxy == args[0];
                    }
                    if ("hashCode".equals(method.getName())) {
                        return System.identityHashCode(proxy);
                    }
                    return method.invoke(rawConnection, args);
                }
        );
    }
}
