package com.example.java.streamsapi;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;

public class StreamsReduction {
    public static void main(String[] args) {
        StreamsReduction module = new StreamsReduction();
        module.taskA();
    }
    
    /**
     * Using reduce (not collect, not mapToInt) for the aggregation steps:
        1. Given List<Integer> nums = List.of(4, 2, 7, 1, 9, 3);, 
        compute the maximum value using reduce. 
        Result type can be Optional<Integer> or int — your choice, justify it.
        
        2. Given List<String> words = List.of("data", "stream", "java"); 
        compute the total number of characters across all words using the 3-argument reduce (element type String, result type Integer).
     */
    public void taskA() {
        List<Integer> nums = List.of(4, 2, 7, 1, 9, 3);
        //1.a: easy , works without an reduce, will be useful if the collection is empty
        Optional<Integer> res = nums.stream().max(Comparator.naturalOrder());
        Assertions.assertEquals(9, res.get());
        
        //1.b : with reduce
        int max = nums.stream().reduce(0, (acc, num) -> Math.max(acc, num));
        Assertions.assertEquals(9, max);

        //2. full reduce, combiner not used
        List<String> words = List.of("data", "stream", "java");
        int count = words.stream().reduce(0, (acc, word) -> acc + word.length(), (l1, l2) -> l1 + l2);
        Assertions.assertEquals(14, count);
    }
}