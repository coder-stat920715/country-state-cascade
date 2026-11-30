package com.example.countrystate.service;

import com.example.countrystate.dto.*;
import com.example.countrystate.entity.*;
import com.example.countrystate.exception.ResourceNotFoundException;
import com.example.countrystate.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class CountryStateService {
    private final CountryRepository countryRepository;
    private final StateRepository stateRepository;
    private final CustomerAddressRepository addressRepository;

    public CountryStateService(CountryRepository countryRepository,
                               StateRepository stateRepository,
                               CustomerAddressRepository addressRepository) {
        this.countryRepository = countryRepository;
        this.stateRepository = stateRepository;
        this.addressRepository = addressRepository;
    }

    @Transactional(readOnly = true)
    public List<CountryResponse> getCountries() {
        return countryRepository.findAll().stream()
            .sorted((a, b) -> a.getName().compareToIgnoreCase(b.getName()))
            .map(c -> new CountryResponse(c.getId(), c.getName(), c.getCode()))
            .toList();
    }

    @Transactional(readOnly = true)
    public List<StateResponse> getStates(Long countryId) {
        if (!countryRepository.existsById(countryId)) {
            throw new ResourceNotFoundException("Country not found: " + countryId);
        }
        return stateRepository.findByCountryIdOrderByNameAsc(countryId).stream()
            .map(s -> new StateResponse(s.getId(), s.getName(), s.getCode()))
            .toList();
    }

    @Transactional
    public Long saveAddress(AddressRequest request) {
        Country country = countryRepository.findById(request.countryId())
            .orElseThrow(() -> new ResourceNotFoundException("Country not found"));

        State state = stateRepository.findByIdAndCountryId(
                request.stateId(), request.countryId())
            .orElseThrow(() -> new IllegalArgumentException(
                "Selected state does not belong to selected country"));

        return addressRepository.save(new CustomerAddress(
            request.customerName(), request.addressLine(), country, state
        )).getId();
    }
}
