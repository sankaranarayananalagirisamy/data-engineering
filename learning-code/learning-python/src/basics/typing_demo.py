"""Python is a dynamically typed language. the type checks happen only at runtime. 
This might be helpful for fast development and prototyping, but in large systems which has 1000 of lines of code, dymanic typing becomes liability
To Overcome this drawback python has introduced annotation based typing declaration for python which can be verified by static code analysis
The python type annotations is never checked by python intrepretor
"typing" module provides basic modules for python typing system. Starting from Python v3.9+, many type hints available in typing module has been directly integrated in python builtins
"""

def add():
	"""Function which demonstrates the dangers of dynamic typing
	input function returns a string value. n1 + n2 concatenates two string
	This function successfully executes and will not throw exception, which will produce bugs hard to debug
	"""
	n1 = input("Enter first Number:")
	n2 = input("Enter second Number:")
	print(f"{n1} + {n2} = {n1+n2}")

def process_payment(amount, tax_rate):
    """Demonstrates the flaws of dynamic typing.
    if thee documentation doesn't give information regarding the input data type,
    it will be hard to understand what arguments should be passed
    """
    # 1. Issue: Silent Data Corruption (String multiplication instead of math)
    # If amount is a string '100' and tax_rate is an integer 3, 
    # Python duplicates the string instead of multiplying the numbers.
    total_tax = amount * tax_rate
    
    # 2. Issue: Delayed Runtime Crash
    # The code breaks here only when it tries to add a string/integer to a float.
    grand_total = amount + total_tax
    
    return grand_total

def add_with_type_hints():
	"""we could provide type hints to python object so that it would be clear to developer what type of arguments to pass
	Also a static type checker can be integrated into IDE and build process, which can arrest most of the type related issues
	There are many static analyssis tool, we are going to use mypy to do type checking
	This function demonstrates the basic type hints

	python -m mypy --check-untyped-defs typing_demo.py # this will produce errors as sring value from input() is assigned to n1 and n2 with type hint 'int'
	The --check-untyped-defs flag tells MyPy to type-check the bodies of functions that do not have type annotations.
	By default, MyPy completely ignores any function that lacks a type signature (e.g., missing an argument or return type). 
	Enabling this flag forces MyPy to look inside those unannotated functions and flag obvious type errors.
	"""
	n1: int = input("Enter first Number:")
	n2: int = input("Enter second Number:")
	print(f"{n1} + {n2} = {n1+n2}")

def basic_type_hints_success() -> None:
    """This function demonstrates the type hints for basic data types. type hints for basic data types are built-in in python
    int,float,complex,bool,bytes,str,None
    """
	i: int =  10
	ib: int = True # int can accomodate bool as bool is a special type of int
	
	# float can accomodate int
	# Method resolution order in python is:
    #   Integral (int)
    #   Rational (float)
    #   Real
    #   Complex (complex)
    #   Number
    #   builtins.object
    # so int is derviced from float, int a subsclass can be used instead of parent class (float)
	f: float = 10.0
	fi: float = 10
	
	c: complex = 2 + 4j
    ci: complex = 12 # complex can accomodate int, type checker will not raise issue
    cf: complex = 12.0 # complex can accomodate float, type checker will not raise issue

    b: bool = True
    by: bytes = b"hello"
    s: str = "hello"
    n: None = None

def basic_collection_hints_success() -> None
    """This function demonstrates the type hints for python collection types
    comonly used collection : list, set, tuple, dict, frozenset, bytearray
    """
    
    

if __name__ == "__main__":
	# add() # Function 1 which demonstrates the disadvantages of dynamic typing

	# Scenario A: Correct usage works perfectly
	print("Scenario A:", process_payment(100.0, 0.05))  # Output: 105.0

	# Scenario B: Passing incorrect types (String and Int)
	try:
	    # A user accidentally passes a string from a web form ('100') 
	    # and an integer for tax_rate (2)
	    result = process_payment('100', 2)
	except TypeError as e:
	    print(f"\nScenario B Crashed! Error: {e}")	    
