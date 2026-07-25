package com.example.java.streamsapi;

import java.util.*;
import java.util.stream.*;

/**
 * A department can have multiple sections, and each section can have multiple students.
    
    Task
    
    Using Java Streams only (avoid explicit for loops where possible), 
    write a method that returns the second-ranked student(s) in each department based on totalMarks.
    
    Requirements:
        Students belonging to all sections of a department must be considered together when calculating ranks.
        Ranking should be based on distinct marks.
        If multiple students have the same marks corresponding to the second rank, return all of them.
        If a department has fewer than two distinct scores, return an empty list for that department.
    The output should be:
        Map<String, List<Student>>
    
    where:
    
    Key = Department name
    Value = List of second-ranked students in that department
    Example
    
    Department: Computer Science
    
    Student    Marks
    A    98
    B    95
    C    95
    D    90
    
    Output:
    
    {
        "Computer Science" : [B, C]
    }
    
    because:
    
    Rank 1 = 98
    Rank 2 = 95
    
    Follow-up Questions
        How would you find the top 3 ranks in each department?
        How would you make the solution efficient for millions of students?
        How would you handle null marks?
        Can you solve it without sorting all marks?
        How would the solution change if rank were based on student count rather than distinct marks?
    
 */
public class Departments {

    static final class College {
        final List<Department> departments;
        College(List<Department> departments) { this.departments = departments; }
        List<Department> departments() { return departments; }
    }

    static final class Department {
        final Long id;
        final String name;
        final List<Section> sections;
        Department(Long id, String name, List<Section> sections) {
            this.id = id;
            this.name = name;
            this.sections = sections;
        }
        Long id() { return id; }
        String name() { return name; }
        List<Section> sections() { return sections; }
    }

    static final class Section {
        final Long id;
        final String name;
        final List<Student> students;
        Section(Long id, String name, List<Student> students) {
            this.id = id;
            this.name = name;
            this.students = students;
        }
        Long id() { return id; }
        String name() { return name; }
        List<Student> students() { return students; }
    }

    static final class Student {
        final Long id;
        final String name;
        final Integer totalMarks;
        Student(Long id, String name, Integer totalMarks) {
            this.id = id;
            this.name = name;
            this.totalMarks = totalMarks;
        }
        Long id() { return id; }
        String name() { return name; }
        Integer totalMarks() { return totalMarks; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Student)) return false;
            Student other = (Student) o;
            return Objects.equals(id, other.id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public String toString() {
            return name + "(" + totalMarks + ")";
        }
    }

    // ---------- IMPLEMENT THIS METHOD WITH STREAMS ----------
    static Map<String, List<Student>> secondRankStudents(List<Department> departments) {
        
        return null;
    }

    // ---------- SAMPLE DATA ----------

    static List<Department> sampleData() {
        return List.of(
            // Two distinct top marks, with a tie at rank 2 spanning two sections.
            new Department(1L, "Computer Science", List.of(
                new Section(10L, "CS-A", List.of(
                    new Student(100L, "A", 98),
                    new Student(101L, "B", 95))),
                new Section(11L, "CS-B", List.of(
                    new Student(102L, "C", 95),
                    new Student(103L, "D", 90))))),
            // Only one distinct mark -> empty list expected.
            new Department(2L, "Mathematics", List.of(
                new Section(20L, "MA-A", List.of(
                    new Student(200L, "E", 70))))),
            // Distinct marks 80, 75, 60 -> rank 2 is 75 (single student H).
            new Department(3L, "Physics", List.of(
                new Section(30L, "PH-A", List.of(
                    new Student(301L, "F", 80),
                    new Student(302L, "G", 80),
                    new Student(303L, "H", 75),
                    new Student(304L, "I", 60))))),
            // All students share one mark -> fewer than two distinct -> empty list.
            new Department(4L, "Chemistry", List.of(
                new Section(40L, "CH-A", List.of(
                    new Student(401L, "J", 50),
                    new Student(402L, "K", 50)))))
        );
    }

    // ---------- VERIFICATION HARNESS (do not modify) ----------

    public static void main(String[] args) {
        List<Department> depts = sampleData();
        int pass = 0, total = 0;

        Map<String, List<Student>> result = secondRankStudents(depts);

        // Build the expected map from the same sample students so equality is by id.
        Map<Long, Student> byId = depts.stream()
            .flatMap(d -> d.sections().stream())
            .flatMap(s -> s.students().stream())
            .collect(Collectors.toMap(Student::id, st -> st));

        Map<String, List<Student>> expected = new HashMap<>();
        expected.put("Computer Science", List.of(byId.get(101L), byId.get(102L))); // B, C @95
        expected.put("Mathematics",      List.of());                               // 1 distinct mark
        expected.put("Physics",          List.of(byId.get(303L)));                 // H @75
        expected.put("Chemistry",        List.of());                               // 1 distinct mark

        total++; if (check("CS rank-2 = [B, C]",
            valuesFor(result, "Computer Science"),
            expected.get("Computer Science"))) pass++;

        total++; if (check("Mathematics rank-2 = [] (1 distinct mark)",
            valuesFor(result, "Mathematics"),
            expected.get("Mathematics"))) pass++;

        total++; if (check("Physics rank-2 = [H]",
            valuesFor(result, "Physics"),
            expected.get("Physics"))) pass++;

        total++; if (check("Chemistry rank-2 = [] (1 distinct mark)",
            valuesFor(result, "Chemistry"),
            expected.get("Chemistry"))) pass++;

        total++; if (check("full map matches expected",
            normalize(result),
            normalize(expected))) pass++;

        System.out.println("\n==== " + pass + "/" + total + " checks passed ====");
    }

    // Order-insensitive view of a department's rank-2 students (sorted by id).
    static List<Student> valuesFor(Map<String, List<Student>> map, String dept) {
        if (map == null) return null;
        List<Student> v = map.get(dept);
        if (v == null) return null;
        List<Student> sorted = new ArrayList<>(v);
        sorted.sort(Comparator.comparing(Student::id));
        return sorted;
    }

    // Normalize a whole map so comparison ignores student ordering within each list.
    static Map<String, List<Student>> normalize(Map<String, List<Student>> map) {
        if (map == null) return null;
        Map<String, List<Student>> out = new TreeMap<>();
        for (Map.Entry<String, List<Student>> e : map.entrySet()) {
            List<Student> v = new ArrayList<>(e.getValue());
            v.sort(Comparator.comparing(Student::id));
            out.put(e.getKey(), v);
        }
        return out;
    }

    static boolean check(String name, Object actual, Object expected) {
        boolean ok = Objects.equals(actual, expected);
        System.out.printf("[%s] %-45s expected=%s actual=%s%n",
            ok ? "PASS" : "FAIL", name, expected, actual);
        return ok;
    }
}


