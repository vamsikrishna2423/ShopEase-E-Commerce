package com.shopease.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.shopease.dto.AddressRequestDTO;
import com.shopease.dto.AddressResponseDTO;
import com.shopease.model.Address;
import com.shopease.model.User;
import com.shopease.repo.AddressRepository;
import com.shopease.repo.UserRepository;

@Service
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public AddressServiceImpl(AddressRepository addressRepository,
                              UserRepository userRepository) {
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
        
    }
    private AddressResponseDTO mapToDTO(Address address) {

        AddressResponseDTO dto = new AddressResponseDTO();

        dto.setId(address.getId());
        dto.setFullName(address.getFullName());
        dto.setPhone(address.getPhone());
        dto.setStreet(address.getStreet());
        dto.setCity(address.getCity());
        dto.setState(address.getState());
        dto.setPostalCode(address.getPostalCode());
        dto.setCountry(address.getCountry());
        dto.setDefaultAddress(address.isDefaultAddress());

        return dto;
    }

    @Override
    public AddressResponseDTO addAddress(String email, AddressRequestDTO request) {

        User user = userRepository.findByEmail(email);

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        // If this is the default address, remove default status from existing addresses
        if (request.isDefaultAddress()) {
            List<Address> addresses = addressRepository.findByUserId(user.getId());

            for (Address existingAddress : addresses) {
                existingAddress.setDefaultAddress(false);
            }

            addressRepository.saveAll(addresses);
        }

        Address address = new Address();

        address.setUser(user);
        address.setFullName(request.getFullName());
        address.setPhone(request.getPhone());
        address.setStreet(request.getStreet());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPostalCode(request.getPostalCode());
        address.setCountry(request.getCountry());
        address.setDefaultAddress(request.isDefaultAddress());

        Address savedAddress = addressRepository.save(address);

        return mapToDTO(savedAddress);
    }

    @Override
    public List<AddressResponseDTO> getMyAddresses(String email) {

        User user = userRepository.findByEmail(email);

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        List<Address> addresses = addressRepository.findByUserId(user.getId());

        return addresses.stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    public AddressResponseDTO updateAddress(String email, Long addressId, AddressRequestDTO request) {

        User user = userRepository.findByEmail(email);

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new RuntimeException("Address not found"));

        // Ensure the address belongs to the logged-in customer
        if (!address.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("You cannot update another user's address");
        }

        // If setting this as default, clear other default addresses
        if (request.isDefaultAddress()) {
            List<Address> addresses = addressRepository.findByUserId(user.getId());

            for (Address existingAddress : addresses) {
                existingAddress.setDefaultAddress(false);
            }

            addressRepository.saveAll(addresses);
        }

        address.setFullName(request.getFullName());
        address.setPhone(request.getPhone());
        address.setStreet(request.getStreet());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPostalCode(request.getPostalCode());
        address.setCountry(request.getCountry());
        address.setDefaultAddress(request.isDefaultAddress());

        Address updatedAddress = addressRepository.save(address);

        return mapToDTO(updatedAddress);
    }

    @Override
    public String deleteAddress(String email, Long addressId) {

        User user = userRepository.findByEmail(email);

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new RuntimeException("Address not found"));

        // Check ownership
        if (!address.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("You cannot delete another user's address");
        }

        addressRepository.delete(address);

        return "Address deleted successfully";
    }
}