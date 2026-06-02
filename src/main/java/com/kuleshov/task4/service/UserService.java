package com.kuleshov.task4.service;

import com.kuleshov.task4.exception.ServiceException;

public interface UserService {
    boolean login(String login, String password) throws ServiceException;
    boolean register(String login, String email, String password) throws ServiceException;
}
