package ru.nsu.fitkulin;

import java.util.*;

public class PartialPerson {
    public String id;

    public String firstName;
    public String lastName;
    public Gender gender = Gender.UNKNOWN;

    public Integer declaredChildren;

    public final Set<String> spouseIds = new LinkedHashSet<>();
    public final List<String> spouseNames = new ArrayList<>();

    public final Set<String> motherIds = new LinkedHashSet<>();
    public final Set<String> fatherIds = new LinkedHashSet<>();
    public final Set<String> parentIds = new LinkedHashSet<>();
    public final Set<String> parentMarkers = new LinkedHashSet<>();
    public String motherName;
    public String fatherName;

    public final Set<String> childIds = new LinkedHashSet<>();
    public final List<String> childNames = new ArrayList<>();

    public final Set<String> siblingIds = new LinkedHashSet<>();
    public final List<String> siblingNames = new ArrayList<>();
}
