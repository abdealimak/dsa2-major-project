import java.util.*;

/*
 * CASE STUDY 16 - TOP-K MOST SOLD PRODUCTS  (Heaps & Hash Maps)
 *
 * PROBLEM: Given a long list of sold product IDs (the transaction log),
 *          find the k products that were sold the most.
 *
 * NOTATION: n = total transactions, u = unique products, k = how many we want.
 *
 * STEP 1 (same for every approach): count how many times each product appears
 *        using a HashMap.                                   -> O(n)
 * STEP 2: pick the top k from those counts, in 3 different ways:
 *        Approach A - Sort everything                      -> O(u log u)
 *        Approach B - Min-heap of size k                   -> O(u log k)
 *        Approach C - Frequency buckets                    -> O(u + maxCount)
 *
 * TIE RULE (so the answer is always the same):
 *        higher count comes first; if counts are equal, the name that comes
 *        first alphabetically wins.
 *
 * INPUT RULES (our assumptions):
 *        - null / empty / blank product IDs are ignored
 *        - spaces around an ID are trimmed (" A" and "A" are the same product)
 *        - k <= 0 gives an empty result
 *        - k bigger than u simply returns all u products
 *
 * HOW TO RUN:   javac TopKProducts.java     then     java TopKProducts
 */
public class TopKProducts {

    // ------------------------------------------------------------------
    // A Product is just a name plus how many times it was sold.
    // compareTo() holds the TIE RULE. A "smaller" product is a BETTER one,
    // so sorting from smallest to largest gives the best-selling product first.
    // ------------------------------------------------------------------
    static class Product implements Comparable<Product> {
        String name;
        int count;

        Product(String name, int count) {
            this.name = name;
            this.count = count;
        }

        public int compareTo(Product other) {
            if (this.count != other.count) {
                return other.count - this.count;          // higher count = better = comes first
            }
            return this.name.compareTo(other.name);       // tie: alphabetical order
        }

        public String toString() {
            return name + "=" + count;
        }
    }

    // ------------------------------------------------------------------
    // STEP 1: Count how often each product appears.   Time: O(n) expected
    // The HashMap maps  product name -> number of sales.
    // ------------------------------------------------------------------
    static Map<String, Integer> countFrequencies(List<String> log) {
        Map<String, Integer> freq = new HashMap<String, Integer>();
        for (String item : log) {
            if (item == null || item.trim().isEmpty()) {
                continue;                                  // invalid entry -> skip it
            }
            String name = item.trim();
            freq.put(name, freq.getOrDefault(name, 0) + 1); // add 1 to its count
        }
        return freq;
    }

    // ------------------------------------------------------------------
    // APPROACH A: FULL SORT.   Time: O(u log u)   Extra space: O(u)
    // Put every product in a list, sort it, and take the first k.
    // ------------------------------------------------------------------
    static List<Product> topKBySort(Map<String, Integer> freq, int k) {
        if (k <= 0) {
            return new ArrayList<Product>();
        }
        List<Product> all = new ArrayList<Product>();
        for (Map.Entry<String, Integer> e : freq.entrySet()) {
            all.add(new Product(e.getKey(), e.getValue()));
        }
        Collections.sort(all);                             // best product first
        int end = Math.min(k, all.size());                 // in case k > u
        return new ArrayList<Product>(all.subList(0, end));
    }

