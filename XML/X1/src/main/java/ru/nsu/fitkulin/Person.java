package ru.nsu.fitkulin;

import java.util.*;

public class Person {
    public String id;
    public boolean realId;

    public String firstName;
    public String lastName;
    public Gender gender = Gender.UNKNOWN;

    public Integer declaredChildren;
    public int sourceEntries = 0;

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

    public Person(String id, boolean realId) {
        this.id = id;
        this.realId = realId;
    }

    public void mergeFrom(PartialPerson p) {
        sourceEntries++;

        if (p.firstName != null && (firstName == null || firstName.isBlank())) firstName = p.firstName;
        if (p.lastName != null && (lastName == null || lastName.isBlank())) lastName = p.lastName;

        if (gender == Gender.UNKNOWN && p.gender != null && p.gender != Gender.UNKNOWN) gender = p.gender;

        if (declaredChildren == null && p.declaredChildren != null) declaredChildren = p.declaredChildren;

        spouseIds.addAll(p.spouseIds);
        spouseNames.addAll(p.spouseNames);

        motherIds.addAll(p.motherIds);
        fatherIds.addAll(p.fatherIds);
        parentIds.addAll(p.parentIds);
        parentMarkers.addAll(p.parentMarkers);
        if (motherName == null && p.motherName != null) motherName = p.motherName;
        if (fatherName == null && p.fatherName != null) fatherName = p.fatherName;

        childIds.addAll(p.childIds);
        childNames.addAll(p.childNames);

        siblingIds.addAll(p.siblingIds);
        siblingNames.addAll(p.siblingNames);
    }
}
