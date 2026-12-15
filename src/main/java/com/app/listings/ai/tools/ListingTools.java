
package com.app.listings.ai.tools;
import com.app.listings.application.service.ListingService;
import com.app.listings.application.service.UserService;
import com.app.listings.web.dto.ListingResponseDto;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import com.app.listings.domain.Category;
import org.springframework.data.domain.PageRequest;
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

    @Tool(
            name = "get_listing",
            description = "Get a listing by its ID. Returns the listing details if the authenticated user is allowed to see it."
    )
    public ListingResponseDto getListing(
            @ToolParam(description = "The ID of the listing to retrieve")
            Long id
    ) {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        Long callerId = userService.findByEmail(authentication.getName()).getId();

        return ListingResponseDto.from(
                listingService.findById(id, callerId)
        );
    }
    @Tool(
            name = "list_listings",
            description = "List available listings. Optionally filter by category and maximum price."
    )
    public List<ListingResponseDto> listListings(
            @ToolParam(description = "Category filter", required = false)
            String category,

            @ToolParam(description = "Maximum price filter", required = false)
            BigDecimal maxPrice
    ) {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        Long callerId = null;

        if (authentication != null && authentication.isAuthenticated()) {
            callerId = userService.findByEmail(authentication.getName()).getId();
        }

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
}
