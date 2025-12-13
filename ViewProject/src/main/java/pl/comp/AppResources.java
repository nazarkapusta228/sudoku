package pl.comp;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

public class AppResources {

    private static final ResourceBundle bundleEn = ResourceBundle.getBundle("i18n.authors", Locale.ENGLISH);
    private static final ResourceBundle bundlePl = ResourceBundle.getBundle("i18n.authors", new Locale("pl"));

    private AppResources() {

    }

    public static List<String> getAuthors() {

        Locale locale = LocaleManager.getLocale();
        ResourceBundle bundle = locale.getLanguage().equals("pl") ? bundlePl : bundleEn;

        String authorsString = bundle.getString("authors");
        return Arrays.asList(authorsString.split(","));
    }

    public static Object getAnyResource(String key) {

        Locale locale = LocaleManager.getLocale();
        ResourceBundle bundle = locale.getLanguage().equals("pl") ? bundlePl : bundleEn;

        return bundle.getObject(key);
    }
}
