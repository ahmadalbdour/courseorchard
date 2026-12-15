package com.courseorchard.course.service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * A trie (prefix tree) of the words in course titles. Typing "jav" walks 3 nodes, whatever the number
 * of courses, and everything below that node is a suggestion.
 */
public class CourseSearchIndex {

    private static final class Node {
        final Map<Character, Node> children = new TreeMap<>();
        final Set<Long> courseIds = new TreeSet<>();          // courses with a word that ends here
    }

    private final Node root = new Node();

    public void add(long courseId, String title) {
        for (String word : words(title)) {
            Node n = root;
            for (char c : word.toCharArray()) {
                n = n.children.computeIfAbsent(c, k -> new Node());
            }
            n.courseIds.add(courseId);
        }
    }

    public void remove(long courseId, String title) {
        for (String word : words(title)) {
            Node n = root;
            for (char c : word.toCharArray()) {
                n = n.children.get(c);
                if (n == null) {
                    break;
                }
            }
            if (n != null) {
                n.courseIds.remove(courseId);
            }
        }
    }

    /** Ids of courses having a word that starts with the prefix, at most limit of them. */
    public List<Long> suggest(String prefix, int limit) {
        Node n = root;
        for (char c : prefix.strip().toLowerCase().toCharArray()) {
            n = n.children.get(c);
            if (n == null) {
                return List.of();
            }
        }
        Set<Long> found = new LinkedHashSet<>();
        collect(n, found, limit);
        return new ArrayList<>(found);
    }

    private void collect(Node n, Set<Long> found, int limit) {
        for (long id : n.courseIds) {
            if (found.size() < limit) {
                found.add(id);
            }
        }
        for (Node child : n.children.values()) {
            if (found.size() >= limit) {
                return;
            }
            collect(child, found, limit);
        }
    }

    private static List<String> words(String title) {
        List<String> out = new ArrayList<>();
        for (String w : title.toLowerCase().split("[^\\p{L}\\p{N}]+")) {
            if (!w.isEmpty()) {
                out.add(w);
            }
        }
        return out;
    }
}
