package net.chaimae.customerservice.dto;

public record CustomerRequest(
        String name,
        String address,
        String email,
        String phone
) {}