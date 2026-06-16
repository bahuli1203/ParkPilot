package com.parkpilot.service.impl;

import com.parkpilot.dto.VehicleRequest;
import com.parkpilot.dto.VehicleResponse;
import com.parkpilot.entity.User;
import com.parkpilot.entity.Vehicle;
import com.parkpilot.exception.ReservationException;
import com.parkpilot.exception.ResourceNotFoundException;
import com.parkpilot.mapper.ModelMapper;
import com.parkpilot.repository.UserRepository;
import com.parkpilot.repository.VehicleRepository;
import com.parkpilot.service.interfaces.VehicleService;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    public VehicleServiceImpl(
            VehicleRepository vehicleRepository,
            UserRepository userRepository,
            ModelMapper modelMapper
    ) {
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public VehicleResponse addVehicle(Long userId, VehicleRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (vehicleRepository.existsByVehicleNumber(request.getVehicleNumber())) {
            throw new ReservationException("Vehicle already registered under another account");
        }

        Vehicle vehicle = Vehicle.builder()
                .vehicleNumber(request.getVehicleNumber())
                .vehicleType(request.getVehicleType())
                .user(user)
                .build();

        Vehicle saved = vehicleRepository.save(vehicle);
        return modelMapper.toVehicleResponse(saved);
    }

    @Override
    public List<VehicleResponse> getVehiclesByUserId(Long userId) {
        return vehicleRepository.findByUserId(userId).stream()
                .map(modelMapper::toVehicleResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteVehicle(Long id) {
        if (!vehicleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicle not found with id: " + id);
        }
        vehicleRepository.deleteById(id);
    }
}
