package ru.nsu.fitkulin;

import javax.xml.stream.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Pattern;

public class PeopleParserStax {

    private static final Pattern PID = Pattern.compile("P\\d+");

    public PeopleStore parse(Path xmlPath) throws Exception {
        PeopleStore store = new PeopleStore();

        XMLInputFactory f = XMLInputFactory.newFactory();
        // защита от XXE/DTD
        try { f.setProperty(XMLInputFactory.SUPPORT_DTD, false); } catch (Exception ignored) {}
        try { f.setProperty("javax.xml.stream.isSupportingExternalEntities", false); } catch (Exception ignored) {}

        try (InputStream in = new BufferedInputStream(Files.newInputStream(xmlPath), 1 << 20)) {
            XMLStreamReader r = f.createXMLStreamReader(in);

            while (r.hasNext()) {
                int e = r.next();
                if (e == XMLStreamConstants.START_ELEMENT && "person".equals(r.getLocalName())) {
                    PartialPerson p = readOnePerson(r);
                    upsert(store, p);
                }
            }
            r.close();
        }

        postProcess(store);
        validate(store);
        return store;
    }

    private PartialPerson readOnePerson(XMLStreamReader r) throws XMLStreamException {
        PartialPerson p = new PartialPerson();
        p.id = attr(r, "id");

        boolean inFullname = false;

        while (r.hasNext()) {
            int e = r.next();

            if (e == XMLStreamConstants.START_ELEMENT) {
                String tag = r.getLocalName();

                if ("fullname".equals(tag) || "name".equals(tag)) { inFullname = true; continue; }

                // ===== gender: <gender>F</gender> или <gender value="female"/> =====
                if ("gender".equals(tag)) {
                    String v = attrAny(r, "value", "val");
                    if (v == null) v = readText(r);
                    p.gender = Gender.from(v);
                    continue;
                }

                // ===== children-number =====
                if ("children-number".equals(tag) || "children_count".equals(tag) || "childrenCount".equals(tag)) {
                    String v = attrAny(r, "value", "val");
                    if (v == null) v = readText(r);
                    p.declaredChildren = tryParseInt(v);
                    continue;
                }

                // ===== first/last names (много вариантов) =====
                if ("firstname".equals(tag) || "given".equals(tag) || (inFullname && "first".equals(tag))) {
                    p.firstName = normName(readText(r));
                    continue;
                }
                if ("lastname".equals(tag) || "familyName".equals(tag) || (inFullname && ("family".equals(tag) || "last".equals(tag)))) {
                    p.lastName = normName(readText(r));
                    continue;
                }
                if ("surname".equals(tag) || "family".equals(tag)) {
                    String v = attrAny(r, "value", "val");
                    if (v == null) v = readText(r);
                    p.lastName = normName(v);
                    continue;
                }

                // ===== spouses =====
                if (isAny(tag, "wife", "husband", "spouse")) {
                    String ref = attrAny(r, "value", "val", "ref", "id");
                    if (ref != null) addRefs(p.spouseIds, ref);
                    else {
                        String t = normName(readText(r));
                        if (t != null) p.spouseNames.add(t);
                    }
                    if (ref != null) skipElement(r);
                    continue;
                }

                // ===== parents (структурно) =====
                if ("mother".equals(tag)) {
                    String ref = attrAny(r, "value", "val", "ref", "id");
                    if (ref != null) addRefs(p.motherIds, ref);
                    else p.motherName = normName(readText(r));
                    if (ref != null) skipElement(r);
                    continue;
                }
                if ("father".equals(tag)) {
                    String ref = attrAny(r, "value", "val", "ref", "id");
                    if (ref != null) addRefs(p.fatherIds, ref);
                    else p.fatherName = normName(readText(r));
                    if (ref != null) skipElement(r);
                    continue;
                }
                if ("parent".equals(tag) || "parents".equals(tag)) {
                    String ref = attrAny(r, "value", "val", "ref", "id");
                    if (ref != null) {
                        if ("UNKNOWN".equalsIgnoreCase(ref.trim())) p.parentMarkers.add("UNKNOWN");
                        else addRefs(p.parentIds, ref);
                        skipElement(r);
                    } else {
                        String t = normName(readText(r));
                        if (t != null && t.equalsIgnoreCase("unknown")) p.parentMarkers.add("UNKNOWN");
                    }
                    continue;
                }

                // ===== children =====
                if (isAny(tag, "child", "children", "son", "daughter")) {
                    String ref = attrAny(r, "value", "val", "ref", "id");
                    if (ref != null) addRefs(p.childIds, ref);
                    else {
                        String t = normName(readText(r));
                        if (t != null) p.childNames.add(t);
                    }
                    if (ref != null) skipElement(r);
                    continue;
                }

                // ===== siblings =====
                if (isAny(tag, "siblings", "sibling", "brother", "sister")) {
                    String ref = attrAny(r, "value", "val", "ref", "id");
                    if (ref != null) addRefs(p.siblingIds, ref);
                    else {
                        String t = normName(readText(r));
                        if (t != null) p.siblingNames.add(t);
                    }
                    if (ref != null) skipElement(r);
                    continue;
                }
            }

            if (e == XMLStreamConstants.END_ELEMENT) {
                String tag = r.getLocalName();
                if ("fullname".equals(tag) || "name".equals(tag)) inFullname = false;
                if ("person".equals(tag)) break;
            }
        }

        return p;
    }

