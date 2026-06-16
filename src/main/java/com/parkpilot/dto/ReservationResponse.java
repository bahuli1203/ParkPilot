package com.parkpilot.dto;

import com.parkpilot.entity.ReservationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationResponse {
    private Long id;
    private LocalDateTime bookingTime;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private ReservationStatus reservationStatus;
    private String qrCodePath;
    private Long userId;
    private String userName;
    private Long parkingSlotId;
    private String slotNumber;
    private Long parkingLotId;
    private String parkingLotName;
}
