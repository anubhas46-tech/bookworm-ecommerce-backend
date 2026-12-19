package com.capstone.ecommerce.service;

import com.capstone.ecommerce.dto.AddressDTO;
import com.capstone.ecommerce.entity.Address;
import com.capstone.ecommerce.entity.User;
import com.capstone.ecommerce.exception.ResourceNotFoundException;
import com.capstone.ecommerce.repository.AddressRepository;
import com.capstone.ecommerce.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public AddressService(AddressRepository addressRepository, UserRepository userRepository) {
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<AddressDTO> getUserAddresses(Long userId) {
        return addressRepository.findByUserId(userId).stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional
    public AddressDTO addAddress(Long userId, AddressDTO dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (dto.isDefault()) {
            addressRepository.findByUserIdAndIsDefaultTrue(userId)
                    .forEach(addr -> {
                        addr.setDefault(false);
                        addressRepository.save(addr);
                    });
        }

        Address address = new Address(
                user,
                dto.recipientName(),
                dto.streetAddress(),
                dto.city(),
                dto.state(),
                dto.postalCode(),
                dto.country(),
                dto.phone(),
                dto.isDefault()
        );

        Address saved = addressRepository.save(address);
        return toDTO(saved);
    }

    public AddressDTO toDTO(Address a) {
        return new AddressDTO(
                a.getId(),
                a.getRecipientName(),
                a.getStreetAddress(),
                a.getCity(),
                a.getState(),
                a.getPostalCode(),
                a.getCountry(),
                a.getPhone(),
                a.isDefault()
        );
    }
}
