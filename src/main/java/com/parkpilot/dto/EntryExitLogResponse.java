package com.parkpilot.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EntryExitLogResponse {
    private Long id;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private Long reservationId;
}
