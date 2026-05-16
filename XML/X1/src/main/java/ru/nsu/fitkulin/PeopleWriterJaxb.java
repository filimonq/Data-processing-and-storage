package ru.nsu.fitkulin;

import jakarta.xml.bind.*;
import ru.nsu.fitkulin.xml.*;
import ru.nsu.fitkulin.xml.ChildrenXml;
import ru.nsu.fitkulin.xml.PersonXml;
import ru.nsu.fitkulin.xml.SiblingsXml;

import javax.xml.XMLConstants;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import java.net.URL;
import java.nio.file.Path;
import java.util.*;

/**
 * Записывает {@link PeopleStore} в нормализованный XML через JAXB
 * с валидацией по схеме {@code people.xsd}.
 *
 * <h3>Как это работает</h3>
 * <ol>
 *   <li>Сначала создаём {@link PersonXml}-объекты для каждой персоны и кладём
 *       в map {@code id → PersonXml}.</li>
 *   <li>Затем заполняем поля (имя, пол, связи). Для связей (супруги, дети…)
 *       берём {@link PersonXml} из map — это нужно для {@code @XmlIDREF}:
 *       JAXB запишет не весь объект, а только его {@code id}.</li>
 *   <li>Передаём всё в {@link People} и сериализуем через {@link Marshaller}.</li>
 * </ol>
 *
 * <h3>Почему только персоны из store</h3>
 * Схема требует, чтобы все ref-значения указывали на реально существующие id
 * (xs:keyref). Поэтому мы пишем ссылку только если персона есть в store.
 */
public class PeopleWriterJaxb {

    public void write(PeopleStore store, Path outPath) throws Exception {

        // ── Шаг 1: создаём пустые PersonXml для всех персон ──────────────────
        // Делаем это первым делом, чтобы @XmlIDREF-ссылки могли указывать
        // на уже существующие объекты.
        Map<String, PersonXml> xmlById = new LinkedHashMap<>();

        List<Person> sorted = new ArrayList<>(store.byId.values());
        sorted.sort(Comparator.comparing(p -> p.id));

        for (Person p : sorted) {
            xmlById.put(p.id, new PersonXml(p.id, p.realId));
        }

        // ── Шаг 2: заполняем поля каждой персоны ─────────────────────────────
        for (Person p : sorted) {
            PersonXml px = xmlById.get(p.id);

            px.name    = new NameXml(p.firstName, p.lastName);
            px.gender  = p.gender.name().toLowerCase(); // MALE → "male"
            px.spouses = buildSpouses(p, xmlById);
            px.parents = buildParents(p, xmlById);
            px.children = buildChildren(p, xmlById);
            px.siblings = buildSiblings(p, xmlById);
            px.meta    = new MetaXml(p.sourceEntries);
        }

        // ── Шаг 3: собираем корневой объект ──────────────────────────────────
        People people = new People(new ArrayList<>(xmlById.values()));

        // ── Шаг 4: создаём JAXBContext и Marshaller ──────────────────────────
        // JAXBContext знает о наших классах и умеет их сериализовать/десериализовать.
        JAXBContext ctx = JAXBContext.newInstance(
                People.class,
                PersonXml.class,
                PersonRef.class,
                NameXml.class,
                SpousesXml.class,
                ParentsXml.class,
                ParentsXml.Mothers.class,
                ParentsXml.Fathers.class,
                ParentsXml.OtherParents.class,
                ChildrenXml.class,
                ChildrenXml.Sons.class,
                ChildrenXml.Daughters.class,
                ChildrenXml.ChildrenUnknown.class,
                ChildrenXml.ChildrenNames.class,
                SiblingsXml.class,
                SiblingsXml.Brothers.class,
                SiblingsXml.Sisters.class,
                SiblingsXml.SiblingsUnknown.class,
                SiblingsXml.SiblingsNames.class,
                MetaXml.class
        );

        Marshaller m = ctx.createMarshaller();

        // Форматированный вывод (с отступами)
        m.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
        m.setProperty(Marshaller.JAXB_ENCODING, "UTF-8");

        // ── Шаг 5: подключаем валидацию по XSD ───────────────────────────────
        // Схема лежит в ресурсах (src/main/resources/people.xsd)
        URL schemaUrl = PeopleWriterJaxb.class
                .getClassLoader()
                .getResource("people.xsd");

        if (schemaUrl == null) {
            System.err.println("WARNING: people.xsd not found in classpath, skipping schema validation");
        } else {
            SchemaFactory sf = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            Schema schema = sf.newSchema(schemaUrl);
            // При маршализации JAXB будет валидировать XML по этой схеме.
            // Если нарушение — бросит SAXException.
            m.setSchema(schema);
        }

        // ── Шаг 6: пишем XML в файл ───────────────────────────────────────────
        m.marshal(people, outPath.toFile());
    }

