package com.courseorchard.console.command;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.courseorchard.rating.model.CourseRating;
import com.courseorchard.rating.service.RatingService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RateCourseCommandTest {

    @Mock
    RatingService ratings;

    @Test
    void undoRemovesAFirstRating() {
        when(ratings.ratingOf(5, 1)).thenReturn(Optional.empty());
        RateCourseCommand command = new RateCourseCommand(ratings, 5, 1, 3, "ok");

        command.execute();
        command.undo();

        verify(ratings).rate(5, 1, 3, "ok");
        verify(ratings).removeRating(5, 1);
    }

    @Test
    void undoPutsBackThePreviousRating() {
        CourseRating old = new CourseRating(1, 5, 5, "great");
        when(ratings.ratingOf(5, 1)).thenReturn(Optional.of(old));
        RateCourseCommand command = new RateCourseCommand(ratings, 5, 1, 2, "changed my mind");

        command.execute();
        command.undo();

        verify(ratings).rate(5, 1, 5, "great");
    }
}
