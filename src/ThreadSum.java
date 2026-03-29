import java.util.Random;

public class ThreadSum {
    public static void main(String[] args) throws InterruptedException {
        int numThreads = args.length > 0 ? Integer.parseInt(args[0]) : 1;
        int size = 100_000;
        int[] array = new int[size];
        Random rand = new Random();
        
        long expectedSum = 0;
        for (int i = 0; i < size; i++) {
            array[i] = rand.nextInt(10);
            expectedSum += array[i];
        }

        SumThread[] threads = new SumThread[numThreads];
        int segmentSize = size / numThreads;

        for (int i = 0; i < numThreads; i++) {
            int start = i * segmentSize;
            int end = (i == numThreads - 1) ? size : (i + 1) * segmentSize;
            threads[i] = new SumThread(array, start, end);
            threads[i].start();
        }

        long totalSum = 0;
        for (SumThread t : threads) {
            t.join();
            totalSum += t.getPartialSum();
        }

        System.out.println("Threads: " + numThreads + " | Sum: " + totalSum);
        
        if (totalSum != expectedSum) {
            System.err.println("Error: Sum mismatch!");
            System.exit(1);
        }
    }
}

class SumThread extends Thread {
    private int[] array;
    private int start, end;
    private long partialSum;

    public SumThread(int[] array, int start, int end) {
        this.array = array;
        this.start = start;
        this.end = end;
    }

    public void run() {
        for (int i = start; i < end; i++) {
            partialSum += array[i];
        }
    }

    public long getPartialSum() { return partialSum; }
}
