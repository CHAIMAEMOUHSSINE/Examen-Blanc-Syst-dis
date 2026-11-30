package net.chaimae.customerservice.query.handlers;

import net.chaimae.customerservice.events.*;
import net.chaimae.customerservice.query.entities.Customer;
import net.chaimae.customerservice.query.repositories.CustomerRepository;
import net.chaimae.customerservice.query.queries.*;

import lombok.RequiredArgsConstructor;

import org.axonframework.eventhandling.EventHandler;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@ProcessingGroup("customer-projection")
public class CustomerProjection {

    private final CustomerRepository customerRepository;

    @EventHandler
    public void on(CustomerCreatedEvent event) {

        Customer customer = Customer.builder()
                .id(event.id())
                .name(event.name())
                .address(event.address())
                .email(event.email())
                .phone(event.phone())
                .build();

        customerRepository.save(customer);
    }

    @EventHandler
    public void on(CustomerUpdatedEvent event) {

        Customer customer = customerRepository
                .findById(event.id())
                .orElseThrow();

        customer.setName(event.name());
        customer.setAddress(event.address());
        customer.setEmail(event.email());
        customer.setPhone(event.phone());

        customerRepository.save(customer);
    }

    @QueryHandler
    public List<Customer> handle(GetAllCustomersQuery query) {

        return customerRepository.findAll();
    }

    @QueryHandler
    public Customer handle(GetCustomerByIdQuery query) {

        return customerRepository.findById(query.id())
                .orElseThrow();
    }
}