package com.fooddelivery.identityservice.presentation.rest;

import com.fooddelivery.identityservice.application.usecase.LoginCustomerUseCase;
import com.fooddelivery.identityservice.application.usecase.RegisterCustomerUseCase;
import com.fooddelivery.identityservice.domain.model.Customer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final RegisterCustomerUseCase registerCustomerUseCase;
    private final LoginCustomerUseCase loginCustomerUseCase; // Добавили новое поле

    // Обновили конструктор, чтобы он принимал оба UseCase
    public AuthController(RegisterCustomerUseCase registerCustomerUseCase,
                          LoginCustomerUseCase loginCustomerUseCase) {
        this.registerCustomerUseCase = registerCustomerUseCase;
        this.loginCustomerUseCase = loginCustomerUseCase;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            String phone = request.get("phone");
            String password = request.get("password");
            String fullName = request.get("fullName");

            Customer customer = registerCustomerUseCase.execute(email, phone, password, fullName);

            // Возвращаем успешный ответ (без пароля)
            return ResponseEntity.ok(Map.of(
                    "id", customer.getId().toString(),
                    "email", customer.getEmail(),
                    "message", "Клиент успешно зарегистрирован"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // НОВЫЙ МЕТОД ДЛЯ ЛОГИНА
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            String password = request.get("password");

            String token = loginCustomerUseCase.execute(email, password);

            return ResponseEntity.ok(Map.of("token", token));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        }
    }
}