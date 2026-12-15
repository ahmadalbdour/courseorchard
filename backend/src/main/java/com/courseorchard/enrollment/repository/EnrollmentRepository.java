package com.courseorchard.enrollment.repository;

import com.courseorchard.common.Repository;
import com.courseorchard.enrollment.model.Enrollment;
import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends Repository<Enrollment> {

    Optional<Enrollment> findByStudentAndCourse(long studentId, long courseId);

    List<Enrollment> findByStudent(long studentId);

    List<Enrollment> findByCourse(long courseId);
}
