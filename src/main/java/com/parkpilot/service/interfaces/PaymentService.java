package com.parkpilot.service.interfaces;

import com.parkpilot.dto.PaymentRequest;
import com.parkpilot.dto.PaymentResponse;

public interface PaymentService {
    PaymentResponse processPayment(PaymentRequest request);
    PaymentResponse getPaymentByReservationId(Long reservationId);
}
