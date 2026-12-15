package com.courseorchard.console.command;

import com.courseorchard.rating.service.RatingService;

/** "Rate course X with N stars". Undo puts back the previous rating, if there was one. */
public class RateCourseCommand implements Command {

    private final RatingService ratings;
    private final long studentId;
    private final long courseId;
    private final int stars;
    private final String comment;
    private Integer previousStars;
    private String previousComment;

    public RateCourseCommand(RatingService ratings, long studentId, long courseId, int stars, String comment) {
        this.ratings = ratings;
        this.studentId = studentId;
        this.courseId = courseId;
        this.stars = stars;
        this.comment = comment;
    }

    @Override
    public String description() {
        return "rate course #" + courseId + " with " + stars + " stars";
    }

    @Override
    public void execute() {
        ratings.ratingOf(studentId, courseId).ifPresent(r -> {
            previousStars = r.getStars();
            previousComment = r.getComment();
        });
        ratings.rate(studentId, courseId, stars, comment);
    }

    @Override
    public void undo() {
        if (previousStars != null) {
            ratings.rate(studentId, courseId, previousStars, previousComment);
        } else {
            ratings.removeRating(studentId, courseId);
        }
    }
}
