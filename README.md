# Top-K Most Sold Products

**Case Study No. 16 · Data Structures and Algorithm II · Topic: Heaps & Hash Maps**
School of Future Tech, ITM Skills University

**Author:** Abdeali Makda · Roll No. 150096725096 · Cohort: Larry Page

## Overview

An online store keeps a large transaction log (one product ID per sale). This project finds the **k products with the highest sales counts** and compares three ways of doing it:

| Approach | Idea | Selection time | Extra space |
|---|---|---|---|
| **A. Full sort** | Sort all u products, take the first k | O(u log u) | O(u) |
| **B. Size-k min-heap** | Keep the k best; remove the weakest (heap root) when the heap grows past k | O(u log k) | O(k) |
| **C. Frequency buckets** | Bucket c holds products sold c times; scan from the highest count down | O(u + M) | O(u + M) |

All approaches first count frequencies with a HashMap in O(n) expected time.
Notation: **n** = transactions, **u** = unique products, **k** = products requested, **M** = highest single-product count.

## Repository contents

| File | Description |
|---|---|
| `TopKProducts.java` | Source code: counting, the three approaches, 15 test cases and the benchmark |
| `console_output.txt` | Full program output (test results and benchmark table) |
| `Case_Study_16_Top-K_Report.pdf` | Final analytical report |
| `Case_Study_16_Slides.pdf` | 4-slide presentation |

## How to run

Requires Java 8 or later.

```bash
javac TopKProducts.java
java TopKProducts
```

The program prints the 15 test cases (expected output against sort, heap and bucket output, with PASS or FAIL) followed by the benchmark table. To save the output:

```bash
java TopKProducts > console_output.txt
```

## Rules and assumptions

- **Tie-breaking:** higher count first; if counts are equal, the alphabetically smaller product ID first. This makes all three approaches return identical results.
- **Invalid input:** null, empty or blank product IDs are ignored; IDs are trimmed and case-sensitive.
- **k <= 0:** returns an empty result. **k > u:** returns all u products.
- The log and the u unique products are assumed to fit in memory.

## Results summary

- **Correctness:** 15 of 15 test cases passed, and the three approaches gave identical output in every case.
- **Benchmark** (selection step only, average of 5 runs after a warm-up, uniform random data):

| n | u | k | Sort (ms) | Heap (ms) | Buckets (ms) |
|---|---|---|---|---|---|
| 1,000,000 | 1,000 | 10 | 1.22 | 0.51 | **0.47** |
| 1,000,000 | 99,995 | 10 | 56.76 | **26.79** | 28.20 |
| 1,000,000 | 99,995 | 1,000 | 39.67 | 39.03 | **7.30** |
| 1,000,000 | 99,995 | 10,000 | 55.88 | 50.03 | **5.78** |
| 1,000,000 | 99,995 | 50,000 | 73.85 | 145.96 | **16.72** |
| 2,000,000 | 490,709 | 10 | 234.56 | 83.27 | **25.02** |

## Conclusion

- The heap beats sorting only for small k and is about 2 times slower at k = 50,000.
- Frequency buckets were fastest or level in every row, because counts are small relative to n so M stays small.
- **Recommendation:** use frequency buckets for this store. Use the size-k min-heap when k is small, memory must be bounded by O(k), or one product could dominate the log.
- **Limitations:** uniform random data on one machine; buckets need memory proportional to M.

## References

- Cormen, Leiserson, Rivest and Stein, *Introduction to Algorithms*, MIT Press.
- Oracle, Java SE API documentation: `java.util.HashMap`, `java.util.PriorityQueue`.