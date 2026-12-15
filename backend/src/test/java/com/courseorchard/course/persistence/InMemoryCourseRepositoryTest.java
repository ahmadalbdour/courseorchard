package com.courseorchard.course.persistence;

/** The contract, run against the in-memory implementation. */
class InMemoryCourseRepositoryTest extends CourseRepositoryContract {

    @Override
    protected void prepare() {
        repository = new InMemoryCourseRepository();
        instructorId = 7;
    }
}
