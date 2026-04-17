package com.makichanov.hbs.dto.mapping;

import com.makichanov.hbs.dto.HotelBriefResponse;
import com.makichanov.hbs.dto.HotelCreateRequest;
import com.makichanov.hbs.dto.HotelFullResponse;
import com.makichanov.hbs.entity.Amenity;
import com.makichanov.hbs.entity.Hotel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface HotelMapper {

    @Mapping(target = "address", expression = "java(hotel.getAddress().toFormattedString())")
    @Mapping(target = "phone", source = "contacts.phone")
    List<HotelBriefResponse> toBriefResponseList(List<Hotel> hotels);

    @Mapping(target = "address", expression = "java(hotel.getAddress().toFormattedString())")
    @Mapping(target = "phone", source = "contacts.phone")
    HotelBriefResponse toBriefResponse(Hotel hotel);

    HotelFullResponse toFullResponse(Hotel hotel);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "amenities", ignore = true)
    Hotel toEntity(HotelCreateRequest request);

    default Set<String> map(Set<Amenity> amenities) {
        if (amenities == null) return new HashSet<>();
        return amenities.stream()
            .map(Amenity::getName)
            .collect(Collectors.toSet());
    }
}
