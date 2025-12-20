package ru.nsu.fitkulin;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws Exception {
        Path in = (args.length >= 1) ? Path.of(args[0]) : Path.of("task_X1/people.xml");
        Path out = (args.length >= 2) ? Path.of(args[1]) : Path.of("normalized.xml");
        Path warn = (args.length >= 3) ? Path.of(args[2]) : Path.of("warnings.txt");

        PeopleStore store = new PeopleParserStax().parse(in);
        new PeopleWriterStax().write(store, out);

        Files.write(warn, store.warnings, StandardCharsets.UTF_8);

        System.out.println("Done.");
        System.out.println("unique persons = " + store.byId.size());
        System.out.println("warnings = " + store.warnings.size());
        System.out.println("out = " + out.toAbsolutePath());
        System.out.println("warnings file = " + warn.toAbsolutePath());
    }
}
