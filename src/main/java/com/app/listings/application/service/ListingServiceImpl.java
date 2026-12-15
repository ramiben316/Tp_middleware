package com.app.listings.application.service;

import com.app.listings.domain.Category;
import com.app.listings.domain.entity.Listing;
import com.app.listings.domain.entity.User;
import com.app.listings.domain.exception.ResourceNotFoundException;
import com.app.listings.domain.repository.ListingRepository;
import com.app.listings.domain.repository.UserRepository;
import com.app.listings.web.dto.ListingRequestDto;
import com.app.listings.web.dto.ListingV2RequestDto;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service @Transactional
public class ListingServiceImpl implements ListingService {
    private final ListingRepository listingRepository;
    private final UserRepository userRepository;
    private final Counter creations;
    public ListingServiceImpl(ListingRepository listingRepository, UserRepository userRepository, MeterRegistry registry) {
        this.listingRepository=listingRepository; this.userRepository=userRepository;
        this.creations=Counter.builder("listings.creations").description("Successful listing creations").register(registry);
    }
    @Override public Listing create(Long ownerId, ListingRequestDto dto) {
        User owner=userRepository.getReferenceById(ownerId);
        Listing saved=listingRepository.save(new Listing().withTitle(dto.getTitle()).withDescription(dto.getDescription())
                .withPrice(dto.getPrice()).withCategory(dto.getCategory()).withOwner(owner)
                .withCreationDate(Instant.now().truncatedTo(ChronoUnit.MICROS)).withActive(true));
        creations.increment(); return saved;
    }
    @Override public Listing createV2(Long ownerId, ListingV2RequestDto dto) {
        Listing x=create(ownerId,dto);
        applyV2(x,dto,true); Listing saved=listingRepository.save(x);
        return saved;
    }
    private void applyV2(Listing x, ListingV2RequestDto d, boolean creating) {
        if(d.getNegotiable()!=null) x.withNegotiable(d.getNegotiable());
        if(d.getStreetAddress()!=null) x.withStreetAddress(d.getStreetAddress());
        if(d.getCity()!=null) x.withCity(d.getCity());
        if(d.getPostalCode()!=null) x.withPostalCode(d.getPostalCode());
        if(d.getCountry()!=null) x.withCountry(d.getCountry());
        if(d.getLatitude()!=null) x.withLatitude(d.getLatitude());
        if(d.getLongitude()!=null) x.withLongitude(d.getLongitude());
    }
    @Override @Transactional(readOnly=true) public Listing findById(Long id, Long callerId) {
        Listing x=listingRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Listing " + id + " not found"));
        if(!x.isActive() && (callerId==null || !x.getOwner().getId().equals(callerId)))
            throw new ResourceNotFoundException("Listing " + id + " not found");
        return x;
    }
    private Listing ownedListing(Long id, Long callerId) {
        Listing x=findById(id,callerId);
        if(callerId==null || !x.getOwner().getId().equals(callerId)) throw new AccessDeniedException("You do not own listing " + id);
        return x;
    }
    @Override public Listing update(Long id, Long callerId, ListingRequestDto dto) {
        Listing x=ownedListing(id,callerId).withTitle(dto.getTitle()).withDescription(dto.getDescription())
                .withPrice(dto.getPrice()).withCategory(dto.getCategory());
        if(dto.getActive()!=null) x.withActive(dto.getActive());
        return listingRepository.save(x);
    }
    @Override public Listing updateV2(Long id, Long callerId, ListingV2RequestDto dto) {
        Listing x=update(id,callerId,dto);
        applyV2(x,dto,false);
        return listingRepository.save(x);
    }
    @Override public void delete(Long id, Long callerId) { listingRepository.delete(ownedListing(id,callerId)); }
    @Override @Transactional(readOnly=true) public Page<Listing> list(Long callerId, Category category, BigDecimal maxPrice, Pageable pageable) {
        return listingRepository.search(callerId,category,maxPrice,pageable);
    }
}
