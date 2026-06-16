package com.parkpilot.service;

import com.parkpilot.dto.ReservationRequest;
import com.parkpilot.dto.ReservationResponse;
import com.parkpilot.entity.*;
import com.parkpilot.exception.SlotUnavailableException;
import com.parkpilot.mapper.ModelMapper;
import com.parkpilot.repository.ParkingLotRepository;
import com.parkpilot.repository.ParkingSlotRepository;
import com.parkpilot.repository.ReservationRepository;
import com.parkpilot.repository.UserRepository;
import com.parkpilot.service.impl.ReservationServiceImpl;
import com.parkpilot.util.QrCodeUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import java.time.LocalDateTime;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReservationServiceImplTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private ParkingSlotRepository parkingSlotRepository;

    @Mock
    private ParkingLotRepository parkingLotRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private QrCodeUtil qrCodeUtil;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @Spy
    private ModelMapper modelMapper;

    @InjectMocks
    private ReservationServiceImpl reservationService;

    private User user;
    private ParkingLot lot;
    private ParkingSlot slot;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).name("User").email("user@test.com").build();
        lot = ParkingLot.builder().id(1L).totalSlots(10).availableSlots(10).build();
        slot = ParkingSlot.builder().id(1L).slotNumber("A-101").slotStatus(SlotStatus.AVAILABLE).parkingLot(lot).build();
    }

    @Test
    void reserveSlot_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(parkingSlotRepository.findById(1L)).thenReturn(Optional.of(slot));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation r = invocation.getArgument(0);
            r.setId(10L); // set mock ID
            return r;
        });
        when(qrCodeUtil.generateQrCode(anyString(), anyString())).thenReturn("qrcodes/reservation_10.png");

        ReservationRequest request = new ReservationRequest();
        request.setParkingSlotId(1L);
        request.setStartTime(LocalDateTime.now().plusHours(1));
        request.setEndTime(LocalDateTime.now().plusHours(3));

        ReservationResponse response = reservationService.reserveSlot(1L, request);

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals("qrcodes/reservation_10.png", response.getQrCodePath());
        assertEquals(SlotStatus.RESERVED, slot.getSlotStatus());
        assertEquals(9, lot.getAvailableSlots());

        verify(parkingSlotRepository, times(1)).save(slot);
        verify(parkingLotRepository, times(1)).save(lot);
        verify(reservationRepository, atLeastOnce()).save(any(Reservation.class));
    }

    @Test
    void reserveSlot_SlotUnavailable() {
        slot.setSlotStatus(SlotStatus.OCCUPIED);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(parkingSlotRepository.findById(1L)).thenReturn(Optional.of(slot));

        ReservationRequest request = new ReservationRequest();
        request.setParkingSlotId(1L);
        request.setStartTime(LocalDateTime.now().plusHours(1));
        request.setEndTime(LocalDateTime.now().plusHours(3));

        assertThrows(SlotUnavailableException.class, () -> {
            reservationService.reserveSlot(1L, request);
        });

        verify(reservationRepository, never()).save(any(Reservation.class));
    }
}
