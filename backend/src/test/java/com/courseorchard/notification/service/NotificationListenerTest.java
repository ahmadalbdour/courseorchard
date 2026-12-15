package com.courseorchard.notification.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.courseorchard.course.model.Course;
import com.courseorchard.course.model.Level;
import com.courseorchard.enrollment.model.Enrollment;
import com.courseorchard.user.model.Email;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.model.User;
import com.courseorchard.user.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificationListenerTest {

    @Mock
    NotificationService notifications;        // a mock: records calls, sends nothing

    @Mock
    UserRepository users;                     // a stub: answers what we tell it to

    @InjectMocks
    NotificationListener listener;            // the real class under test

    @Test
    void enrollingNotifiesTheStudentAndTheInstructor() {
        // Arrange
        User sara = new User("Sara Fox", new Email("sara@example.com"), Role.STUDENT);
        when(users.findById(5L)).thenReturn(Optional.of(sara));
        Course sql = new Course("SQL & Databases", "Tables", Level.BEGINNER, 7);
        Enrollment enrollment = new Enrollment(5, 2);

        // Act
        listener.enrolled(enrollment, sql);

        // Assert
        ArgumentCaptor<Long> to = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<String> message = ArgumentCaptor.forClass(String.class);
        verify(notifications, times(2)).notify(to.capture(), message.capture());
        assertEquals(List.of(5L, 7L), to.getAllValues());
        assertEquals(List.of("You enrolled in SQL & Databases", "Sara Fox joined SQL & Databases"),
                message.getAllValues());
    }

    @Test
    void aFailedQuizSendsNothing() {
        var quiz = new com.courseorchard.quiz.model.Quiz(2, "SQL check", 60);
        var attempt = new com.courseorchard.quiz.model.QuizAttempt(1, 5, List.of(0),
                new com.courseorchard.quiz.model.QuizResult(0, 1, false));

        listener.quizSubmitted(attempt, quiz);

        verify(notifications, never()).notify(anyLong(), anyString());
    }
}
