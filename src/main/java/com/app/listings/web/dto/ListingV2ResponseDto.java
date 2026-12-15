package com.app.listings.web.dto;

import com.app.listings.domain.entity.Listing;
import java.math.BigDecimal;
import java.time.Instant;

public class ListingV2ResponseDto {
    private Long id; private String title; private String description; private BigDecimal price;
    private com.app.listings.domain.Category category; private Instant creationDate;
    private Boolean negotiable; private Boolean active; private String streetAddress;
    private String city; private String postalCode; private String country; private Double latitude; private Double longitude;

    public static ListingV2ResponseDto from(Listing x, boolean owner) {
        ListingV2ResponseDto d = new ListingV2ResponseDto().withId(x.getId()).withTitle(x.getTitle())
                .withDescription(x.getDescription()).withPrice(x.getPrice()).withCategory(x.getCategory())
                .withCreationDate(x.getCreationDate()).withNegotiable(x.getNegotiable());
        if (owner) d.withActive(x.isActive()).withStreetAddress(x.getStreetAddress()).withCity(x.getCity())
                .withPostalCode(x.getPostalCode()).withCountry(x.getCountry()).withLatitude(x.getLatitude()).withLongitude(x.getLongitude());
        return d;
    }
    public Long getId(){return id;} public ListingV2ResponseDto withId(Long v){id=v;return this;}
    public String getTitle(){return title;} public ListingV2ResponseDto withTitle(String v){title=v;return this;}
    public String getDescription(){return description;} public ListingV2ResponseDto withDescription(String v){description=v;return this;}
    public BigDecimal getPrice(){return price;} public ListingV2ResponseDto withPrice(BigDecimal v){price=v;return this;}
    public com.app.listings.domain.Category getCategory(){return category;} public ListingV2ResponseDto withCategory(com.app.listings.domain.Category v){category=v;return this;}
    public Instant getCreationDate(){return creationDate;} public ListingV2ResponseDto withCreationDate(Instant v){creationDate=v;return this;}
    public Boolean getNegotiable(){return negotiable;} public ListingV2ResponseDto withNegotiable(Boolean v){negotiable=v;return this;}
    public Boolean getActive(){return active;} public ListingV2ResponseDto withActive(Boolean v){active=v;return this;}
    public String getStreetAddress(){return streetAddress;} public ListingV2ResponseDto withStreetAddress(String v){streetAddress=v;return this;}
    public String getCity(){return city;} public ListingV2ResponseDto withCity(String v){city=v;return this;}
    public String getPostalCode(){return postalCode;} public ListingV2ResponseDto withPostalCode(String v){postalCode=v;return this;}
    public String getCountry(){return country;} public ListingV2ResponseDto withCountry(String v){country=v;return this;}
    public Double getLatitude(){return latitude;} public ListingV2ResponseDto withLatitude(Double v){latitude=v;return this;}
    public Double getLongitude(){return longitude;} public ListingV2ResponseDto withLongitude(Double v){longitude=v;return this;}
}
