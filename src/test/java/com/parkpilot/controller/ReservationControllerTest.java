package com.parkpilot.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.parkpilot.controller.reservation.ReservationController;
import com.parkpilot.dto.ReservationRequest;
import com.parkpilot.dto.ReservationResponse;
import com.parkpilot.entity.ReservationStatus;
import com.parkpilot.security.jwt.JwtService;
import com.parkpilot.security.service.CustomUserDetailsService;
import com.parkpilot.service.interfaces.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDateTime;
import java.util.List;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReservationController.class)
@AutoConfigureMockMvc
public class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReservationService reservationService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private ObjectMapper objectMapper;

    private ReservationResponse reservationResponse;

    @BeforeEach
    void setUp() {
        reservationResponse = ReservationResponse.builder()
                .id(101L)
                .bookingTime(LocalDateTime.now())
                .startTime(LocalDateTime.now().plusHours(1))
                .endTime(LocalDateTime.now().plusHours(2))
                .reservationStatus(ReservationStatus.PENDING)
                .qrCodePath("qrcodes/reservation_101.png")
                .userId(1L)
                .userName("Test User")
                .parkingSlotId(5L)
                .slotNumber("A-12")
                .parkingLotId(2L)
                .parkingLotName("City Center Mall")
                .build();
    }

    @Test
    @WithMockUser(username = "user@test.com", roles = "USER")
    void getReservationById_Success() throws Exception {
        when(reservationService.getReservationById(101L)).thenReturn(reservationResponse);

        mockMvc.perform(get("/api/reservations/101")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(101))
                .andExpect(jsonPath("$.data.slotNumber").value("A-12"))
                .andExpect(jsonPath("$.data.reservationStatus").value("PENDING"));
    }

    @Test
    @WithMockUser(username = "user@test.com", roles = "USER")
    void cancelReservation_Success() throws Exception {
        mockMvc.perform(delete("/api/reservations/101")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Reservation cancelled successfully"));
    }
}
