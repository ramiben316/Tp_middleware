
package com.app.listings.ai.tools;

import com.app.listings.application.service.ListingService;
import com.app.listings.application.service.UserService;
import com.app.listings.domain.Category;
import com.app.listings.web.dto.ListingRequestDto;
import com.app.listings.web.dto.ListingResponseDto;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class ListingTools {

    private final ListingService listingService;
    private final UserService userService;

    public ListingTools(ListingService listingService, UserService userService) {
        this.listingService = listingService;
        this.userService = userService;
    }

    @Tool(name = "get_listing", description = "Get a listing by its ID.")
    public ListingResponseDto getListing(
            @ToolParam(description = "The ID of the listing") Long id) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        Long callerId = userService.findByEmail(authentication.getName()).getId();

        return ListingResponseDto.from(listingService.findById(id, callerId));
    }

    @Tool(name = "list_listings", description = "List listings with optional category and maximum price filters.")
    public List<ListingResponseDto> listListings(
            @ToolParam(description = "Category filter", required = false) String category,
            @ToolParam(description = "Maximum price filter", required = false) BigDecimal maxPrice) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        Long callerId = userService.findByEmail(authentication.getName()).getId();

        Category categoryFilter = category == null
                ? null
                : Category.valueOf(category.toUpperCase());

        return listingService.list(
                callerId,
                categoryFilter,
                maxPrice,
                PageRequest.of(0, 20)
        ).map(ListingResponseDto::from).getContent();
    }

    @Tool(name = "change_listing_price", description = "Change the price of a listing owned by the authenticated user.")
    public ListingResponseDto changeListingPrice(
            @ToolParam(description = "The ID of the listing") Long id,
            @ToolParam(description = "The new price, greater than zero") BigDecimal newPrice) {

        if (newPrice == null || newPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw AiErrorMapper.map(
                    new IllegalArgumentException("must be greater than zero"));
        }

        try {
            Authentication authentication =
                    SecurityContextHolder.getContext().getAuthentication();

            Long callerId = userService.findByEmail(authentication.getName()).getId();

            var existing = listingService.findById(id, callerId);

            ListingRequestDto dto = new ListingRequestDto()
                    .withTitle(existing.getTitle())
                    .withDescription(existing.getDescription())
                    .withCategory(existing.getCategory())
                    .withPrice(newPrice);

            return ListingResponseDto.from(
                    listingService.update(id, callerId, dto));

        } catch (Exception e) {
            throw AiErrorMapper.map(e);
        }
    }
}
