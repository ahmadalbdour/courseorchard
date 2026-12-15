package com.courseorchard.common;

/**
 * Turns a title into a "slug": the readable part of a web address.
 * "Java for Beginners!" becomes "java-for-beginners", so the course page can live at
 * courseorchard.example.com/courses/java-for-beginners
 */
public final class Slugs {

    private Slugs() {
        // only static methods: nobody needs a Slugs object
    }

    public static String slugify(String title) {
        StringBuilder slug = new StringBuilder();
        boolean lastWasDash = false;
        for (char c : title.trim().toLowerCase().toCharArray()) {
            if (Character.isLetterOrDigit(c)) {
                slug.append(c);
                lastWasDash = false;
            } else if (!lastWasDash && slug.length() > 0) {
                slug.append('-');              // spaces and symbols become one dash
                lastWasDash = true;
            }
        }
        if (lastWasDash) {
            slug.setLength(slug.length() - 1); // no dash at the end
        }
        return slug.toString();
    }
}
