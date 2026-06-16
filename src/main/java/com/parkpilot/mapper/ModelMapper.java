package com.parkpilot.mapper;

import com.parkpilot.dto.*;
import com.parkpilot.entity.*;
import org.springframework.stereotype.Component;

@Component
public class ModelMapper {

    public UserResponse toUserResponse(User user) {
        if (user == null) return null;
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .build();
    }

    public VehicleResponse toVehicleResponse(Vehicle vehicle) {
        if (vehicle == null) return null;
        return VehicleResponse.builder()
                .id(vehicle.getId())
                .vehicleNumber(vehicle.getVehicleNumber())
                .vehicleType(vehicle.getVehicleType())
                .build();
    }

    public ParkingLotResponse toParkingLotResponse(ParkingLot lot) {
        if (lot == null) return null;
        return ParkingLotResponse.builder()
                .id(lot.getId())
                .name(lot.getName())
                .address(lot.getAddress())
                .city(lot.getCity())
                .latitude(lot.getLatitude())
                .longitude(lot.getLongitude())
                .totalSlots(lot.getTotalSlots())
                .availableSlots(lot.getAvailableSlots())
                .build();
    }

    public ParkingSlotResponse toParkingSlotResponse(ParkingSlot slot) {
        if (slot == null) return null;
        return ParkingSlotResponse.builder()
                .id(slot.getId())
                .slotNumber(slot.getSlotNumber())
                .slotType(slot.getSlotType())
                .slotStatus(slot.getSlotStatus())
                .parkingLotId(slot.getParkingLot() != null ? slot.getParkingLot().getId() : null)
                .build();
    }

    public ReservationResponse toReservationResponse(Reservation reservation) {
        if (reservation == null) return null;
        return ReservationResponse.builder()
                .id(reservation.getId())
                .bookingTime(reservation.getBookingTime())
                .startTime(reservation.getStartTime())
                .endTime(reservation.getEndTime())
                .reservationStatus(reservation.getReservationStatus())
                .qrCodePath(reservation.getQrCodePath())
                .userId(reservation.getUser() != null ? reservation.getUser().getId() : null)
                .userName(reservation.getUser() != null ? reservation.getUser().getName() : null)
                .parkingSlotId(reservation.getParkingSlot() != null ? reservation.getParkingSlot().getId() : null)
                .slotNumber(reservation.getParkingSlot() != null ? reservation.getParkingSlot().getSlotNumber() : null)
                .parkingLotId(reservation.getParkingSlot() != null && reservation.getParkingSlot().getParkingLot() != null ? reservation.getParkingSlot().getParkingLot().getId() : null)
                .parkingLotName(reservation.getParkingSlot() != null && reservation.getParkingSlot().getParkingLot() != null ? reservation.getParkingSlot().getParkingLot().getName() : null)
                .build();
    }

    public PaymentResponse toPaymentResponse(Payment payment) {
        if (payment == null) return null;
        return PaymentResponse.builder()
                .id(payment.getId())
                .amount(payment.getAmount())
                .paymentMethod(payment.getPaymentMethod())
                .paymentStatus(payment.getPaymentStatus())
                .paymentTime(payment.getPaymentTime())
                .reservationId(payment.getReservation() != null ? payment.getReservation().getId() : null)
                .build();
    }

    public EntryExitLogResponse toEntryExitLogResponse(EntryExitLog log) {
        if (log == null) return null;
        return EntryExitLogResponse.builder()
                .id(log.getId())
                .entryTime(log.getEntryTime())
                .exitTime(log.getExitTime())
                .reservationId(log.getReservation() != null ? log.getReservation().getId() : null)
                .build();
    }
}
