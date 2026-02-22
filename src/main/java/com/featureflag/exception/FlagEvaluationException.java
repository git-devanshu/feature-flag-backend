package com.featureflag.exception;

public class FlagEvaluationException extends RuntimeException {
    public FlagEvaluationException(String message) {
        super(message);
    }
}
