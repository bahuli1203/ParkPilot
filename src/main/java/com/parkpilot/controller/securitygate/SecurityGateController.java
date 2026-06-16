package com.parkpilot.controller.securitygate;

import com.parkpilot.common.ApiResponse;
import com.parkpilot.dto.EntryExitLogResponse;
import com.parkpilot.dto.ReservationResponse;
import com.parkpilot.dto.VerifyQrRequest;
import com.parkpilot.service.interfaces.SecurityGateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/security")
@PreAuthorize("hasAnyRole('ADMIN', 'SECURITY')")
@Tag(name = "Security Gate Controller", description = "Endpoints for gate security guards to scan tickets, log entry, and log exit")
public class SecurityGateController {

    private final SecurityGateService securityGateService;

    public SecurityGateController(SecurityGateService securityGateService) {
        this.securityGateService = securityGateService;
    }

    @PostMapping("/verify-qr")
    @Operation(summary = "Verify scanned QR reservation", description = "Validates the QR content (reservation ID) scanned at the gate.")
    public ResponseEntity<ApiResponse<ReservationResponse>> verifyQr(@Valid @RequestBody VerifyQrRequest request) {
        ReservationResponse response = securityGateService.verifyQrCode(request.getReservationId());
        return ResponseEntity.ok(ApiResponse.success("Reservation verified successfully", response));
    }

    @PostMapping("/entry")
    @Operation(summary = "Log vehicle check-in", description = "Records the timestamp of vehicle entry, changing slot to OCCUPIED.")
    public ResponseEntity<ApiResponse<EntryExitLogResponse>> recordEntry(@Valid @RequestBody VerifyQrRequest request) {
        EntryExitLogResponse response = securityGateService.recordEntry(request.getReservationId());
        return ResponseEntity.ok(ApiResponse.success("Entry check-in logged successfully", response));
    }

    @PostMapping("/exit")
    @Operation(summary = "Log vehicle check-out", description = "Records the timestamp of vehicle exit, freeing slot to AVAILABLE and completing reservation.")
    public ResponseEntity<ApiResponse<EntryExitLogResponse>> recordExit(@Valid @RequestBody VerifyQrRequest request) {
        EntryExitLogResponse response = securityGateService.recordExit(request.getReservationId());
        return ResponseEntity.ok(ApiResponse.success("Exit check-out logged successfully", response));
    }
}
