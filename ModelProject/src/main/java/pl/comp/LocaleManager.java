package pl.comp;

import java.util.Locale;
import java.util.ResourceBundle;

public class LocaleManager {
    private static Locale currentLocale = Locale.ENGLISH;

    private static ResourceBundle bundle;

    private static ResourceBundle errorBundle;

    private static ResourceBundle authorsBundle =
            ResourceBundle.getBundle("pl.comp.Authors", currentLocale);

    private LocaleManager() {

    }

    public static void setLocale(Locale locale) {
        if (locale != null) {
            currentLocale = locale;
            // UI bundle можна перезавантажувати тільки якщо потрібно для view
            bundle = ResourceBundle.getBundle("i18n.messages", currentLocale);
            errorBundle = ResourceBundle.getBundle("exceptions", currentLocale);
        }
    }

    public static Locale getLocale() {
        return currentLocale;
    }

    public static String getMessage(String key, Object... args) {
        if (bundle == null) { // lazy load
            bundle = ResourceBundle.getBundle("i18n.messages", currentLocale);
        }
        String msg = bundle.getString(key);
        return String.format(msg, args);
    }

    public static String getErrorMessage(String key) {
        if (errorBundle == null) { // lazy load
            errorBundle = ResourceBundle.getBundle("exceptions", currentLocale);
        }
        return errorBundle.getString(key);
    }

    public static String getAuthors() {
        if (authorsBundle == null) {
            try {
                authorsBundle = ResourceBundle.getBundle("pl.comp.Authors_en", currentLocale);
            } catch (Exception e) {
                return "Maksym Lotitskyi, Nazar Kapustynskyi";
            }
        }
        return authorsBundle.getString("authors");
    }
}
