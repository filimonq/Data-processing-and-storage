package ru.nsu.fitkulin.xml;

import jakarta.xml.bind.annotation.*;
import java.util.*;

/**
 * Дети персоны, разделённые по полу + имена без ID.
 * <pre>{@code
 * <children declared="3">
 *   <sons><son ref="P6"/></sons>
 *   <daughters><daughter ref="P7"/></daughters>
 *   <childrenUnknown><child ref="P8"/></childrenUnknown>
 *   <childrenNames><childName>Alice</childName></childrenNames>
 * </children>
 * }</pre>
 */
@XmlAccessorType(XmlAccessType.FIELD)
public class ChildrenXml {

    /**
     * Задекларированное число детей из исходного XML.
     * Может отличаться от реального количества (предупреждение в warnings.txt).
     * Атрибут необязателен — не все записи содержали это поле.
     */
    @XmlAttribute(name = "declared")
    public Integer declared;

    @XmlElement(name = "sons")
    public Sons sons = new Sons();

    @XmlElement(name = "daughters")
    public Daughters daughters = new Daughters();

    @XmlElement(name = "childrenUnknown")
    public ChildrenUnknown childrenUnknown = new ChildrenUnknown();

    @XmlElement(name = "childrenNames")
    public ChildrenNames childrenNames = new ChildrenNames();

    // --- вложенные классы ---

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Sons {
        @XmlElement(name = "son")
        public List<PersonRef> sons = new ArrayList<>();
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Daughters {
        @XmlElement(name = "daughter")
        public List<PersonRef> daughters = new ArrayList<>();
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class ChildrenUnknown {
        @XmlElement(name = "child")
        public List<PersonRef> children = new ArrayList<>();
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class ChildrenNames {
        /** Имена детей, которых нет в файле как отдельных персон. */
        @XmlElement(name = "childName")
        public List<String> names = new ArrayList<>();
    }
}
