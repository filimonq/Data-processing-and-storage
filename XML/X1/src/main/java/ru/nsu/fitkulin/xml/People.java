package ru.nsu.fitkulin.xml;

import jakarta.xml.bind.annotation.*;
import java.util.*;

/**
 * Корневой элемент XML-документа {@code <people>}.
 *
 * <p>{@code @XmlRootElement} — говорит JAXB, что этот класс соответствует
 * корневому тегу {@code <people>} в XML.</p>
 */
@XmlRootElement(name = "people")
@XmlAccessorType(XmlAccessType.FIELD)
public class People {

    /** Число уникальных персон — атрибут корневого элемента. */
    @XmlAttribute(name = "uniqueCount")
    public int uniqueCount;

    /** Список всех персон. */
    @XmlElement(name = "person")
    public List<PersonXml> persons = new ArrayList<>();

    public People() {}

    public People(List<PersonXml> persons) {
        this.persons     = persons;
        this.uniqueCount = persons.size();
    }
}
