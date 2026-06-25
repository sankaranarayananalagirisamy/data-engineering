"""Queue basics demonstrates the basics of queue module.
python queue module implements a 
- FIFO queue (queue.Queue(maxsize = 0))
- FILO queue (queue.LifoQueue(maxsize = 0))
- Priority queue (queue.PriorityQueue(maxsize = 0))

Functions or Classes learned:
queue.put(item, block=True, timeout=None)
queue.get(block=True, timeout=None)
queue.get_nowait()
queue.put_nowait(item)
queue.task_done()
queue.join()
queue.qsize()
queue.empty()
queue.full()
"""

import queue
import threading

def queue_basics_demo() -> None:
    """Queue basics demonstrates how to create and use queue.Queue
    This function demonstrates the multiple producer and consumers using the queue
    """
    queue_size: int = 50
    producers_count: int = 1
    consumers_count: int = 4
    SENTINEL_VALUE = object()
    # create a first in first out queue
    task_queue: queue.Queue[object] = queue.Queue(queue_size)

    def produce(worker_id: int, no_of_tasks:int = 100) -> None:
        for i in range(no_of_tasks):
            task_queue.put(f"producer-{worker_id}-task-{i}", block=True)
        print(f"producer-{worker_id} produced {no_of_tasks} tasks")


    def consume(worker_id: int) -> None:
        # Queue.shutdown() was added in Python 3.13, so this sentinel pattern is common before 3.13
        count = 0
        while True:
            item = task_queue.get(block=True)
            try: 
                if item is SENTINEL_VALUE:
                    break
                print(f"{item} consumed")
                count += 1
            finally:
                task_queue.task_done()
        print(f"consumer-{worker_id} consumed {count} tasks")

    # consumers will wait for the tasks to be produced
    c_threads = []
    for i in range(consumers_count):
        thread = threading.Thread(target=consume, args=(i,))
        c_threads.append(thread)
        thread.start()

    # producers will produce the tasks
    p_threads = []
    for i in range(producers_count):
        thread = threading.Thread(target=produce, args=(i,200,))
        p_threads.append(thread)
        thread.start()

    wait_for_threads(p_threads)

    # signal consumers that there will be no more tasks
    # each consumer thread needs a SENTINEL_VALUE to exit
    for i in range(consumers_count):
        task_queue.put(SENTINEL_VALUE)

    # wait for the consumers to consume all the tasks
    task_queue.join()
    wait_for_threads(c_threads)
    print("All tasks complete")


def wait_for_threads(threads: list[threading.Thread]) -> None:
    for thread in threads:
        thread.join()

    


