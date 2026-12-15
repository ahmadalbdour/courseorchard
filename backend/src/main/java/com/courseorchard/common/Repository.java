package com.courseorchard.common;

import java.util.List;
import java.util.Optional;

/**
 * What every CourseOrchard storage can do, whatever it uses underneath:
 * memory now, files in v0.5, a MySQL database in Chapter 6, Spring Data JPA in Chapter 8.
 *
 * @param <T> the entity type it stores (User, Course, Enrollment...)
 */
public interface Repository<T extends BaseEntity> {

    /** Saves a new entity (and gives it an id) or updates an existing one. */
    T save(T entity);

    Optional<T> findById(long id);

    List<T> findAll();

    void deleteById(long id);
}
