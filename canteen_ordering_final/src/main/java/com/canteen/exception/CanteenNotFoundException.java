package com.canteen.exception;

public class CanteenNotFoundException extends RuntimeException {
    public CanteenNotFoundException(String message) {
        super(message);
    }
}
