package pl.comp;

import java.util.Locale;
import java.util.ResourceBundle;

public class LocaleManager {
    private static Locale currentLocale = Locale.ENGLISH;

    private static ResourceBundle bundle;

    private LocaleManager() {

    }

    public static void setLocale(Locale locale) {
        if (locale != null) {
            currentLocale = locale;
            bundle = ResourceBundle.getBundle("i18n.messages", currentLocale);
        }
    }

    public static Locale getLocale() {
        return currentLocale;
    }

    public static ResourceBundle getBundle() {
        if (bundle == null) {
            bundle = ResourceBundle.getBundle("i18n.messages", currentLocale);
        }
        return bundle;
    }

    public static String getMessage(String key, Object... args) {
        if (bundle == null) {
            bundle = ResourceBundle.getBundle("i18n.messages", currentLocale);
        }
        String msg = bundle.getString(key);
        return String.format(msg, args);
    }
}
