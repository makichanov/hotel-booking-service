package com.makichanov.hbs.service.strategy;

import com.makichanov.hbs.entity.Hotel;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Component;

@Component
public class BrandHistogramStrategy extends AbstractHotelHistogramStrategy {

    public BrandHistogramStrategy(EntityManager entityManager) {
        super(entityManager);
    }

    @Override
    public String getParameter() {
        return "brand";
    }

    @Override
    protected Path<String> getGroupByPath(Root<Hotel> root) {
        return root.get("brand");
    }
}
