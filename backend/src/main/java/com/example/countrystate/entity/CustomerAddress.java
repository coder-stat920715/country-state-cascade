package com.example.countrystate.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "customer_addresses")
public class CustomerAddress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String customerName;

    @Column(nullable = false, length = 250)
    private String addressLine;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "country_id", nullable = false)
    private Country country;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "state_id", nullable = false)
    private State state;

    protected CustomerAddress() {}

    public CustomerAddress(String customerName, String addressLine,
                           Country country, State state) {
        this.customerName = customerName;
        this.addressLine = addressLine;
        this.country = country;
        this.state = state;
    }

    public Long getId() { return id; }
}
