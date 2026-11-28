package com.fooddelivery.identityservice.application.usecase;

import com.fooddelivery.identityservice.domain.model.Customer;
import com.fooddelivery.identityservice.domain.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegisterCustomerUseCaseTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private com.fooddelivery.identityservice.application.port.Passwords passwords;

    @InjectMocks
    private RegisterCustomerUseCase useCase;

    @Test
    void shouldRegisterNewCustomer() {
        // Подготовка
        String email = "test@test.com";
        when(customerRepository.existsByEmail(email)).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenAnswer(i -> i.getArgument(0));

        // Действие
        when(passwords.encode("pass")).thenReturn("encoded");
        Customer result = useCase.execute(email, "+7999", "pass", "Name");

        // Проверка
        assertNotNull(result);
        assertEquals(email, result.getEmail());
        assertEquals("encoded", result.getPasswordHash());
        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    void shouldThrowExceptionIfEmailExists() {
        String email = "test@test.com";
        when(customerRepository.existsByEmail(email)).thenReturn(true);

        assertThrows(RuntimeException.class, () -> {
            useCase.execute(email, "+7999", "pass", "Name");
        });
    }
}