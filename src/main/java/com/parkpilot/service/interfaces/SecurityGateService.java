package com.parkpilot.service.interfaces;

import com.parkpilot.dto.EntryExitLogResponse;
import com.parkpilot.dto.ReservationResponse;

public interface SecurityGateService {
    ReservationResponse verifyQrCode(Long reservationId);
    EntryExitLogResponse recordEntry(Long reservationId);
    EntryExitLogResponse recordExit(Long reservationId);
}
