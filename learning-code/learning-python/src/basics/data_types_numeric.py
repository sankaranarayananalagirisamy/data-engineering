"""Data Types and Operators provides a hands-on learning for the built-in and standard numeric data type

Summary of the Basic Data Types by category:
    Numeric Types:
        int
        float
        complex

    Boolean Type:
        bool

    Other Numeric Types:
        fractions.Fraction
        decimal.Decimal
"""

import numbers
import decimal as dec
import fractions as fr 

def numeric_types_demo() -> None:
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


def numeric_pryamid_demo() -> None:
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
    issubclass(bool, int) # True

def decimal_number_demo() -> None:
    """decimal number demo function explains the need for decimal type numbers
    and explains the usage of decimal.Decimal
    """
    # accuracy of float
    # float is an approximation data type, this approximation might cause issues when precision is needed like financial transactions
    # floats have limited precision. With small fractions, the issue is representation error. 
    # With large numbers, the issue is loss of detail.
    # the errors can get accumulated over multiple arithmetic operations
    price = 19.99
    tax = 0.18
    total = price + (price * tax)  # 23.588199999999997, If you round inconsistently across millions of transactions, invoices, refunds, and ledgers can disagree.
    amount_due = 0.3
    total_amount_paid = 0.1 + 0.2
    if total_amount_paid != amount_due:
        print(f"total_amount_paid: {total_amount_paid}, amount_due: {amount_due}")

    # use decimal to represent the numbers exact and have precise rounding strategy
    # Decimal numbers can be created using integers, numeric string, from float ot from tuple
    # creating decimal numbers from float is discouraged as it might have lead to wrong precision
    darr: list = [None] * 8
    darr[0] = dec.Decimal() # 0
    darr[1] = dec.Decimal("-12")
    darr[2] = dec.Decimal(13)
    darr[3] = dec.Decimal("13.23") # decimal from float string is recommended than from float
    darr[4] = dec.Decimal(0.3) # Decimal('0.299999999999999988897769753748434595763683319091796875')
    darr[5] = dec.Decimal((0, (1,2,3,4), -2)) # Decimal('12.34')
    darr[6] = dec.Decimal((1, (1,2,3,4), 0)) # Decimal('-1234')
    darr[7] = dec.Decimal((1, (1,2,3,4), 2)) # Decimal('-1.234E+5')

    print(f"decimal creation demo: {darr}")

    # Any arithmetic operation between two Decimals will result in a Decimal
    # Any arithmetic operations between a s decimal and int will result in decimal
    # Arithmetic operation between decimal and float or complex will raise TypeError
    res: list = [None] * 2
    res[0] = dec.Decimal("0.1") / dec.Decimal("0.2")
    res[1] = dec.Decimal("0.1") * 3
    print("decimal arithmetic results:", res) 
    try:
        dec.Decimal("0.1") + 0.3
    except TypeError as err:
        print('dec.Decimal("0.1") + 0.3 raises:', repr(err))  
    try:
        dec.Decimal("0.1") + (3 + 3j)
    except TypeError as err:
        print('dec.Decimal("0.1") + (3 + 3j) raises:', repr(err))
    
def fraction_type_demo() -> None:
    """Some numbers in real world is fractions, ex: ratio, size of pipes or hardware equipments, probability heavily uses fractions
    To accomodate the same python has fractions.Fraction class
    Fraction is a subclass of numbers.Rational
    """

    # How to create a Fraction

    # Fraction(numerator=0, denominator=None)
    # This class implements rational numbers.
    # In the two-argument form of the constructor, 
    # Fraction(8, 6) will produce a rational number equivalent to 4/3. 
    # Both arguments must be Rational. The numerator defaults to 0 and the denominator defaults to 1 so that Fraction(3) == 3 and Fraction() == 0.
    # Fractions can also be constructed from:
    #   - numeric strings similar to those accepted by the float constructor (for example, '-2.3' or '1e10')
    #   - strings of the form '123/456'
    #   - float and Decimal instances
    #   - other Rational instances (including integers)
    res: list[fr.Fration|None] = [None] * 5
    res[0] = fr.Fraction(6, 2) # Fraction(3, 1)
    
    # arguments to create fractions should be numbers.Rational, float and str in not rational
    try:
        fr.Fraction("3", "4")  # TypeError: both arguments should be Rational instances
    except TypeError as err:
        print(f'fr.Fraction("3", "4") raises:', repr(err))
        
    try:
        fr.Fraction(3.0, 4.0)  # TypeError: both arguments should be Rational instances
    except TypeError as err:
        print(f'fr.Fraction(3.0, 4.0) raises:', repr(err))
    
    # fractions can be created from fraction strings        
    res[1] = fr.Fraction("-10/5") # Fraction(-2, 1)
    
    # fractions can be created from float literals
    res[2] = fr.Fraction("1.23")    # Fraction(123, 100)
    res[3] = fr.Fraction(1.23)      # Fraction(2769713770832855, 2251799813685248) , not encouraged
    res[4] = fr.Fraction()          # Fraction(0, 1)

    # Fraction + Fraction -> Fraction
    # Fraction + int      -> Fraction
    # Fraction + bool     -> Fraction, because bool is a subclass of int
    # Fraction + float    -> float
    # Fraction + complex  -> complex
    # Fraction + Decimal  -> TypeError
    
    # One nuance: exponentiation can differ:
    # Fraction(4, 9) ** Fraction(1, 2) # 0.6666666666666666 Fractional powers may produce float because the result may not be rational.
    print(f"fraction creation demo", res)


    