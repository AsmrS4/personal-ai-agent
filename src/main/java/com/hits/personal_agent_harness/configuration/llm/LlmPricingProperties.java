package com.hits.personal_agent_harness.configuration.llm;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.util.Map;

@ConfigurationProperties(prefix = "llm.pricing")
public record LlmPricingProperties(Map<String, ModelPrice> models) {
    public record ModelPrice(BigDecimal inputUsdPerMillion, BigDecimal outputUsdPerMillion) {}

    public BigDecimal estimate(String model, long inputTokens, long outputTokens) {
        if (models == null || !models.containsKey(model)) return BigDecimal.ZERO;
        ModelPrice price = models.get(model);
        BigDecimal input = price.inputUsdPerMillion() == null
                ? BigDecimal.ZERO : price.inputUsdPerMillion();
        BigDecimal output = price.outputUsdPerMillion() == null
                ? BigDecimal.ZERO : price.outputUsdPerMillion();
        return BigDecimal.valueOf(inputTokens).multiply(input)
                .add(BigDecimal.valueOf(outputTokens).multiply(output))
                .divide(BigDecimal.valueOf(1_000_000), 10, java.math.RoundingMode.HALF_UP);
    }
}
