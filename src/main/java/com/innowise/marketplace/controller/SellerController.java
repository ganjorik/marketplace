package com.innowise.marketplace.controller;

import com.innowise.marketplace.model.User;
import com.innowise.marketplace.service.ListingService;
import com.innowise.marketplace.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.security.Principal;

@Controller
public class SellerController {

    private final UserService userService;
    private final ListingService listingService;

    public SellerController(UserService userService, ListingService listingService) {
        this.userService = userService;
        this.listingService = listingService;
    }

    @GetMapping("/sellers/{id}")
    public String seller(@PathVariable Long id, Model model) {
        User seller = userService.getById(id);
        model.addAttribute("seller", seller);
        model.addAttribute("listings", listingService.findBySeller(seller.getId()));
        return "seller";
    }

    @GetMapping("/me")
    public String me(Principal principal) {
        User me = userService.getByUsername(principal.getName());
        return "redirect:/sellers/" + me.getId();
    }
}