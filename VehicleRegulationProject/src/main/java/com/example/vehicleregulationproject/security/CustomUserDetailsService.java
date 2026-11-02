package com.example.vehicleregulationproject.security;

import com.example.vehicleregulationproject.domain.customer.CustomerEntity;
import com.example.vehicleregulationproject.domain.customer.CustomerRepository;
import com.example.vehicleregulationproject.domain.driver.DriverEntity;
import com.example.vehicleregulationproject.domain.driver.DriverRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final CustomerRepository customerRepository;
    private final DriverRepository driverRepository;

    public CustomUserDetailsService(CustomerRepository customerRepository, DriverRepository driverRepository) {
        this.customerRepository = customerRepository;
        this.driverRepository = driverRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Optional<CustomerEntity> customer = customerRepository.findByEmail(email);
        if (customer.isPresent()) {
            return new SecurityUser(customer.get());
        }

        Optional<DriverEntity> driver = driverRepository.findByEmail(email);
        if (driver.isPresent()) {
            return new SecurityUser(driver.get());
        }

        throw new UsernameNotFoundException("User not found with email: " + email);
    }
}