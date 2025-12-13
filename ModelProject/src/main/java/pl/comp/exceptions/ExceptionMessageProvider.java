package pl.comp.exceptions;

import java.util.Locale;
import java.util.ResourceBundle;

public class ExceptionMessageProvider {
    private static Locale locale = Locale.ENGLISH;

    public static void setLocale(Locale newLocale) {
        locale = newLocale;
    }

    public static Locale getLocale() {
        return locale;
    }

    public static String getMessage(String key, Object... args) {
        ResourceBundle bundle = ResourceBundle.getBundle("i18n.exceptions", locale);
        String pattern = bundle.getString(key);
        return String.format(pattern, args);
    }
}
