"""Threading is the main module in python which supports multi threading
"""
import threading
import time

def threading_basics_demo() -> None:
    """This function describes the basics of threading module
    I will add more complexity to the function as i learn threading
    
    Functions or Classes learned:
    thread.Thread()
    thread.start()
    thread.join()
    """
    # A unit of work which can be done in background
    def work(worker_id: int) -> None:
        print(f"worker {worker_id} started")
        time.sleep(5)
        print(f"worker {worker_id} completed")

    # range(stop) -> range object
    # range(start, stop[, step]) -> range object
    # start default is zero, start is inclusive, end is exclusive

    # Thread(group=None, target=None, name=None, args=(), kwargs=None, *, daemon=None)
    # #*group* should be None; reserved for future extension when a ThreadGroup class is implemented.
    # *target* is the callable object to be invoked by the run() method. Defaults to None, meaning nothing is called.
    # *name* is the thread name. By default, a unique name is constructed of the form "Thread-N" where N is a small decimal number.
    # *args* is a list or tuple of arguments for the target invocation. Defaults to ().
    # *kwargs* is a dictionary of keyword arguments for the target
    threads: list[threading.Thread] = []
    for i in range(3):
        thread = threading.Thread(target=work, name="worker" + str(i), args=(i,))
        threads.append(thread)
        thread.start()
    
    # join(timeout=None)
    # join blocks the calling thread until the thread whose join() method is called terminates or timeout occurs
    # timeout is a floating point number in seconds
    # As join() always returns None, you must call is_alive() after join() to decide whether a timeout happened
    # A thread can be join()ed many times.
    # join() raises a RuntimeError if an attempt is made to join the current thread or a thread which is not started yet
    for th in threads:
        print("Waiting for thread", th.name)
        th.join()

    print("Main Process Completed")

def race_condition_demo(thread_count: int = 100) -> None:
    """All threads share main memory of the process. An update to the shared memory (ex: incrementing a variable) is usually not atomic. it involves read, add and write operations 
    when multiple thread is trying to update the shared memory, there is no guarentee of the order and atomicity of the update.
    Multiple threads races to update the memory, this is called Race Condition.

    Ex:
    counter = 0
    Thread A reads counter as 0
    Thread B reads counter as 0
    Thread A updates and write counter as 1
    Thread B updates and write counter as 1, (Thread A work is lost here)
    """
    counter: int = 0

    # this unit of work is not atomic, it involves read, add, write at low level
    def inc() -> None:
        nonlocal counter
        current_value = counter
        time.sleep(0.001) # sleep is needed so that the code doesn't complete very fast
        current_value += 1
        counter = current_value
    
    # simulate race condition 
    threads: list[threading.Thread] = []
    for i in range(thread_count):
        thread = threading.Thread(name="Race Condition Demo Thread" + str(i), target=inc)
        threads.append(thread)
        thread.start()

    # wait for all thread to complete
    for th in threads:
        th.join()

    print(f"Race Condition Demo: Expected: {thread_count}, Actual: {counter}")

def thread_lock_demo() -> None:
    """Thread Lock Demonstractes the threading.Lock() class and its features.
    A lock object is a synchronization primitive.  To create a lock, call threading.Lock().  Methods are:

    acquire() -- lock the lock, possibly blocking until it can be obtained
    release() -- unlock of the lock
    locked() -- test whether the lock is currently locked

    A lock is not owned by the thread that locked it; another thread may unlock it.  
    A thread attempting to lock a lock that it has already locked will block until another thread unlocks it. Deadlocks may ensue.

    Mental Picture: threading.Locks are like real world Locks where all threads have the key to lock and unlock.
    The State has be Locked to be Unlocked and UnLocked to be Locked
    """
    lock = threading.Lock()

    print("acquired lock for the first time:", lock.acquire()) # True as the lock is unlocked and Lock is acquired
    # lock.acquire() - calling acquire on the locked lock will block the called thread
    
    # this can be prevented by modifying the behaviour of the acquire process
    print("non blocking attempt to acquire a locked lock, lockAcquired:", lock.acquire(blocking=False)) # False, as the lock cannot be acquired as it is already in locked state
    print("blocking with timeout attempt to acquire a locked lock, lockAcquired:", lock.acquire(blocking=True, timeout=1)) # False, as the lock cannot be acquired as it is already in locked state

    print("check the state of locked Lock, lockLocked", lock.locked()) # True

    def unlock(lock: threading.Lock, wait_sec: int = 5):
        print("lockLocked:", lock.locked())
        print(f"waiting for {wait_sec} seconds before trying to unlock..")
        time.sleep(wait_sec)
        try:
            lock.release()
        except RuntimeError as err:
            # this error happens if the lock is already released
            print("error during releasing a lock", repr(err))
        else:
            print("lock Released Successfully.")

    thread = threading.Thread(name="Lock Demo Thread", target=unlock, args=(lock,))
    thread.start()

    # with statement will clean the resources automatically
    # with statement works with objects called Context Managers. 
    # Any object used with a with statement must implement two built-in methods
    # __enter__(): Runs before the code block starts. It sets up the resource (e.g., opens the file) and assigns it to the variable after the as keyword.
    # __exit__(): Runs after the code block finishes or crashes. It handles clean-up (e.g., closes the file or releases a lock) and manages errors.
    with lock as locked:    
        print("locked again:", locked)                
    thread.join()

    print("lock Demo Completed. Lock Unlocked:", (not lock.locked()))

