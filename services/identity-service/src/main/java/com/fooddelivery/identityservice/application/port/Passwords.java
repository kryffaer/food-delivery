package com.fooddelivery.identityservice.application.port;

public interface Passwords {
    String encode(String password);
    boolean matches(String password, String hash);
}
