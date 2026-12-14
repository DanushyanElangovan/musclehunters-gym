package com.musclehunters.gym.dao;

/** Wraps SQL failures in a message the UI can show to the user. */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }

    public DataAccessException(String message) {
        super(message);
    }
}
