package ru.nsu.fitkulin.xml;

import jakarta.xml.bind.annotation.*;

/**
 * Мета-информация: сколько записей из исходного XML было смержено в эту персону.
 * {@code <meta><sourceEntries>3</sourceEntries></meta>}
 */
@XmlAccessorType(XmlAccessType.FIELD)
public class MetaXml {

    @XmlElement
    public int sourceEntries;

    public MetaXml() {}

    public MetaXml(int sourceEntries) {
        this.sourceEntries = sourceEntries;
    }
}
