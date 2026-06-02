package com.kuleshov.task4.command.impl;

import com.kuleshov.task4.command.Command;
import jakarta.servlet.http.HttpServletRequest;

public class DefaultCommand implements Command {
    @Override
    public String execute(HttpServletRequest request) throws Exception {
        return "index";
    }
}
