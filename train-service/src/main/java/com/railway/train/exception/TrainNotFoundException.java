package com.railway.train.exception;

/**
 * TrainNotFoundException - Custom exception thrown when a train is not found.
 * Part of clean error handling strategy.
 */
public class TrainNotFoundException extends RuntimeException {
    public TrainNotFoundException(String message) {
        super(message);
    }

    public TrainNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
