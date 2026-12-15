package com.shubham.creditwise.exception;

public class EmailAlreadyUsedException extends RuntimeException {

    public EmailAlreadyUsedException(String email) {
        super("An account with e-mail " + email + " already exists");
    }
}
