package org.acme.entity;

import com.fasterxml.jackson.annotation.JsonAlias;

public record Address(String street, String city, String state,
                      @JsonAlias({"zip", "zipCode"}) String zipCode) {
}
