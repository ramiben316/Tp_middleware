package com.app.listings.web.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

public class ListingV2RequestDto extends ListingRequestDto {
    private Boolean negotiable;
    @Size(max = 255) private String streetAddress;
    @Size(max = 100) private String city;
    @Size(max = 20) private String postalCode;
    @Size(max = 100) private String country;
    @DecimalMin("-90.0") @DecimalMax("90.0") private Double latitude;
    @DecimalMin("-180.0") @DecimalMax("180.0") private Double longitude;

    public Boolean getNegotiable() { return negotiable; }
    public ListingV2RequestDto withNegotiable(Boolean v) { negotiable=v; return this; }
    public String getStreetAddress() { return streetAddress; }
    public ListingV2RequestDto withStreetAddress(String v) { streetAddress=v; return this; }
    public String getCity() { return city; }
    public ListingV2RequestDto withCity(String v) { city=v; return this; }
    public String getPostalCode() { return postalCode; }
    public ListingV2RequestDto withPostalCode(String v) { postalCode=v; return this; }
    public String getCountry() { return country; }
    public ListingV2RequestDto withCountry(String v) { country=v; return this; }
    public Double getLatitude() { return latitude; }
    public ListingV2RequestDto withLatitude(Double v) { latitude=v; return this; }
    public Double getLongitude() { return longitude; }
    public ListingV2RequestDto withLongitude(Double v) { longitude=v; return this; }
}
