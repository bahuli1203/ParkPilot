package com.parkpilot.service.impl;

import com.parkpilot.dto.ParkingLotRequest;
import com.parkpilot.dto.ParkingLotResponse;
import com.parkpilot.dto.ParkingSlotResponse;
import com.parkpilot.entity.ParkingLot;
import com.parkpilot.exception.ResourceNotFoundException;
import com.parkpilot.mapper.ModelMapper;
import com.parkpilot.repository.ParkingLotRepository;
import com.parkpilot.repository.ParkingSlotRepository;
import com.parkpilot.service.interfaces.ParkingLotService;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ParkingLotServiceImpl implements ParkingLotService {

    private final ParkingLotRepository parkingLotRepository;
    private final ParkingSlotRepository parkingSlotRepository;
    private final ModelMapper modelMapper;

    public ParkingLotServiceImpl(
            ParkingLotRepository parkingLotRepository,
            ParkingSlotRepository parkingSlotRepository,
            ModelMapper modelMapper
    ) {
        this.parkingLotRepository = parkingLotRepository;
        this.parkingSlotRepository = parkingSlotRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public ParkingLotResponse createParkingLot(ParkingLotRequest request) {
        ParkingLot lot = ParkingLot.builder()
                .name(request.getName())
                .address(request.getAddress())
                .city(request.getCity())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .totalSlots(request.getTotalSlots())
                .availableSlots(request.getTotalSlots()) // Initially all slots are available
                .build();

        ParkingLot saved = parkingLotRepository.save(lot);
        return modelMapper.toParkingLotResponse(saved);
    }

    @Override
    public ParkingLotResponse updateParkingLot(Long id, ParkingLotRequest request) {
        ParkingLot lot = parkingLotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parking lot not found with id: " + id));

        int diff = request.getTotalSlots() - lot.getTotalSlots();
        lot.setName(request.getName());
        lot.setAddress(request.getAddress());
        lot.setCity(request.getCity());
        lot.setLatitude(request.getLatitude());
        lot.setLongitude(request.getLongitude());
        lot.setTotalSlots(request.getTotalSlots());
        lot.setAvailableSlots(Math.max(0, lot.getAvailableSlots() + diff));

        ParkingLot updated = parkingLotRepository.save(lot);
        return modelMapper.toParkingLotResponse(updated);
    }

    @Override
    public void deleteParkingLot(Long id) {
        if (!parkingLotRepository.existsById(id)) {
            throw new ResourceNotFoundException("Parking lot not found with id: " + id);
        }
        parkingLotRepository.deleteById(id);
    }

    @Override
    public ParkingLotResponse getParkingLotById(Long id) {
        ParkingLot lot = parkingLotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parking lot not found with id: " + id));
        return modelMapper.toParkingLotResponse(lot);
    }

    @Override
    public List<ParkingLotResponse> getAllParkingLots() {
        return parkingLotRepository.findAll().stream()
                .map(modelMapper::toParkingLotResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ParkingLotResponse> searchParkingLots(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllParkingLots();
        }
        return parkingLotRepository.findByNameContainingIgnoreCaseOrAddressContainingIgnoreCaseOrCityContainingIgnoreCase(query, query, query)
                .stream()
                .map(modelMapper::toParkingLotResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ParkingSlotResponse> getSlotsByParkingLotId(Long lotId) {
        if (!parkingLotRepository.existsById(lotId)) {
            throw new ResourceNotFoundException("Parking lot not found with id: " + lotId);
        }
        return parkingSlotRepository.findByParkingLotId(lotId).stream()
                .map(modelMapper::toParkingSlotResponse)
                .collect(Collectors.toList());
    }
}
