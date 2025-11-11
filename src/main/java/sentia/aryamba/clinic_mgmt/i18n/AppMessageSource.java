package sentia.aryamba.clinic_mgmt.i18n;

import jakarta.validation.constraints.NotNull;
import org.springframework.context.MessageSource;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.context.NoSuchMessageException;

import java.text.MessageFormat;
import java.util.Locale;

public class AppMessageSource implements MessageSource {

    // Overriding getMessage method from MessageSource interface (not implemented yet)
    @Override
    public String getMessage(@NotNull String code, Object[] args, String defaultMessage, @NotNull Locale locale) {
        return defaultMessage != null ? defaultMessage : code;
    }

    @NotNull
    @Override
    public String getMessage(@NotNull String code, Object[] args, @NotNull Locale locale) throws NoSuchMessageException {
        return code;
    }

    @NotNull
    @Override
    public String getMessage(@NotNull MessageSourceResolvable resolvable, @NotNull Locale locale) throws NoSuchMessageException {
        String defaultMessage = resolvable.getDefaultMessage();
        return defaultMessage != null ? defaultMessage : String.join(",", resolvable.getCodes());
    }

    // Method to get a message by Msg object, with support for placeholders
    public String get(Msg msg, Object... args) {
        String val = msg.getValue();
        if (args != null && args.length > 0) {
            return MessageFormat.format(val, args);
        }
        return val;
    }
}
