package com.kuleshov.task4.service.impl;

import com.kuleshov.task4.dao.UserDao;
import com.kuleshov.task4.dao.impl.UserDaoImpl;
import com.kuleshov.task4.entity.User;
import com.kuleshov.task4.exception.DaoException;
import com.kuleshov.task4.exception.ServiceException;
import com.kuleshov.task4.service.UserService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;

public class UserServiceImpl implements UserService {
    private static final Logger logger = LogManager.getLogger(UserServiceImpl.class);
    private static final UserServiceImpl instance = new UserServiceImpl();
    private static final String HASH_ALGORITHM = "SHA-256";

    private final UserDao userDao = UserDaoImpl.getInstance();

    private UserServiceImpl() {
    }

    public static UserServiceImpl getInstance() {
        return instance;
    }

    @Override
    public boolean login(String login, String password) throws ServiceException {
        try {
            Optional<User> userOpt = userDao.findByLogin(login);
            if (userOpt.isEmpty()) {
                return false;
            }

            User user = userOpt.get();
            String inputHash = hashPassword(password);
            return user.getPasswordHash().equals(inputHash);

        } catch (DaoException e) {
            logger.error("Authentication service error for user: " + login, e);
            throw new ServiceException("Authentication process failed", e);
        }
    }

    @Override
    public boolean register(String login, String email, String password) throws ServiceException {
        try {
            Optional<User> userOpt = userDao.findByLogin(login);
            if (userOpt.isPresent()) {
                return false;
            }

            String passwordHash = hashPassword(password);
            User newUser = new User(0L, login, passwordHash, "CLIENT", email);
            return userDao.save(newUser);

        } catch (DaoException e) {
            logger.error("Registration service error for user: " + login, e);
            throw new ServiceException("Registration process failed", e);
        }
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            logger.fatal("Hashing algorithm SHA-256 is not available", e);
            throw new RuntimeException("Critical security initialization failure", e);
        }
    }
}
