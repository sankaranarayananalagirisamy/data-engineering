import sys

"""Arguments given to the python script is stored as a list of string in variable 'argv' in 'sys' module
the first list item is the name of the 
- python script file 
- python module full path
followed by the arguments given to the script

if python is opened in interactive mode, the arguments is list of one empty string
"""
print("Arguments passed to this script is", sys.argv)

# open a terminal and try running the folllowing variations to understand the arguments
# python arguments.py
# python arguments.py "hello World"
# python arguments.py hello world
# python -m arguments "hello world"
# python -c "import sys; print(sys.argv)"
# python -c "import sys; print(sys.argv)" "hello world"
# echo "import sys; print(sys.argv)" python - "hello"