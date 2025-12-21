package ru.nsu.fitkulin;

import java.util.*;

public class PeopleStore {
    public final Map<String, Person> byId = new LinkedHashMap<>();

    public final Map<String, String> nameToId = new HashMap<>();

    public final List<String> warnings = new ArrayList<>();
    private int syntheticCounter = 1;

    public String nextSyntheticId() {
        return "U" + (syntheticCounter++);
    }
}
