package com.parkpilot.service.impl;

import com.parkpilot.dto.ReservationRequest;
import com.parkpilot.dto.ReservationResponse;
import com.parkpilot.entity.*;
import com.parkpilot.exception.ReservationException;
import com.parkpilot.exception.ResourceNotFoundException;
import com.parkpilot.exception.SlotUnavailableException;
import com.parkpilot.mapper.ModelMapper;
import com.parkpilot.repository.ParkingLotRepository;
import com.parkpilot.repository.ParkingSlotRepository;
import com.parkpilot.repository.ReservationRepository;
import com.parkpilot.repository.UserRepository;
import com.parkpilot.service.interfaces.ReservationService;
import com.parkpilot.util.QrCodeUtil;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final ParkingSlotRepository parkingSlotRepository;
    private final ParkingLotRepository parkingLotRepository;
    private final UserRepository userRepository;
    private final QrCodeUtil qrCodeUtil;
    private final ModelMapper modelMapper;
    private final SimpMessagingTemplate messagingTemplate;

    public ReservationServiceImpl(
            ReservationRepository reservationRepository,
            ParkingSlotRepository parkingSlotRepository,
            ParkingLotRepository parkingLotRepository,
            UserRepository userRepository,
            QrCodeUtil qrCodeUtil,
            ModelMapper modelMapper,
            SimpMessagingTemplate messagingTemplate
    ) {
        this.reservationRepository = reservationRepository;
        this.parkingSlotRepository = parkingSlotRepository;
        this.parkingLotRepository = parkingLotRepository;
        this.userRepository = userRepository;
        this.qrCodeUtil = qrCodeUtil;
        this.modelMapper = modelMapper;
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    @Transactional
    public ReservationResponse reserveSlot(Long userId, ReservationRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        ParkingSlot slot = parkingSlotRepository.findById(request.getParkingSlotId())
                .orElseThrow(() -> new ResourceNotFoundException("Parking slot not found with id: " + request.getParkingSlotId()));

        if (slot.getSlotStatus() != SlotStatus.AVAILABLE) {
            throw new SlotUnavailableException("Parking slot is already occupied or reserved");
        }

        if (request.getStartTime().isAfter(request.getEndTime())) {
            throw new ReservationException("Start time must be before end time");
        }

        if (request.getStartTime().isBefore(LocalDateTime.now().minusDays(1))) {
            throw new ReservationException("Reservation start time cannot be in the past");
        }

        // Reserve the slot
        slot.setSlotStatus(SlotStatus.RESERVED);
        parkingSlotRepository.save(slot);

        // Update parking lot available slots count
        ParkingLot lot = slot.getParkingLot();
        if (lot != null) {
            lot.setAvailableSlots(Math.max(0, lot.getAvailableSlots() - 1));
            parkingLotRepository.save(lot);
        }

        // Create Reservation
        Reservation reservation = Reservation.builder()
                .bookingTime(LocalDateTime.now())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .reservationStatus(ReservationStatus.PENDING) // Pending payment confirmation
                .user(user)
                .parkingSlot(slot)
                .build();

        // Save initially to generate reservation ID
        Reservation savedReservation = reservationRepository.save(reservation);

        // Generate QR code encoding reservation ID
        String qrFileName = "reservation_" + savedReservation.getId() + ".png";
        String qrPath = qrCodeUtil.generateQrCode(savedReservation.getId().toString(), qrFileName);
        savedReservation.setQrCodePath(qrPath);

        // Save with QR path
        Reservation finalSaved = reservationRepository.save(savedReservation);

        // Push Websocket Update
        messagingTemplate.convertAndSend("/topic/slots", "Slot " + slot.getSlotNumber() + " is now RESERVED");

        return modelMapper.toReservationResponse(finalSaved);
    }

    @Override
    @Transactional
    public void cancelReservation(Long id, Long userId) {
        Reservation res = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        // Allow cancellation if user matches or user is Admin
        if (!res.getUser().getId().equals(userId) && user.getRole() != Role.ADMIN) {
            throw new ReservationException("Unauthorized to cancel this reservation");
        }

        if (res.getReservationStatus() == ReservationStatus.CANCELLED || res.getReservationStatus() == ReservationStatus.COMPLETED) {
            throw new ReservationException("Reservation is already in " + res.getReservationStatus() + " state");
        }

        res.setReservationStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(res);

        // Revert slot status
        ParkingSlot slot = res.getParkingSlot();
        if (slot != null && (slot.getSlotStatus() == SlotStatus.RESERVED || slot.getSlotStatus() == SlotStatus.OCCUPIED)) {
            slot.setSlotStatus(SlotStatus.AVAILABLE);
            parkingSlotRepository.save(slot);

            ParkingLot lot = slot.getParkingLot();
            if (lot != null) {
                lot.setAvailableSlots(Math.min(lot.getTotalSlots(), lot.getAvailableSlots() + 1));
                parkingLotRepository.save(lot);
            }

            messagingTemplate.convertAndSend("/topic/slots", "Slot " + slot.getSlotNumber() + " is now AVAILABLE");
        }
    }

    @Override
    public List<ReservationResponse> getReservationHistory(Long userId) {
        return reservationRepository.findByUserId(userId).stream()
                .map(modelMapper::toReservationResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ReservationResponse getReservationById(Long id) {
        Reservation res = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
        return modelMapper.toReservationResponse(res);
    }

    @Override
    public List<ReservationResponse> getAllReservations() {
        return reservationRepository.findAll().stream()
                .map(modelMapper::toReservationResponse)
                .collect(Collectors.toList());
    }
}
