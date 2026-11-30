package com.example.countrystate.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "states",
       uniqueConstraints = @UniqueConstraint(
           name = "uk_state_country_code",
           columnNames = {"country_id", "code"}),
       indexes = @Index(name = "idx_state_country", columnList = "country_id"))
public class State {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 10)
    private String code;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "country_id", nullable = false)
    private Country country;

    protected State() {}

    public State(String name, String code, Country country) {
        this.name = name;
        this.code = code;
        this.country = country;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getCode() { return code; }
    public Country getCountry() { return country; }
}
