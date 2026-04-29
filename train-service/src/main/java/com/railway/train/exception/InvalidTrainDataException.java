package com.railway.train.exception;

/**
 * InvalidTrainDataException - Custom exception thrown when train data is invalid.
 * Part of clean error handling strategy.
 */
public class InvalidTrainDataException extends RuntimeException {
    public InvalidTrainDataException(String message) {
        super(message);
    }

    public InvalidTrainDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
