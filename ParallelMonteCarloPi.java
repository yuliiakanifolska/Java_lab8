import java.util.concurrent.ThreadLocalRandom;

public class ParallelMonteCarloPi {

    private static final long ITERATIONS = 1_000_000_000L;

    private static class Worker extends Thread {
        private final long iterations;
        private long insideCircle;

        public Worker(long iterations) {
            this.iterations = iterations;
        }

        @Override
        public void run() {
            long inside = 0;
            ThreadLocalRandom rnd = ThreadLocalRandom.current();

            for (long i = 0; i < iterations; i++) {
                double x = rnd.nextDouble(); // [0,1)
                double y = rnd.nextDouble(); // [0,1)
                if (x * x + y * y <= 1.0) {
                    inside++;
                }
            }

            insideCircle = inside;
        }

        public long getInsideCircle() {
            return insideCircle;
        }
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Usage: java ParallelMonteCarloPi <threads>");
            return;
        }

        int threads;
        try {
            threads = Integer.parseInt(args[0]);
            if (threads <= 0) {
                System.out.println("Number of threads must be positive");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid number of threads: " + args[0]);
            return;
        }

        // Розподілення ітерацій між потоками
        long baseIters = ITERATIONS / threads;
        long remainder = ITERATIONS % threads;

        Worker[] workers = new Worker[threads];

        long startTime = System.nanoTime();

        // стартують всі потоки
        for (int i = 0; i < threads; i++) {
            long itersForThisThread = baseIters + (i < remainder ? 1 : 0);
            workers[i] = new Worker(itersForThisThread);
            workers[i].start();
        }

        // синхронізація/блокування, збір результатів
        long totalInside = 0;
        for (Worker w : workers) {
            try {
                w.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            totalInside += w.getInsideCircle();
        }

        long endTime = System.nanoTime();

        // Обчислення Пі та вивід
        double piEstimate = 4.0 * totalInside / (double) ITERATIONS;
        double timeMs = (endTime - startTime) / 1_000_000.0;

        System.out.printf("PI is %.5f%n", piEstimate);
        System.out.printf("THREADS %d%n", threads);
        System.out.printf("ITERATIONS %,d%n", ITERATIONS);
        System.out.printf("TIME %.2fms%n", timeMs);
    }
}
