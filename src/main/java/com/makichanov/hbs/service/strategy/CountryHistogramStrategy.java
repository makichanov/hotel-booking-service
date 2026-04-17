package com.makichanov.hbs.service.strategy;

import com.makichanov.hbs.entity.Hotel;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Component;

@Component
public class CountryHistogramStrategy extends AbstractHotelHistogramStrategy {

    public CountryHistogramStrategy(EntityManager entityManager) {
        super(entityManager);
    }

    @Override
    public String getParameter() {
        return "country";
    }

    @Override
    protected Path<String> getGroupByPath(Root<Hotel> root) {
        return root.get("address").get("country");
    }
}
