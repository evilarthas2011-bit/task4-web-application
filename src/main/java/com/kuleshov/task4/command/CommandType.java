package com.kuleshov.task4.command;

import com.kuleshov.task4.command.impl.AddUserCommand;
import com.kuleshov.task4.command.impl.DefaultCommand;
import com.kuleshov.task4.command.impl.LoginCommand;
import com.kuleshov.task4.command.impl.LogoutCommand;

public enum CommandType {
    ADD_USER(new AddUserCommand()),
    LOGIN(new LoginCommand()),
    LOGOUT(new LogoutCommand()),
    DEFAULT(new DefaultCommand()),


    GO_TO_REGISTRATION(request -> "register");

    private final Command command;

    CommandType(Command command) {
        this.command = command;
    }

    public Command getCommand() {
        return command;
    }

    public static Command define(String commandStr) {
        if (commandStr == null || commandStr.isBlank()) {
            return DEFAULT.command;
        }
        try {
            return CommandType.valueOf(commandStr.trim().toUpperCase()).command;
        } catch (IllegalArgumentException e) {
            return DEFAULT.command;
        }
    }
}
