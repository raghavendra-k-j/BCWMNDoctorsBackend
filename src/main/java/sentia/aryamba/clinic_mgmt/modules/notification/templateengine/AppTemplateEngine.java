package sentia.aryamba.clinic_mgmt.modules.notification.templateengine;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.StringTemplateResolver;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Thymeleaf-based template engine with support for custom [[#include:fragmentName]] directives.
 * Code Review: COMPLETED
 */
@Service
@Validated
public class AppTemplateEngine {

    private static final Pattern INCLUDE_PATTERN = Pattern.compile("\\[\\[#include:([^]]+)]]");

    private final SpringTemplateEngine textTemplateEngine;
    private final SpringTemplateEngine htmlTemplateEngine;

    public AppTemplateEngine() {
        this.textTemplateEngine = buildEngine(TemplateMode.TEXT);
        this.htmlTemplateEngine = buildEngine(TemplateMode.HTML);
    }

    /**
     * Creates a SpringTemplateEngine configured for the specified template mode.
     */
    private static SpringTemplateEngine buildEngine(TemplateMode mode) {
        SpringTemplateEngine engine = new SpringTemplateEngine();
        StringTemplateResolver resolver = new StringTemplateResolver();
        resolver.setTemplateMode(mode);
        engine.setTemplateResolver(resolver);
        return engine;
    }

    /**
     * Processes the input text template, resolving any [[#include:fragmentName]] directives
     * using the provided TemplateFragmentResolver.
     */
    public String processText(@NotBlank String inputText, @NotNull Context context, TemplateFragmentResolver fragmentResolver) {
        String assembled = assembleFragments(inputText, fragmentResolver, new HashSet<>());
        return this.textTemplateEngine.process(assembled, context);
    }

    /**
     * Processes the input HTML template, resolving any [[#include:fragmentName]] directives
     * using the provided TemplateFragmentResolver.
     */
    public String processHtml(@NotBlank String inputHtml, @NotNull Context context, TemplateFragmentResolver fragmentResolver) {
        String assembled = assembleFragments(inputHtml, fragmentResolver, new HashSet<>());
        return this.htmlTemplateEngine.process(assembled, context);
    }

    /**
     * Recursively assembles the template by resolving [[#include:fragmentName]] directives
     * using the provided TemplateFragmentResolver.
     */
    private String assembleFragments(String template, TemplateFragmentResolver resolver, Set<String> visited) {
        Matcher matcher = INCLUDE_PATTERN.matcher(template);
        if (!matcher.find()) {
            return template;
        }

        if (resolver == null) {
            throw new IllegalArgumentException("Template contains [[#include:...]] directives but no TemplateFragmentResolver was provided.");
        }

        matcher.reset();
        StringBuilder result = new StringBuilder();

        while (matcher.find()) {
            String fragmentName = matcher.group(1).trim();

            if (visited.contains(fragmentName)) {
                throw new IllegalStateException(String.format("Circular fragment include detected: '%s' is already being resolved. Include chain: %s", fragmentName, visited));
            }

            String fragmentContent = resolver.resolve(fragmentName);
            if (fragmentContent == null) {
                throw new TemplateFragmentNotFoundException(String.format("No template fragment found for name: '%s'. Ensure the TemplateFragmentResolver can resolve this name.", fragmentName));
            }

            visited.add(fragmentName);
            String resolvedFragment = assembleFragments(fragmentContent, resolver, visited);
            visited.remove(fragmentName);

            matcher.appendReplacement(result, Matcher.quoteReplacement(resolvedFragment));
        }

        matcher.appendTail(result);
        return result.toString();
    }
}