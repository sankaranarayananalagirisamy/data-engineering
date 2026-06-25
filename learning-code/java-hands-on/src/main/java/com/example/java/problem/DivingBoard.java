package com.example.java.problem;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.apache.commons.lang3.Validate;
import org.junit.jupiter.api.Assertions;

/**
 * Diving Board Problem
You're constructing a diving board by laying wooden planks end-to-end in a single line. You have an unlimited supply of two kinds of planks:
	• A shorter plank of length shorter
	• A longer plank of length longer
You must use exactly K planks in total (any mix of shorter and longer). Your task is to find all possible distinct total lengths the diving board can have.
How the length is determined
If you use i longer planks, then you must use K - i shorter planks (since the total count is fixed at K). The total length is:

"length"=i×"longer"+(K−i)×"shorter"
where i ranges from 0 to K. Each choice of i gives one candidate length — but some may collide, so the result should contain only distinct values.
Inputs
	• shorter — integer, length of the short plank
	• longer — integer, length of the long plank
	• K — integer, the exact number of planks to use
Constraints
	• 0 <= shorter <= longer (the short plank is never longer than the long one)
	• K >= 0 (number of planks; note the edge case K = 0)
	• Lengths are positive integers (or non-negative)
	• The output set can have at most K + 1 distinct values

    Example 1
Input: shorter = 1, longer = 2, K = 3
Possible combinations (longer count i = 0, 1, 2, 3):
longer (i)	shorter (K−i)	total length
0	3	3
1	2	4
2	1	5
3	0	6
Output: [3, 4, 5, 6]

Example 2 (equal planks)
Input: shorter = 2, longer = 2, K = 4
Every combination gives 4 × 2 = 8.
Output: [8]

Example 3
Input: shorter = 1, longer = 3, K = 2
longer (i)	shorter (K−i)	total length
0	2	2
1	1	4
2	0	6
Output: [2, 4, 6]

 */
public class DivingBoard {
    public static void main(String[] args) {
        DivingBoard board = new DivingBoard();

        List<DivingBoard.TestCase> testCases = Arrays.asList(
                // Example 1: distinct ascending lengths
                board.new TestCase(3, 1, 2, Arrays.asList(3, 4, 5, 6)),
                // Example 3: gap of 2 between lengths
                board.new TestCase(2, 1, 3, Arrays.asList(2, 4, 6)),
                // Example 2: equal planks -> single distinct length
                board.new TestCase(4, 2, 2, Arrays.asList(8)),
                // Edge case: k = 0 -> no planks -> empty result
                board.new TestCase(0, 1, 5, Collections.emptyList()),
                // Single plank, distinct lengths -> two options
                board.new TestCase(1, 2, 7, Arrays.asList(2, 7)),
                // Single plank, equal lengths -> one distinct option
                board.new TestCase(1, 5, 5, Arrays.asList(5)),
                // shorter = 0 is allowed (non-negative)
                board.new TestCase(3, 0, 4, Arrays.asList(0, 4, 8, 12)),
                // Larger k with distinct planks
                board.new TestCase(5, 3, 10, Arrays.asList(15, 22, 29, 36, 43, 50))
        );

        int passed = 0;
        for (int i = 0; i < testCases.size(); i++) {
            DivingBoard.TestCase tc = testCases.get(i);
            try {
                tc.execute();
                passed++;
                System.out.printf("Test %d PASSED -> k=%d, shorter=%d, longer=%d, expected=%s%n",
                        i + 1, tc.k, tc.shorter, tc.longer, tc.expected);
            } catch (AssertionError e) {
                System.out.printf("Test %d FAILED -> k=%d, shorter=%d, longer=%d : %s%n",
                        i + 1, tc.k, tc.shorter, tc.longer, e.getMessage());
            }
        }
        System.out.printf("%nSummary: %d/%d tests passed.%n", passed, testCases.size());
    }

    public List<Integer> solve(int k, int shorter, int longer) {
        // shorter = length of shorter plank
        // longer = length of longer plank
        // k = total no of panks
        // i = no of planks of type longer, choosen i = 0...k
        // length = i * longer + (k-i) shorter
        // the bove function has only one variable i, and this function is a affine function , it will produce arithmentic progression results
        // so need to deduplicate, if shorter == longer, it will have only distinct value
        if (k == 0) { //no planks can be used
            return Collections.emptyList();
        }
        if (shorter == longer) {
            return Collections.singletonList((k*shorter));
        }
        List<Integer> result = new ArrayList<>(k+1);
        for (int i = 0; i <= k; i++) {
            int length = i * longer + (k - i) * shorter;
            result.add(length);
        }
        return result;
    }

    public class TestCase {
        public int k;
        public int shorter;
        public int longer;
        public List<Integer> expected;

        public TestCase(int k, int shorter, int longer, List<Integer> expected) {
            Validate.isTrue(k >= 0, "The no of planks k=%d should not be negative", k);
            Validate.isTrue(shorter >= 0, "The length of shorter plank, shorter=%d should not be negative", shorter);
            Validate.isTrue(longer >= 0, "The length of longer plank, longer=%d should not be negative", longer);
            Validate.isTrue(shorter <= longer, "The length of shorter plank should be less than length than or equal to longer plank, shorter <= longer, but %d > %d", shorter, longer);
            this.shorter = shorter;
            this.longer = longer;
            this.k = k;
            this.expected = Collections.unmodifiableList(expected);
        }

        public void execute() {
            List<Integer> actual = new ArrayList<>(solve(k, shorter, longer));
            List<Integer> expectedSorted = new ArrayList<>(expected);
            Collections.sort(expectedSorted);
            Collections.sort(actual);
            Assertions.assertIterableEquals(expectedSorted, actual);
        }
    }
}
