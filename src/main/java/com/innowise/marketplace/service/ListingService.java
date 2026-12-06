package com.innowise.marketplace.service;

import com.innowise.marketplace.dto.ListingForm;
import com.innowise.marketplace.dto.ListingSort;
import com.innowise.marketplace.exception.ListingNotFoundException;
import com.innowise.marketplace.model.City;
import com.innowise.marketplace.model.Listing;
import com.innowise.marketplace.model.User;
import com.innowise.marketplace.repository.ListingRepository;
import com.innowise.marketplace.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
public class ListingService {

    private final ListingRepository listingRepository;
    private final UserRepository userRepository;
    private final PhotoStorage photoStorage;

    public ListingService(ListingRepository listingRepository,
                          UserRepository userRepository,
                          PhotoStorage photoStorage) {
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
        this.photoStorage = photoStorage;
    }

    @Transactional
    public Listing create(ListingForm form, String sellerUsername) {
        User seller = userRepository.findByUsername(sellerUsername)
                .orElseThrow(() -> new IllegalStateException("User '" + sellerUsername + "' not found"));
        Listing listing = new Listing(
                form.getTitle().trim(),
                form.getDescription().trim(),
                form.getPrice(),
                form.getCity(),
                seller);

        List<String> savedFiles = new ArrayList<>();
        try {
            for (MultipartFile file : form.getPhotos()) {
                if (!file.isEmpty()) {
                    String fileName = photoStorage.save(file);
                    savedFiles.add(fileName);
                    listing.addPhoto(fileName);
                }
            }
            return listingRepository.save(listing);
        } catch (RuntimeException e) {
            savedFiles.forEach(photoStorage::delete);
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public Listing getById(Long id) {
        return listingRepository.findById(id)
                .orElseThrow(() -> new ListingNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public Page<Listing> search(String query, City city, ListingSort sort, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), size, sort.getSort());
        return listingRepository.search(query.trim(), city, pageable);
    }

    @Transactional(readOnly = true)
    public List<Listing> findBySeller(Long sellerId) {
        return listingRepository.findBySellerIdOrderByCreatedAtDesc(sellerId);
    }
}