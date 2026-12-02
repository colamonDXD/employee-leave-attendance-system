package com.leaveattendance.exception;

/** Thrown when a request violates a business rule (e.g. overlapping leave, duplicate attendance). Mapped to HTTP 400. */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
