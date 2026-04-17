package com.makichanov.hbs.service.strategy;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class HistogramStrategyRegistry {

    private final Map<String, HistogramStrategy> strategyMap;

    public HistogramStrategyRegistry(List<HistogramStrategy> strategies) {
        this.strategyMap = strategies.stream()
            .collect(Collectors.toMap(
                HistogramStrategy::getParameter,
                Function.identity()
            ));
    }

    public HistogramStrategy getStrategy(String param) {
        HistogramStrategy strategy = strategyMap.get(param.toLowerCase());
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported histogram parameter: " + param);
        }
        return strategy;
    }
}
