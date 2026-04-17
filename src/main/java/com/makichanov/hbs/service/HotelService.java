package com.makichanov.hbs.service;

import com.makichanov.hbs.dto.HotelBriefResponse;
import com.makichanov.hbs.dto.HotelCreateRequest;
import com.makichanov.hbs.dto.HotelFullResponse;
import com.makichanov.hbs.dto.mapping.HotelMapper;
import com.makichanov.hbs.entity.Amenity;
import com.makichanov.hbs.entity.Hotel;
import com.makichanov.hbs.repository.AmenityRepository;
import com.makichanov.hbs.repository.HotelRepository;
import com.makichanov.hbs.specification.HotelSpecification;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HotelService {

    private final HotelRepository hotelRepository;
    private final AmenityRepository amenityRepository;
    private final HotelMapper hotelMapper;

    public List<HotelBriefResponse> getAllHotels() {
        return hotelMapper.toBriefResponseList(hotelRepository.findAll());
    }

    public HotelFullResponse getHotelById(Long id) {
        Hotel hotel = hotelRepository.findByIdWithAmenities(id)
            .orElseThrow(() -> new EntityNotFoundException("Hotel not found with id: " + id));
        return hotelMapper.toFullResponse(hotel);
    }

    public List<HotelBriefResponse> searchHotels(String name, String brand, String city,
                                                 String country, List<String> amenities) {
        Specification<Hotel> spec = Specification.allOf(
            HotelSpecification.nameContains(name),
            HotelSpecification.brandEquals(brand),
            HotelSpecification.cityEquals(city),
            HotelSpecification.countryEquals(country),
            HotelSpecification.hasAmenities(amenities)
        );
        return hotelMapper.toBriefResponseList(hotelRepository.findAll(spec));
    }

    @Transactional
    public HotelBriefResponse createHotel(HotelCreateRequest request) {
        Hotel hotel = hotelMapper.toEntity(request);
        Hotel saved = hotelRepository.save(hotel);
        return hotelMapper.toBriefResponse(saved);
    }

    @Transactional
    public void addAmenitiesToHotel(Long hotelId, List<String> amenityNames) {
        if (CollectionUtils.isEmpty(amenityNames)) {
            return;
        }

        Hotel hotel = hotelRepository.findById(hotelId)
            .orElseThrow(() -> new EntityNotFoundException("Hotel not found with id: " + hotelId));

        Set<String> uniqueNames = new HashSet<>(amenityNames);

        List<Amenity> existingAmenities = amenityRepository.findByNameIn(uniqueNames);
        Map<String, Amenity> existingMap = existingAmenities.stream()
            .collect(Collectors.toMap(Amenity::getName, Function.identity()));

        Set<Amenity> newAmenitiesToSave = new HashSet<>();
        Set<Amenity> amenitiesToAdd = new HashSet<>();

        for (String name : uniqueNames) {
            Amenity amenity = existingMap.get(name);
            if (amenity == null) {
                amenity = new Amenity(null, name);
                newAmenitiesToSave.add(amenity);
            }
            amenitiesToAdd.add(amenity);
        }

        if (!newAmenitiesToSave.isEmpty()) {
            amenityRepository.saveAll(newAmenitiesToSave);
        }

        hotel.getAmenities().addAll(amenitiesToAdd);
        hotelRepository.save(hotel);
    }
}