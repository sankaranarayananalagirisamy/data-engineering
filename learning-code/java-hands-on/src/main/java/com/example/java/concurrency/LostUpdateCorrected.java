package com.example.java.concurrency;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * This time you're not fixing anything — you're making the bug happen on purpose and proving you understand it. Create LostUpdateDemo.java in com.example.java.concurrency.

Spec:

A shared Counter object with a plain private int count; and an increment() method that does count++. Add a getCount().
Spin up T = 8 threads. Each thread calls increment() exactly 100_000 times on the same shared Counter instance.
Main thread join()s all workers, then prints count.
The expected value is 8 * 100_000 = 800_000.
Run it several times and observe the actual value.

What to demonstrate / deliver:
Show the actual output across a couple of runs (it should be < 800,000, and different each run — that non-determinism is the signature of a race).
In a comment, answer: which specific interleaving of the read-modify-write steps causes a count to be lost? (Walk through 2 threads)
In a comment, state: is this a data race, a race condition, or both? Justify using the Module 2 definitions.

Goal: fix the issue with synchronization
 */
public class LostUpdateCorrected {
    public static void main(String[] args) {
        Counter counter = new Counter();
        int noOfThreads = 8;
        int loopCount = 100_000;
        List<Thread> threads = IntStream.range(0, noOfThreads)
                                    .boxed()
                                    .map(i -> {
                                        return new Thread("Thread-"+i) {
                                            public void run() {
                                                for (int i=0; i < loopCount; i++) {
                                                    counter.increment();
                                                }
                                            }
                                        };
                                    })
                                    .collect(Collectors.toList());
        
        // start all threads
        threads.forEach(th -> th.start());

        // let all threads complete
        threads.forEach(th -> {
            try {
                th.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
                throw new RuntimeException(e);
            }
        });

        // check
        int expected = noOfThreads * loopCount;
        int actual = counter.getCount();
        System.out.printf("expected: %d, actual: %d", expected, actual);                                 
    }

    private static class Counter {
        private int count;
        public synchronized void increment() {
            count++;
        }
        // needed if the count is retrieved during thread execution
        public synchronized int getCount() {
            return count;
        }
    }
}
