package com.innowise.marketplace.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ListingNotFoundException extends RuntimeException {

    public ListingNotFoundException(Long id) {
        super("Listing " + id + " not found");
    }
}