import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class DualThreadCounter {

    // Shared state variables
    private static final int TARGET_COUNT = 20;
    private static int sharedCounter = 0;
    private static boolean countCompleted = false;

    // Synchronization primitives
    private static final ReentrantLock lock = new ReentrantLock();
    private static final Condition countReached = lock.newCondition();

    public static void main(String[] args) {
        // Thread 1: Increments from 1 to 20
        Thread countUpThread = new Thread(() -> {
            lock.lock();
            try {
                System.out.println("[Thread 1] Starting Count Up...");
                for (int i = 1; i <= TARGET_COUNT; i++) {
                    sharedCounter = i;
                    System.out.printf("[Thread 1] Incremented: %d%n", sharedCounter);
                    Thread.sleep(50); // Simulated work delay
                }
                
                // Set flag and notify waiting thread
                countCompleted = true;
                countReached.signal();
                System.out.println("[Thread 1] Reached 20. Signal sent to Thread 2.");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("[Thread 1] Was interrupted.");
            } finally {
                lock.unlock();
            }
        }, "Thread-CountUp");

        // Thread 2: Waits for signal, then decrements from 20 to 0
        Thread countDownThread = new Thread(() -> {
            lock.lock();
            try {
                // Wait safely until Thread 1 completes the up-count
                while (!countCompleted) {
                    System.out.println("[Thread 2] Waiting for Thread 1 to finish...");
                    countReached.await();
                }

                System.out.println("[Thread 2] Received signal. Starting Count Down...");
                for (int i = sharedCounter; i >= 0; i--) {
                    sharedCounter = i;
                    System.out.printf("[Thread 2] Decremented: %d%n", sharedCounter);
                    Thread.sleep(50); // Simulated work delay
                }
                System.out.println("[Thread 2] Countdown complete.");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("[Thread 2] Was interrupted.");
            } finally {
                lock.unlock();
            }
        }, "Thread-CountDown");

        // Start both threads
        countDownThread.start();
        countUpThread.start();

        // Ensure main thread waits for completion
        try {
            countUpThread.join();
            countDownThread.join();
            System.out.println("Execution finished cleanly.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Main thread interrupted.");
        }
    }
}