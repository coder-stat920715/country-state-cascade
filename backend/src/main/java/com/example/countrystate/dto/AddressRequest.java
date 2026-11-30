package com.example.countrystate.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AddressRequest(
    @NotBlank @Size(max = 100) String customerName,
    @NotBlank @Size(max = 250) String addressLine,
    @NotNull Long countryId,
    @NotNull Long stateId
) {}
