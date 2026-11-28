package com.fooddelivery.identityservice.presentation.rest;

import com.fooddelivery.identityservice.application.usecase.LoginCustomerUseCase;
import com.fooddelivery.identityservice.application.usecase.RegisterCustomerUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final RegisterCustomerUseCase register;
    private final LoginCustomerUseCase login;

    public AuthController(RegisterCustomerUseCase register, LoginCustomerUseCase login) {
        this.register = register;
        this.login = login;
    }

    @PostMapping("/register")
    public Map<String, String> register(@Valid @RequestBody Registration request) {
        try {
            var customer = register.execute(request.email(), request.phone(), request.password(), request.fullName());
            return Map.of("id", customer.getId().toString(), "email", customer.getEmail());
        } catch (RegisterCustomerUseCase.EmailAlreadyRegistered | DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }

    @PostMapping("/login")
    public Map<String, String> login(@Valid @RequestBody Credentials request) {
        try {
            return Map.of("token", login.execute(request.email(), request.password()));
        } catch (LoginCustomerUseCase.InvalidCredentials e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
    }

    public record Registration(@NotBlank @Email @Size(max = 255) String email,
                               @NotBlank @Size(max = 50) String phone,
                               @NotBlank @Size(max = 72) String password,
                               @NotBlank @Size(max = 255) String fullName) {}

    public record Credentials(@NotBlank @Email @Size(max = 255) String email,
                              @NotBlank @Size(max = 72) String password) {}
}
