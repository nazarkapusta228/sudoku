package pl.lodz.p;

import java.util.List;

public interface Dao<T> {
    T read(String name);

    void write(String name,T obj);

    List<String> names();
}
