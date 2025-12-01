import java.io.*;
import java.util.concurrent.*;

// Simple multithreaded data processing in Java
public class DataProcessingJava {

    // Shared task queue using blocking queue
    static class TaskQueue {
        private final BlockingQueue<String> queue = new LinkedBlockingQueue<>();

        public void addTask(String task) {
            try {
                queue.put(task);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Error adding task: " + e.getMessage());
            }
        }

        public String getTask() throws InterruptedException {
            return queue.take();
        }
    }

    // Worker thread class
    static class Worker implements Runnable {
        private final int id;
        private final TaskQueue queue;
        private final BufferedWriter writer;

        public Worker(int id, TaskQueue queue, BufferedWriter writer) {
            this.id = id;
            this.queue = queue;
            this.writer = writer;
        }

        @Override
        public void run() {
            System.out.println("Worker " + id + " started.");

            try {
                while (true) {
                    String task = queue.getTask();

                    // Stop command
                    if (task.equals("STOP")) {
                        System.out.println("Worker " + id + " stopping.");
                        break;
                    }

                    // Simulate processing work
                    Thread.sleep(300);

                    String result = "Worker " + id + " processed: " + task;

                    synchronized (writer) {
                        writer.write(result);
                        writer.newLine();
                    }
                }
            } catch (InterruptedException e) {
                System.err.println("Worker " + id + " interrupted.");
                Thread.currentThread().interrupt();
            } catch (IOException e) {
                System.err.println("Worker " + id + " file error: " + e.getMessage());
            }

            System.out.println("Worker " + id + " finished.");
        }
    }

    public static void main(String[] args) {
        int workers = 4;
        int numTasks = 10;

        TaskQueue queue = new TaskQueue();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter("java_output.txt"))) {

            ExecutorService executor = Executors.newFixedThreadPool(workers);

            // Start workers
            for (int i = 1; i <= workers; i++) {
                executor.submit(new Worker(i, queue, writer));
            }

            // Add tasks
            for (int i = 1; i <= numTasks; i++) {
                queue.addTask("Task " + i);
            }

            // Add STOP signals
            for (int i = 0; i < workers; i++) {
                queue.addTask("STOP");
            }

            executor.shutdown();
            executor.awaitTermination(1, TimeUnit.MINUTES);

            System.out.println("Main finished. Output written to java_output.txt");

        } catch (IOException | InterruptedException e) {
            System.err.println("Main error: " + e.getMessage());
        }
    }
}
