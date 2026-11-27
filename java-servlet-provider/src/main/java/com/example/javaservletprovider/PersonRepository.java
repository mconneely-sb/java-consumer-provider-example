package com.example.javaservletprovider;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** In-memory store. Provider states replace its contents. */
public class PersonRepository {
    private final List<Person> persons = new CopyOnWriteArrayList<>();

    public void replaceAll(List<Person> newPersons) {
        persons.clear();
        persons.addAll(newPersons);
    }

    public List<Person> search(String lastName, String firstName, Long personNumber) {
        return persons.stream()
            .filter(p -> lastName == null || p.lastName().equalsIgnoreCase(lastName))
            .filter(p -> firstName == null || p.firstName().equalsIgnoreCase(firstName))
            .filter(p -> personNumber == null || p.personNumber() == personNumber)
            .toList();
    }

    /** Fake demo data for running the server locally. */
    public static PersonRepository seeded() {
        PersonRepository r = new PersonRepository();
        r.replaceAll(List.of(
            new Person(1001, "Smith", "John", LocalDate.of(1980, 1, 1)),
            new Person(1002, "Smith", "Jane", LocalDate.of(1985, 5, 5)),
            new Person(1003, "Doe", "Test", LocalDate.of(1990, 9, 9))));
        return r;
    }
}
