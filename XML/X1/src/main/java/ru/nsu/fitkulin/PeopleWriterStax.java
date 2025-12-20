package ru.nsu.fitkulin;

import javax.xml.stream.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class PeopleWriterStax {

    public void write(PeopleStore store, Path outPath) throws Exception {
        XMLOutputFactory of = XMLOutputFactory.newFactory();

        try (OutputStream os = new BufferedOutputStream(Files.newOutputStream(outPath), 1 << 20)) {
            XMLStreamWriter w = of.createXMLStreamWriter(new OutputStreamWriter(os, StandardCharsets.UTF_8));

            w.writeStartDocument("UTF-8", "1.0");
            w.writeStartElement("people");
            w.writeAttribute("uniqueCount", String.valueOf(store.byId.size()));

            List<Person> persons = new ArrayList<>(store.byId.values());
            persons.sort(Comparator.comparing(p -> p.id));

            for (Person p : persons) {
                w.writeStartElement("person");
                w.writeAttribute("id", p.id);
                w.writeAttribute("realId", String.valueOf(p.realId));

                writeName(w, p);
                writeGender(w, p);
                writeSpouses(w, p);
                writeParents(w, p);
                writeChildren(w, store, p);
                writeSiblings(w, store, p);

                w.writeStartElement("meta");
                w.writeStartElement("sourceEntries");
                w.writeCharacters(String.valueOf(p.sourceEntries));
                w.writeEndElement();
                w.writeEndElement();

                w.writeEndElement(); // person
            }

            w.writeEndElement(); // people
            w.writeEndDocument();

            w.flush();
            w.close();
        }
    }

    private void writeName(XMLStreamWriter w, Person p) throws XMLStreamException {
        w.writeStartElement("name");
        if (p.firstName != null) {
            w.writeStartElement("first");
            w.writeCharacters(p.firstName);
            w.writeEndElement();
        }
        if (p.lastName != null) {
            w.writeStartElement("last");
            w.writeCharacters(p.lastName);
            w.writeEndElement();
        }
        w.writeEndElement();
    }

    private void writeGender(XMLStreamWriter w, Person p) throws XMLStreamException {
        w.writeStartElement("gender");
        w.writeCharacters(p.gender.name().toLowerCase());
        w.writeEndElement();
    }

    private void writeSpouses(XMLStreamWriter w, Person p) throws XMLStreamException {
        w.writeStartElement("spouses");

        for (String id : p.spouseIds) {
            w.writeEmptyElement("spouse");
            w.writeAttribute("ref", id);
        }
        for (String name : p.spouseNames) {
            w.writeStartElement("spouseName");
            w.writeCharacters(name);
            w.writeEndElement();
        }

        w.writeEndElement();
    }

    private void writeParents(XMLStreamWriter w, Person p) throws XMLStreamException {
        w.writeStartElement("parents");

        w.writeStartElement("mothers");
        for (String id : p.motherIds) { w.writeEmptyElement("mother"); w.writeAttribute("ref", id); }
        if (p.motherName != null) {
            w.writeStartElement("motherName");
            w.writeCharacters(p.motherName);
            w.writeEndElement();
        }
        w.writeEndElement();

        w.writeStartElement("fathers");
        for (String id : p.fatherIds) { w.writeEmptyElement("father"); w.writeAttribute("ref", id); }
        if (p.fatherName != null) {
            w.writeStartElement("fatherName");
            w.writeCharacters(p.fatherName);
            w.writeEndElement();
        }
        w.writeEndElement();

        w.writeStartElement("otherParents");
        for (String id : p.parentIds) { w.writeEmptyElement("parent"); w.writeAttribute("ref", id); }
        for (String mk : p.parentMarkers) { w.writeEmptyElement("parent"); w.writeAttribute("ref", mk); }
        w.writeEndElement();

        w.writeEndElement();
    }

    private void writeChildren(XMLStreamWriter w, PeopleStore store, Person p) throws XMLStreamException {
        w.writeStartElement("children");
        if (p.declaredChildren != null) w.writeAttribute("declared", String.valueOf(p.declaredChildren));

        List<String> sons = new ArrayList<>();
        List<String> daughters = new ArrayList<>();
        List<String> unknown = new ArrayList<>();

        for (String cid : p.childIds) {
            Person c = store.byId.get(cid);
            if (c == null || c.gender == Gender.UNKNOWN) unknown.add(cid);
            else if (c.gender == Gender.MALE) sons.add(cid);
            else daughters.add(cid);
        }

        w.writeStartElement("sons");
        for (String id : sons) { w.writeEmptyElement("son"); w.writeAttribute("ref", id); }
        w.writeEndElement();

        w.writeStartElement("daughters");
        for (String id : daughters) { w.writeEmptyElement("daughter"); w.writeAttribute("ref", id); }
        w.writeEndElement();

        w.writeStartElement("childrenUnknown");
        for (String id : unknown) { w.writeEmptyElement("child"); w.writeAttribute("ref", id); }
        w.writeEndElement();

        w.writeStartElement("childrenNames");
        for (String name : p.childNames) {
            w.writeStartElement("childName");
            w.writeCharacters(name);
            w.writeEndElement();
        }
        w.writeEndElement();

        w.writeEndElement();
    }

    private void writeSiblings(XMLStreamWriter w, PeopleStore store, Person p) throws XMLStreamException {
        w.writeStartElement("siblings");

        List<String> brothers = new ArrayList<>();
        List<String> sisters = new ArrayList<>();
        List<String> unknown = new ArrayList<>();

        for (String sid : p.siblingIds) {
            Person s = store.byId.get(sid);
            if (s == null || s.gender == Gender.UNKNOWN) unknown.add(sid);
            else if (s.gender == Gender.MALE) brothers.add(sid);
            else sisters.add(sid);
        }

        w.writeStartElement("brothers");
        for (String id : brothers) { w.writeEmptyElement("brother"); w.writeAttribute("ref", id); }
        w.writeEndElement();

        w.writeStartElement("sisters");
        for (String id : sisters) { w.writeEmptyElement("sister"); w.writeAttribute("ref", id); }
        w.writeEndElement();

        w.writeStartElement("siblingsUnknown");
        for (String id : unknown) { w.writeEmptyElement("sibling"); w.writeAttribute("ref", id); }
        w.writeEndElement();

        w.writeStartElement("siblingsNames");
        for (String name : p.siblingNames) {
            w.writeStartElement("siblingName");
            w.writeCharacters(name);
            w.writeEndElement();
        }
        w.writeEndElement();

        w.writeEndElement();
    }
}
