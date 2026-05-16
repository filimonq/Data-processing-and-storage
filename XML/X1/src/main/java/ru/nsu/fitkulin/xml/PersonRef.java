package ru.nsu.fitkulin.xml;

import jakarta.xml.bind.annotation.*;

/**
 * Вспомогательный класс — элемент-ссылка вида {@code <foo ref="P1"/>}.
 *
 * <p>Поле {@code person} помечено {@code @XmlIDREF}: JAXB при сериализации
 * запишет не весь объект PersonXml, а только его {@code id} (строку).
 * При десериализации JAXB сам найдёт PersonXml с таким id и подставит ссылку.</p>
 *
 * <p>Имя XML-элемента задаётся аннотацией {@code @XmlElement} в родительском классе,
 * поэтому этот класс универсален для spouse, mother, son, brother и т.д.</p>
 */
@XmlAccessorType(XmlAccessType.FIELD)
public class PersonRef {

    /**
     * Ссылка на другую персону.
     * @XmlIDREF — JAXB сериализует это поле как значение id целевого PersonXml.
     * @XmlAttribute(name="ref") — в XML будет атрибут ref="P1".
     */
    @XmlIDREF
    @XmlAttribute(name = "ref")
    public PersonXml person;

    public PersonRef() {}

    public PersonRef(PersonXml person) {
        this.person = person;
    }
}
