"""Data Types and Operators provides a hands-on learning for the commonly used data types and operators in python

Summary of the Basic Data Types by category:
    String Type:
        str

    Binary Types:
        bytes
        bytearray
        memoryview
"""

import numbers

def numeric_types_demo() -> None
    """numeric_types_demo function demonstrates the basic numeric data types in python
    basic numeric data types are (int, float, complex)
    """
    # how to create a numeric type objects
    # Since python is a dynamic typed language, there is no need to declare variable type.
    # A numeric object can be created using numeric literals or using class constructor
    i = -10
    f = 23.45
    c = 23 - 4j

    # Numbers can be created by calling constructor of numeric class
    i_f = int(-20.77) # -20, drops the decimal part 
    f_f = float(34) # 34.0
    c_f = complex(real=2 , imag=-3) # creates 2 - 3j 

    # constructor signature for creating complex numbers: complex(real=0, imag=0)
    # constructor signature for creating float numbers: float(x=0, /)
    f = float("-34.56")     # -34.56

    # constructor signature for creating int numbers:
    
    # int([x]) -> integer
    # int(x, base=10) -> integer
 
    # Convert a number or string to an integer, or return 0 if no arguments
    # are given.  If x is a number, return x.__int__().  For floating point
    # numbers, this truncates towards zero.

    # If x is not a number or if base is given, then x must be a string,
    # bytes, or bytearray instance representing an integer literal in the
    # given base.  

    # The literal can be preceded by '+' or '-' and be surrounded
    # by whitespace.  The base defaults to 10.  Valid bases are 0 and 2-36.
    # Base 0 means to interpret the base from the string as an integer literal.
    # >>> int('0b100', base=0)
    # 4

    # From a numeric string
    d = int("123")       # 123

    # From a string with surrounding whitespace
    e = int("   123   ") # 123

    # From a string with explicit sign
    f = int("+123")      # 123
    g = int("-123")      # -123

    # From a string with a specified base
    h = int("1010", 2)   # 10, binary
    i = int("12", 8)     # 10, octal
    j = int("10", 10)    # 10, decimal
    k = int("A", 16)     # 10, hexadecimal

    # From strings with prefixes, using base 0 for auto-detection
    l = int("0b1010", 0) # 10, binary prefix
    m = int("0o12", 0)   # 10, octal prefix
    n = int("0xA", 0)    # 10, hexadecimal prefix

    # From a boolean: bool is a subclass of int
    o = int(True)        # 1
    p = int(False)       # 0

    # From bytes
    q = int(b"678")      # 678

    # From bytearray
    r = int(bytearray(b"123"))  # 123


def numeric_pryamid_demo() -> None
    """numeric pryamid demonstrates the relationship between numbers type
        Integral         int is a implementation of Integral
        Rational         float is a implementation of Rational
        Real             fractions.Fraction is a implementation of Real
        Complex          complex is a implementation of Complex   
        Number           All numeric types are instances of Number
        builtins.objects All types are objects

        Parent to child Class:
        object -> Number -> Complex -> Real -> Rational -> Integral
        if issubclass(C, P):
            isinstance(C(), P) # True

        so the typing system usually accepts int where float or complex is expected
        and accepts float where complex is expected
    """
    isinstance(10, numbers.Number) # True for all Numbers
    isinstance(10, numbers.Complex) # True
    isinstance(10, numbers.Rational) # True


