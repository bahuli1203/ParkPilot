package com.parkpilot.service.impl;

import com.parkpilot.dto.PaymentRequest;
import com.parkpilot.dto.PaymentResponse;
import com.parkpilot.entity.*;
import com.parkpilot.exception.PaymentException;
import com.parkpilot.exception.ResourceNotFoundException;
import com.parkpilot.mapper.ModelMapper;
import com.parkpilot.repository.PaymentRepository;
import com.parkpilot.repository.ReservationRepository;
import com.parkpilot.service.interfaces.PaymentService;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final ReservationRepository reservationRepository;
    private final ModelMapper modelMapper;
    private final SimpMessagingTemplate messagingTemplate;

    public PaymentServiceImpl(
            PaymentRepository paymentRepository,
            ReservationRepository reservationRepository,
            ModelMapper modelMapper,
            SimpMessagingTemplate messagingTemplate
    ) {
        this.paymentRepository = paymentRepository;
        this.reservationRepository = reservationRepository;
        this.modelMapper = modelMapper;
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        Reservation reservation = reservationRepository.findById(request.getReservationId())
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + request.getReservationId()));

        if (reservation.getReservationStatus() != ReservationStatus.PENDING) {
            throw new PaymentException("Payment is only allowed for PENDING reservations. Current status: " 
                    + reservation.getReservationStatus());
        }

        // Create mock payment record
        Payment payment = Payment.builder()
                .amount(request.getAmount())
                .paymentMethod(request.getPaymentMethod())
                .paymentStatus(PaymentStatus.SUCCESS)
                .paymentTime(LocalDateTime.now())
                .reservation(reservation)
                .build();

        Payment savedPayment = paymentRepository.save(payment);

        // Update reservation status to CONFIRMED
        reservation.setReservationStatus(ReservationStatus.CONFIRMED);
        reservationRepository.save(reservation);

        // Broadcast notifications
        messagingTemplate.convertAndSend("/topic/slots", "Reservation " + reservation.getId() + " is now CONFIRMED");

        return modelMapper.toPaymentResponse(savedPayment);
    }

    @Override
    public PaymentResponse getPaymentByReservationId(Long reservationId) {
        Payment payment = paymentRepository.findByReservationId(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for reservation id: " + reservationId));
        return modelMapper.toPaymentResponse(payment);
    }
}
