package com.parkpilot.service.impl;

import com.parkpilot.dto.EntryExitLogResponse;
import com.parkpilot.dto.ReservationResponse;
import com.parkpilot.entity.*;
import com.parkpilot.exception.ReservationException;
import com.parkpilot.exception.ResourceNotFoundException;
import com.parkpilot.mapper.ModelMapper;
import com.parkpilot.repository.EntryExitLogRepository;
import com.parkpilot.repository.ParkingLotRepository;
import com.parkpilot.repository.ParkingSlotRepository;
import com.parkpilot.repository.ReservationRepository;
import com.parkpilot.service.interfaces.SecurityGateService;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class SecurityGateServiceImpl implements SecurityGateService {

    private final ReservationRepository reservationRepository;
    private final ParkingSlotRepository parkingSlotRepository;
    private final ParkingLotRepository parkingLotRepository;
    private final EntryExitLogRepository entryExitLogRepository;
    private final ModelMapper modelMapper;
    private final SimpMessagingTemplate messagingTemplate;

    public SecurityGateServiceImpl(
            ReservationRepository reservationRepository,
            ParkingSlotRepository parkingSlotRepository,
            ParkingLotRepository parkingLotRepository,
            EntryExitLogRepository entryExitLogRepository,
            ModelMapper modelMapper,
            SimpMessagingTemplate messagingTemplate
    ) {
        this.reservationRepository = reservationRepository;
        this.parkingSlotRepository = parkingSlotRepository;
        this.parkingLotRepository = parkingLotRepository;
        this.entryExitLogRepository = entryExitLogRepository;
        this.modelMapper = modelMapper;
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    public ReservationResponse verifyQrCode(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + reservationId));
        return modelMapper.toReservationResponse(reservation);
    }

    @Override
    @Transactional
    public EntryExitLogResponse recordEntry(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + reservationId));

        if (reservation.getReservationStatus() != ReservationStatus.CONFIRMED) {
            throw new ReservationException("Cannot check-in. Reservation is " + reservation.getReservationStatus());
        }

        ParkingSlot slot = reservation.getParkingSlot();
        if (slot == null) {
            throw new ResourceNotFoundException("No parking slot associated with reservation");
        }

        // Mark slot as occupied
        slot.setSlotStatus(SlotStatus.OCCUPIED);
        parkingSlotRepository.save(slot);

        // Record Entry Log
        EntryExitLog logRecord = EntryExitLog.builder()
                .entryTime(LocalDateTime.now())
                .reservation(reservation)
                .build();
        EntryExitLog savedLog = entryExitLogRepository.save(logRecord);

        // Broadcast live updates
        messagingTemplate.convertAndSend("/topic/slots", "Slot " + slot.getSlotNumber() + " is now OCCUPIED");
        messagingTemplate.convertAndSend("/topic/occupancy", "Vehicle entered slot " + slot.getSlotNumber());

        return modelMapper.toEntryExitLogResponse(savedLog);
    }

    @Override
    @Transactional
    public EntryExitLogResponse recordExit(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + reservationId));

        List<EntryExitLog> logs = entryExitLogRepository.findByReservationId(reservationId);
        EntryExitLog activeLog = logs.stream()
                .filter(l -> l.getExitTime() == null)
                .findFirst()
                .orElseThrow(() -> new ReservationException("No active entry check-in found for reservation"));

        ParkingSlot slot = reservation.getParkingSlot();
        if (slot == null) {
            throw new ResourceNotFoundException("No parking slot associated with reservation");
        }

        // Free the slot
        slot.setSlotStatus(SlotStatus.AVAILABLE);
        parkingSlotRepository.save(slot);

        // Complete the reservation
        reservation.setReservationStatus(ReservationStatus.COMPLETED);
        reservationRepository.save(reservation);

        // Increment lot availability count
        ParkingLot lot = slot.getParkingLot();
        if (lot != null) {
            lot.setAvailableSlots(Math.min(lot.getTotalSlots(), lot.getAvailableSlots() + 1));
            parkingLotRepository.save(lot);
        }

        // Record exit details
        activeLog.setExitTime(LocalDateTime.now());
        EntryExitLog savedLog = entryExitLogRepository.save(activeLog);

        // Broadcast updates
        messagingTemplate.convertAndSend("/topic/slots", "Slot " + slot.getSlotNumber() + " is now AVAILABLE");
        messagingTemplate.convertAndSend("/topic/occupancy", "Vehicle exited slot " + slot.getSlotNumber());

        return modelMapper.toEntryExitLogResponse(savedLog);
    }
}
