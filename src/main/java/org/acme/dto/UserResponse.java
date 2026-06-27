package org.acme.dto;

public record UserResponse (
    Long id,
    String name,
    String email,

    AddressDTO address
) {}
