package sentia.aryamba.clinic_mgmt.modules.notification.aop;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface WhatsappParam {
    /**
     * Position in the WhatsApp template parameters array
     */
    int position();

    /**
     * Parameter type (e.g., "text")
     * Default is "text"
     */
    String type() default "text";
}