    // =========================================================================
    // Вспомогательные методы — строят части XML-модели из Person
    // =========================================================================

    /**
     * Ищет PersonXml по id. Возвращает null, если персоны нет в файле.
     * Мы пишем ссылку только на тех, кто реально существует —
     * иначе xs:keyref в схеме не пройдёт.
     */
    private PersonRef ref(String id, Map<String, PersonXml> map) {
        PersonXml px = map.get(id);
        return (px == null) ? null : new PersonRef(px);
    }

    private SpousesXml buildSpouses(Person p, Map<String, PersonXml> map) {
        SpousesXml sx = new SpousesXml();
        for (String id : p.spouseIds) {
            PersonRef r = ref(id, map);
            if (r != null) sx.spouses.add(r);
        }
        sx.spouseNames.addAll(p.spouseNames);
        return sx;
    }

    private ParentsXml buildParents(Person p, Map<String, PersonXml> map) {
        ParentsXml px = new ParentsXml();

        for (String id : p.motherIds) {
            PersonRef r = ref(id, map);
            if (r != null) px.mothers.mothers.add(r);
        }
        px.mothers.motherName = p.motherName;

        for (String id : p.fatherIds) {
            PersonRef r = ref(id, map);
            if (r != null) px.fathers.fathers.add(r);
        }
        px.fathers.fatherName = p.fatherName;

        for (String id : p.parentIds) {
            PersonRef r = ref(id, map);
            if (r != null) px.otherParents.parents.add(r);
        }
        // parentMarkers (вроде "UNKNOWN") не пишем — это не валидные IDREF

        return px;
    }

    private ChildrenXml buildChildren(Person p, Map<String, PersonXml> map) {
        ChildrenXml cx = new ChildrenXml();
        cx.declared = p.declaredChildren;

        for (String id : p.childIds) {
            PersonXml child = map.get(id);
            if (child == null) continue;

            PersonRef r = new PersonRef(child);
            if (child.gender == null) {
                cx.childrenUnknown.children.add(r);
            } else {
                switch (child.gender) {
                    case "male"   -> cx.sons.sons.add(r);
                    case "female" -> cx.daughters.daughters.add(r);
                    default       -> cx.childrenUnknown.children.add(r);
                }
            }
        }
        cx.childrenNames.names.addAll(p.childNames);
        return cx;
    }

    private SiblingsXml buildSiblings(Person p, Map<String, PersonXml> map) {
        SiblingsXml sx = new SiblingsXml();

        for (String id : p.siblingIds) {
            PersonXml sibling = map.get(id);
            if (sibling == null) continue;

            PersonRef r = new PersonRef(sibling);
            if (sibling.gender == null) {
                sx.siblingsUnknown.siblings.add(r);
            } else {
                switch (sibling.gender) {
                    case "male"   -> sx.brothers.brothers.add(r);
                    case "female" -> sx.sisters.sisters.add(r);
                    default       -> sx.siblingsUnknown.siblings.add(r);
                }
            }
        }
        sx.siblingsNames.names.addAll(p.siblingNames);
        return sx;
    }
}
