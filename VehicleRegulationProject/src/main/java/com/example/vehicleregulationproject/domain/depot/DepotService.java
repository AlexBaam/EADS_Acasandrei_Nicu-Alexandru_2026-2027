package com.example.vehicleregulationproject.domain.depot;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class DepotService {

    private final DepotRepository depotRepository;

    public DepotService(DepotRepository depotRepository) {
        this.depotRepository = depotRepository;
    }

    @Transactional
    public DepotEntity save(DepotEntity depot) {
        return depotRepository.save(depot);
    }

    public List<DepotEntity> findAll() {
        return depotRepository.findAll();
    }

    public Optional<DepotEntity> findById(Long id) {
        return depotRepository.findById(id);
    }

    public Optional<DepotEntity> findByName(String name) {
        return depotRepository.findByName(name);
    }

    @Transactional
    public void deleteById(Long id) {
        depotRepository.deleteById(id);
    }
}