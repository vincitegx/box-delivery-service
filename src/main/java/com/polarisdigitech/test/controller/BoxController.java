package com.polarisdigitech.test.controller;

import com.polarisdigitech.test.dto.*;
import com.polarisdigitech.test.service.BoxService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/boxes")
@CrossOrigin(origins = "*")
public class BoxController {

    @Autowired
    private BoxService boxService;

    @PostMapping
    public ResponseEntity<ApiResponse<BoxResponse>> createBox(@Valid @RequestBody BoxRequest boxRequest) {
        ApiResponse<BoxResponse> response = boxService.createBox(boxRequest);
        return ResponseEntity.status(response.isSuccess() ? 201 : 400).body(response);
    }

    @PostMapping("/{txref}/items")
    public ResponseEntity<ApiResponse<BoxResponse>> loadBoxWithItem(
            @PathVariable String txref,
            @Valid @RequestBody ItemRequest itemRequest) {
        ApiResponse<BoxResponse> response = boxService.loadBoxWithItem(txref, itemRequest);
        return ResponseEntity.status(response.isSuccess() ? 200 : 400).body(response);
    }

    @GetMapping("/{txref}/items")
    public ResponseEntity<ApiResponse<List<ItemResponse>>> getLoadedItems(@PathVariable String txref) {
        ApiResponse<List<ItemResponse>> response = boxService.getLoadedItems(txref);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<BoxResponse>>> getAvailableBoxesForLoading() {
        ApiResponse<List<BoxResponse>> response = boxService.getAvailableBoxesForLoading();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{txref}/battery")
    public ResponseEntity<ApiResponse<Integer>> getBatteryLevel(@PathVariable String txref) {
        ApiResponse<Integer> response = boxService.getBatteryLevel(txref);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{txref}")
    public ResponseEntity<ApiResponse<BoxResponse>> getBox(@PathVariable String txref) {
        ApiResponse<BoxResponse> response = boxService.getBox(txref);
        return ResponseEntity.ok(response);
    }
}
