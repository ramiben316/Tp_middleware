package com.app.listings.application.service;

import com.app.listings.domain.Category;
import com.app.listings.domain.entity.Listing;
import com.app.listings.web.dto.ListingRequestDto;
import com.app.listings.web.dto.ListingV2RequestDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;

public interface ListingService {
    Listing create(Long ownerId, ListingRequestDto dto);
    Listing createV2(Long ownerId, ListingV2RequestDto dto);
    Listing findById(Long id, Long requestingUserId);
    Listing update(Long id, Long requestingUserId, ListingRequestDto dto);
    Listing updateV2(Long id, Long requestingUserId, ListingV2RequestDto dto);
    void delete(Long id, Long requestingUserId);
    Page<Listing> list(Long requestingUserId, Category category, BigDecimal maxPrice, Pageable pageable);
}
