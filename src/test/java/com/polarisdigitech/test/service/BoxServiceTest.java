package com.polarisdigitech.test.service;

import com.polarisdigitech.test.dto.BoxRequest;
import com.polarisdigitech.test.dto.ItemRequest;
import com.polarisdigitech.test.model.Box;
import com.polarisdigitech.test.model.BoxState;
import com.polarisdigitech.test.repository.BoxRepository;
import com.polarisdigitech.test.repository.ItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BoxServiceTest {

    @Mock
    private BoxRepository boxRepository;

    @Mock
    private ItemRepository itemRepository;

    @InjectMocks
    private BoxService boxService;

    private BoxRequest validBoxRequest;
    private ItemRequest validItemRequest;

    @BeforeEach
    void setUp() {
        validBoxRequest = new BoxRequest();
        validBoxRequest.setTxref("TEST001");
        validBoxRequest.setWeightLimit(500);
        validBoxRequest.setBatteryCapacity(100);

        validItemRequest = new ItemRequest();
        validItemRequest.setName("Test_Item-1");
        validItemRequest.setWeight(100);
        validItemRequest.setCode("ITEM_001");
    }

    @Test
    void createBox_Success() {
        when(boxRepository.existsById("TEST001")).thenReturn(false);
        when(boxRepository.save(any(Box.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = boxService.createBox(validBoxRequest);

        assertTrue(response.isSuccess());
        assertEquals("TEST001", response.getData().getTxref());
    }

    @Test
    void createBox_AlreadyExists() {
        when(boxRepository.existsById("TEST001")).thenReturn(true);

        var response = boxService.createBox(validBoxRequest);

        assertFalse(response.isSuccess());
        assertTrue(response.getMessage().contains("already exists"));
    }

    @Test
    void loadBoxWithItem_Success() {
        Box box = new Box("TEST001", 500, 100, BoxState.IDLE);
        when(boxRepository.findByTxref("TEST001")).thenReturn(Optional.of(box));
        when(itemRepository.existsByCode("ITEM_001")).thenReturn(false);
        when(boxRepository.save(any(Box.class))).thenReturn(box);

        var response = boxService.loadBoxWithItem("TEST001", validItemRequest);

        assertTrue(response.isSuccess());
    }

    @Test
    void loadBoxWithItem_LowBattery() {
        Box box = new Box("TEST001", 500, 20, BoxState.IDLE);
        when(boxRepository.findByTxref("TEST001")).thenReturn(Optional.of(box));

        var response = boxService.loadBoxWithItem("TEST001", validItemRequest);

        assertFalse(response.isSuccess());
        assertTrue(response.getMessage().contains("battery level"));
    }
}