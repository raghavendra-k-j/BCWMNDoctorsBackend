package sentia.aryamba.clinic_mgmt.modules.transcriber.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import sentia.aryamba.clinic_mgmt.config.TranscriptionGeminiConfig;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Calculates API usage cost based on Gemini token pricing.
 * <p>
 * Pricing is configured via {@link TranscriptionGeminiConfig} and defaults to
 * Gemini 2.5 Flash rates ($0.30/1M input, $2.50/1M output).
 */
@Component
@RequiredArgsConstructor
public class GeminiCostCalculator {

    private static final int COST_SCALE = 8;

    private final TranscriptionGeminiConfig geminiConfig;

    /**
     * Calculates the total cost for a transcription request.
     *
     * @param promptTokens     Number of input/prompt tokens
     * @param candidatesTokens Number of output/candidates tokens
     * @return Cost in USD, scaled to 8 decimal places
     */
    public BigDecimal calculateCost(long promptTokens, long candidatesTokens) {
        BigDecimal inputCost = BigDecimal.valueOf(promptTokens)
                .multiply(BigDecimal.valueOf(geminiConfig.getInputCostPerMillion()))
                .divide(BigDecimal.valueOf(1_000_000), COST_SCALE, RoundingMode.HALF_UP);

        BigDecimal outputCost = BigDecimal.valueOf(candidatesTokens)
                .multiply(BigDecimal.valueOf(geminiConfig.getOutputCostPerMillion()))
                .divide(BigDecimal.valueOf(1_000_000), COST_SCALE, RoundingMode.HALF_UP);

        return inputCost.add(outputCost);
    }
}
