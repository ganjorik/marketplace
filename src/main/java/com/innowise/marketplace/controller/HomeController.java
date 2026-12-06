package com.innowise.marketplace.controller;

import com.innowise.marketplace.dto.ListingSort;
import com.innowise.marketplace.model.City;
import com.innowise.marketplace.model.Listing;
import com.innowise.marketplace.service.ListingService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    private static final int PAGE_SIZE = 12;

    private final ListingService listingService;

    public HomeController(ListingService listingService) {
        this.listingService = listingService;
    }

    @GetMapping("/")
    public String home(@RequestParam(defaultValue = "") String q,
                       @RequestParam(required = false) City city,
                       @RequestParam(defaultValue = "NEWEST") ListingSort sort,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        Page<Listing> listings = listingService.search(q, city, sort, page, PAGE_SIZE);
        model.addAttribute("listings", listings);
        model.addAttribute("q", q);
        model.addAttribute("city", city);
        model.addAttribute("sort", sort);
        model.addAttribute("cities", City.values());
        model.addAttribute("sorts", ListingSort.values());
        return "home";
    }
}