package sentia.aryamba.clinic_mgmt.config;

import java.util.Set;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.templateresolver.ITemplateResolver;
import org.thymeleaf.templateresolver.StringTemplateResolver;

@Configuration
public class ThymeleafConfig {

    @Bean
    public ITemplateResolver htmlStringTemplateResolver() {
        StringTemplateResolver resolver = new StringTemplateResolver();
        resolver.setOrder(0);
        resolver.setTemplateMode(TemplateMode.HTML);
        resolver.setCacheable(true);
        return resolver;
    }

    @Bean
    public ITemplateResolver textStringTemplateResolver() {
        StringTemplateResolver resolver = new StringTemplateResolver();
        resolver.setOrder(1);
        resolver.setTemplateMode(TemplateMode.TEXT);
        resolver.setCacheable(true);
        return resolver;
    }

    @Bean
    public ITemplateResolver emailTemplateResolver() {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("email-templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode(TemplateMode.HTML);
        resolver.setCharacterEncoding("UTF-8");
        resolver.setOrder(2);
        resolver.setCacheable(false);
        return resolver;
    }

    @Bean
    public SpringTemplateEngine templateEngine() {
        SpringTemplateEngine templateEngine = new SpringTemplateEngine();
        templateEngine.setTemplateResolvers(Set.of(
            htmlStringTemplateResolver(),
            textStringTemplateResolver(),
            emailTemplateResolver()
        ));
        return templateEngine;
    }
}
