package com.parkpilot.service.impl;

import com.parkpilot.dto.ParkingSlotRequest;
import com.parkpilot.dto.ParkingSlotResponse;
import com.parkpilot.entity.ParkingLot;
import com.parkpilot.entity.ParkingSlot;
import com.parkpilot.entity.SlotStatus;
import com.parkpilot.exception.ReservationException;
import com.parkpilot.exception.ResourceNotFoundException;
import com.parkpilot.mapper.ModelMapper;
import com.parkpilot.repository.ParkingLotRepository;
import com.parkpilot.repository.ParkingSlotRepository;
import com.parkpilot.service.interfaces.ParkingSlotService;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ParkingSlotServiceImpl implements ParkingSlotService {

    private final ParkingSlotRepository parkingSlotRepository;
    private final ParkingLotRepository parkingLotRepository;
    private final ModelMapper modelMapper;
    private final SimpMessagingTemplate messagingTemplate;

    public ParkingSlotServiceImpl(
            ParkingSlotRepository parkingSlotRepository,
            ParkingLotRepository parkingLotRepository,
            ModelMapper modelMapper,
            SimpMessagingTemplate messagingTemplate
    ) {
        this.parkingSlotRepository = parkingSlotRepository;
        this.parkingLotRepository = parkingLotRepository;
        this.modelMapper = modelMapper;
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    @Transactional
    public ParkingSlotResponse createParkingSlot(Long lotId, ParkingSlotRequest request) {
        ParkingLot lot = parkingLotRepository.findById(lotId)
                .orElseThrow(() -> new ResourceNotFoundException("Parking lot not found with id: " + lotId));

        if (parkingSlotRepository.findByParkingLotIdAndSlotNumber(lotId, request.getSlotNumber()).isPresent()) {
            throw new ReservationException("Slot number " + request.getSlotNumber() + " already exists in this lot");
        }

        ParkingSlot slot = ParkingSlot.builder()
                .slotNumber(request.getSlotNumber())
                .slotType(request.getSlotType())
                .slotStatus(request.getSlotStatus())
                .parkingLot(lot)
                .build();

        ParkingSlot saved = parkingSlotRepository.save(slot);

        // Recalculate available slots
        if (saved.getSlotStatus() == SlotStatus.AVAILABLE) {
            lot.setAvailableSlots(lot.getAvailableSlots() + 1);
            parkingLotRepository.save(lot);
        }

        // Send websocket update
        messagingTemplate.convertAndSend("/topic/slots", "Created Slot: " + saved.getSlotNumber());

        return modelMapper.toParkingSlotResponse(saved);
    }

    @Override
    @Transactional
    public ParkingSlotResponse updateParkingSlot(Long id, ParkingSlotRequest request) {
        ParkingSlot slot = parkingSlotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parking slot not found with id: " + id));

        SlotStatus oldStatus = slot.getSlotStatus();
        SlotStatus newStatus = request.getSlotStatus();

        slot.setSlotNumber(request.getSlotNumber());
        slot.setSlotType(request.getSlotType());
        slot.setSlotStatus(newStatus);

        ParkingSlot updated = parkingSlotRepository.save(slot);

        // Update lot availability count
        if (oldStatus != newStatus && slot.getParkingLot() != null) {
            ParkingLot lot = slot.getParkingLot();
            if (oldStatus == SlotStatus.AVAILABLE) {
                lot.setAvailableSlots(Math.max(0, lot.getAvailableSlots() - 1));
            } else if (newStatus == SlotStatus.AVAILABLE) {
                lot.setAvailableSlots(Math.min(lot.getTotalSlots(), lot.getAvailableSlots() + 1));
            }
            parkingLotRepository.save(lot);
        }

        // Send websocket update
        messagingTemplate.convertAndSend("/topic/slots", "Updated Slot: " + updated.getSlotNumber() + " status to " + newStatus);

        return modelMapper.toParkingSlotResponse(updated);
    }

    @Override
    @Transactional
    public void deleteParkingSlot(Long id) {
        ParkingSlot slot = parkingSlotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parking slot not found with id: " + id));

        ParkingLot lot = slot.getParkingLot();
        if (lot != null && slot.getSlotStatus() == SlotStatus.AVAILABLE) {
            lot.setAvailableSlots(Math.max(0, lot.getAvailableSlots() - 1));
            parkingLotRepository.save(lot);
        }

        parkingSlotRepository.delete(slot);
        messagingTemplate.convertAndSend("/topic/slots", "Deleted Slot ID: " + id);
    }

    @Override
    public ParkingSlotResponse getParkingSlotById(Long id) {
        ParkingSlot slot = parkingSlotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parking slot not found with id: " + id));
        return modelMapper.toParkingSlotResponse(slot);
    }
}
