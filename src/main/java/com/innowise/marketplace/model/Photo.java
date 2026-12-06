package com.innowise.marketplace.model;

import jakarta.persistence.*;

@Entity
@Table(name = "photos")
public class Photo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String fileName;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "listing_id", nullable = false)
    private Listing listing;

    protected Photo() {
    }

    Photo(String fileName, Listing listing) {
        this.fileName = fileName;
        this.listing = listing;
    }

    public Long getId() {
        return id;
    }

    public String getFileName() {
        return fileName;
    }
}