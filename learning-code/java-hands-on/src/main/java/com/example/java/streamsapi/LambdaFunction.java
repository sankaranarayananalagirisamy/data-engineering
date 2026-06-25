package com.example.java.streamsapi;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

import org.junit.jupiter.api.Assertions;

/** 
Task A: Declare the following four variables, each assigned a lambda or method reference. Use the correct functional interface type for each:
A variable that, given a String, returns its length as an Integer.
A variable that, given an Integer, returns true if it is even.
A variable that takes no input and produces the String "new-id".
A variable that, given a String, prints it to the console and returns nothing.
Then, for #1 and #4, also write the method-reference form (where one exists) as a comment next to it.

Constraints:

Pick the right interface from Function, Predicate, Supplier, Consumer for each.
Use correct generic type parameters.
  
 */

public class LambdaFunction {
    
    public static void main(String[] args) {
        LambdaFunction module = new LambdaFunction();
        module.taskA();
    }

    public void taskA() {
        // A variable that, given a String, returns its length as an Integer.
        Function<String, Integer> length = s -> s.length(); //String::length
        Assertions.assertEquals(3, length.apply("hai"));

        // A variable that, given an Integer, returns true if it is even.
        Predicate<Integer> isEven = i -> (i % 2) == 0;
        Assertions.assertEquals(false, isEven.test(3));
        Assertions.assertEquals(true, isEven.test(6));

        // A variable that takes no input and produces the String "new-id".
        Supplier<String> supplier = () -> "new-id";
        Assertions.assertEquals("new-id", supplier.get());
        
        // A variable that, given a String, prints it to the console and returns nothing.
        Consumer<String> consumer = s -> System.out.println(s); // System.out::printLn
        consumer.accept("hello world");
    }
}
