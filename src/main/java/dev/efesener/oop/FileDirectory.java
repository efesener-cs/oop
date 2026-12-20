package dev.efesener.oop;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

final class FileDirectory implements Directory {
    private final Path file;
    private Map<UUID, Person> people = new LinkedHashMap<>();

    FileDirectory(Path file) throws IOException {
        this.file = file;
        if (Files.notExists(file)) return;
        try (var in = new DataInputStream(new BufferedInputStream(Files.newInputStream(file)))) {
            if (!in.readUTF().equals("GYM-1")) throw new IOException("Unknown data format.");
            int size = in.readInt();
            if (size < 0) throw new IOException("Invalid record count.");
            for (int i = 0; i < size; i++) {
                UUID id = UUID.fromString(in.readUTF());
                String name = in.readUTF();
                String phone = in.readUTF();
                Person person = switch (in.readUTF()) {
                    case "trainer" -> new Trainer(id, name, phone);
                    case "member" -> new Member(id, name, phone, Plan.valueOf(in.readUTF()),
                            LocalDate.parse(in.readUTF()), new BigDecimal(in.readUTF()),
                            in.readBoolean() ? UUID.fromString(in.readUTF()) : null);
                    default -> throw new IOException("Unknown record type.");
                };
                if (people.put(id, person) != null) throw new IOException("Duplicate ID.");
            }
            if (in.read() != -1) throw new IOException("Unexpected trailing data.");
            validate(people);
        } catch (IllegalArgumentException | java.time.DateTimeException | EOFException e) {
            throw new IOException("Invalid or incomplete gym file.", e);
        }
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
        Path temp = Files.createTempFile(file.getParent(), "gym-", ".tmp");
        try {
            try (var out = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(temp)))) {
                out.writeUTF("GYM-1");
                out.writeInt(next.size());
                for (Person p : next.values()) {
                    out.writeUTF(p.getId().toString());
                    out.writeUTF(p.getName());
                    out.writeUTF(p.getPhone());
                    if (p instanceof Member m) {
                        out.writeUTF("member");
                        out.writeUTF(m.getPlan().name());
                        out.writeUTF(m.getStart().toString());
                        out.writeUTF(m.getPaid().toPlainString());
                        out.writeBoolean(m.getTrainerId() != null);
                        if (m.getTrainerId() != null) out.writeUTF(m.getTrainerId().toString());
                    } else {
                        out.writeUTF("trainer");
                    }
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
        return people.values().stream().filter(type::isInstance).map(type::cast)
                .filter(p -> p.getName().toLowerCase(Locale.ROOT).contains(term)
                        || p.getPhone().contains(term) || p.getId().toString().startsWith(term))
                .toList();
    }
}
