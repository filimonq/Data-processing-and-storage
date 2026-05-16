package ru.nsu.fitkulin.xml;

import jakarta.xml.bind.annotation.*;
import java.util.*;

/**
 * Родители персоны, разделённые на три группы.
 * <pre>{@code
 * <parents>
 *   <mothers>
 *     <mother ref="P3"/>
 *     <motherName>Mary</motherName>   <!-- если матери нет в файле -->
 *   </mothers>
 *   <fathers>
 *     <father ref="P4"/>
 *     <fatherName>Bob</fatherName>
 *   </fathers>
 *   <otherParents>
 *     <parent ref="P5"/>
 *   </otherParents>
 * </parents>
 * }</pre>
 */
@XmlAccessorType(XmlAccessType.FIELD)
public class ParentsXml {

    @XmlElement(name = "mothers")
    public Mothers mothers = new Mothers();

    @XmlElement(name = "fathers")
    public Fathers fathers = new Fathers();

    @XmlElement(name = "otherParents")
    public OtherParents otherParents = new OtherParents();

    // --- вложенные классы ---

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Mothers {
        @XmlElement(name = "mother")
        public List<PersonRef> mothers = new ArrayList<>();

        /** Имя матери, если нет отдельной записи в файле. */
        @XmlElement(name = "motherName")
        public String motherName;
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Fathers {
        @XmlElement(name = "father")
        public List<PersonRef> fathers = new ArrayList<>();

        @XmlElement(name = "fatherName")
        public String fatherName;
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class OtherParents {
        /** Ссылки на родителей, пол которых неизвестен или не указан явно. */
        @XmlElement(name = "parent")
        public List<PersonRef> parents = new ArrayList<>();
    }
}
