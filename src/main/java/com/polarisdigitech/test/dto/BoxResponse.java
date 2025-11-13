package com.polarisdigitech.test.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BoxResponse {
    private String txref;
    private Integer weightLimit;
    private Integer batteryCapacity;
    private String state;
    private Integer currentWeight;
    private List<ItemResponse> items;
}
