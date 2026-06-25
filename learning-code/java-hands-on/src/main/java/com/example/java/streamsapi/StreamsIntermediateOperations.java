package com.example.java.streamsapi;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class StreamsIntermediateOperations {
    public static void main(String[] args) {
        StreamsIntermediateOperations module = new StreamsIntermediateOperations();
        module.taskA();
    }

    /**
    Given a list of sentences, produce a sorted list of distinct words longer than 3 characters, all lowercased.
        List<String> sentences = List.of(
            "The quick brown fox",
            "the lazy Dog sleeps",
            "Quick foxes jump"
        );
        Expected (sorted, distinct, lowercased, length > 3): [brown, foxes, jump, lazy, quick, sleeps]
     */
    public void taskA() {
        List<String> sentences = List.of(
            "The quick brown fox",
            "the lazy Dog sleeps",
            "Quick foxes jump"
        );

        // sentences -> words -> len(words) > 3 -> distinct -> sorted -> lowercase
        List<String> out = sentences.stream()
                            .flatMap(line -> Arrays.stream(line.split(" ")))
                            .filter(word -> word.length() > 3)
                            .map(String::toLowerCase)
                            .distinct()
                            .sorted()
                            .collect(Collectors.toList());
        System.out.println(out);
    }
}
