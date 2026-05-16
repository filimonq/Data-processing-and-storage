package ru.nsu.fitkulin.xml;

import jakarta.xml.bind.annotation.*;

/** Имя персоны: {@code <name><first>…</first><last>…</last></name>} */
@XmlAccessorType(XmlAccessType.FIELD)
public class NameXml {

    @XmlElement(name = "first")
    public String firstName;

    @XmlElement(name = "last")
    public String lastName;

    public NameXml() {}

    public NameXml(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName  = lastName;
    }
}
