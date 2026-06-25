package com.example.java.streamsapi;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class StreamsBasic {
    public static void main(String[] args) {
        StreamsBasic module = new StreamsBasic();
        module.taskA();
    }

    /**
        Write down, before running anything:

        1. The exact console output, in order, line by line (including which source: and passed filter: lines print).
        2. The final result list.
        3. One sentence: why does the processing stop where it does (what role does limit(2) play)?
        peek is like map but returns the element unchanged — it just lets you observe what flows through at that stage. Trace it element-by-element.

        Result:
        1. 
        source: 5
        source: 12
          passed filter: 12
        source: 3
        source: 20
          passed filter: 20
 
        2. [120, 200]

        3 limit(2) will stop the stream pipeline when it got 2 elements, so pipeline stops at 2
     */
    public void taskA() {
        List<Integer> nums = List.of(5, 12, 3, 20, 8, 15);
        List<Integer> result = nums.stream()
            .peek(n -> System.out.println("source: " + n))
            .filter(n -> n > 6)
            .peek(n -> System.out.println("  passed filter: " + n))
            .map(n -> n * 10)
            .limit(2)
            .collect(Collectors.toList());
        System.out.println(result);
    }

    /**
     * A teammate calls it and iterates the returned stream twice (two separate forEach calls on the same returned Stream), and the second call throws.
        1 Explain why the second iteration fails.
        2 What would you change about the method's return type to make it safe to consume multiple times, and why is returning a Stream from a method often considered a design smell?

        Soln:
        1. the second iteration fails because the stream is already traversed or done. You need to call the getActiveUsernames() again to get a new stream or combine the two foreach into one block, or better collect the stream and return a list
        2 I would consider returning a list as list can hold results and the stream pipeline objects can be garbage collected. returning a stream is a bad option unless u r building a custom stream pipeline
     * */
    public Stream<String> getActiveUsernames(List<User> users) {
        return users.stream()
            .filter(User::isActive)
            .map(User::getName);
    }

    public class User {
        public boolean isActive() {
            return true;
        }
        public String getName() {
            return "default_user";
        }
    }
}
