package com.hdfclife.secureauthservice.exception;

import java.util.List;

public class UserIdAlreadyExistsException extends RuntimeException{

    private final String userId;
    private final List<String> suggestions;
    private final String value;

    public UserIdAlreadyExistsException(String userId,String value, List<String> suggestions) {
        super(userId + " '" + value + "' already exists.");
        this.userId = userId;
        this.value = value;
        this.suggestions = suggestions;
    }

    public String getUserId() {
        return userId;
    }

    public List<String> getSuggestions() {
        return suggestions;
    }

    public String getValue() {
        return value;
    }
}
