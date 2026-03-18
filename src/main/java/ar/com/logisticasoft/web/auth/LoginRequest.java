package ar.com.logisticasoft.web.auth;

public record LoginRequest(String usernameOrEmail, String password) {}
