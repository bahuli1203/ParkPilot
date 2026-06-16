package com.parkpilot.controller.reservation;

import com.parkpilot.common.ApiResponse;
import com.parkpilot.dto.ReservationRequest;
import com.parkpilot.dto.ReservationResponse;
import com.parkpilot.security.service.CustomUserDetails;
import com.parkpilot.service.interfaces.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@Tag(name = "Reservation Controller", description = "Endpoints for reserving slots and viewing reservation history")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    @Operation(summary = "Reserve a parking slot", description = "Locks a slot in RESERVED status and creates a PENDING reservation ticket.")
    public ResponseEntity<ApiResponse<ReservationResponse>> reserveSlot(
            @Valid @RequestBody ReservationRequest request,
            Authentication authentication
    ) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        ReservationResponse response = reservationService.reserveSlot(userDetails.getId(), request);
        return ResponseEntity.ok(ApiResponse.success("Slot reserved successfully. Awaiting payment.", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancel a reservation", description = "Cancels a reservation ticket and releases the associated parking slot back to AVAILABLE.")
    public ResponseEntity<ApiResponse<Void>> cancelReservation(@PathVariable Long id, Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        reservationService.cancelReservation(id, userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success("Reservation cancelled successfully", null));
    }

    @GetMapping("/history")
    @Operation(summary = "Get reservation history", description = "Fetches the full booking history of the authenticated user.")
    public ResponseEntity<ApiResponse<List<ReservationResponse>>> getMyHistory(Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        List<ReservationResponse> history = reservationService.getReservationHistory(userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success("Reservation history fetched successfully", history));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get reservation details", description = "Fetches complete details of a specific reservation ticket.")
    public ResponseEntity<ApiResponse<ReservationResponse>> getReservation(@PathVariable Long id) {
        ReservationResponse response = reservationService.getReservationById(id);
        return ResponseEntity.ok(ApiResponse.success("Reservation details fetched successfully", response));
    }
}
