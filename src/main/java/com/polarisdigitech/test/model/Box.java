package com.polarisdigitech.test.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "boxes")
public class Box {

    @Id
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

    @Enumerated(EnumType.STRING)
    @NotNull(message = "State is required")
    private BoxState state;

    @OneToMany(mappedBy = "box", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Item> items = new ArrayList<>();

    public Integer getCurrentWeight() {
        return items.stream().mapToInt(Item::getWeight).sum();
    }

    public boolean canAcceptWeight(Integer additionalWeight) {
        return getCurrentWeight() + additionalWeight <= weightLimit;
    }

    public boolean canBeLoaded() {
        return batteryCapacity >= 25 && state == BoxState.IDLE;
    }

    public Box(String txref, Integer weightLimit, Integer batteryCapacity, BoxState state) {
        this.txref = txref;
        this.weightLimit = weightLimit;
        this.batteryCapacity = batteryCapacity;
        this.state = state;
    }
}
