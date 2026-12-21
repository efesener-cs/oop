package dev.efesener.oop;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

final class FileDirectory implements Directory {
    private final Path file;
    private Map<UUID, Person> people = new LinkedHashMap<>();

    private static final String HEADER = "type\tid\tname\tphone\tplan\tstart\tpaid\ttrainerId";

    FileDirectory(Path file) throws IOException {
        this.file = file;
        Files.createDirectories(file.getParent());
        if (Files.notExists(file)) {
            commit(people);
            return;
        }
        try (var reader = Files.newBufferedReader(file)) {
            if (!HEADER.equals(reader.readLine())) throw new IOException("Invalid column header.");
            int lineNumber = 1;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                try {
                    Person person = parse(line);
                    if (people.putIfAbsent(person.getId(), person) != null)
                        throw new IllegalArgumentException("Duplicate ID.");
                } catch (IllegalArgumentException | java.time.DateTimeException ex) {
                    throw new IOException("Invalid record on line " + lineNumber + ". " + ex.getMessage(), ex);
                }
            }
            validate(people);
        }
    }

    private Person parse(String line) {
        String[] fields = line.split("\t", -1);
        if (fields.length != 8) throw new IllegalArgumentException("Expected eight tab-separated columns.");
        UUID id = UUID.fromString(fields[1]);
        return switch (fields[0]) {
            case "trainer" -> {
                for (int i = 4; i < fields.length; i++) {
                    if (!fields[i].isEmpty()) throw new IllegalArgumentException("Unexpected trainer details.");
                }
                yield new Trainer(id, fields[2], fields[3]);
            }
            case "member" -> new Member(id, fields[2], fields[3], Plan.valueOf(fields[4]),
                    LocalDate.parse(fields[5]), new BigDecimal(fields[6]),
                    fields[7].isEmpty() ? null : UUID.fromString(fields[7]));
            default -> throw new IllegalArgumentException("Unknown record type.");
        };
    }

    private String format(Person person) {
        String id = person.getId().toString();
        if (person instanceof Member m) {
            return String.join("\t", "member", id, m.getName(), m.getPhone(), m.getPlan().name(),
                    m.getStart().toString(), m.getPaid().toPlainString(),
                    m.getTrainerId() == null ? "" : m.getTrainerId().toString());
        }
        return String.join("\t", "trainer", id, person.getName(), person.getPhone(), "", "", "", "");
    }

    private void validate(Map<UUID, Person> records) throws IOException {
        for (Person person : records.values()) {
            if (person instanceof Member m && m.getTrainerId() != null
                    && !(records.get(m.getTrainerId()) instanceof Trainer))
                throw new IOException("Reassign or unassign all members before deleting a trainer.");
        }
    }

    @Override public void save(Person person) throws IOException {
        var next = new LinkedHashMap<>(people);
        next.put(person.getId(), person);
        commit(next);
    }

    @Override public void delete(Person person) throws IOException {
        var next = new LinkedHashMap<>(people);
        next.remove(person.getId());
        commit(next);
    }

    private void commit(Map<UUID, Person> next) throws IOException {
        validate(next);
        Path temp = Files.createTempFile(file.getParent(), "gym-", ".txt");
        try {
            try (var writer = Files.newBufferedWriter(temp)) {
                writer.write(HEADER);
                writer.newLine();
                for (Person person : next.values()) {
                    writer.write(format(person));
                    writer.newLine();
                }
            }
            Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            people = next;
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    @Override public <T extends Person> List<T> search(Class<T> type, String query) {
        String term = query.strip().toLowerCase(Locale.ROOT);
        List<T> matches = new ArrayList<>();
        for (Person person : people.values()) {
            if (!type.isInstance(person)) continue;

            String name = person.getName().toLowerCase(Locale.ROOT);
            if (name.contains(term) || person.getPhone().contains(term)
                    || person.getId().toString().startsWith(term)) {
                matches.add(type.cast(person));
            }
        }
        return List.copyOf(matches);
    }
}
