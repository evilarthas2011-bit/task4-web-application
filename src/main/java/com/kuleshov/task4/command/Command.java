package com.kuleshov.task4.command;

import jakarta.servlet.http.HttpServletRequest;

@FunctionalInterface
public interface Command {
    String execute(HttpServletRequest request) throws Exception;

    default void refresh() {
    }
}
