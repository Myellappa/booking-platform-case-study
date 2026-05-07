package com.bookingplatform.theatre;

import jakarta.persistence.*;

@Entity
public class Screen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Theatre theatre;

    @Column(nullable = false)
    private String name;

    public Screen(Theatre theatre, String name) {
        this.theatre = theatre;
        this.name = name;
    }

    public Screen() {
    }

    public Long getId() {
        return id;
    }

    public Theatre getTheatre() {
        return theatre;
    }

    public void setTheatre(Theatre theatre) {
        this.theatre = theatre;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
