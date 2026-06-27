package org.acme.dto;

import com.fasterxml.jackson.annotation.JsonAlias;

public record AddressDTO(
        String street, String city, String state,
        String zipCode
) {
}
