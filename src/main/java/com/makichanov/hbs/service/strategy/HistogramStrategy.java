package com.makichanov.hbs.service.strategy;

import java.util.Map;

public interface HistogramStrategy {

    String getParameter();

    Map<String, Long> calculate();
}
