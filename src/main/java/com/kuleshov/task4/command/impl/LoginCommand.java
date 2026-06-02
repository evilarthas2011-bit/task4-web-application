package com.kuleshov.task4.command.impl;

import com.kuleshov.task4.command.Command;
import com.kuleshov.task4.service.UserService;
import com.kuleshov.task4.service.impl.UserServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public class LoginCommand implements Command {
    @Override
    public String execute(HttpServletRequest request) throws Exception {
        String login = request.getParameter("login");
        String password = request.getParameter("pass");

        UserService userService = UserServiceImpl.getInstance();

        if (userService.login(login, password)) {
            HttpSession session = request.getSession();
            session.setAttribute("currentUser", login);
            return "redirect:controller?command=default";
        } else {
            request.setAttribute("login_msg", "Incorrect login name or password");
            return "redirect:controller?command=go_to_main";
        }
    }
}
