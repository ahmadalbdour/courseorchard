package com.courseorchard.console;

import com.courseorchard.course.model.Course;
import com.courseorchard.course.model.Level;
import com.courseorchard.user.model.Email;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.model.User;

/** Sample users and courses, so the console has something to show from the first run. */
public final class DemoData {

    private DemoData() {
    }

    public static User[] users() {
        User admin = new User("Leah Harper", new Email("leah@example.com"), Role.ADMIN);
        User oliver = new User("Oliver King", new Email("oliver@example.com"), Role.INSTRUCTOR);
        User sara = new User("Sara Fox", new Email("sara@example.com"), Role.STUDENT);
        User[] users = {admin, oliver, sara};
        for (int i = 0; i < users.length; i++) {
            users[i].assignId(i + 1);          // ids 1, 2, 3
        }
        return users;
    }

    public static Course[] courses() {
        long oliverId = 2;
        Course[] courses = {
            new Course("Java from Zero", "Your first steps in programming with Java.", Level.BEGINNER, oliverId),
            new Course("SQL & Databases", "Store and query data like a professional.", Level.BEGINNER, oliverId),
            new Course("Spring Boot: REST APIs", "Build the backend of a real website.", Level.INTERMEDIATE, oliverId)
        };
        for (int i = 0; i < courses.length; i++) {
            courses[i].assignId(i + 1);
        }
        return courses;
    }
}
