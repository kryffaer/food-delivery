package com.fooddelivery.paymentservice.application;

import com.fooddelivery.paymentservice.domain.Payment;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class AuthorizePaymentTest {
    private final PaymentStore store = mock(PaymentStore.class);
    private final AuthorizePayment authorize = new AuthorizePayment(store);
    private final UUID order = UUID.randomUUID();
    private final UUID customer = UUID.randomUUID();

    @Test
    void approvesAtDemoLimit() {
        var amount = new BigDecimal("5000.00");
        authorize.execute(order, customer, amount);
        verify(store).recordWithResult(new Payment(order, customer, amount, true));
    }

    @Test
    void persistsDeclineAboveDemoLimit() {
        var amount = new BigDecimal("5000.01");
        authorize.execute(order, customer, amount);
        verify(store).recordWithResult(new Payment(order, customer, amount, false));
    }

    @Test
    void rejectsInvalidAmountsBeforeWriting() {
        assertThrows(IllegalArgumentException.class, () -> authorize.execute(order, customer, BigDecimal.ZERO));
        verifyNoInteractions(store);
    }
}
