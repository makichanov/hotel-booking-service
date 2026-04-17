package com.makichanov.hbs.dto;

import lombok.Data;

@Data
public class HotelBriefResponse {
    private Long id;
    private String name;
    private String description;
    private String address;
    private String phone;
}
