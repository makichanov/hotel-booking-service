package com.makichanov.hbs.specification;

import com.makichanov.hbs.entity.Amenity;
import com.makichanov.hbs.entity.Hotel;
import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public class HotelSpecification {
    public static Specification<Hotel> nameContains(String name) {
        return (root, query, cb) -> name == null ? null :
            cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
    }

    public static Specification<Hotel> brandEquals(String brand) {
        return (root, query, cb) -> brand == null ? null :
            cb.equal(cb.lower(root.get("brand")), brand.toLowerCase());
    }

    public static Specification<Hotel> cityEquals(String city) {
        return (root, query, cb) -> city == null ? null :
            cb.equal(cb.lower(root.get("address").get("city")), city.toLowerCase());
    }

    public static Specification<Hotel> countryEquals(String country) {
        return (root, query, cb) -> country == null ? null :
            cb.equal(cb.lower(root.get("address").get("country")), country.toLowerCase());
    }

    public static Specification<Hotel> hasAmenities(List<String> amenities) {
        if (amenities == null || amenities.isEmpty()) return null;
        return (root, query, cb) -> {
            query.distinct(true);
            Join<Hotel, Amenity> amenitiesJoin = root.join("amenities");
            return amenitiesJoin.get("name").in(amenities);
        };
    }
}
