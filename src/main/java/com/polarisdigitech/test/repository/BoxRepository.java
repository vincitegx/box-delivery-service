package com.polarisdigitech.test.repository;

import com.polarisdigitech.test.model.Box;
import com.polarisdigitech.test.model.BoxState;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BoxRepository extends JpaRepository<Box, String> {

    List<Box> findByStateAndBatteryCapacityGreaterThanEqual(BoxState state, Integer batteryCapacity);

    @Query("SELECT b FROM Box b WHERE b.state = 'IDLE' AND b.batteryCapacity >= 25")
    List<Box> findAvailableBoxesForLoading();

    Optional<Box> findByTxref(String txref);
}