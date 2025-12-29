package sentia.aryamba.clinic_mgmt.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ITemplateResolver;
import org.thymeleaf.templateresolver.StringTemplateResolver;

@Configuration
public class ThymeleafConfig {

    @Bean
    public ITemplateResolver htmlStringTemplateResolver() {
        StringTemplateResolver resolver = new StringTemplateResolver();
        resolver.setOrder(1);
        resolver.setTemplateMode(TemplateMode.HTML);
        resolver.setCacheable(true);
        return resolver;
    }

    @Bean
    public ITemplateResolver textStringTemplateResolver() {
        StringTemplateResolver resolver = new StringTemplateResolver();
        resolver.setOrder(2);
        resolver.setTemplateMode(TemplateMode.TEXT);
        resolver.setCacheable(true);
        return resolver;
    }
}