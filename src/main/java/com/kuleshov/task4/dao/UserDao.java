package com.kuleshov.task4.dao;

import com.kuleshov.task4.entity.User;
import com.kuleshov.task4.exception.DaoException;
import java.util.Optional;

public interface UserDao {
    Optional<User> findByLogin(String login) throws DaoException;
    boolean save(User user) throws DaoException;
}
