package com.makichanov.hbs.dto;

import lombok.Builder;
import lombok.Data;

import java.util.Set;

@Data
public class HotelFullResponse {

    private Long id;

    private String name;

    private String description;

    private String brand;

    private AddressDto address;

    private ContactDto contacts;

    private ArrivalTimeDto arrivalTime;

    private Set<String> amenities;

    @Data
    @Builder
    public static class AddressDto {
        private Integer houseNumber;

        private String street;

        private String city;

        private String country;

        private String postCode;
    }

    @Data
    @Builder
    public static class ContactDto {
        private String phone;

        private String email;
    }

    @Data
    @Builder
    public static class ArrivalTimeDto {
        private String checkIn;

        private String checkOut;
    }
}
