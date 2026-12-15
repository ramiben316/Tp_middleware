package com.app.listings.domain.repository;

import com.app.listings.domain.Category;
import com.app.listings.domain.entity.Listing;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ListingRepository extends JpaRepository<Listing, Long> {
    @Query("select l from Listing l where (l.active = true or (:ownerId is not null and l.owner.id = :ownerId)) and (:category is null or l.category = :category) and (:maxPrice is null or l.price <= :maxPrice)")
    Page<Listing> search(@Param("ownerId") Long ownerId, @Param("category") Category category,
                         @Param("maxPrice") java.math.BigDecimal maxPrice, Pageable pageable);
}
