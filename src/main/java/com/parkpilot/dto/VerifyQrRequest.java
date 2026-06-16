package com.parkpilot.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class VerifyQrRequest {

    @NotNull(message = "Reservation ID is required")
    private Long reservationId;
}
