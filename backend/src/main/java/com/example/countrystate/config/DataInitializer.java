package com.example.countrystate.config;

import com.example.countrystate.entity.Country;
import com.example.countrystate.entity.State;
import com.example.countrystate.repository.CountryRepository;
import com.example.countrystate.repository.StateRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner loadData(CountryRepository countries, StateRepository states) {
        return args -> {
            if (countries.count() > 0) return;

            Country india = countries.save(new Country("India", "IN"));
            Country usa = countries.save(new Country("United States", "US"));
            Country uk = countries.save(new Country("United Kingdom", "GB"));
            Country australia = countries.save(new Country("Australia", "AU"));

            add(states, india, new String[][] {
                {"Andhra Pradesh","AP"}, {"Delhi","DL"}, {"Gujarat","GJ"},
                {"Karnataka","KA"}, {"Kerala","KL"}, {"Maharashtra","MH"},
                {"Tamil Nadu","TN"}, {"Telangana","TS"}, {"West Bengal","WB"}
            });
            add(states, usa, new String[][] {
                {"California","CA"}, {"Florida","FL"}, {"New York","NY"}, {"Texas","TX"}
            });
            add(states, uk, new String[][] {
                {"England","ENG"}, {"Northern Ireland","NIR"},
                {"Scotland","SCT"}, {"Wales","WLS"}
            });
            add(states, australia, new String[][] {
                {"New South Wales","NSW"}, {"Queensland","QLD"},
                {"Victoria","VIC"}, {"Western Australia","WA"}
            });
        };
    }

    private void add(StateRepository repository, Country country, String[][] values) {
        for (String[] value : values) {
            repository.save(new State(value[0], value[1], country));
        }
    }
}
