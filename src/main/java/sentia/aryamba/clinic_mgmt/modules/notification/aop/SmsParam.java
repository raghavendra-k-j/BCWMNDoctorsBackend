package sentia.aryamba.clinic_mgmt.modules.notification.aop;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface SmsParam {
    /**
     * Position in the SMS template (determines var1, var2, var3, etc.)
     */
    int position();
}
