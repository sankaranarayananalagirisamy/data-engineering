package com.example.java.streamsapi;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class StreamsCollectors {
    public static void main(String[] args) {
        StreamsCollectors module = new StreamsCollectors();
        module.taskA();
        module.taskB();
    }

    /**
     * Write the stream/collector pipeline for each:
        1. Count of employees per department → Map<String, Long>.
        2. List of employee names per department → Map<String, List<String>> (hint: downstream mapping).
        3. Partition employees into high earners (salary >= 100) vs not → Map<Boolean, List<Employee>>.
        4. Total salary per city → Map<String, Integer>.
     */
    public void taskA() {
        List<Employee> staff = List.of(
                new Employee("Alice", "ENG", 120, "NYC"),
                new Employee("Bob",   "ENG", 100, "SF"),
                new Employee("Cara",  "SALES", 90, "NYC"),
                new Employee("Dan",   "SALES", 90, "SF"),
                new Employee("Eve",   "ENG", 110, "NYC")
        );
        // 1. Count of employees per department → Map<String, Long>.
        Map<String, Long> empCountPerDept = staff.stream()
                                                .collect(Collectors.groupingBy(emp -> emp.getDept(), Collectors.counting()));
        System.out.println(empCountPerDept);

        // 2. List of employee names per department → Map<String, List<String>> (hint: downstream mapping).
        Map<String, List<String>> empNamePerDept = staff.stream()
                                                    .collect(Collectors.groupingBy(emp -> emp.getDept(), Collectors.mapping(emp -> emp.getName(), Collectors.toList())));
        System.out.println(empNamePerDept);

        // 3. Partition employees into high earners (salary >= 100) vs not → Map<Boolean, List<Employee>>.
        Map<Boolean, List<Employee>> earnersmap = staff.stream()
                                                        .collect(Collectors.partitioningBy(emp -> emp.getSalary() >= 100));
        // 4. Total salary per city → Map<String, Integer>.
        Map<String, Integer> salPerCity = staff.stream()
                                                .collect(Collectors.groupingBy(emp -> emp.getCity(), Collectors.summingInt(emp -> emp.getSalary())));
        salPerCity.forEach((key, val) -> {
            System.out.println(key + " total salary: " + val);
        });

    }

    public class Employee {
        private String name;
        private String dept;
        private int salary;
        private String city;

        public Employee(String name, String dept, int salary, String city) {
            this.name = name;
            this.dept = dept;
            this.salary = salary;
            this.city = city;
        }

        public String getName() {
            return name;
        }

        public String getDept() {
            return dept;
        }

        public int getSalary() {
            return salary;
        }

        public String getCity() {
            return city;
        }
    }


    /** 
        1. Compute the average price of all products using a primitive stream (mapToDouble). What type does average() return, and how do you safely extract the value?
        2. Compute the sum of the lengths of all product names using mapToInt.
        3. Using IntStream, build a List<Integer> of the squares 1, 4, 9, 16, 25 (i.e., squares of 1..5). (Hint: rangeClosed, map, boxed.)
    */
    public void taskB() {
        List<Product> products = List.of(
            new Product("Pen", 1.5, "Office"),
            new Product("Laptop", 999.0, "Tech"),
            new Product("Notebook", 3.0, "Office"),
            new Product("Mouse", 25.0, "Tech")
        );

        // 1. Compute the average price of all products using a primitive stream (mapToDouble). What type does average() return, and how do you safely extract the value?
        double avg = products.stream()
                        .mapToDouble(p -> p.getPrice())
                        .average()
                        .orElse(0.0);
        System.out.println(avg);

        // 2. Compute the sum of the lengths of all product names using mapToInt.
        int totalLength = products.stream()
                            .mapToInt(p -> p.getName().length())
                            .sum();
        System.out.println(totalLength);

        // 3. Using IntStream, build a List<Integer> of the squares 1, 4, 9, 16, 25 (i.e., squares of 1..5). (Hint: rangeClosed, map, boxed.)
        List<Integer> squares = IntStream.range(1, 6).map(i -> i*i).boxed().collect(Collectors.toList());
        squares.forEach(System.out::println);
    }

    public final class Product {
        private final String name;
        private final double price;
        private final String category;
    
        // Canonical Constructor
        public Product(String name, double price, String category) {
            this.name = name;
            this.price = price;
            this.category = category;
        }
    
        // Standard Java Getters
        public String getName() {
            return name;
        }
    
        public double getPrice() {
            return price;
        }
    
        public String getCategory() {
            return category;
        }
    }
    
}
