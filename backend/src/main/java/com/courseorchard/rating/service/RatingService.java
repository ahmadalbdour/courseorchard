package com.courseorchard.rating.service;

import com.courseorchard.common.BusinessRuleException;
import com.courseorchard.course.model.Course;
import com.courseorchard.course.repository.CourseRepository;
import com.courseorchard.enrollment.model.EnrollmentStatus;
import com.courseorchard.enrollment.repository.EnrollmentRepository;
import com.courseorchard.rating.model.CourseRating;
import com.courseorchard.rating.model.RatedCourse;
import com.courseorchard.rating.repository.RatingRepository;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.PriorityQueue;

/** Students rate the courses they took; everyone sees averages and the top-rated courses. */
public class RatingService {

    private final RatingRepository ratings;
    private final EnrollmentRepository enrollments;
    private final CourseRepository courses;
    private final Clock clock;

    public RatingService(RatingRepository ratings, EnrollmentRepository enrollments, CourseRepository courses,
                         Clock clock) {
        this.ratings = ratings;
        this.enrollments = enrollments;
        this.courses = courses;
        this.clock = clock;
    }

    /** Rating again replaces the student's previous rating of that course. */
    public CourseRating rate(long studentId, long courseId, int stars, String comment) {
        boolean enrolled = enrollments.findByStudentAndCourse(studentId, courseId)
                .filter(e -> e.getStatus() != EnrollmentStatus.CANCELLED)
                .isPresent();
        if (!enrolled) {
            throw new BusinessRuleException("only students of the course can rate it");
        }
        Optional<CourseRating> existing = ratings.findByStudentAndCourse(studentId, courseId);
        if (existing.isPresent()) {
            existing.get().change(stars, comment);
            return ratings.save(existing.get());
        }
        CourseRating rating = new CourseRating(courseId, studentId, stars, comment);
        rating.markCreated(clock.instant());
        return ratings.save(rating);
    }

    public OptionalDouble averageStars(long courseId) {
        return ratings.findByCourse(courseId).stream().mapToInt(CourseRating::getStars).average();
    }

    /**
     * The k best-rated published courses. A min-heap of size k keeps the best k seen so far:
     * each course costs O(log k), so the whole ranking is O(n log k) instead of sorting everything.
     */
    public List<RatedCourse> topRated(int k) {
        PriorityQueue<RatedCourse> heap = new PriorityQueue<>(Comparator.comparingDouble(RatedCourse::averageStars));
        for (Course c : courses.findAll()) {
            List<CourseRating> list = ratings.findByCourse(c.getId());
            if (!c.isPublished() || list.isEmpty()) {
                continue;
            }
            double avg = list.stream().mapToInt(CourseRating::getStars).average().orElse(0);
            heap.add(new RatedCourse(c.getId(), c.getTitle(), avg, list.size()));
            if (heap.size() > k) {
                heap.poll();                                    // drop the weakest of the k + 1
            }
        }
        List<RatedCourse> result = new ArrayList<>(heap);
        result.sort(Comparator.comparingDouble(RatedCourse::averageStars).reversed());
        return result;
    }

    public Optional<CourseRating> ratingOf(long studentId, long courseId) {
        return ratings.findByStudentAndCourse(studentId, courseId);
    }

    public void removeRating(long studentId, long courseId) {
        ratings.findByStudentAndCourse(studentId, courseId).ifPresent(r -> ratings.deleteById(r.getId()));
    }

    public int count(long courseId) {
        return ratings.findByCourse(courseId).size();
    }
}
