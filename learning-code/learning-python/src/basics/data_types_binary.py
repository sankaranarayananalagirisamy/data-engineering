"""Data Types and Operators provides a hands-on learning for the commonly used data types and operators in python

Summary of the Basic Data Types by category:
    Numeric Types:
        int
        float
        complex

    Boolean Type:
        bool

    String Type:
        str

    Binary Types:
        bytes
        bytearray
        memoryview

    Sequence Types:
        list
        tuple
        range

    Mapping Type:
        dict

    Set Types:
        set
        frozenset

    Other Numeric Types:
        fractions.Fraction
        decimal.Decimal

    Null / Absence Type:
        NoneType
        value: None

Summary of Python operators by category:
    Arithmetic operators:
        +     addition
        -     subtraction
        *     multiplication
        /     true division
        //    floor division
        %     modulo / remainder
        **    exponentiation

    Unary operators:
        +x    unary plus
        -x    unary minus
        ~x    bitwise invert

    Comparison operators:
        ==    equal to
        !=    not equal to
        >     greater than
        <     less than
        >=    greater than or equal to
        <=    less than or equal to

    Logical operators:
        and   logical AND
        or    logical OR
        not   logical NOT

    Assignment operators:
        =      assignment
        +=     add and assign
        -=     subtract and assign
        *=     multiply and assign
        /=     divide and assign
        //=    floor divide and assign
        %=     modulo and assign
        **=    exponent and assign
        &=     bitwise AND and assign
        |=     bitwise OR and assign
        ^=     bitwise XOR and assign
        >>=    right shift and assign
        <<=    left shift and assign
        :=     assignment expression / walrus operator

    Bitwise operators:
        &     bitwise AND
        |     bitwise OR
        ^     bitwise XOR
        ~     bitwise NOT
        <<    left shift
        >>    right shift

    Membership operators:
        in        value exists in a container
        not in    value does not exist in a container

    Identity operators:
        is        same object identity
        is not    different object identity

    Conditional expression:
        value_if_true if condition else value_if_false

    Access, call, and indexing operators:
        obj.attr              attribute access
        func(...)             function call
        obj[index]            indexing
        obj[start:end]        slicing
        obj[start:end:step]   slicing with step

    Collection and unpacking syntax:
        []     list literal / indexing
        ()     tuple literal / grouping / function call
        {}     dict or set literal
        :      slicing / dictionary key-value separator
        ,      item separator / tuple creation
        *      iterable unpacking
        **     dictionary unpacking / keyword argument unpacking

    Common membership-related functions and methods:
        any(iterable)             True if any item is truthy
        all(iterable)             True if all items are truthy
        len(container)            number of items
        seq.count(value)          count occurrences in a sequence
        seq.index(value)          find index in a sequence
        text.find(substring)      find substring position, or -1
        text.index(substring)     find substring position, or raise ValueError
        text.startswith(prefix)   check prefix
        text.endswith(suffix)     check suffix
        set.issubset(other)       check whether set is subset
        set.issuperset(other)     check whether set is superset
        set.isdisjoint(other)     check whether sets have no common elements
        dict.keys()               dictionary key view
        dict.values()             dictionary value view
        dict.items()              dictionary item view
        dict.get(key)             get value by key with optional default
        __contains__(self, item)  custom membership implementation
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


