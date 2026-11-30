package com.example.countrystate.repository;

import com.example.countrystate.entity.State;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StateRepository extends JpaRepository<State, Long> {
    List<State> findByCountryIdOrderByNameAsc(Long countryId);
    Optional<State> findByIdAndCountryId(Long stateId, Long countryId);
}
