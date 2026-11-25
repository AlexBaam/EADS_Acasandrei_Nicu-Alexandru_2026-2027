package com.example.vehicleregulationproject.customer.internal;

import com.example.vehicleregulationproject.customer.CustomerDeletedEvent;
import com.example.vehicleregulationproject.customer.CustomerDtoV1;
import com.example.vehicleregulationproject.customer.CustomerService;
import com.example.vehicleregulationproject.customer.RegisterCustomerRequest;
import com.example.vehicleregulationproject.customer.UpdateCustomerRequest;
import com.example.vehicleregulationproject.identity.Role;
import com.example.vehicleregulationproject.identity.UserAccounts;
import com.example.vehicleregulationproject.identity.UserEntity;
import com.example.vehicleregulationproject.shared.Coordinates;
import com.example.vehicleregulationproject.shared.ResourceNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final UserAccounts userAccounts;          // identity module's public API
    private final ApplicationEventPublisher events;   // Spring's event bus

    public CustomerServiceImpl(CustomerRepository customerRepository,
                               UserAccounts userAccounts,
                               ApplicationEventPublisher events) {
        this.customerRepository = customerRepository;
        this.userAccounts = userAccounts;
        this.events = events;
    }

    @Override
    @Transactional
    public CustomerDtoV1 registerCustomer(RegisterCustomerRequest request) {
        // identity owns accounts: it checks the e-mail is free and hashes the password
        UserEntity user = userAccounts.register(
                request.name(), request.email(), request.password(), Role.CUSTOMER, request.phone());

        CustomerEntity customer = new CustomerEntity(user, request.address(), new Coordinates(0.0, 0.0));
        return mapToDto(customerRepository.save(customer));
    }

    @Override
    public List<CustomerDtoV1> getAllCustomers() {
        return customerRepository.findAll().stream().map(this::mapToDto).toList();
    }

    @Override
    public CustomerDtoV1 getCustomerById(UUID id) {
        return mapToDto(findOrThrow(id));
    }

    @Override
    public CustomerDtoV1 getCustomerByEmail(String email) {
        CustomerEntity customer = customerRepository.findByUserEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with email: " + email));
        return mapToDto(customer);
    }

    @Override
    public boolean exists(UUID id) {
        return customerRepository.existsById(id);
    }

    @Override
    @Transactional
    public CustomerDtoV1 updateCustomer(UUID id, UpdateCustomerRequest request) {
        CustomerEntity customer = findOrThrow(id);

        customer.getUser().setName(request.name());
        customer.getUser().setPhone(request.phone());
        customer.setAddress(request.address());
        customer.setCoordinates(request.coordinates());

        return mapToDto(customerRepository.save(customer));
    }

    @Override
    @Transactional
    public void deleteCustomer(UUID id) {
        CustomerEntity customer = findOrThrow(id);
        customerRepository.delete(customer);

        // Announce the fact. We do NOT call the delivery module: we don't even know it exists.
        // Listeners annotated with @ApplicationModuleListener run after this transaction commits.
        events.publishEvent(new CustomerDeletedEvent(id));
    }

    private CustomerEntity findOrThrow(UUID id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
    }

    private CustomerDtoV1 mapToDto(CustomerEntity customer) {
        return new CustomerDtoV1(
                customer.getId(),
                customer.getUser().getName(),
                customer.getUser().getEmail(),
                customer.getUser().getPhone(),
                customer.getAddress(),
                customer.getCoordinates()
        );
    }
}
