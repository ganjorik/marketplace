package com.innowise.marketplace.dto;

import org.springframework.data.domain.Sort;

public enum ListingSort {
    NEWEST("Сначала новые", Sort.by(Sort.Direction.DESC, "createdAt", "id")),
    CHEAPEST("Сначала дешёвые", Sort.by(Sort.Direction.ASC, "price", "id")),
    MOST_EXPENSIVE("Сначала дорогие", Sort.by(Sort.Direction.DESC, "price", "id"));

    private final String label;
    private final Sort sort;

    ListingSort(String label, Sort sort) {
        this.label = label;
        this.sort = sort;
    }

    public String getLabel() {
        return label;
    }

    public Sort getSort() {
        return sort;
    }
}