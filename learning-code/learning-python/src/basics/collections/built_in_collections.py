"""
Built in collections studies about the basic built-in collection types and commonly used functions
The following built-in collection types are covered
- list
- tuple
- range
- set
- frozenset
- dict

| Type      | Ordered?  | Mutable?  | Allows duplicates? | Main use |
|---        |---:       |---:       |---:|---|
| `list` | Yes | Yes | Yes | Sequence of items that can change |
| `tuple` | Yes | No | Yes | Fixed sequence of items |
| `dict` | Yes | Yes | Keys unique | Key-value lookup |
| `set` | No practical order guarantee | Yes | No | Unique items, membership tests |
| `frozenset` | No practical order guarantee | No | No | Immutable set |

The following additional related concepts are covered:
Iterator and common sequence operation 
Identity, Order and Hashing of objects
"""

def list_type_demo() -> None:
    """lists are ordered sequence of heterogeneous items, list are mutable and allow duplicates"""
    
    res: dict[str, list[object]] = {}

    # various methods to create list
    res["list_from_literal"] = ["john doe", 35, "male", True]
    # list(iterable=(), /)
    # If no argument is given, the constructor creates a new empty list.
    # The argument must be an iterable if specified. 
    # list, set, tuple, range, dict all are instances of collections.abc.Iterable  
    res["empty_list"] = list() # empty list
    res["list_from_iterable"] = list({"name":"John doe", "age": 35, "sex": "male", "married": True}) # the keys will be used to create a list
    res["list_from_range"] = list(range(6))

    print(f"create list demo:", res)

    items = [10,20,30,40]
    
    # Add element to a list
    print(f"length of list: {len(items)}") # 4
    items.append(50) # adds 50 at the last
    items.extend((60, 70)) # extends the list by adding the items from the iterable
    items.insert(0, -10) # inserts the element at the given index
    items[0] = 0 # can change the elements by assigment operator, but it couldnot add a new element
    print(f"add elements to list: {items}")

    # Access list elements
    print(f"access items by index items[1] = {items[i]}")  # access by index, 20
    for i in items:
        print(f"accessing list in for loop: {i}")

    # removing elements from list
    items.remove(60) # removes the element 
    print(f"items.pop() removes the last element: {items.pop()}") # removes and returns the item at the last index
    # items.clear() # clear all elements from the list and set it to empty list

    # other useful methods
    print(f"index of 30 in {items} is {items.index(30)}") # find the index of an element, Raises ValueError if the element doesn't exists
    items.sort() # sort method sorts the list to ascending order in place.
    print(f"sorted list using items.sort(): {items}")
    items.reverse() # reverses the list
    print(f"list.reverse() reverses the list: {items}")
    print(f"list.count(ele) returns the number of occurences of a element: {items.count(20)}")
    print(f"list.copy() returns a shallow copy of the list, same can be achieved by list() method: {items.copy()}")

def slicing_demo() -> None:
    """Slicing refers to the concept of creating subscet of sequence from the original sequence objects using indices
    sequence types are ordered types:
    - list
    - tuple
    - range
    - str
    - bytes
    - bytearray
    """
    # seq_object[start_index_inclusive:end_index_exclusive:step]
    name = "JohnDoe"
    print(f"name[0:3]: {name[0:3]}") # Joh
    print(f"name[:]: {name[:]}") # JohnDoe, as start defaults to zeo and end is length of sequence
    print(f"name[4:]: {name[4:]}") # Doe
    print(f"name[:4]: {name[:4]}") # John
    print(f"name[0:]: {name[0::2]}") # step parameters skips the step count of parameter # JhDe
    print(f"name[100:200]: {name[100:200]}") # empty list [] as slicing is forgiving on indexes
    print(f"name[-1:-4:-1]: {name[-1:-4:-1]}") # eoD as the step is -1

    
    


