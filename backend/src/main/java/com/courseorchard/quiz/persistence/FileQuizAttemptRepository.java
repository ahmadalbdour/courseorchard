package com.courseorchard.quiz.persistence;

import com.courseorchard.common.Csv;
import com.courseorchard.quiz.model.QuizAttempt;
import com.courseorchard.quiz.model.QuizResult;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;

/** Quiz attempts in attempts.csv. The answers are one field: 0;2;-1;1 */
public class FileQuizAttemptRepository extends InMemoryQuizAttemptRepository {

    private static final List<String> HEADER = List.of("id", "quizId", "studentId", "score", "maxScore",
            "passed", "createdAt", "answers");
    private final Path file;

    public FileQuizAttemptRepository(Path dataFolder) {
        this.file = dataFolder.resolve("attempts.csv");
        for (List<String> f : Csv.read(file)) {
            List<Integer> answers = f.get(7).isBlank() ? List.of()
                    : Arrays.stream(f.get(7).split(";")).map(Integer::parseInt).toList();
            QuizResult result = new QuizResult(Integer.parseInt(f.get(3)), Integer.parseInt(f.get(4)),
                    Boolean.parseBoolean(f.get(5)));
            QuizAttempt attempt = new QuizAttempt(Long.parseLong(f.get(1)), Long.parseLong(f.get(2)), answers, result);
            attempt.assignId(Long.parseLong(f.get(0)));
            attempt.markCreated(Instant.parse(f.get(6)));
            restore(attempt);
        }
    }

    @Override
    public QuizAttempt save(QuizAttempt attempt) {
        QuizAttempt saved = super.save(attempt);
        flush();
        return saved;
    }

    @Override
    public void deleteById(long id) {
        super.deleteById(id);
        flush();
    }

    private void flush() {
        List<List<String>> rows = items.values().stream()
                .map(a -> List.of(String.valueOf(a.getId()), String.valueOf(a.getQuizId()),
                        String.valueOf(a.getStudentId()), String.valueOf(a.getResult().score()),
                        String.valueOf(a.getResult().maxScore()), String.valueOf(a.getResult().passed()),
                        String.valueOf(a.getCreatedAt()), Csv.ids(a.getAnswers())))
                .toList();
        Csv.write(file, HEADER, rows);
    }
}
