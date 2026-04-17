package com.makichanov.hbs.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class HotelCreateRequest {
    @NotBlank(message = "Hotel name is required")
    private String name;

    private String description;

    @NotBlank(message = "Brand is required")
    private String brand;

    @NotNull(message = "Address is required")
    @Valid
    private AddressDto address;

    @NotNull(message = "Contacts are required")
    @Valid
    private ContactDto contacts;

    @Valid
    @NotNull(message = "Arrival time is required")
    private ArrivalTimeDto arrivalTime;

    @Data
    @Builder
    public static class AddressDto {
        @NotNull(message = "House number is required")
        private Integer houseNumber;

        @NotBlank(message = "Street is required")
        private String street;

        @NotBlank(message = "City is required")
        private String city;

        @NotBlank(message = "Country is required")
        private String country;

        @NotBlank(message = "Invalid post code format")
        private String postCode;
    }

    @Data
    @Builder
    public static class ContactDto {
        @NotBlank(message = "Phone is required")
        private String phone;

        @Email(message = "Invalid email format")
        private String email;
    }

    @Data
    @Builder
    public static class ArrivalTimeDto {
        @NotBlank(message = "Check in time is required")
        private String checkIn;

        private String checkOut;
    }
}
