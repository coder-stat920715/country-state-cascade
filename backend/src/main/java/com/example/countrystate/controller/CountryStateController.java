package com.example.countrystate.controller;

import com.example.countrystate.dto.*;
import com.example.countrystate.service.CountryStateService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "http://localhost:4200")
public class CountryStateController {
    private final CountryStateService service;

    public CountryStateController(CountryStateService service) {
        this.service = service;
    }

    @GetMapping("/countries")
    public ResponseEntity<List<CountryResponse>> getCountries() {
        return ResponseEntity.ok(service.getCountries());
    }

    @GetMapping("/countries/{countryId}/states")
    public ResponseEntity<List<StateResponse>> getStates(@PathVariable Long countryId) {
        return ResponseEntity.ok(service.getStates(countryId));
    }

    @PostMapping("/customer-addresses")
    public ResponseEntity<?> saveAddress(@Valid @RequestBody AddressRequest request) {
        Long id = service.saveAddress(request);
        return ResponseEntity.ok(Map.of(
            "message", "Customer address saved successfully",
            "addressId", id
        ));
    }
}
