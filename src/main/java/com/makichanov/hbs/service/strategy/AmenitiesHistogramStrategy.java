package com.makichanov.hbs.service.strategy;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class AmenitiesHistogramStrategy implements HistogramStrategy {

    private final EntityManager entityManager;

    public AmenitiesHistogramStrategy(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public String getParameter() {
        return "amenities";
    }

    @Override
    public Map<String, Long> calculate() {
        List<Object[]> results = entityManager.createQuery(
                "SELECT a.name, COUNT(DISTINCT h) FROM Hotel h JOIN h.amenities a GROUP BY a.name",
                Object[].class)
            .getResultList();
        return results.stream()
            .collect(Collectors.toMap(
                row -> (String) row[0],
                row -> (Long) row[1]
            ));
    }
}
