package ru.nsu.fitkulin.xml;

import jakarta.xml.bind.annotation.*;
import java.util.*;

/**
 * Братья и сёстры персоны.
 * <pre>{@code
 * <siblings>
 *   <brothers><brother ref="P9"/></brothers>
 *   <sisters><sister ref="P10"/></sisters>
 *   <siblingsUnknown><sibling ref="P11"/></siblingsUnknown>
 *   <siblingsNames><siblingName>Carol</siblingName></siblingsNames>
 * </siblings>
 * }</pre>
 */
@XmlAccessorType(XmlAccessType.FIELD)
public class SiblingsXml {

    @XmlElement(name = "brothers")
    public Brothers brothers = new Brothers();

    @XmlElement(name = "sisters")
    public Sisters sisters = new Sisters();

    @XmlElement(name = "siblingsUnknown")
    public SiblingsUnknown siblingsUnknown = new SiblingsUnknown();

    @XmlElement(name = "siblingsNames")
    public SiblingsNames siblingsNames = new SiblingsNames();

    // --- вложенные классы ---

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Brothers {
        @XmlElement(name = "brother")
        public List<PersonRef> brothers = new ArrayList<>();
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class Sisters {
        @XmlElement(name = "sister")
        public List<PersonRef> sisters = new ArrayList<>();
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class SiblingsUnknown {
        @XmlElement(name = "sibling")
        public List<PersonRef> siblings = new ArrayList<>();
    }

    @XmlAccessorType(XmlAccessType.FIELD)
    public static class SiblingsNames {
        @XmlElement(name = "siblingName")
        public List<String> names = new ArrayList<>();
    }
}
