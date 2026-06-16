package com.parkpilot.service.impl;

import com.parkpilot.dto.AnalyticsResponse;
import com.parkpilot.entity.ParkingSlot;
import com.parkpilot.entity.Payment;
import com.parkpilot.entity.PaymentStatus;
import com.parkpilot.entity.SlotStatus;
import com.parkpilot.repository.ParkingSlotRepository;
import com.parkpilot.repository.PaymentRepository;
import com.parkpilot.repository.ReservationRepository;
import com.parkpilot.repository.UserRepository;
import com.parkpilot.service.interfaces.AnalyticsService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AnalyticsServiceImpl implements AnalyticsService {

    private final UserRepository userRepository;
    private final ReservationRepository reservationRepository;
    private final PaymentRepository paymentRepository;
    private final ParkingSlotRepository parkingSlotRepository;

    public AnalyticsServiceImpl(
            UserRepository userRepository,
            ReservationRepository reservationRepository,
            PaymentRepository paymentRepository,
            ParkingSlotRepository parkingSlotRepository
    ) {
        this.userRepository = userRepository;
        this.reservationRepository = reservationRepository;
        this.paymentRepository = paymentRepository;
        this.parkingSlotRepository = parkingSlotRepository;
    }

    @Override
    public AnalyticsResponse getDashboardAnalytics() {
        long totalUsers = userRepository.count();
        long totalReservations = reservationRepository.count();

        // Calculate total revenue
        List<Payment> payments = paymentRepository.findAll();
        double totalRevenue = payments.stream()
                .filter(p -> p.getPaymentStatus() == PaymentStatus.SUCCESS)
                .mapToDouble(Payment::getAmount)
                .sum();

        // Calculate occupancy rate (OCCUPIED slots / total slots)
        List<ParkingSlot> slots = parkingSlotRepository.findAll();
        long totalSlots = slots.size();
        long occupiedSlots = slots.stream()
                .filter(s -> s.getSlotStatus() == SlotStatus.OCCUPIED)
                .count();

        double occupancyRate = 0.0;
        if (totalSlots > 0) {
            occupancyRate = ((double) occupiedSlots / totalSlots) * 100.0;
        }

        return AnalyticsResponse.builder()
                .totalUsers(totalUsers)
                .totalReservations(totalReservations)
                .totalRevenue(totalRevenue)
                .occupancyRate(occupancyRate)
                .build();
    }
}
