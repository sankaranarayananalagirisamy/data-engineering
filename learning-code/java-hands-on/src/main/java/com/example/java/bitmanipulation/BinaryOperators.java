package com.example.java.bitmanipulation;

public class BinaryOperators {
    public static void main(String[] args) {
        BinaryOperators module = new BinaryOperators();
        module.and();
        module.leftShift();
    }

    // binary & operator result in 1 only if both bits are set (1), else 0
    // it is like logical and, but for individual bits 1 = true, 0 = false
    // cumulative: a & b = b & a
    // associative: a & (b & c) = (a & b) & c
    // a & a = a
    // a & 0 = 0
    // a & b <= min(a, b)
    // a & (b | c) = (a & b) | (a & c)
    public void and() {
        int i = 3; //0011
        int j = 7; //0111
        System.out.printf("%d & %d = %d, binary format = %s%n", i, j, i & j, Integer.toBinaryString(i & j));
    }

    // cumulative: a | b = b | a
    // associative (a | b) | c = a | (b | c)
    // a | a = a
    // a | 0 = a
    // a | b >= max(a, b)
    public void or() {
        int i = 3;
        int j = 7;
        System.out.printf("%d | %d = %d, binary format = %s",i, i , i | j, Integer.toBinaryString(i | j));
    }

    // xor - either or , if either bit is same 0, different - 1
    // this property cab be used to turn off / on specific bits by creatig specific masks
    // cumulative: a ^ b = b ^ a 
    // associative: a ^ (b ^ c) = (a ^ b) ^ c
    // a ^ a = 0
    // a ^ 0 = a
    // applying same xor twice will undo it, (a ^ b) ^ b = a
    public void xor() {
        int i = 3;
        int j = 7;
        System.out.printf("%d | %d = %d, binary format = %s",i, i , i ^ j, Integer.toBinaryString(i ^ j));
    }

    // ~a - negates the a, changes the zero to one and one to zero, then it is intrepreted as 2's complement binary
    public void negate() {
        // negaate changes the zero to 1 and 1 to zero
        // the result is interpreted as 2 complement for
        int i = 3; // 0000 0000 0000 0011 -> 1111 1111 1111 1100 -> for integer number java interprets the binary as 2's complement.
        // so 1111 1111 1111 1100 -> MSB is 1 so ngative number -> 0000 0000 0000 0011 + 1 -> 100 -> -4
        System.out.println(~3); // -4
    }

    // shifts the lsb into x places and populate the shifted places with zero
    // Each left shift by 1 doubles the value (adds a 0 on the right = multiply by 2). So x << n == x * 2ⁿ
    public void leftShift() {
        // what would happen if the largest possible integer is left shifted,
        // what happens to the MSBs
        // the MSB would be lost, since the type is int it is interpreted as 2's complement binary
        System.out.printf("max value of integer = %d, binary representation = %s,%n", 
            Integer.MAX_VALUE, 
            Integer.toBinaryString(Integer.MAX_VALUE)
        );
        // 1111 1111 1111 1111 (Integer.MAX_VALUE) -> 1111 1111 1111 1110 (intrepreting as 2's complement) 
        // since MSB is 1 -> 0000 0000 0000 0001 + 1 -> 10 => -2
        System.out.printf("max_interger << 1 = , binary representtion: %s%n",
            Integer.MAX_VALUE << 1,
            Integer.toBinaryString(Integer.MAX_VALUE << 1)
        );
    }

    // Signed right shift (>>) — slide bits right; fill the vacated left side with copies of the sign bit (this is called sign extension). This preserves the number's sign.
    public void rightShift() {

    }
}
