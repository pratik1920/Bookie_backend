package com.bookswap.controller;

import com.bookswap.dto.listing.BookListingResponse;
import com.bookswap.dto.review.ReviewResponse;
import com.bookswap.dto.seller.SellerResponse;
import com.bookswap.service.SellerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/sellers")
@RequiredArgsConstructor
@Tag(name = "Sellers", description = "Seller profiles and their listings/reviews")
public class SellerController {

    private final SellerService sellerService;

    @GetMapping("/{id}")
    @Operation(summary = "Get seller public profile")
    public ResponseEntity<SellerResponse> getSellerProfile(@PathVariable UUID id) {
        return ResponseEntity.ok(sellerService.getSellerProfile(id));
    }

    @GetMapping("/{id}/listings")
    @Operation(summary = "Get active listings for a seller (paginated)")
    public ResponseEntity<Page<BookListingResponse>> getSellerListings(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ResponseEntity.ok(sellerService.getSellerListings(
            id, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "postedDate"))));
    }

    @GetMapping("/{id}/reviews")
    @Operation(summary = "Get reviews for a seller (paginated)")
    public ResponseEntity<Page<ReviewResponse>> getSellerReviews(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(sellerService.getSellerReviews(
            id, PageRequest.of(page, size)));
    }
}

