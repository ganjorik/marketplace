package com.innowise.marketplace.repository;

import com.innowise.marketplace.model.City;
import com.innowise.marketplace.model.Listing;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ListingRepository extends JpaRepository<Listing, Long> {

    @Query("""
            select l from Listing l
            where (:city is null or l.city = :city)
              and (:query = ''
                   or lower(l.title) like lower(concat('%', :query, '%'))
                   or lower(l.description) like lower(concat('%', :query, '%')))
            """)
    Page<Listing> search(@Param("query") String query,
                         @Param("city") City city,
                         Pageable pageable);

    List<Listing> findBySellerIdOrderByCreatedAtDesc(Long sellerId);
}