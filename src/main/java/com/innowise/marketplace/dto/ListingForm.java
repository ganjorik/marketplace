package com.innowise.marketplace.dto;

import com.innowise.marketplace.model.City;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ListingForm {

    public static final int MAX_PHOTOS = 9;

    @NotBlank(message = "Укажите название")
    @Size(max = 100, message = "Название: не длиннее 100 символов")
    private String title;

    @NotBlank(message = "Добавьте описание")
    @Size(max = 4000, message = "Описание: не длиннее 4000 символов")
    private String description;

    @NotNull(message = "Укажите цену")
    @DecimalMin(value = "0.00", message = "Цена не может быть отрицательной")
    @Digits(integer = 8, fraction = 2, message = "Цена: до 8 цифр и 2 знака после запятой")
    private BigDecimal price;

    @NotNull(message = "Выберите город")
    private City city;

    @Size(max = MAX_PHOTOS, message = "Можно загрузить не больше " + MAX_PHOTOS + " фото")
    private List<MultipartFile> photos = new ArrayList<>();

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public City getCity() {
        return city;
    }

    public void setCity(City city) {
        this.city = city;
    }

    public List<MultipartFile> getPhotos() {
        return photos;
    }

    public void setPhotos(List<MultipartFile> photos) {
        this.photos = photos;
    }
}