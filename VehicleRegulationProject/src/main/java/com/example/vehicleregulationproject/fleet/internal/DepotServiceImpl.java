package com.example.vehicleregulationproject.fleet.internal;

import com.example.vehicleregulationproject.shared.ResourceNotFoundException;

import com.example.vehicleregulationproject.fleet.DepotDto;
import com.example.vehicleregulationproject.fleet.DepotRequest;
import com.example.vehicleregulationproject.fleet.DepotService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DepotServiceImpl implements DepotService {

    private final DepotRepository depotRepository;

    public DepotServiceImpl(DepotRepository depotRepository) {
        this.depotRepository = depotRepository;
    }

    @Override
    public List<DepotDto> getAllDepots() {
        return depotRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public DepotDto getDepotById(UUID id) {
        DepotEntity depot = depotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Depot not found with id: " + id));
        return mapToDto(depot);
    }

    @Override
    @Transactional
    public DepotDto createDepot(DepotRequest request) {
        DepotEntity depot = new DepotEntity(request.name(), request.coordinates());
        return mapToDto(depotRepository.save(depot));
    }

    @Override
    @Transactional
    public DepotDto updateDepot(UUID id, DepotRequest request) {
        DepotEntity depot = depotRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Depot not found with id: " + id));

        depot.setName(request.name());
        depot.setCoordinates(request.coordinates());

        return mapToDto(depotRepository.save(depot));
    }

    @Override
    @Transactional
    public void deleteDepot(UUID id) {
        if (!depotRepository.existsById(id)) {
            throw new ResourceNotFoundException("Depot not found with id: " + id);
        }
        depotRepository.deleteById(id);
    }

    private DepotDto mapToDto(DepotEntity depot) {
        return new DepotDto(depot.getId(), depot.getName(), depot.getCoordinates());
    }
}