    private void upsert(PeopleStore store, PartialPerson p) {
        boolean hasRealId = p.id != null && PID.matcher(p.id.trim()).matches();
        String key;

        if (hasRealId) {
            key = p.id.trim();
        } else {
            String nk = nameKey(p.firstName, p.lastName);
            String mapped = (nk != null) ? store.nameToId.get(nk) : null;
            key = (mapped != null) ? mapped : store.nextSyntheticId();
        }

        Person person = store.byId.get(key);
        if (person == null) {
            person = new Person(key, hasRealId);
            store.byId.put(key, person);
        } else if (hasRealId) {
            person.realId = true;
        }

        person.mergeFrom(p);

        String nk2 = nameKey(person.firstName, person.lastName);
        if (nk2 != null) {
            if (person.realId) store.nameToId.put(nk2, person.id);
            else store.nameToId.putIfAbsent(nk2, person.id);
        }
    }

    private void postProcess(PeopleStore store) {
        // 1) spouses симметрично
        for (Person a : store.byId.values()) {
            for (String bId : a.spouseIds) {
                Person b = store.byId.get(bId);
                if (b != null) b.spouseIds.add(a.id);
            }
        }

        // 2) parent <-> child симметрия
        for (Person child : store.byId.values()) {
            for (String mid : child.motherIds) {
                Person m = store.byId.get(mid);
                if (m != null) m.childIds.add(child.id);
            }
            for (String fid : child.fatherIds) {
                Person f = store.byId.get(fid);
                if (f != null) f.childIds.add(child.id);
            }
            for (String pid : child.parentIds) {
                Person p = store.byId.get(pid);
                if (p != null) p.childIds.add(child.id);
            }
        }

        // 3) siblings симметрия
        for (Person a : store.byId.values()) {
            for (String bId : a.siblingIds) {
                Person b = store.byId.get(bId);
                if (b != null) b.siblingIds.add(a.id);
            }
        }
    }

    private void validate(PeopleStore store) {
        for (Person p : store.byId.values()) {
            if (p.declaredChildren != null) {
                int actual = p.childIds.size() + p.childNames.size();
                if (actual != p.declaredChildren) {
                    store.warnings.add("Children mismatch for " + p.id +
                            ": declared=" + p.declaredChildren + ", actual=" + actual);
                }
            }
        }
    }

    // ===== helpers =====

    private static boolean isAny(String tag, String... names) {
        for (String n : names) if (n.equals(tag)) return true;
        return false;
    }

    private static String attr(XMLStreamReader r, String name) {
        String v = r.getAttributeValue(null, name);
        return (v == null || v.isBlank()) ? null : v;
    }

    private static String attrAny(XMLStreamReader r, String... names) {
        for (String n : names) {
            String v = r.getAttributeValue(null, n);
            if (v != null && !v.isBlank()) return v;
        }
        return null;
    }

    private static void addRefs(Set<String> out, String raw) {
        if (raw == null) return;
        String s = raw.trim();
        if (s.isEmpty()) return;
        String[] parts = s.split("[,;\\s]+");
        for (String p : parts) {
            String t = p.trim();
            if (!t.isEmpty()) out.add(t);
        }
    }

    private static Integer tryParseInt(String v) {
        if (v == null) return null;
        String s = v.trim();
        if (s.isEmpty()) return null;
        try { return Integer.parseInt(s); } catch (Exception ignored) { return null; }
    }

    private static String normName(String s) {
        if (s == null) return null;
        String t = s.replace('\u00A0', ' ').trim();
        t = t.replaceAll("\\s+", " ");
        return t.isBlank() ? null : t;
    }

    private static String nameKey(String first, String last) {
        String f = (first == null) ? "" : first.trim().toLowerCase();
        String l = (last == null) ? "" : last.trim().toLowerCase();
        if (f.isBlank() && l.isBlank()) return null;
        return f + "|" + l;
    }

    private static String readText(XMLStreamReader r) throws XMLStreamException {
        StringBuilder sb = new StringBuilder();
        while (r.hasNext()) {
            int e = r.next();
            if (e == XMLStreamConstants.CHARACTERS || e == XMLStreamConstants.CDATA) {
                sb.append(r.getText());
            } else if (e == XMLStreamConstants.END_ELEMENT) {
                break;
            } else if (e == XMLStreamConstants.START_ELEMENT) {
                skipElement(r);
            }
        }
        return sb.toString();
    }

    private static void skipElement(XMLStreamReader r) throws XMLStreamException {
        int depth = 1;
        while (depth > 0 && r.hasNext()) {
            int e = r.next();
            if (e == XMLStreamConstants.START_ELEMENT) depth++;
            else if (e == XMLStreamConstants.END_ELEMENT) depth--;
        }
    }
}