    // ------------------------------------------------------------------
    // APPROACH B: MIN-HEAP OF SIZE k.   Time: O(u log k)   Extra space: O(k)
    //
    // Idea: keep only the k best products seen so far in a heap.
    // The heap's ROOT is the WEAKEST of those k (that is why it is a "min-heap"
    // of strength). For every product:
    //     1. add it to the heap
    //     2. if the heap now has more than k products, remove the root
    //        (the weakest one) - it can never be in the top k.
    // At the end the heap contains exactly the top k.
    //
    // Collections.reverseOrder() flips our compareTo, so the WORST product
    // (the "largest" by compareTo) sits at the root.
    // ------------------------------------------------------------------
    static List<Product> topKByHeap(Map<String, Integer> freq, int k) {
        if (k <= 0) {
            return new ArrayList<Product>();
        }
        PriorityQueue<Product> heap =
                new PriorityQueue<Product>(Collections.<Product>reverseOrder());

        for (Map.Entry<String, Integer> e : freq.entrySet()) {
            heap.add(new Product(e.getKey(), e.getValue()));
            if (heap.size() > k) {
                heap.poll();                               // throw away the weakest
            }
        }

        // poll() gives the weakest first, so fill the answer from the back
        // to end up with the best product first.
        int size = heap.size();
        Product[] answer = new Product[size];
        for (int i = size - 1; i >= 0; i--) {
            answer[i] = heap.poll();
        }
        return new ArrayList<Product>(Arrays.asList(answer));
    }

    // ------------------------------------------------------------------
    // APPROACH C: FREQUENCY BUCKETS.   Time: O(u + maxCount)   Space: O(u + maxCount)
    //
    // Idea: bucket number c holds every product that was sold exactly c times.
    // Start at the highest bucket and walk down until we have k products.
    // Inside one bucket all counts are equal, so we sort names alphabetically
    // (this is the tie rule).
    // ------------------------------------------------------------------
    static List<Product> topKByBuckets(Map<String, Integer> freq, int k) {
        List<Product> answer = new ArrayList<Product>();
        if (k <= 0 || freq.isEmpty()) {
            return answer;
        }

        // find the largest count so we know how many buckets we need
        int maxCount = 0;
        for (int c : freq.values()) {
            if (c > maxCount) {
                maxCount = c;
            }
        }

        // create buckets 0..maxCount
        List<List<String>> buckets = new ArrayList<List<String>>();
        for (int i = 0; i <= maxCount; i++) {
            buckets.add(new ArrayList<String>());
        }

        // drop each product into the bucket that matches its count
        for (Map.Entry<String, Integer> e : freq.entrySet()) {
            buckets.get(e.getValue()).add(e.getKey());
        }

        // walk from the highest bucket down, stop when we have k products
        for (int c = maxCount; c >= 1 && answer.size() < k; c--) {
            List<String> bucket = buckets.get(c);
            Collections.sort(bucket);                      // tie rule: alphabetical
            for (String name : bucket) {
                if (answer.size() < k) {
                    answer.add(new Product(name, c));
                }
            }
        }
        return answer;
    }

    // Helper: run one approach by name, starting from the raw log.
    static List<Product> run(String method, Map<String, Integer> freq, int k) {
        if (method.equals("sort")) {
            return topKBySort(freq, k);
        } else if (method.equals("heap")) {
            return topKByHeap(freq, k);
        } else {
            return topKByBuckets(freq, k);
        }
    }

    // ==================================================================
    // TESTS: each test gives a log and k, and the answer we expect.
    // All three approaches must produce exactly the expected answer.
    // ==================================================================
    static int passed = 0;
    static int failed = 0;

    static List<String> list(String... items) {
        return new ArrayList<String>(Arrays.asList(items));
    }

    static void test(int id, String description, List<String> log, int k, String expected) {
        Map<String, Integer> freq = countFrequencies(log);
        String a = topKBySort(freq, k).toString();
        String b = topKByHeap(freq, k).toString();
        String c = topKByBuckets(freq, k).toString();

        boolean ok = a.equals(expected) && b.equals(expected) && c.equals(expected);
        if (ok) { passed++; } else { failed++; }

        System.out.println("Test " + id + ": " + description + "  (k=" + k + ")");
        System.out.println("   expected: " + expected);
        System.out.println("   sort    : " + a);
        System.out.println("   heap    : " + b);
        System.out.println("   bucket  : " + c);
        System.out.println("   result  : " + (ok ? "PASS" : "FAIL"));
    }

