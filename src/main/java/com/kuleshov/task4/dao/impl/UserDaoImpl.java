package com.kuleshov.task4.dao.impl;

import com.kuleshov.task4.connection.ConnectionPool;
import com.kuleshov.task4.dao.UserDao;
import com.kuleshov.task4.entity.User;
import com.kuleshov.task4.exception.DaoException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UserDaoImpl implements UserDao {
    private static final Logger logger = LogManager.getLogger(UserDaoImpl.class);
    private static final UserDaoImpl instance = new UserDaoImpl();

    private static final String SELECT_BY_LOGIN = "SELECT id, login, password_hash, role, email FROM users WHERE login = ?";
    private static final String INSERT_USER = "INSERT INTO users (login, password_hash, role, email) VALUES (?, ?, ?, ?)";

    private UserDaoImpl() {
    }

    public static UserDaoImpl getInstance() {
        return instance;
    }

    @Override
    public Optional<User> findByLogin(String login) throws DaoException {
        try (Connection connection = ConnectionPool.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_LOGIN)) {

            statement.setString(1, login);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    User user = new User(
                            resultSet.getLong("id"),
                            resultSet.getString("login"),
                            resultSet.getString("password_hash"),
                            resultSet.getString("role"),
                            resultSet.getString("email")
                    );
                    return Optional.of(user);
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to find user by login: " + login, e);
            throw new DaoException("Database error during findByLogin query", e);
        }
        return Optional.empty();
    }

    @Override
    public boolean save(User user) throws DaoException {
        try (Connection connection = ConnectionPool.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_USER)) {

            statement.setString(1, user.getLogin());
            statement.setString(2, user.getPasswordHash());
            statement.setString(3, user.getRole());
            statement.setString(4, user.getEmail());

            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Failed to save user: " + user.getLogin(), e);
            throw new DaoException("Database error during user insertion", e);
        }
    }
}
