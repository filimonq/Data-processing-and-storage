package ru.nsu.fitkulin.xml;

import jakarta.xml.bind.annotation.*;

/**
 * JAXB-модель одной персоны.
 *
 * <p>Ключевые аннотации:</p>
 * <ul>
 *   <li>{@code @XmlID} на поле {@code id} — говорит JAXB, что это поле является
 *       уникальным идентификатором объекта. В XML станет атрибутом {@code id="P1"}.
 *       Все {@code @XmlIDREF}-поля в других классах будут ссылаться именно на него.</li>
 *   <li>{@code @XmlAttribute} — поле становится XML-атрибутом, а не дочерним элементом.</li>
 *   <li>{@code @XmlElement} — поле становится дочерним XML-элементом.</li>
 * </ul>
 */
@XmlAccessorType(XmlAccessType.FIELD)
public class PersonXml {

    /**
     * Уникальный ID персоны.
     * @XmlID: JAXB регистрирует этот объект по данному ключу,
     * чтобы @XmlIDREF-ссылки из других объектов могли на него указывать.
     */
    @XmlID
    @XmlAttribute(name = "id")
    public String id;

    /**
     * true = id взят из исходного файла (P1, P2…),
     * false = синтетический (U1, U2…), придуман парсером для персон без явного id.
     */
    @XmlAttribute(name = "realId")
    public boolean realId;

    @XmlElement(name = "name")
    public NameXml name;

    /** Значение — "male", "female" или "unknown" (см. схему GenderType). */
    @XmlElement(name = "gender")
    public String gender;

    @XmlElement(name = "spouses")
    public SpousesXml spouses;

    @XmlElement(name = "parents")
    public ParentsXml parents;

    @XmlElement(name = "children")
    public ChildrenXml children;

    @XmlElement(name = "siblings")
    public SiblingsXml siblings;

    @XmlElement(name = "meta")
    public MetaXml meta;

    public PersonXml() {}

    public PersonXml(String id, boolean realId) {
        this.id     = id;
        this.realId = realId;
    }
}
