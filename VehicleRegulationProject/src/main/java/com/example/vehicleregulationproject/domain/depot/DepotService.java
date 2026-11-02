package com.example.vehicleregulationproject.domain.depot;

import java.util.List;
import java.util.UUID;

public interface DepotService {
    List<DepotDto> getAllDepots();
    DepotDto getDepotById(UUID id);
    DepotDto createDepot(DepotRequest request);
    DepotDto updateDepot(UUID id, DepotRequest request);
    void deleteDepot(UUID id);
}