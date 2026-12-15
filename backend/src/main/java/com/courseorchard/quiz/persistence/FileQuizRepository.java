package com.courseorchard.quiz.persistence;

import com.courseorchard.common.Csv;
import com.courseorchard.quiz.model.GradingMode;
import com.courseorchard.quiz.model.Question;
import com.courseorchard.quiz.model.Quiz;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Quizzes in quizzes.csv; questions in questions.csv (one column per option). */
public class FileQuizRepository extends InMemoryQuizRepository {

    private static final List<String> QUIZ_HEADER = List.of("id", "courseId", "title", "passMark", "createdAt",
            "gradingMode");
    private static final List<String> QUESTION_HEADER = List.of("quizId", "position", "text", "correctIndex",
            "points", "option1", "option2", "option3...");
    private final Path quizzesFile;
    private final Path questionsFile;

    public FileQuizRepository(Path dataFolder) {
        this.quizzesFile = dataFolder.resolve("quizzes.csv");
        this.questionsFile = dataFolder.resolve("questions.csv");
        List<List<String>> questionRows = new ArrayList<>(Csv.read(questionsFile));
        questionRows.sort(Comparator.comparingInt(r -> Integer.parseInt(r.get(1))));
        for (List<String> f : Csv.read(quizzesFile)) {
            long id = Long.parseLong(f.get(0));
            Quiz quiz = new Quiz(Long.parseLong(f.get(1)), f.get(2), Integer.parseInt(f.get(3)));
            quiz.assignId(id);
            quiz.markCreated(Instant.parse(f.get(4)));
            if (f.size() > 5 && !f.get(5).isBlank()) {                 // files from v0.7 have no such column
                quiz.changeGradingMode(GradingMode.valueOf(f.get(5)));
            }
            for (List<String> q : questionRows) {
                if (Long.parseLong(q.get(0)) == id) {
                    quiz.addQuestion(new Question(q.get(2), q.subList(5, q.size()),
                            Integer.parseInt(q.get(3)), Integer.parseInt(q.get(4))));
                }
            }
            restore(quiz);
        }
    }

    @Override
    public Quiz save(Quiz quiz) {
        Quiz saved = super.save(quiz);
        flush();
        return saved;
    }

    @Override
    public void deleteById(long id) {
        super.deleteById(id);
        flush();
    }

    private void flush() {
        List<List<String>> quizRows = new ArrayList<>();
        List<List<String>> questionRows = new ArrayList<>();
        for (Quiz quiz : items.values()) {
            quizRows.add(List.of(String.valueOf(quiz.getId()), String.valueOf(quiz.getCourseId()), quiz.getTitle(),
                    String.valueOf(quiz.getPassMark()), String.valueOf(quiz.getCreatedAt()),
                    quiz.getGradingMode().name()));
            List<Question> questions = quiz.getQuestions();
            for (int i = 0; i < questions.size(); i++) {
                Question q = questions.get(i);
                List<String> row = new ArrayList<>(List.of(String.valueOf(quiz.getId()), String.valueOf(i + 1),
                        q.text(), String.valueOf(q.correctIndex()), String.valueOf(q.points())));
                row.addAll(q.options());
                questionRows.add(row);
            }
        }
        Csv.write(quizzesFile, QUIZ_HEADER, quizRows);
        Csv.write(questionsFile, QUESTION_HEADER, questionRows);
    }
}
