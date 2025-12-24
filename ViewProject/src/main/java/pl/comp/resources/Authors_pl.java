package pl.comp.resources;

import java.util.ListResourceBundle;

public class Authors_pl extends ListResourceBundle {

    @Override
    protected Object[][] getContents() {
        return new Object[][]{
                { "authors", new String[]{ "Nazar Kapustynskyi", "Maksym Lotitskyi" } }
        };
    }
}