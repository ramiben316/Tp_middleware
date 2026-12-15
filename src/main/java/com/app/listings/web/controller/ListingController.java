package com.app.listings.web.controller;

import com.app.listings.application.service.ListingService;
import com.app.listings.application.service.UserService;
import com.app.listings.domain.Category;
import com.app.listings.domain.entity.Listing;
import com.app.listings.domain.entity.User;
import com.app.listings.web.dto.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.math.BigDecimal;

@RestController @RequestMapping("/listings")
public class ListingController {
    private final ListingService listingService; private final UserService userService;
    public ListingController(ListingService listingService, UserService userService) { this.listingService=listingService; this.userService=userService; }
    private Long callerId(Authentication a) { if(a==null) return null; User u=userService.findByEmail(a.getName()); return u.getId(); }
    private Long requiredOwnerId(Authentication a) { return userService.findByEmail(a.getName()).getId(); }

    @PostMapping(version="1") public ResponseEntity<ListingResponseDto> createV1(@Valid @RequestBody ListingRequestDto request, Authentication auth) {
        Listing x=listingService.create(requiredOwnerId(auth),request);
        var uri=ServletUriComponentsBuilder.fromCurrentRequestUri().path("/{id}").buildAndExpand(x.getId()).toUri();
        return ResponseEntity.created(uri).body(ListingResponseDto.from(x));
    }
    @PostMapping(version="2") public ResponseEntity<ListingV2ResponseDto> createV2(@Valid @RequestBody ListingV2RequestDto request, Authentication auth) {
        Listing x=listingService.createV2(requiredOwnerId(auth),request);
        var uri=ServletUriComponentsBuilder.fromCurrentRequestUri().path("/{id}").buildAndExpand(x.getId()).toUri();
        return ResponseEntity.created(uri).body(ListingV2ResponseDto.from(x,true));
    }
    @GetMapping(version="1") public Page<ListingResponseDto> listV1(@RequestParam(required=false) Category category, @RequestParam(required=false) BigDecimal maxPrice, @PageableDefault(size=20) Pageable pageable, Authentication auth) {
        return listingService.list(callerId(auth),category,maxPrice,pageable).map(ListingResponseDto::from);
    }
    @GetMapping(version="2") public Page<ListingV2ResponseDto> listV2(@RequestParam(required=false) Category category, @RequestParam(required=false) BigDecimal maxPrice, @PageableDefault(size=20) Pageable pageable, Authentication auth) {
        Long id=callerId(auth); return listingService.list(id,category,maxPrice,pageable).map(x -> ListingV2ResponseDto.from(x,id!=null && x.getOwner().getId().equals(id)));
    }
    @GetMapping(value="/{id}",version="1") public ListingResponseDto getV1(@PathVariable Long id, Authentication auth) { return ListingResponseDto.from(listingService.findById(id,callerId(auth))); }
    @GetMapping(value="/{id}",version="2") public ListingV2ResponseDto getV2(@PathVariable Long id, Authentication auth) { Long userId=callerId(auth); Listing x=listingService.findById(id,userId); return ListingV2ResponseDto.from(x,userId!=null && x.getOwner().getId().equals(userId)); }
    @PutMapping(value="/{id}",version="1") public ListingResponseDto updateV1(@PathVariable Long id,@Valid @RequestBody ListingRequestDto request,Authentication auth) { return ListingResponseDto.from(listingService.update(id,requiredOwnerId(auth),request)); }
    @PutMapping(value="/{id}",version="2") public ListingV2ResponseDto updateV2(@PathVariable Long id,@Valid @RequestBody ListingV2RequestDto request,Authentication auth) { Listing x=listingService.updateV2(id,requiredOwnerId(auth),request); return ListingV2ResponseDto.from(x,true); }
    @DeleteMapping(value="/{id}",version="1") @org.springframework.web.bind.annotation.ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
    public void deleteV1(@PathVariable Long id,Authentication auth) { listingService.delete(id,requiredOwnerId(auth)); }
    @DeleteMapping(value="/{id}",version="2") @org.springframework.web.bind.annotation.ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
    public void deleteV2(@PathVariable Long id,Authentication auth) { listingService.delete(id,requiredOwnerId(auth)); }
}
