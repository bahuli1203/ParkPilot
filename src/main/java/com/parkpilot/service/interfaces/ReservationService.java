package com.parkpilot.service.interfaces;

import com.parkpilot.dto.ReservationRequest;
import com.parkpilot.dto.ReservationResponse;
import java.util.List;

public interface ReservationService {
    ReservationResponse reserveSlot(Long userId, ReservationRequest request);
    void cancelReservation(Long id, Long userId);
    List<ReservationResponse> getReservationHistory(Long userId);
    ReservationResponse getReservationById(Long id);
    List<ReservationResponse> getAllReservations();
}
