package com.courseorchard.rating.model;

/** A course with its average stars and number of ratings, for rankings. */
public record RatedCourse(long courseId, String title, double averageStars, int ratings) {

    @Override
    public String toString() {
        return title + " " + String.format("%.1f", averageStars) + " (" + ratings + ")";
    }
}
