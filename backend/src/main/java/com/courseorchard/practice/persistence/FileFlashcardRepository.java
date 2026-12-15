package com.courseorchard.practice.persistence;

import com.courseorchard.common.Csv;
import com.courseorchard.practice.model.Flashcard;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

/** Flashcards in flashcards.csv. */
public class FileFlashcardRepository extends InMemoryFlashcardRepository {

    private static final List<String> HEADER = List.of("id", "courseId", "front", "back", "createdAt");
    private final Path file;

    public FileFlashcardRepository(Path dataFolder) {
        this.file = dataFolder.resolve("flashcards.csv");
        for (List<String> f : Csv.read(file)) {
            Flashcard card = new Flashcard(Long.parseLong(f.get(1)), f.get(2), f.get(3));
            card.assignId(Long.parseLong(f.get(0)));
            card.markCreated(Instant.parse(f.get(4)));
            restore(card);
        }
    }

    @Override
    public Flashcard save(Flashcard card) {
        Flashcard saved = super.save(card);
        flush();
        return saved;
    }

    @Override
    public void deleteById(long id) {
        super.deleteById(id);
        flush();
    }

    private void flush() {
        Csv.write(file, HEADER, items.values().stream()
                .map(c -> List.of(String.valueOf(c.getId()), String.valueOf(c.getCourseId()), c.getFront(), c.getBack(),
                        String.valueOf(c.getCreatedAt())))
                .toList());
    }
}
