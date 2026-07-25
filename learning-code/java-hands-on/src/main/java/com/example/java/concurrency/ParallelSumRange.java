package com.example.java.concurrency;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

import javax.swing.SpinnerNumberModel;

import org.apache.commons.lang3.Validate;
import org.apache.commons.lang3.stream.Streams;
import org.junit.jupiter.api.Assertions;

/**
 * Assessment 1 of 3 — Coding
Spec:

Compute the sum of all integers from 1 to N (use N = 1_000_000).
Split the work across T worker threads (use T = 4), 
each summing a contiguous sub-range (e.g. worker 0 does 1..250000, worker 1 does 250001..500000, etc.).

Constraint (important): each worker must store its partial sum in its own storage — no shared mutable counter that all threads update. 
This forces you to use the stack/heap lesson correctly.
The main thread must wait for all workers to finish, then add up the partial sums and print the total.
Print each worker's name and its partial result as it finishes.

Verify your total equals the closed-form answer N*(N+1)/2 (use long — this overflows int!).

Requirements to demonstrate:
Create and start() threads (not run()).
Use join() correctly so main doesn't read results too early.
Keep partial results per-thread with no shared mutation.
Things I'll be grading:

Correct start vs run, correct join placement.
No shared mutable state being written concurrently.
long used to avoid overflow.
Clean handling of how main collects the per-thread results (think about how a Runnable "returns" a value — there's a gotcha here worth wrestling with).
Write it, run it, and paste your code + output back. If you get stuck on the "how does a thread return a value" part, tell me where you're stuck rather than pasting a copied answer — that struggle is the point of this exercise.
 */
public class ParallelSumRange {
    
    public static void main(String[] args) throws Exception {
        long n = 1_000_000;
        int t = 4;
        SumThread[] threads = new SumThread[t];
        //assuming the n is cleanly split int t
        long split = n / t;
        for (int i = 0; i < t; i++) {
            long start = (i * split) + 1;
            long end = start + split - 1;
            System.out.printf("i: %d, start: %d, end: %d%n", i, start, end);
            threads[i] = new SumThread("thread-"+i, start, end);
            threads[i].start();
        }

        //wait for all threads to complete
        for (int i = 0; i < t; i++) {
            threads[i].join();
        }

        // all threads are complete, get total sum
        long sum = Streams.of(threads).mapToLong(th -> th.getSum()).sum();
        System.out.printf("toatal sum from partial sum: %d%n", sum);

        long expected = (n * (n + 1)) / 2;
        long actual = sum;
        Assertions.assertEquals(expected, actual);
    }
    
    private static final class SumThread extends Thread {
        // both start and end are incusive
        private long start;
        private long end;
        private long sum;

        public SumThread(String tName, long start, long end) {
            Validate.isTrue(start >= 0 && end >= 0, "Both start and end should be positive numbers, start: %d, end: %d",start, end);
            Validate.isTrue(end >= start, "End should be greater than start, end: %d , start: %d", end, start);
            super.setName(tName);
            this.start = start;
            this.end = end;
        }

        @Override
        public void run() {
            sum = LongStream.rangeClosed(start, end).sum();
            System.out.printf("%s completed, partialsum: %d%n", getName(), sum);
        }

        private long getSum() {
            return sum;
        }
    }
}
