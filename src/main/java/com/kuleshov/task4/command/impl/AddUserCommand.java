package com.kuleshov.task4.command.impl;

import com.kuleshov.task4.command.Command;
import com.kuleshov.task4.service.UserService;
import com.kuleshov.task4.service.impl.UserServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

public class AddUserCommand implements Command {
    private static final Logger logger = LogManager.getLogger(AddUserCommand.class);

    @Override
    public String execute(HttpServletRequest request) throws Exception {
        String login = request.getParameter("login");
        String email = request.getParameter("email");
        String password = request.getParameter("pass");
        String repeatPassword = request.getParameter("pass_repeat");

        Map<String, String> errors = new HashMap<>();

        if (login == null || login.isBlank()) {
            errors.put("login_err", "Login cannot be empty");
        }
        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            errors.put("email_err", "Invalid email format");
        }
        if (password == null || password.length() < 6) {
            errors.put("pass_err", "Password must be at least 6 characters");
        } else if (!password.equals(repeatPassword)) {
            errors.put("pass_repeat_err", "Passwords do not match");
        }

        if (!errors.isEmpty()) {
            for (Map.Entry<String, String> entry : errors.entrySet()) {
                request.setAttribute(entry.getKey(), entry.getValue());
            }
            request.setAttribute("typed_login", login != null ? login : "");
            request.setAttribute("typed_email", email != null ? email : "");
            return "register";
        }

        UserService userService = UserServiceImpl.getInstance();
        boolean isRegistered = userService.register(login, email, password);

        if (isRegistered) {
            logger.info("User successfully registered: " + login);
            return "redirect:controller?command=default";
        } else {
            request.setAttribute("register_msg", "Username or email already exists");
            return "register";
        }
    }
}
