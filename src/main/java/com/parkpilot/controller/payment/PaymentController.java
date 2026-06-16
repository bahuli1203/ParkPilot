package com.parkpilot.controller.payment;

import com.parkpilot.common.ApiResponse;
import com.parkpilot.dto.PaymentRequest;
import com.parkpilot.dto.PaymentResponse;
import com.parkpilot.service.interfaces.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payment Controller", description = "Endpoints for processing reservations invoices payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    @Operation(summary = "Process reservation payment", description = "Processes mock slot payment, changing ticket status to CONFIRMED.")
    public ResponseEntity<ApiResponse<PaymentResponse>> processPayment(@Valid @RequestBody PaymentRequest request) {
        PaymentResponse response = paymentService.processPayment(request);
        return ResponseEntity.ok(ApiResponse.success("Payment processed successfully", response));
    }

    @GetMapping("/reservation/{resId}")
    @Operation(summary = "Get payment receipt by reservation ID", description = "Retrieves payment info for a specific reservation.")
    public ResponseEntity<ApiResponse<PaymentResponse>> getReceiptByReservation(@PathVariable Long resId) {
        PaymentResponse response = paymentService.getPaymentByReservationId(resId);
        return ResponseEntity.ok(ApiResponse.success("Receipt retrieved successfully", response));
    }
}
