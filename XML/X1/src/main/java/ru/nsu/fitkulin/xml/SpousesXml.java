package ru.nsu.fitkulin.xml;

import jakarta.xml.bind.annotation.*;
import java.util.*;

/**
 * Супруги персоны.
 * <pre>{@code
 * <spouses>
 *   <spouse ref="P2"/>          <!-- ссылка на PersonXml с id="P2" -->
 *   <spouseName>Jane</spouseName> <!-- имя, если нет отдельной записи -->
 * </spouses>
 * }</pre>
 */
@XmlAccessorType(XmlAccessType.FIELD)
public class SpousesXml {

    /** Супруги, которые есть в файле как отдельные персоны (IDREF-ссылки). */
    @XmlElement(name = "spouse")
    public List<PersonRef> spouses = new ArrayList<>();

    /** Имена супругов, которых нет в файле. */
    @XmlElement(name = "spouseName")
    public List<String> spouseNames = new ArrayList<>();
}
