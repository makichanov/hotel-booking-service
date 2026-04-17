package com.makichanov.hbs.service.strategy;

import com.makichanov.hbs.entity.Hotel;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public abstract class AbstractHotelHistogramStrategy implements HistogramStrategy {

    protected final EntityManager entityManager;

    protected abstract Path<String> getGroupByPath(Root<Hotel> root);

    @Override
    public Map<String, Long> calculate() {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Object[]> cq = cb.createQuery(Object[].class);
        Root<Hotel> root = cq.from(Hotel.class);

        Path<String> groupByPath = getGroupByPath(root);
        cq.multiselect(groupByPath, cb.count(root));
        cq.groupBy(groupByPath);

        List<Object[]> results = entityManager.createQuery(cq).getResultList();
        Map<String, Long> histogram = new LinkedHashMap<>();
        for (Object[] row : results) {
            histogram.put((String) row[0], (Long) row[1]);
        }
        return histogram;
    }
}
