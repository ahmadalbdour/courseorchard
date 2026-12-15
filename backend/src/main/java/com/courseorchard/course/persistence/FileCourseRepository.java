package com.courseorchard.course.persistence;

import com.courseorchard.common.Csv;
import com.courseorchard.course.model.Course;
import com.courseorchard.course.model.CourseStatus;
import com.courseorchard.course.model.Lesson;
import com.courseorchard.course.model.Level;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Courses in courses.csv and their lessons in lessons.csv. */
public class FileCourseRepository extends InMemoryCourseRepository {

    private static final List<String> COURSE_HEADER = List.of("id", "title", "summary", "level",
            "instructorId", "status", "price", "createdAt", "prerequisiteIds");
    private static final List<String> LESSON_HEADER = List.of("id", "courseId", "position", "title", "minutes");
    private final Path coursesFile;
    private final Path lessonsFile;

    public FileCourseRepository(Path dataFolder) {
        this.coursesFile = dataFolder.resolve("courses.csv");
        this.lessonsFile = dataFolder.resolve("lessons.csv");
        List<List<String>> lessonRows = new ArrayList<>(Csv.read(lessonsFile));
        lessonRows.sort(Comparator.comparingInt(r -> Integer.parseInt(r.get(2))));   // by position
        for (List<String> f : Csv.read(coursesFile)) {
            long id = Long.parseLong(f.get(0));
            Course course = new Course(f.get(1), f.get(2), Level.valueOf(f.get(3)), Long.parseLong(f.get(4)));
            course.assignId(id);
            course.changePrice(new BigDecimal(f.get(6)));
            course.markCreated(Instant.parse(f.get(7)));
            Csv.parseIds(f.get(8)).forEach(course::addPrerequisite);
            for (List<String> l : lessonRows) {
                if (Long.parseLong(l.get(1)) == id) {
                    Lesson lesson = course.addLesson(l.get(3), Integer.parseInt(l.get(4)));
                    lesson.assignId(Long.parseLong(l.get(0)));
                }
            }
            CourseStatus status = CourseStatus.valueOf(f.get(5));
            if (status == CourseStatus.PUBLISHED) {
                course.publish();                       // rebuilt through the normal rules
            } else if (status == CourseStatus.ARCHIVED) {
                course.archive();
            }
            restore(course);
            super.save(course);                         // keeps the lesson id counter correct
        }
    }

    @Override
    public Course save(Course course) {
        Course saved = super.save(course);
        flush();
        return saved;
    }

    @Override
    public void deleteById(long id) {
        super.deleteById(id);
        flush();
    }

    private void flush() {
        List<List<String>> courseRows = new ArrayList<>();
        List<List<String>> lessonRows = new ArrayList<>();
        for (Course c : items.values()) {
            courseRows.add(List.of(String.valueOf(c.getId()), c.getTitle(), c.getSummary(), c.getLevel().name(),
                    String.valueOf(c.getInstructorId()), c.getStatus().name(), c.getPrice().toPlainString(),
                    String.valueOf(c.getCreatedAt()), Csv.ids(c.getPrerequisiteIds())));
            for (Lesson l : c.getLessons()) {
                lessonRows.add(List.of(String.valueOf(l.getId()), String.valueOf(c.getId()),
                        String.valueOf(l.getPosition()), l.getTitle(), String.valueOf(l.getDurationMinutes())));
            }
        }
        Csv.write(coursesFile, COURSE_HEADER, courseRows);
        Csv.write(lessonsFile, LESSON_HEADER, lessonRows);
    }
}
