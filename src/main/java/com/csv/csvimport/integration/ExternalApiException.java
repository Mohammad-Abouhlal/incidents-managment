package com.csv.csvimport.integration;

public class ExternalApiException extends RuntimeException {
    private final String messageCode;
    private final Object[] messageArguments;

    public ExternalApiException(String message, Throwable cause) {
        super(message, cause);
        this.messageCode = null;
        this.messageArguments = new Object[0];
    }

    public ExternalApiException(String messageCode, Object[] messageArguments, Throwable cause) {
        super(messageCode, cause);
        this.messageCode = messageCode;
        this.messageArguments = messageArguments;
    }

    public String getMessageCode() { return messageCode == null ? getMessage() : messageCode; }
    public Object[] getMessageArguments() { return messageArguments; }
}
