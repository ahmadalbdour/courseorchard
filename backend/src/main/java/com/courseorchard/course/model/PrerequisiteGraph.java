package com.courseorchard.course.model;

import com.courseorchard.common.BusinessRuleException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** The directed graph "course -> the courses it requires", built from the courses themselves. */
public final class PrerequisiteGraph {

    private final Map<Long, Set<Long>> requires = new HashMap<>();

    private PrerequisiteGraph() {
    }

    public static PrerequisiteGraph of(Collection<Course> courses) {
        PrerequisiteGraph g = new PrerequisiteGraph();
        for (Course c : courses) {
            g.requires.put(c.getId(), c.getPrerequisiteIds());
        }
        return g;
    }

    /** Is there a path from -> ... -> to? Used to refuse a prerequisite that would close a cycle. */
    public boolean reaches(long from, long to) {
        Deque<Long> stack = new ArrayDeque<>(List.of(from));
        Set<Long> seen = new HashSet<>();
        while (!stack.isEmpty()) {
            long c = stack.pop();
            if (c == to) {
                return true;
            }
            if (seen.add(c)) {
                stack.addAll(requires.getOrDefault(c, Set.of()));
            }
        }
        return false;
    }

    /** Topological order: every course appears after all the courses it requires; the goal comes last. */
    public List<Long> learningOrder(long goal) {
        List<Long> order = new ArrayList<>();
        visit(goal, new HashSet<>(), new HashSet<>(), order);
        return order;
    }

    private void visit(long c, Set<Long> done, Set<Long> inProgress, List<Long> order) {
        if (done.contains(c)) {
            return;
        }
        if (!inProgress.add(c)) {
            throw new BusinessRuleException("prerequisites form a cycle at course " + c);
        }
        for (long r : requires.getOrDefault(c, Set.of())) {
            visit(r, done, inProgress, order);
        }
        inProgress.remove(c);
        done.add(c);
        order.add(c);
    }
}
