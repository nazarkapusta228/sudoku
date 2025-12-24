package pl.comp.resources;

import java.util.ListResourceBundle;

public class Authors_en extends ListResourceBundle {

    @Override
    protected Object[][] getContents() {
        return new Object[][]{
                { "authors", new String[]{ "Maksym Lotitskyi", "Nazar Kapustynskyi" } }
        };
    }
}