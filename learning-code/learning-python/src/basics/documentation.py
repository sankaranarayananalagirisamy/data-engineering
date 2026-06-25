"""
In python triple quoted strings preserves the intendation and new line as it is
It is used to document modules, classes and functions.
A module documentation appears first in the file before the import section
Module documentation can have infor about the module and its high level usage

The primary official standard is PEP 257, while major organizations have created structural styles to make docstrings easier to read and parse.

1. The Official Standard: PEP 257
The official Python standard for docstrings is defined in Python Enhancement Proposal 257 (PEP 257). It establishes the structural rules:

* Always use triple double quotes (\"""), even for single-line docstrings.
* Place a summary line on the very first line, starting with a capital letter and ending with a period.
* For multi-line docstrings, place a blank line between the summary and the detailed description.
* The closing quotes (\""") must be on a line by themselves.
Because PEP 257 only covers general layout rules, the community relies on three main style guides to format parameters, return types, and exceptions.

the below command is used to generate documentation and serve it in mentioned port
python -m pydoc -p 8080
"""

def demo_function():
    """demo function is a simple placeholder function to demonstrate the documentation of a function.
    This function does nothing 
    """
    pass

def notes_doc_demo():
    x = 10
    # python also supports single line documentation to document implementation logic
    # for developers
    # it can span multiple lines	
    x += 1

## Google Style
## The Google Python Style Guide is highly popular because it is clean, minimalistic, and reads like natural English.

def goolge_style_doc(distance: float, time: float) -> float:
    """Calculate the velocity of a moving object.

    Args:
        distance: The total distance traveled in meters.
        time: The total time taken in seconds.

    Returns:
        The calculated velocity in meters per second.

    Raises:
        ValueError: If time is less than or equal to zero.
    """
    if time <= 0:
        raise ValueError("Time must be greater than zero.")
    return distance / time

## NumPy Style
## The NumPy Style is preferred in data science, machine learning, and academic programming because it handles highly detailed mathematical inputs well. It uses underlines for section headers.

def numpy_style_doc(distance, time):
    """
    Calculate the velocity of a moving object.

    Parameters
    ----------
    distance : float
        The total distance traveled in meters.
    time : float
        The total time taken in seconds.

    Returns
    -------
    float
        The calculated velocity in meters per second.

    Raises
    ------
    ValueError
        If time is less than or equal to zero.
    """
    pass

## Sphinx / reStructuredText Style
## Sphinx is the native documentation generator for Python. It uses specific colon-prefixed tags (:param, :returns). It is powerful for building automated HTML documentation sites, though it is slightly harder for humans to read directly in the code.

def sphinx_style_doc(distance, time):
    """Calculate the velocity of a moving object.

    :param distance: The total distance traveled in meters.
    :type distance: float
    :param time: The total time taken in seconds.
    :type time: float
    :returns: The calculated velocity in meters per second.
    :rtype: float
    """
    pass