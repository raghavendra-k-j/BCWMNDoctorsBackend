package sentia.aryamba.clinic_mgmt.modules.transcriber.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Super flexible JSON extractor for AI model responses.
 * <p>
 * Handles various malformed JSON scenarios commonly produced by AI models:
 * <ul>
 *   <li>JSON wrapped in markdown code blocks (```json ... ``` or ``` ... ```)</li>
 *   <li>JSON with leading/trailing text or explanations</li>
 *   <li>JSON with BOM (Byte Order Mark) characters</li>
 *   <li>JSON with control characters or unicode issues</li>
 *   <li>Multiple JSON objects in response (extracts first valid one)</li>
 *   <li>JSON with trailing commas</li>
 *   <li>JSON with single quotes instead of double quotes</li>
 *   <li>Partial JSON responses</li>
 * </ul>
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class ModelJsonExtractor {

    private final ObjectMapper objectMapper;

    // Patterns for extracting JSON from various formats
    private static final Pattern MARKDOWN_JSON_BLOCK = Pattern.compile(
            "```(?:json)?\\s*\\n?([\\s\\S]*?)\\n?```",
            Pattern.MULTILINE
    );

    private static final Pattern JSON_OBJECT_PATTERN = Pattern.compile(
            "\\{(?:[^{}]|\\{(?:[^{}]|\\{[^{}]*\\})*\\})*\\}",
            Pattern.DOTALL
    );

    private static final Pattern JSON_ARRAY_PATTERN = Pattern.compile(
            "\\[(?:[^\\[\\]]|\\[(?:[^\\[\\]]|\\[[^\\[\\]]*\\])*\\])*\\]",
            Pattern.DOTALL
    );

    /**
     * Attempts to extract and parse valid JSON from a raw model response.
     *
     * Strategy order:
     * 1. Parse the response as-is
     * 2. Clean BOM / whitespace artifacts and parse again
     * 3. Extract JSON from markdown code fences
     * 4. Extract the first balanced JSON object
     * 5. Extract the first balanced JSON array
     * 6. Apply targeted fixes for common model formatting mistakes
     *
     * @param rawResponse The raw text response from the AI model
     * @return Optional containing the parsed JsonNode, or empty if extraction fails
     */
    public Optional<JsonNode> extractJson(String rawResponse) {
        if (StringUtils.isBlank(rawResponse)) {
            return Optional.empty();
        }

        String cleaned = rawResponse;

        // Strategy 1: Try direct parsing first (best case)
        Optional<JsonNode> result = tryParse(cleaned);
        if (result.isPresent()) {
            log.debug("JSON extracted via direct parsing");
            return result;
        }

        // Strategy 2: Clean the response and try again
        cleaned = cleanRawResponse(cleaned);
        result = tryParse(cleaned);
        if (result.isPresent()) {
            log.debug("JSON extracted after basic cleaning");
            return result;
        }

        // Strategy 3: Extract from markdown code blocks
        result = extractFromMarkdownBlock(rawResponse);
        if (result.isPresent()) {
            log.debug("JSON extracted from markdown code block");
            return result;
        }

        // Strategy 4: Find JSON object pattern in text
        result = extractFirstJsonObject(cleaned);
        if (result.isPresent()) {
            log.debug("JSON object extracted using pattern matching");
            return result;
        }

        // Strategy 5: Find JSON array pattern in text
        result = extractFirstJsonArray(cleaned);
        if (result.isPresent()) {
            log.debug("JSON array extracted using pattern matching");
            return result;
        }

        // Strategy 6: Try fixing common JSON issues
        result = tryFixAndParse(cleaned);
        if (result.isPresent()) {
            log.debug("JSON extracted after fixing common issues");
            return result;
        }

        log.warn("Failed to extract valid JSON from response");
        return Optional.empty();
    }

    /**
     * Extracts JSON and maps it to a specific type.
     *
     * @param rawResponse The raw text response from the AI model
     * @param targetType  The class to map the JSON to
     * @param <T>         The type parameter
     * @return Optional containing the parsed object, or empty if extraction/mapping fails
     */
    public <T> Optional<T> extractJson(String rawResponse, Class<T> targetType) {
        return extractJson(rawResponse).flatMap(jsonNode -> {
            try {
                T result = objectMapper.treeToValue(jsonNode, targetType);
                return Optional.ofNullable(result);
            } catch (JsonProcessingException e) {
                log.warn("Failed to map JSON to type {}: {}", targetType.getSimpleName(), e.getMessage());
                return Optional.empty();
            }
        });
    }

    /**
     * Extracts JSON with a fallback value if extraction fails.
     *
     * @param rawResponse  The raw text response from the AI model
     * @param fallbackJson The fallback JsonNode to return if extraction fails
     * @return The extracted JsonNode or the fallback value
     */
    public JsonNode extractJsonOrDefault(String rawResponse, JsonNode fallbackJson) {
        return extractJson(rawResponse).orElse(fallbackJson);
    }

    /**
     * Cleans the raw response by removing common problematic characters.
     */
    private String cleanRawResponse(String raw) {
        if (raw == null) {
            return null;
        }

        String cleaned = raw;

        // Remove BOM characters
        cleaned = cleaned.replace("\uFEFF", "");
        cleaned = cleaned.replace("\uFFFE", "");

        // Remove common unicode characters that cause issues
        cleaned = cleaned.replace("\u00A0", " "); // Non-breaking space
        cleaned = cleaned.replace("\u200B", "");  // Zero-width space
        cleaned = cleaned.replace("\u200C", "");  // Zero-width non-joiner
        cleaned = cleaned.replace("\u200D", "");  // Zero-width joiner

        // Trim whitespace
        cleaned = cleaned.trim();

        return cleaned;
    }

    /**
     * Tries to parse JSON directly.
     */
    private Optional<JsonNode> tryParse(String content) {
        if (StringUtils.isBlank(content)) {
            return Optional.empty();
        }

        try {
            JsonNode node = objectMapper.readTree(content);
            if (node != null && !node.isMissingNode()) {
                return Optional.of(node);
            }
        } catch (JsonProcessingException ignored) {
            // Not valid JSON
        }
        return Optional.empty();
    }

    /**
     * Extracts JSON from markdown code blocks.
     */
    private Optional<JsonNode> extractFromMarkdownBlock(String content) {
        if (StringUtils.isBlank(content)) {
            return Optional.empty();
        }

        Matcher matcher = MARKDOWN_JSON_BLOCK.matcher(content);
        while (matcher.find()) {
            String extracted = matcher.group(1).trim();
            Optional<JsonNode> result = tryParse(extracted);
            if (result.isPresent()) {
                return result;
            }
            // Try cleaning and parsing again
            result = tryParse(cleanRawResponse(extracted));
            if (result.isPresent()) {
                return result;
            }
        }
        return Optional.empty();
    }

    /**
     * Extracts the first JSON object from text.
     */
    private Optional<JsonNode> extractFirstJsonObject(String content) {
        if (StringUtils.isBlank(content)) {
            return Optional.empty();
        }

        // First try to find balanced braces
        int start = content.indexOf('{');
        if (start == -1) {
            return Optional.empty();
        }

        int depth = 0;
        int end = -1;
        boolean inString = false;
        char prevChar = 0;

        for (int i = start; i < content.length(); i++) {
            char c = content.charAt(i);

            // Handle string boundaries
            if (c == '"' && prevChar != '\\') {
                inString = !inString;
            }

            if (!inString) {
                if (c == '{') {
                    depth++;
                } else if (c == '}') {
                    depth--;
                    if (depth == 0) {
                        end = i + 1;
                        break;
                    }
                }
            }
            prevChar = c;
        }

        if (end > start) {
            String extracted = content.substring(start, end);
            return tryParse(extracted);
        }

        // Fallback to regex pattern (less accurate for nested objects)
        Matcher matcher = JSON_OBJECT_PATTERN.matcher(content);
        while (matcher.find()) {
            Optional<JsonNode> result = tryParse(matcher.group());
            if (result.isPresent()) {
                return result;
            }
        }
        return Optional.empty();
    }

    /**
     * Extracts the first JSON array from text.
     */
    private Optional<JsonNode> extractFirstJsonArray(String content) {
        if (StringUtils.isBlank(content)) {
            return Optional.empty();
        }

        // First try to find balanced brackets
        int start = content.indexOf('[');
        if (start == -1) {
            return Optional.empty();
        }

        int depth = 0;
        int end = -1;
        boolean inString = false;
        char prevChar = 0;

        for (int i = start; i < content.length(); i++) {
            char c = content.charAt(i);

            // Handle string boundaries
            if (c == '"' && prevChar != '\\') {
                inString = !inString;
            }

            if (!inString) {
                if (c == '[') {
                    depth++;
                } else if (c == ']') {
                    depth--;
                    if (depth == 0) {
                        end = i + 1;
                        break;
                    }
                }
            }
            prevChar = c;
        }

        if (end > start) {
            String extracted = content.substring(start, end);
            return tryParse(extracted);
        }

        // Fallback to regex pattern
        Matcher matcher = JSON_ARRAY_PATTERN.matcher(content);
        while (matcher.find()) {
            Optional<JsonNode> result = tryParse(matcher.group());
            if (result.isPresent()) {
                return result;
            }
        }
        return Optional.empty();
    }

    /**
     * Attempts to fix common JSON issues and parse.
     */
    private Optional<JsonNode> tryFixAndParse(String content) {
        if (StringUtils.isBlank(content)) {
            return Optional.empty();
        }

        String fixed = content;

        // Fix 1: Replace single quotes with double quotes (crude but often works)
        // Only do this if the content doesn't have double quotes
        if (!fixed.contains("\"") && fixed.contains("'")) {
            fixed = fixed.replace("'", "\"");
            Optional<JsonNode> result = tryParse(fixed);
            if (result.isPresent()) {
                return result;
            }
        }

        // Fix 2: Remove trailing commas in objects
        fixed = content.replaceAll(",\\s*}", "}");
        fixed = fixed.replaceAll(",\\s*]", "]");
        Optional<JsonNode> result = tryParse(fixed);
        if (result.isPresent()) {
            return result;
        }

        // Fix 3: Try to extract just the JSON portion if there's explanatory text
        // Look for patterns like "Here's the JSON:" or "Output:"
        String[] prefixPatterns = {
                "(?i)(?:here'?s?\\s+(?:the\\s+)?json\\s*:?\\s*)",
                "(?i)(?:output\\s*:?\\s*)",
                "(?i)(?:response\\s*:?\\s*)",
                "(?i)(?:result\\s*:?\\s*)"
        };

        for (String prefixPattern : prefixPatterns) {
            String afterPrefix = content.replaceFirst(prefixPattern, "").trim();
            if (!afterPrefix.equals(content)) {
                result = tryParse(afterPrefix);
                if (result.isPresent()) {
                    return result;
                }
                // Try extracting object/array from cleaned content
                result = extractFirstJsonObject(afterPrefix);
                if (result.isPresent()) {
                    return result;
                }
                result = extractFirstJsonArray(afterPrefix);
                if (result.isPresent()) {
                    return result;
                }
            }
        }

        return Optional.empty();
    }

    /**
     * Checks if the given string likely contains JSON content.
     *
     * @param content The string to check
     * @return true if the content likely contains JSON
     */
    public boolean likelyContainsJson(String content) {
        if (StringUtils.isBlank(content)) {
            return false;
        }

        String trimmed = content.trim();

        // Check for JSON object or array patterns
        if ((trimmed.startsWith("{") && trimmed.endsWith("}")) ||
            (trimmed.startsWith("[") && trimmed.endsWith("]"))) {
            return true;
        }

        // Check for markdown code blocks with JSON
        if (MARKDOWN_JSON_BLOCK.matcher(content).find()) {
            return true;
        }

        // Check for embedded JSON patterns
        return content.contains("{") && content.contains("}") &&
               (content.contains(":") || content.contains("\""));
    }

    /**
     * Gets the raw text content from a model response, stripping any JSON wrapper if present.
     * Useful when you expect plain text but the model might have wrapped it in JSON.
     *
     * @param rawResponse The raw response from the model
     * @return The extracted text content
     */
    public String extractTextContent(String rawResponse) {
        if (StringUtils.isBlank(rawResponse)) {
            return rawResponse;
        }

        // First try to extract from markdown blocks (for plain text in code blocks)
        Matcher matcher = Pattern.compile("```(?:text)?\\s*\\n?([\\s\\S]*?)\\n?```").matcher(rawResponse);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }

        // If it looks like JSON, try to extract a common text field
        Optional<JsonNode> jsonOpt = extractJson(rawResponse);
        if (jsonOpt.isPresent()) {
            JsonNode json = jsonOpt.get();
            
            // Check common text field names
            String[] textFields = {"text", "content", "message", "response", "output", "result", "transcription"};
            for (String field : textFields) {
                if (json.has(field) && json.get(field).isTextual()) {
                    return json.get(field).asText();
                }
            }
            
            // If it's a simple string node, return its value
            if (json.isTextual()) {
                return json.asText();
            }
        }

        // Return original content cleaned
        return cleanRawResponse(rawResponse);
    }
}
