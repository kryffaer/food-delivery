package com.fooddelivery.orderservice.application.port;

public class CatalogUnavailableException extends RuntimeException {
    public CatalogUnavailableException(Throwable cause) {
        super("Restaurant service unavailable", cause);
    }
}
