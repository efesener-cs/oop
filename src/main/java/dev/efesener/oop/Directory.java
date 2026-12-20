package dev.efesener.oop;

import java.io.IOException;
import java.util.List;

interface Directory {
    void save(Person person) throws IOException;
    void delete(Person person) throws IOException;
    <T extends Person> List<T> search(Class<T> type, String query);
}