def atomic_updates_demo(thread_count: int = 100) -> None:
    """Atomic Updates demonstrates how Race COndition can be solved using using threading.Lock"""
    counter: int = 0
    lock = threading.Lock()

    # this unit of work is not atomic, it involves read, add, write at low level
    def inc() -> None:
        nonlocal counter
        # The critical section is the smallest part of code that must not be executed by multiple threads at the same time.
        with lock:
            current_value = counter
            time.sleep(0.001) # sleep is needed to simulate the work
            current_value += 1
            counter = current_value
    
    # simulate race condition 
    threads: list[threading.Thread] = []
    for i in range(thread_count):
        thread = threading.Thread(name="Race Condition Demo Thread" + str(i), target=inc)
        threads.append(thread)
        thread.start()

    # wait for all thread to complete
    for th in threads:
        th.join()

    print(f"Atomic Updates Demo ith Locks: Expected: {thread_count}, Actual: {counter}")

def deadlock_demo() -> None:
    """Deadlock is a condition where threads waits for each other to relase the lock and stuck forever
    Deadlock can be avoided by
        Use fewer locks.
        Keep lock scope small.
        Avoid nested locks when possible.
        Use a consistent lock acquisition order.
        Use higher-level tools like Queue when threads need to pass work around.
        Use timeout with lock.acquire(timeout=...) when appropriate.
    """
    lock_a = threading.Lock()
    lock_b = threading.Lock()

    # deadlocks can be avoided by using the same lock order
    # with lock_a:
    #    with lock_b:
    #       //do work
    # in both the task
    def task_1() -> None:
        current_thread_name = threading.current_thread().name
        with lock_a:
            print(f"lock_a acquired by {current_thread_name}")
            time.sleep(1)
            print(f"{current_thread_name} waiting to acquire lock_b")
            with lock_b:
                pass
        print(f"{current_thread_name} completed")

    def task_2() -> None:
        current_thread_name = threading.current_thread().name
        with lock_b:
            print(f"lock_b acquired by {current_thread_name}")
            time.sleep(1)
            print(f"{current_thread_name} waiting to acquire lock_a")
            with lock_a:
                pass
        print(f"{current_thread_name} completed")
    
    thread_a = threading.Thread(name="worker-1", target=task_1)
    thread_b = threading.Thread(name="worker-2", target=task_2)
    
    thread_a.start()
    thread_b.start()

    thread_a.join()
    thread_b.join()
    print("this message will never be printed")
    
def thread_local_demo() -> None:
    """Thread Local Demo demonstrates the use of threading.local() class
    threading.local() is a subclass of dict that provides a way to store data that is local to a thread.
    all local variables inside a function and all immutable arguments passed are effectively thread local
    """
    local_data = threading.local()
    def worker() -> None:
        local_data.value = 10
        print(f"value of local_data.value in thread {threading.current_thread()} is {local_data.value}")

    # this assignment should not affect the worker thread data
    local_data.value = 20
    print(f"value of local_data.value in thread {threading.current_thread()} is {local_data.value}")

    thread = threading.Thread(name="local_data_demo", target=worker)
    thread.start()
    thread.join()
    
    # even after the worker thread assigned a new value to the value it will not affect the main thread data
    print(f"value of local_data.value in thread {threading.current_thread()} is {local_data.value}")
        
    




    

