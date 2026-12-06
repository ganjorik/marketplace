package com.innowise.marketplace.service;

import com.innowise.marketplace.dto.ListingForm;
import com.innowise.marketplace.exception.InvalidPhotoException;
import com.innowise.marketplace.exception.ListingNotFoundException;
import com.innowise.marketplace.model.City;
import com.innowise.marketplace.model.Listing;
import com.innowise.marketplace.model.Photo;
import com.innowise.marketplace.model.User;
import com.innowise.marketplace.repository.ListingRepository;
import com.innowise.marketplace.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListingServiceTest {

    @Mock
    private ListingRepository listingRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PhotoStorage photoStorage;

    @InjectMocks
    private ListingService listingService;

    private final User seller = new User("denis", "hash", "Денис", null, City.MINSK);

    @Test
    void createSavesListingWithPhotos() {
        MockMultipartFile photo = image("bike.jpg");
        when(userRepository.findByUsername("denis")).thenReturn(Optional.of(seller));
        when(photoStorage.save(photo)).thenReturn("abc.jpg");
        when(listingRepository.save(any(Listing.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Listing listing = listingService.create(form(photo), "denis");

        assertThat(listing.getSeller()).isSameAs(seller);
        assertThat(listing.getPhotos()).extracting(Photo::getFileName).containsExactly("abc.jpg");
    }

    @Test
    void createDeletesSavedPhotosWhenNextPhotoIsInvalid() {
        MockMultipartFile good = image("good.jpg");
        MockMultipartFile bad = new MockMultipartFile("photos", "doc.pdf", "application/pdf", new byte[]{1});
        when(userRepository.findByUsername("denis")).thenReturn(Optional.of(seller));
        when(photoStorage.save(good)).thenReturn("first.jpg");
        when(photoStorage.save(bad)).thenThrow(new InvalidPhotoException("not an image"));

        assertThatThrownBy(() -> listingService.create(form(good, bad), "denis"))
                .isInstanceOf(InvalidPhotoException.class);

        verify(photoStorage).delete("first.jpg");
        verify(listingRepository, never()).save(any());
    }

    @Test
    void getByIdThrowsWhenListingNotFound() {
        when(listingRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> listingService.getById(99L))
                .isInstanceOf(ListingNotFoundException.class);
    }

    private MockMultipartFile image(String name) {
        return new MockMultipartFile("photos", name, "image/jpeg", new byte[]{1, 2, 3});
    }

    private ListingForm form(MultipartFile... photos) {
        ListingForm form = new ListingForm();
        form.setTitle("Велосипед");
        form.setDescription("Почти новый");
        form.setPrice(new BigDecimal("150.00"));
        form.setCity(City.MINSK);
        form.setPhotos(List.of(photos));
        return form;
    }
}