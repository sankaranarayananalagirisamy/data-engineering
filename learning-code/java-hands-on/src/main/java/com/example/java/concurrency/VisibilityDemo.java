package com.example.java.concurrency;

/**
 * Part A — reproduce the infinite-loop visibility bug:

A class with a plain private boolean running = true; 
(NOT volatile), plus a stop() method that sets it false, and a getter.
Start one worker thread that loops: while (running) { busy work } and prints a message + iteration count when it finally exits.
The main thread sleeps ~1 second, then calls stop(), 
prints "requested stop", then join()s the worker.

Goal: observe that the worker may never terminate 
(main prints "requested stop" but the worker keeps spinning), or that it hangs. Report what you see.
Important gotchas that can hide the bug (so you learn what accidentally introduces happens-before):

If your loop body calls System.out.println every iteration,
it may accidentally fix visibility (println is synchronized internally → inserts a happens-before edge). 
Keep the hot loop free of println/synchronized/sleep so the bug shows. Only print after the loop exits.

Run with a real JIT (normal java run / mvn run), not a debugger (debuggers often disable optimizations and mask it).
If it still terminates on your machine/JVM, that's OK — note it, and explain why the code is still wrong even if your particular 
JVM happens to make it visible. (Correctness ≠ "worked on my machine.")

Part B — fix it:
Make it correct with the minimal change, and state exactly which happens-before rule your fix establishes.
Deliver: code (both versions, or a toggle), what you observed, and a one-line justification of the fix. Paste it back and I'll review.
 *
 */
public class VisibilityDemo {
    
    public static void main(String[] args) throws Exception {
        Work k = new Work();
        Thread th = new Thread(k);
        th.start();
        Thread.sleep(1000);
        k.stop();
        System.out.println("Requested stop");
        th.join();
    }   
    
    private static class Work implements Runnable {
        private boolean running = true;
        private long counter = 0;
        
        @Override
        public void run() {
            while (running) {
                counter++;
            }
            System.out.printf("Worker Thread Stopped. Counter: %d%n", counter);  
        }

        public synchronized void stop() {
            this.running = false;
        }
    }
}
