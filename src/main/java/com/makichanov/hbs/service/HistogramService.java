package com.makichanov.hbs.service;

import com.makichanov.hbs.service.strategy.HistogramStrategy;
import com.makichanov.hbs.service.strategy.HistogramStrategyRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class HistogramService {

    private final HistogramStrategyRegistry strategyRegistry;

    public Map<String, Long> getHistogram(String param) {
        HistogramStrategy strategy = strategyRegistry.getStrategy(param);
        return strategy.calculate();
    }
}