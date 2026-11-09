package com.example.vehicleregulationproject.domain.user.customer;

import com.example.vehicleregulationproject.domain.delivery.DeliveryDto;
import com.example.vehicleregulationproject.domain.delivery.DeliveryEntity;
import com.example.vehicleregulationproject.domain.delivery.DeliveryRepository;
import com.example.vehicleregulationproject.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final DeliveryRepository deliveryRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository, DeliveryRepository deliveryRepository) {
        this.customerRepository = customerRepository;
        this.deliveryRepository = deliveryRepository;
    }

    @Override
    public List<CustomerDtoV1> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public CustomerDtoV1 getCustomerById(UUID id) {
        CustomerEntity customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        return mapToDto(customer);
    }

    @Override
    public CustomerDtoV1 getCustomerByEmail(String email) {
        CustomerEntity customer = customerRepository.findByUserEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with email: " + email));
        return mapToDto(customer);
    }

    @Override
    @Transactional
    public CustomerDtoV1 updateCustomer(UUID id, UpdateCustomerRequest request) {
        CustomerEntity customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));

        customer.getUser().setName(request.name());
        customer.getUser().setPhone(request.phone());

        customer.setAddress(request.address());
        customer.setCoordinates(request.coordinates());

        return mapToDto(customerRepository.save(customer));
    }

    @Override
    @Transactional
    public void deleteCustomer(UUID id) {
        if (!customerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Customer not found with id: " + id);
        }
        customerRepository.deleteById(id);
    }

    @Override
    public List<DeliveryDto> searchCustomerDeliveries(UUID customerId, Double minQuantity, Instant fromDate, Instant toDate) {
        getCustomerById(customerId);

        List<DeliveryEntity> deliveries = deliveryRepository.searchDeliveries(customerId, minQuantity, fromDate, toDate);

        return deliveries.stream()
                .map(d -> new DeliveryDto(
                        d.getId(),
                        d.getCustomer().getId(),
                        d.getQuantity(),
                        d.getNotes(),
                        d.getTimestamp()
                ))
                .collect(Collectors.toList());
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