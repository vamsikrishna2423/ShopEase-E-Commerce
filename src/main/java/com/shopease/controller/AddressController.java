package com.shopease.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.shopease.dto.AddressRequestDTO;
import com.shopease.dto.AddressResponseDTO;
import com.shopease.service.AddressService;
import jakarta.validation.Valid;
@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }
    @PostMapping
    public AddressResponseDTO addAddress(
            @AuthenticationPrincipal Jwt jwt,
           @Valid @RequestBody AddressRequestDTO request) {

        String email = jwt.getSubject();

        return addressService.addAddress(email, request);
    }
    @GetMapping
    public List<AddressResponseDTO> getMyAddresses(
            @AuthenticationPrincipal Jwt jwt) {

        String email = jwt.getSubject();

        return addressService.getMyAddresses(email);
    }
    @PutMapping("/{addressId}")
    public AddressResponseDTO updateAddress(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long addressId,
           @Valid @RequestBody AddressRequestDTO request) {

        String email = jwt.getSubject();

        return addressService.updateAddress(email, addressId, request);
    }
    @DeleteMapping("/{addressId}")
    public String deleteAddress(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long addressId) {

        String email = jwt.getSubject();

        return addressService.deleteAddress(email, addressId);
    }
}