    static void runTests() {
        System.out.println("================ TEST CASES ================");

        // The sales used by tests 13 and 14 (easy to check by hand):
        // milk x4, bread x3, eggs x3, tea x1
        List<String> store = list("milk", "bread", "milk", "eggs", "milk", "bread",
                                  "eggs", "milk", "bread", "eggs", "tea");

        test(1,  "Empty log",                         list(),                         3,  "[]");
        test(2,  "One transaction",                   list("A"),                      1,  "[A=1]");
        test(3,  "k=1, clear winner",                 list("A", "B", "A", "C", "A", "B"), 1, "[A=3]");
        test(4,  "k=1, tie -> alphabetical wins",     list("B", "A", "B", "A"),       1,  "[A=2]");
        test(5,  "Tie at the cut-off (all sold once)", list("C", "A", "B"),           2,  "[A=1, B=1]");
        test(6,  "k equals number of products",       list("A", "A", "B"),            2,  "[A=2, B=1]");
        test(7,  "k bigger than number of products",  list("A", "A", "B"),            10, "[A=2, B=1]");
        test(8,  "k = 0",                             list("A", "B"),                 0,  "[]");
        test(9,  "k negative",                        list("A", "B"),                 -3, "[]");
        test(10, "Invalid entries are ignored",       list(null, "", "   ", "A", "A", "B"), 1, "[A=2]");
        test(11, "All the same product",              list("X", "X", "X", "X", "X"),  3,  "[X=5]");
        test(12, "All different products",            list("p3", "p1", "p2"),         2,  "[p1=1, p2=1]");
        test(13, "Store example, k=3",                store,                          3,  "[milk=4, bread=3, eggs=3]");
        test(14, "Store example, k=2 (tie cut)",      store,                          2,  "[milk=4, bread=3]");
        test(15, "Spaces are trimmed",                list(" A", "A ", "B"),          1,  "[A=2]");

        System.out.println();
        System.out.println("Passed: " + passed + "   Failed: " + failed);
        System.out.println();
    }

    // ==================================================================
    // BENCHMARK: measure how long Step 2 takes for each approach.
    // (Step 1, the counting, is the same for all three approaches.)
    // ==================================================================
    static List<String> makeRandomLog(int n, int u) {
        Random random = new Random(1);                     // fixed seed = repeatable results
        List<String> log = new ArrayList<String>();
        for (int i = 0; i < n; i++) {
            log.add("P" + random.nextInt(u));              // product P0 ... P(u-1)
        }
        return log;
    }

    // Average time in milliseconds over 5 runs (after 1 warm-up run).
    static double averageMs(String method, Map<String, Integer> freq, int k) {
        run(method, freq, k);                              // warm-up so Java's JIT is ready
        long total = 0;
        for (int i = 0; i < 5; i++) {
            long start = System.nanoTime();
            run(method, freq, k);
            total += System.nanoTime() - start;
        }
        return total / 5.0 / 1000000.0;                    // nanoseconds -> milliseconds
    }

    static void runBenchmark() {
        System.out.println("================ BENCHMARK (milliseconds) ================");
        System.out.printf("%-10s %-9s %-8s | %-10s %-10s %-10s%n",
                "n", "u", "k", "Sort", "Heap", "Buckets");

        // each row is { n, u, k }
        int[][] settings = {
                { 1000000,   1000,    10 },
                { 1000000, 100000,    10 },
                { 1000000, 100000,  1000 },
                { 1000000, 100000, 10000 },
                { 1000000, 100000, 50000 },
                { 2000000, 500000,    10 },
        };

        for (int[] s : settings) {
            int n = s[0];
            int u = s[1];
            int k = s[2];

            List<String> log = makeRandomLog(n, u);
            Map<String, Integer> freq = countFrequencies(log);

            double sortTime   = averageMs("sort", freq, k);
            double heapTime   = averageMs("heap", freq, k);
            double bucketTime = averageMs("bucket", freq, k);

            System.out.printf("%-10d %-9d %-8d | %-10.2f %-10.2f %-10.2f%n",
                    n, freq.size(), k, sortTime, heapTime, bucketTime);
        }
    }

    // ==================================================================
    public static void main(String[] args) {
        runTests();
        runBenchmark();
    }
}