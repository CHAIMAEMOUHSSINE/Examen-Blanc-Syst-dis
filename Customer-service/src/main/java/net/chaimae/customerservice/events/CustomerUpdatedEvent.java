package net.chaimae.customerservice.events;

public record CustomerUpdatedEvent(
        String id,
        String name,
        String address,
        String email,
        String phone
) {}