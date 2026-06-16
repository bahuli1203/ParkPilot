package com.parkpilot.scheduler;

import com.parkpilot.entity.ParkingSlot;
import com.parkpilot.entity.Reservation;
import com.parkpilot.entity.ReservationStatus;
import com.parkpilot.entity.SlotStatus;
import com.parkpilot.repository.ParkingSlotRepository;
import com.parkpilot.repository.ReservationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Component
@EnableScheduling
public class ReservationScheduler {

    private static final Logger log = LoggerFactory.getLogger(ReservationScheduler.class);

    private final ReservationRepository reservationRepository;
    private final ParkingSlotRepository parkingSlotRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Value("${app.reservation.expiration-minutes:15}")
    private int expirationMinutes;

    public ReservationScheduler(
            ReservationRepository reservationRepository,
            ParkingSlotRepository parkingSlotRepository,
            SimpMessagingTemplate messagingTemplate
    ) {
        this.reservationRepository = reservationRepository;
        this.parkingSlotRepository = parkingSlotRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @Scheduled(fixedRate = 60000) // Runs every minute
    @Transactional
    public void expirePendingReservations() {
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(expirationMinutes);
        List<Reservation> expiredReservations = reservationRepository.findByReservationStatusAndBookingTimeBefore(
                ReservationStatus.PENDING, threshold
        );

        if (!expiredReservations.isEmpty()) {
            log.info("Found {} expired pending reservations to cancel", expiredReservations.size());
            for (Reservation res : expiredReservations) {
                res.setReservationStatus(ReservationStatus.CANCELLED);
                reservationRepository.save(res);

                // Free up the slot
                ParkingSlot slot = res.getParkingSlot();
                if (slot != null && slot.getSlotStatus() == SlotStatus.RESERVED) {
                    slot.setSlotStatus(SlotStatus.AVAILABLE);
                    parkingSlotRepository.save(slot);

                    // Update total/available slots in ParkingLot
                    if (slot.getParkingLot() != null) {
                        int currentAvailable = slot.getParkingLot().getAvailableSlots();
                        slot.getParkingLot().setAvailableSlots(Math.min(slot.getParkingLot().getTotalSlots(), currentAvailable + 1));
                    }

                    // Push WebSocket update
                    messagingTemplate.convertAndSend("/topic/slots", "Slot " + slot.getSlotNumber() + " is now AVAILABLE");
                }
            }
        }
    }

    @Scheduled(fixedRate = 60000) // Runs every minute
    @Transactional
    public void expireMissedReservations() {
        // If reservation is CONFIRMED (paid) but the driver hasn't entered (checked-in) by e.g. 1 hour after start_time
        LocalDateTime threshold = LocalDateTime.now().minusHours(1);
        List<Reservation> missedReservations = reservationRepository.findByReservationStatusAndStartTimeBefore(
                ReservationStatus.CONFIRMED, threshold
        );

        if (!missedReservations.isEmpty()) {
            log.info("Found {} missed confirmed reservations to cancel", missedReservations.size());
            for (Reservation res : missedReservations) {
                res.setReservationStatus(ReservationStatus.CANCELLED);
                reservationRepository.save(res);

                ParkingSlot slot = res.getParkingSlot();
                if (slot != null && slot.getSlotStatus() == SlotStatus.RESERVED) {
                    slot.setSlotStatus(SlotStatus.AVAILABLE);
                    parkingSlotRepository.save(slot);

                    if (slot.getParkingLot() != null) {
                        int currentAvailable = slot.getParkingLot().getAvailableSlots();
                        slot.getParkingLot().setAvailableSlots(Math.min(slot.getParkingLot().getTotalSlots(), currentAvailable + 1));
                    }

                    messagingTemplate.convertAndSend("/topic/slots", "Slot " + slot.getSlotNumber() + " is now AVAILABLE");
                }
            }
        }
    }
}
