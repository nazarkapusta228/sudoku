package pl.comp;

import pl.comp.resources.Authors_en;
import pl.comp.resources.Authors_pl;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

public class AppResources {

    private AppResources() {

    }

    public static List<String> getAuthors() {
        Locale locale = LocaleManager.getLocale();

        ResourceBundle bundle;
        if ("pl".equals(locale.getLanguage())) {
            bundle = ResourceBundle.getBundle("pl.comp.resources.Authors", locale, Authors_pl.class.getClassLoader());
        } else {
            bundle = ResourceBundle.getBundle("pl.comp.resources.Authors", locale, Authors_en.class.getClassLoader());
        }

        String[] authorsArray = bundle.getStringArray("authors");
        return Arrays.asList(authorsArray);
    }

    public static Object getAnyResource(String key) {
        Locale locale = LocaleManager.getLocale();

        ResourceBundle bundle;
        if ("pl".equals(locale.getLanguage())) {
            bundle = ResourceBundle.getBundle("pl.comp.resources.Authors", locale, Authors_pl.class.getClassLoader());
        } else {
            bundle = ResourceBundle.getBundle("pl.comp.resources.Authors", locale, Authors_en.class.getClassLoader());
        }

        return bundle.getObject(key);
    }

}
