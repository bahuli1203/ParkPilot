package com.parkpilot.dto;

import com.parkpilot.entity.VehicleType;
import com.parkpilot.entity.SlotStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ParkingSlotRequest {

    @NotBlank(message = "Slot number is required")
    private String slotNumber;

    @NotNull(message = "Slot type is required")
    private VehicleType slotType;

    @NotNull(message = "Slot status is required")
    private SlotStatus slotStatus;
}
