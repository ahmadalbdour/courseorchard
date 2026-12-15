package com.courseorchard.enrollment.model;

/** How far a student is in a course: 3 of 5 lessons = 60%. */
public record Progress(int done, int total) {

    public Progress {
        if (done < 0 || total < 0 || done > total) {
            throw new IllegalArgumentException("invalid progress " + done + "/" + total);
        }
    }

    public int percent() {
        return total == 0 ? 0 : done * 100 / total;
    }

    public boolean isComplete() {
        return total > 0 && done == total;
    }

    @Override
    public String toString() {
        return done + "/" + total + " (" + percent() + "%)";
    }
}
