package com.example.vehicleregulationproject.service;

import com.example.vehicleregulationproject.entity.Depot;
import com.example.vehicleregulationproject.repository.DepotRepository;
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
    public Depot save(Depot depot) {
        return depotRepository.save(depot);
    }

    public List<Depot> findAll() {
        return depotRepository.findAll();
    }

    public Optional<Depot> findById(Long id) {
        return depotRepository.findById(id);
    }

    public Optional<Depot> findByName(String name) {
        return depotRepository.findByName(name);
    }

    @Transactional
    public void deleteById(Long id) {
        depotRepository.deleteById(id);
    }
}