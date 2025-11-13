package com.polarisdigitech.test.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BoxRequest {
    @NotBlank(message = "TxRef is required")
    @Size(max = 20, message = "TxRef must be at most 20 characters")
    private String txref;

    @NotNull(message = "Weight limit is required")
    @Max(value = 500, message = "Weight limit cannot exceed 500gr")
    @Min(value = 1, message = "Weight limit must be at least 1gr")
    private Integer weightLimit;

    @NotNull(message = "Battery capacity is required")
    @Min(value = 0, message = "Battery capacity cannot be less than 0%")
    @Max(value = 100, message = "Battery capacity cannot exceed 100%")
    private Integer batteryCapacity;
}
