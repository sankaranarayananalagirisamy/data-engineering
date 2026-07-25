package com.example.java.bitmanipulation;

public class ToBinaryDemo {

    public static void main(String[] args) {
        ToBinaryDemo demo = new ToBinaryDemo();

        int passed = 0;
        int failed = 0;

        // input -> expected 8-bit (8-character) binary string
        String[][] expectations = {
                {"0", "00000000"},
                {"1", "00000001"},
                {"2", "00000010"},
                {"3", "00000011"},
                {"4", "00000100"},
                {"5", "00000101"},
                {"8", "00001000"},
                {"13", "00001101"},
                {"16", "00010000"},
                {"31", "00011111"},
                {"128", "10000000"},
                {"170", "10101010"},
                {"255", "11111111"}
        };

        for (String[] pair : expectations) {
            int input = Integer.parseInt(pair[0]);
            String expected = pair[1];
            String actual = demo.toBinary(input);
            boolean ok = expected.equals(actual);
            if (ok) {
                passed++;
            } else {
                failed++;
            }
            System.out.printf("%-6s toBinary(%3d) = %-10s (expected %-10s)%n",
                    ok ? "PASS" : "FAIL", input, actual, expected);
        }

        // Property check across the full valid range: result is exactly 8 characters,
        // matches the left-padded Integer.toBinaryString, and round-trips back to n.
        int propertyFailures = 0;
        for (int n = 0; n <= 255; n++) {
            String actual = demo.toBinary(n);
            String expectedPadded = String.format("%8s", Integer.toBinaryString(n)).replace(' ', '0');
            boolean isEightChars = actual.length() == 8;
            boolean matchesJdk = expectedPadded.equals(actual);
            boolean roundTrips = Integer.parseInt(actual, 2) == n;
            if (!isEightChars || !matchesJdk || !roundTrips) {
                propertyFailures++;
                System.out.printf("FAIL   property check for n=%d -> %s%n", n, actual);
            }
        }
        if (propertyFailures == 0) {
            passed++;
            System.out.println("PASS   property check for all n in [0, 255]");
        } else {
            failed++;
        }

        System.out.printf("%n=== Results: %d passed, %d failed ===%n", passed, failed);
    }
    /**
     * Task: Without using Integer.toBinaryString, 
     * write a method String toBinary8(int n) that returns the 8-bit binary representation of a number n where 0 ≤ n ≤ 255.
     * For example, toBinary8(13) returns "00001101" and toBinary8(255) returns "11111111".
     * @param number decimal number 0 ≤ n ≤ 255
     * @return binary string
     */
    public String toBinary(int number) {
        // number to binary
        // divide by 2, the remainder is the bit representation is the lsb, then divide the quotient by 2 and go on till the quotient reaches 0
        if (number == 0) {
            return "00000000";
        }
        StringBuilder builder = new StringBuilder();
        int quotient = number;
        while (quotient > 0) {
            int remainder = quotient % 2; // 0 or 1
            quotient = quotient / 2;
            builder.append(remainder);
        }
        return String.format("%8s", builder.reverse().toString()).replace(' ', '0');
    }   
}
