package com.innowise.marketplace.controller;

import com.innowise.marketplace.dto.ListingForm;
import com.innowise.marketplace.exception.InvalidPhotoException;
import com.innowise.marketplace.model.City;
import com.innowise.marketplace.model.Listing;
import com.innowise.marketplace.service.ListingService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;

@Controller
@RequestMapping("/listings")
public class ListingController {

    private final ListingService listingService;

    public ListingController(ListingService listingService) {
        this.listingService = listingService;
    }

    @ModelAttribute("cities")
    public City[] cities() {
        return City.values();
    }

    @GetMapping("/new")
    public String newListingForm(Model model) {
        model.addAttribute("form", new ListingForm());
        return "listing-form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("form") ListingForm form,
                         BindingResult errors,
                         Principal principal) {
        if (errors.hasErrors()) {
            return "listing-form";
        }
        try {
            Listing listing = listingService.create(form, principal.getName());
            return "redirect:/listings/" + listing.getId();
        } catch (InvalidPhotoException e) {
            errors.rejectValue("photos", "invalid", e.getMessage());
            return "listing-form";
        }
    }

    @GetMapping("/{id}")
    public String show(@PathVariable Long id, Model model) {
        model.addAttribute("listing", listingService.getById(id));
        return "listing";
    }
}