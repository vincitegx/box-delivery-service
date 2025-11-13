package com.polarisdigitech.test.service;

import com.polarisdigitech.test.dto.*;
import com.polarisdigitech.test.model.Box;
import com.polarisdigitech.test.model.BoxState;
import com.polarisdigitech.test.model.Item;
import com.polarisdigitech.test.repository.BoxRepository;
import com.polarisdigitech.test.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BoxService {

    private final BoxRepository boxRepository;
    private final ItemRepository itemRepository;

    public ApiResponse<BoxResponse> createBox(BoxRequest boxRequest) {
        try {
            if (boxRepository.existsById(boxRequest.getTxref())) {
                return ApiResponse.error("Box with txref " + boxRequest.getTxref() + " already exists");
            }

            Box box = new Box(
                    boxRequest.getTxref(),
                    boxRequest.getWeightLimit(),
                    boxRequest.getBatteryCapacity(),
                    BoxState.IDLE
            );

            Box savedBox = boxRepository.save(box);
            return ApiResponse.success(mapToBoxResponse(savedBox));
        } catch (Exception e) {
            return ApiResponse.error("Failed to create box: " + e.getMessage());
        }
    }

    @Transactional
    public ApiResponse<BoxResponse> loadBoxWithItem(String txref, ItemRequest itemRequest) {
        try {
            Box box = boxRepository.findByTxref(txref)
                    .orElseThrow(() -> new RuntimeException("Box not found with txref: " + txref));

            if (!box.canBeLoaded()) {
                return ApiResponse.error("Box cannot be loaded. Check battery level (min 25%) and state (must be IDLE)");
            }

            if (!box.canAcceptWeight(itemRequest.getWeight())) {
                return ApiResponse.error("Item exceeds box weight limit. Current: " +
                        box.getCurrentWeight() + "gr, Limit: " + box.getWeightLimit() + "gr");
            }

            if (itemRepository.existsByCode(itemRequest.getCode())) {
                return ApiResponse.error("Item with code " + itemRequest.getCode() + " already exists");
            }
            Item item = new Item(
                    itemRequest.getName(),
                    itemRequest.getWeight(),
                    itemRequest.getCode(),
                    box
            );

            box.getItems().add(item);
            box.setState(BoxState.LOADING);
            Box updatedBox = boxRepository.save(box);
            updatedBox.setState(BoxState.LOADED);
            return ApiResponse.success(mapToBoxResponse(updatedBox));
        } catch (Exception e) {
            return ApiResponse.error("Failed to load item: " + e.getMessage());
        }
    }

    public ApiResponse<List<ItemResponse>> getLoadedItems(String txref) {
        try {
            if (!boxRepository.existsById(txref)) {
                return ApiResponse.error("Box not found with txref: " + txref);
            }

            List<Item> items = itemRepository.findByBoxTxref(txref);
            List<ItemResponse> itemResponses = items.stream()
                    .map(this::mapToItemResponse)
                    .collect(Collectors.toList());

            return ApiResponse.success(itemResponses);
        } catch (Exception e) {
            return ApiResponse.error("Failed to retrieve items: " + e.getMessage());
        }
    }

    public ApiResponse<List<BoxResponse>> getAvailableBoxesForLoading() {
        try {
            List<Box> availableBoxes = boxRepository.findAvailableBoxesForLoading();
            List<BoxResponse> boxResponses = availableBoxes.stream()
                    .map(this::mapToBoxResponse)
                    .collect(Collectors.toList());

            return ApiResponse.success(boxResponses);
        } catch (Exception e) {
            return ApiResponse.error("Failed to retrieve available boxes: " + e.getMessage());
        }
    }

    public ApiResponse<Integer> getBatteryLevel(String txref) {
        try {
            Box box = boxRepository.findByTxref(txref)
                    .orElseThrow(() -> new RuntimeException("Box not found with txref: " + txref));

            return ApiResponse.success(box.getBatteryCapacity());
        } catch (Exception e) {
            return ApiResponse.error("Failed to retrieve battery level: " + e.getMessage());
        }
    }

    public ApiResponse<BoxResponse> getBox(String txref) {
        try {
            Box box = boxRepository.findByTxref(txref)
                    .orElseThrow(() -> new RuntimeException("Box not found with txref: " + txref));
            BoxResponse boxResponse = mapToBoxResponse(box);
            return ApiResponse.success(boxResponse);
        } catch (Exception e) {
            return ApiResponse.error("Failed to retrieve box: " + e.getMessage());
        }
    }

    private BoxResponse mapToBoxResponse(Box box) {
        return new BoxResponse(
                box.getTxref(),
                box.getWeightLimit(),
                box.getBatteryCapacity(),
                box.getState().name(),
                box.getCurrentWeight(),
                box.getItems().stream().map(this::mapToItemResponse).toList()
        );
    }

    private ItemResponse mapToItemResponse(Item item) {
        return new ItemResponse(
                item.getId(),
                item.getName(),
                item.getWeight(),
                item.getCode()
        );
    }
}
