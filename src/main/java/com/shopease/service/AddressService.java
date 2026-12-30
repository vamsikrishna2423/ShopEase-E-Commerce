package com.shopease.service;

import java.util.List;

import com.shopease.dto.AddressRequestDTO;
import com.shopease.dto.AddressResponseDTO;

public interface AddressService {

    AddressResponseDTO addAddress(String email, AddressRequestDTO request);

    List<AddressResponseDTO> getMyAddresses(String email);

    AddressResponseDTO updateAddress(String email, Long addressId, AddressRequestDTO request);

    String deleteAddress(String email, Long addressId);
}