package com.courseorchard.practice.persistence;

import com.courseorchard.common.Csv;
import com.courseorchard.practice.model.PracticeCard;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** Practice cards in practice_cards.csv. */
public class FilePracticeCardRepository extends InMemoryPracticeCardRepository {

    private static final List<String> HEADER = List.of("id", "studentId", "flashcardId", "box", "dueDate", "createdAt");
    private final Path file;

    public FilePracticeCardRepository(Path dataFolder) {
        this.file = dataFolder.resolve("practice_cards.csv");
        for (List<String> f : Csv.read(file)) {
            LocalDate due = LocalDate.parse(f.get(4));
            PracticeCard card = new PracticeCard(Long.parseLong(f.get(1)), Long.parseLong(f.get(2)), due);
            card.restoreState(Integer.parseInt(f.get(3)), due);
            card.assignId(Long.parseLong(f.get(0)));
            card.markCreated(Instant.parse(f.get(5)));
            restore(card);
        }
    }

    @Override
    public PracticeCard save(PracticeCard card) {
        PracticeCard saved = super.save(card);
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
                .map(c -> List.of(String.valueOf(c.getId()), String.valueOf(c.getStudentId()),
                        String.valueOf(c.getFlashcardId()), String.valueOf(c.getBox()), c.getDueDate().toString(),
                        String.valueOf(c.getCreatedAt())))
                .toList());
    }
}
