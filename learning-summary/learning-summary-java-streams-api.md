# Java Streams API — Learning Summary

> Source: agent transcript [Java Streams API tutoring](8951b99d-1fd5-4c6b-8964-8fcc2817bbb2) · Level: intermediate Java (interview / exam prep)
>
> Scope: This summary covers **all 7 modules** of the learning path that were taught and passed. Pace was "thorough," lambdas kept as a separate foundation module, pure-Java focus with an interview lens.

## Learning Path Overview

```mermaid
flowchart LR
    M1["Module 1:<br/>Lambdas &amp;<br/>functional interfaces"] --> M2["Module 2:<br/>Stream anatomy<br/>&amp; pipeline model"]
    M2 --> M3["Module 3:<br/>Core intermediate ops"]
    M3 --> M4["Module 4:<br/>Terminal ops<br/>&amp; reduction"]
    M4 --> M5["Module 5:<br/>Collectors deep-dive"]
    M5 --> M6["Module 6:<br/>Primitive streams<br/>&amp; Optional"]
    M6 --> M7["Module 7:<br/>Parallel streams<br/>&amp; pitfalls"]
```

| # | Module | Key takeaway |
|---|--------|--------------|
| 1 | Lambdas & Functional Interfaces | A lambda is an *object* implementing a single-abstract-method interface; its type is decided by the target context. `Function`/`Predicate`/`Consumer`/`Supplier` are the streams API in disguise. |
| 2 | Stream Anatomy & Pipeline Model | A stream is a conveyor belt, not a container: source → intermediate (lazy) → terminal (triggers). Elements flow **vertically, one at a time**, enabling short-circuiting; streams are **single-use**. |
| 3 | Core Intermediate Operations | `map` is 1:1, `flatMap` is 1:N(≥0). `filter`/`map`/`peek` are stateless; `distinct`/`sorted`/`limit`/`skip` are stateful. `sorted` is a full barrier that blocks upstream short-circuiting. |
| 4 | Terminal Operations & Reduction | `reduce` (3 overloads) is *immutable* reduction; `collect` is *mutable* reduction. Identity must be a true identity. Short-circuiting matchers (`anyMatch`, `findFirst`) can't be expressed as `reduce` without losing early exit. |
| 5 | Collectors Deep-Dive | `groupingBy(classifier, downstream)` buckets by key then reduces each bucket; downstream collectors are the power move. `partitioningBy` = boolean special case; `toMap` needs a merge function on key collision. |
| 6 | Primitive Streams & `Optional` | `IntStream`/`LongStream`/`DoubleStream` avoid boxing and expose `sum`/`average`/`summaryStatistics`. `Optional` is a **return-type** tool; `orElse` always evaluates, `orElseGet` is lazy. |
| 7 | Parallel Streams & Pitfalls | `.parallel()` uses the shared common ForkJoinPool. Default to sequential. Correctness needs stateless + associative + side-effect-free ops; speed needs splittable source + large CPU-bound work — and you must measure. |

---

## Module 1: Lambdas & Functional Interfaces

### Summary

Intuition first: before Java 8, passing *behavior* (not data) into a method meant wrapping it in an anonymous class — lots of ceremony for one line of logic. A **lambda** is shorthand for exactly that: it is an **object that holds behavior**, a "recipe card" you hand to other code to run later.

The precise mechanic that most copy-paste users miss (and a classic interview question): **a lambda is not a free-floating function. It is an instance of a functional interface** — an interface with exactly one abstract method (the SAM, Single Abstract Method). The same lambda *text* can be a `Comparator`, a `Function`, or anything else; its type is decided by the **target type** in context. So:

```java
Predicate<String> isLong = s -> s.length() > 5;
```

is the compiler synthesizing an implementation of `Predicate.test(T)`. The `@FunctionalInterface` annotation is optional but makes the compiler enforce the "exactly one abstract method" rule.

The four interfaces in `java.util.function` you'll see everywhere — they *are* the streams API:

| Interface | Abstract method | Takes | Returns | Mnemonic |
|---|---|---|---|---|
| `Function<T,R>` | `R apply(T t)` | one value | a value | "transform T into R" |
| `Predicate<T>` | `boolean test(T t)` | one value | `boolean` | "yes/no question" |
| `Consumer<T>` | `void accept(T t)` | one value | nothing | "do something with it" |
| `Supplier<T>` | `T get()` | nothing | a value | "produce a value" |

These map directly onto `map` (takes a `Function`), `filter` (takes a `Predicate`), `forEach` (takes a `Consumer`).

**Method references** (`::`) are a shorter spelling when a lambda does nothing but call one existing method — purely cosmetic, same resulting object. The subtle one is the **bound vs unbound** distinction:

- `System.out::println` is a **bound** instance method reference — bound to the specific `out` object.
- `String::length` is an **unbound** instance method reference — the incoming argument *becomes* the receiver, so it's a `Function<String,Integer>`.

**Interview-grade lens:**

- **Effectively final:** a lambda can capture local variables only if they're never reassigned (effectively final). Instance/static fields have no such restriction.
- **`this`:** inside a lambda, `this` is the *enclosing* object — unlike an anonymous class, where `this` is the anonymous instance.
- A lambda runs **nothing** when created; it executes only when its method (`apply`/`test`/…) is called. That "defined now, run later" property is exactly what makes streams lazy.

### Diagram

```mermaid
flowchart TD
    L["Lambda text:<br/>s -&gt; s.length()"] -->|"target type decides"| CTX{"Context /<br/>expected type"}
    CTX -->|"Function&lt;String,Integer&gt;"| F["compiler synthesizes<br/>R apply(T) = s.length()"]
    CTX -->|"no input expected"| X["Supplier&lt;Integer&gt;<br/>ILLEGAL (needs an input s)"]
    F --> OBJ["A functional-interface<br/>OBJECT (runs only when<br/>.apply() is called)"]
```

### Code Examples

Recap — from the conversation (the four core interfaces, with method-reference forms):

```java
import java.util.function.*;

Function<String, Integer> length   = s -> s.length();          // or String::length
Predicate<Integer>        isEven    = n -> (n % 2) == 0;
Supplier<String>          supplier  = () -> "new-id";
Consumer<String>          printer   = s -> System.out.println(s); // or System.out::println

int len      = length.apply("hai");   // 3
boolean even = isEven.test(6);          // true
String id    = supplier.get();          // "new-id"
printer.accept("hello world");
```

New — added to extend the concept (composing functional interfaces, plus the bind-vs-unbind distinction in one place):

```java
import java.util.function.*;

// Function composition: andThen runs left-to-right, compose runs right-to-left
Function<String, String> trim  = String::trim;
Function<String, String> upper = String::toUpperCase;
Function<String, String> clean = trim.andThen(upper);   // trim THEN upper
System.out.println(clean.apply("  hi  "));               // "HI"

// Predicate combinators: and / or / negate
Predicate<Integer> positive = n -> n > 0;
Predicate<Integer> even     = n -> n % 2 == 0;
Predicate<Integer> posEven  = positive.and(even);
System.out.println(posEven.test(4));   // true
System.out.println(posEven.test(-4));  // false

// Bound vs unbound method reference, side by side
Supplier<Long> nowMillis = System::currentTimeMillis;    // bound (static)
Function<String, Integer> parse = Integer::parseInt;     // static method ref
Function<String, Integer> sizeOf = String::length;       // UNBOUND: arg becomes receiver
```

### Q&A (from the conversation)

- **Q: Why can `x -> x.length()` be assigned to `Function<String, Integer>` but not `Supplier<Integer>`?**
  **A:** `Function<String,Integer>` needs *input → output*; the lambda takes an `x` and returns its length, which fits. `Supplier<Integer>` is *no input → output* (`T get()` takes nothing), so a lambda that requires an `x` to act on cannot satisfy it.

- **Q: Rewrite `name -> name.toUpperCase()` as a method reference.**
  **A:** `String::toUpperCase` — **no parentheses** (a method reference names a method, it never invokes it). It's the unbound "instance method of an arbitrary object of a type" form: the incoming `String` becomes the receiver, so the reference is a `Function<String,String>`.

- **Q: What makes an interface a *functional interface*, and is `@FunctionalInterface` required?**
  **A:** Exactly one abstract method (SAM). `@FunctionalInterface` is **optional** — it's a compile-time guard that makes the compiler reject the interface if it doesn't have exactly one abstract method. Lambdas work without it.

- **Q: Can `(a, b) -> a + b` be assigned to `Function<Integer, Integer>`?**
  **A:** No — `Function` takes a single argument. A two-argument lambda fits `BinaryOperator<Integer>` or `BiFunction<Integer,Integer,Integer>`.

- **Q: In `Integer::parseInt`, is `parseInt` static or instance, and what shape does it fit?**
  **A:** Static. It fits `Function<String, Integer>` (`String` in → `Integer` out).

### Practice Problems

1. `[easy]` Declare a `BiFunction<Integer, Integer, Integer>` that multiplies its two arguments, then call it on `(6, 7)`.
2. `[easy]` Convert each lambda to a method reference: (a) `s -> s.isBlank()`, (b) `() -> new ArrayList<String>()`, (c) `(a, b) -> a.compareTo(b)` for `String a, b`.
3. `[medium]` This does not compile: `int factor = 2; Function<Integer,Integer> f = x -> x * factor; factor = 3;`. Explain why, and give a one-line fix that keeps the multiply-by-2 behavior.
4. `[medium]` Using `Predicate` combinators, build a single predicate `validUsername` that is true when a `String` is non-blank **and** length ≤ 12 **and** not equal to `"admin"`.
5. `[hard]` Explain the difference in what `this` refers to inside (a) a lambda and (b) an anonymous class, both defined inside an instance method of class `Foo`. Why does it matter when registering a callback that calls `this.someField`?

<details>
<summary>Solutions</summary>

1. `BiFunction<Integer,Integer,Integer> mul = (a, b) -> a * b; mul.apply(6, 7); // 42`
2. (a) `String::isBlank`, (b) `ArrayList::new`, (c) `String::compareTo` (unbound — first arg is the receiver, second is the parameter).
3. A lambda can only capture local variables that are *effectively final*; reassigning `factor` to `3` breaks that, so the capture is illegal. Fix: don't reassign it — e.g. `final int factor = 2;` and remove the later `factor = 3;` (or capture a constant `x -> x * 2`).
4. `Predicate<String> validUsername = ((Predicate<String>) s -> !s.isBlank()).and(s -> s.length() <= 12).and(s -> !s.equals("admin"));` — or build them as named predicates and chain `.and(...)`.
5. In a lambda, `this` is the **enclosing `Foo` instance**, so `this.someField` reads `Foo`'s field. In an anonymous class, `this` is the **anonymous instance**, so `this.someField` would need to be a field of that anonymous class (and to reach `Foo`'s you'd write `Foo.this.someField`). It matters because a callback written as a lambda transparently sees the outer object's state, while an anonymous class shadows `this`.

</details>

---

## Module 2: Stream Anatomy & the Pipeline Model

### Summary

Intuition first: a `List` is a **box of data** — it stores elements, you can index it, iterate it many times. A `Stream` is **not storage**; it's a *pipeline of operations* describing **how to process** a sequence of elements that flow through it — a factory conveyor belt. The belt holds nothing once it has run, which is exactly why a stream is **single-use**.

Every pipeline has three kinds of parts:

| Part | Examples | Returns | When it runs |
|---|---|---|---|
| **Source** | `collection.stream()`, `Stream.of(...)`, `IntStream.range(...)` | a `Stream` | — |
| **Intermediate** | `filter`, `map`, `sorted`, `limit`, `distinct` | another `Stream` | **never on its own** (lazy) |
| **Terminal** | `collect`, `count`, `forEach`, `reduce`, `anyMatch` | a result (or void) | triggers the whole pipeline |

**The rule that explains everything:** intermediate operations are **lazy** — they only build up the recipe. **Nothing executes until a terminal operation is invoked.** No terminal op ⇒ no work.

Two famous properties:

1. **Laziness + short-circuiting.** Elements are pulled through **one at a time, vertically** (the first element flows all the way through before the second is sourced), *not* horizontally (filter all, then map all). This is why `findFirst` / `limit` can stop early and never even ask the source for later elements.
2. **Single-use.** After a terminal op runs, the stream is consumed; reusing it throws `IllegalStateException: stream has already been operated upon or closed`. To process the same data again, re-create the stream from the source.

Streams also **never mutate the source** — `names.stream().map(...)` leaves `names` untouched and produces new data.

**Data/design lens:** returning a `Stream` from a method is often a smell — it leaks a lazy, single-use, must-be-consumed resource that a caller can easily misuse (consume twice) or forget to terminate. Prefer returning a materialized `List`. The exception is deliberately exposing a lazy pipeline for huge/infinite data where the caller should control consumption.

### Diagram

```mermaid
flowchart LR
    SRC["Source<br/>list.stream()"] --> I1["filter (lazy)"]
    I1 --> I2["map (lazy)"]
    I2 --> T{"Terminal?<br/>e.g. collect / count"}
    T -->|"present"| RUN["Pipeline executes<br/>elements pulled vertically,<br/>one at a time"]
    T -->|"absent"| NOOP["Nothing happens<br/>(recipe only)"]
    RUN --> DONE["Stream consumed<br/>(reuse -&gt; IllegalStateException)"]
```

### Code Examples

Recap — from the conversation (laziness, short-circuiting, single-use):

```java
// (a) No terminal op => the pipeline is just an unexecuted recipe; nothing runs.
someList.stream().filter(x -> x > 10).map(x -> x * 2);   // does nothing

// (b) Short-circuiting: "cherry" is never checked, because findFirst stops early.
Optional<String> first = Stream.of("apple", "banana", "cherry")
    .filter(s -> { System.out.println("checking " + s); return s.startsWith("b"); })
    .findFirst();
// prints: checking apple / checking banana

// (c) Single-use
Stream<String> s = Stream.of("a", "b");
s.forEach(System.out::println);   // OK
s.forEach(System.out::println);   // IllegalStateException
```

New — added to extend the concept (proving "vertical, one-at-a-time" flow with interleaved logging, and the safe re-run pattern):

```java
List<Integer> nums = List.of(1, 2, 3);

// Interleaved logging shows VERTICAL flow: each element goes all the way
// through filter THEN map before the next element is sourced.
List<Integer> out = nums.stream()
    .peek(n -> System.out.println("source " + n))
    .filter(n -> { System.out.println("  filter " + n); return n % 2 == 1; })
    .map(n -> { System.out.println("    map " + n); return n * 10; })
    .collect(java.util.stream.Collectors.toList());
// source 1 / filter 1 / map 1 / source 2 / filter 2 / source 3 / filter 3 / map 3
// out = [10, 30]

// Safe "process twice": re-create the stream from the SOURCE each time
java.util.function.Supplier<Stream<Integer>> pipeline =
    () -> nums.stream().filter(n -> n > 1);
long count = pipeline.get().count();          // fresh stream
List<Integer> list = pipeline.get().collect(java.util.stream.Collectors.toList()); // another fresh stream
```

### Q&A (from the conversation)

- **Q: I wrote `someList.stream().filter(...).map(...)` and nothing happens. Why?**
  **A:** There is no terminal operation. Only lazy intermediate ops were called, so the pipeline is an unexecuted recipe — zero work happens.

- **Q: In the short-circuit example, why is `"cherry"` never checked?**
  **A:** Elements flow vertically, one at a time. `"apple"` fails the filter, `"banana"` passes → `findFirst` now has its answer and **stops pulling**, so the source is never asked for `"cherry"`.

- **Q: A method returns a `Stream`; a caller iterates it twice and the second call throws. Why, and what should the method return instead?**
  **A:** The stream is already consumed (single-use) → `IllegalStateException`. Return a materialized `List` instead, so the caller can iterate freely. Returning a `Stream` leaks a lazy, single-use resource and is generally a design smell.

- **Q: Does `.sorted()` sort immediately?**
  **A:** No — `sorted` is a (stateful) intermediate op; it does nothing until a terminal runs. It must **buffer** all elements before it can emit any, which is why it's "stateful."

- **Q: Does `list.stream().map(x -> x + 1)` modify the original list?**
  **A:** No. `map` produces new values into a new stream; the source list is untouched. (Caveat: if your mapping lambda mutates the *objects* it receives, that's a side-effect bug — but the list structure is never modified.)

### Practice Problems

1. `[easy]` What does `Stream.of("a", "b", "c").map(String::toUpperCase);` print, and why?
2. `[easy]` Name the three structural parts of a pipeline and state which one triggers execution.
3. `[medium]` Given `Stream<Integer> s = Stream.of(1,2,3,4);`, write code that prints the count **and** the max. Why can't you just call `s.count()` then `s.max(...)` on the same `s`?
4. `[medium]` Predict the printed lines: `Stream.of(5,6,7).peek(n -> System.out.print("p"+n+" ")).filter(n -> n > 5).findFirst();`
5. `[hard]` A teammate exposes `public Stream<Order> recentOrders()`. Give two concrete failure modes a caller can hit, and rewrite the signature to avoid both while still supporting "process lazily for very large data."

<details>
<summary>Solutions</summary>

1. It prints **nothing** — `map` is a lazy intermediate op and there is no terminal operation, so the pipeline never runs.
2. Source → intermediate → terminal; the **terminal** operation triggers execution.
3. Materialize once, then query: `List<Integer> list = s.collect(Collectors.toList()); long c = list.size(); int max = list.stream().max(Comparator.naturalOrder()).get();`. You can't call two terminals on the same `s` because the first terminal consumes it (single-use) → `IllegalStateException`.
4. `p5 p6 ` — `5` is sourced (`p5`), fails filter; `6` is sourced (`p6`), passes, `findFirst` short-circuits, so `7` is never sourced.
5. Failure modes: (a) the caller iterates the returned stream twice → `IllegalStateException`; (b) the caller never invokes a terminal, so nothing runs / a resource-backed stream isn't closed. Rewrite: return `List<Order> recentOrders()` for normal use; for genuinely large/lazy needs offer `void forEachRecentOrder(Consumer<Order> action)` or accept a collector — keeping control of consumption inside the method.

</details>

---

## Module 3: Core Intermediate Operations

### Summary

Intuition first: intermediate operations reshape a stream mid-pipeline. Split them into the **simple shapers** and the **flattener**.

| Op | Takes | Does | Stateful? |
|---|---|---|---|
| `filter` | `Predicate<T>` | keeps elements where test is true | no |
| `map` | `Function<T,R>` | transforms each element 1→1 | no |
| `flatMap` | `Function<T, Stream<R>>` | expands each element to many, then concatenates | no |
| `distinct` | — | removes dups via `equals`/`hashCode` | **yes** (remembers seen) |
| `sorted` | — or `Comparator<T>` | orders elements | **yes** (buffers all) |
| `limit(n)` | `long` | first `n`, then short-circuit | **yes** (counter) |
| `skip(n)` | `long` | discards first `n` | **yes** (counter) |
| `peek` | `Consumer<T>` | observe each element, pass through | no |

Two crucial points:

- **`map` is strictly 1→1** — stream length unchanged, only element type/value changes. **`flatMap` is 1→N (N ≥ 0)** — each element becomes a *sub-stream*, and all sub-streams are concatenated into one flat stream (returning an empty stream contributes nothing). Using `map` where you mean `flatMap` gives you a nested `Stream<Stream<T>>`.
- **Statefulness & short-circuiting (the senior-level insight):** operations split into:

| Type | Examples | Can short-circuit upstream? |
|---|---|---|
| **Stateless** | `filter`, `map`, `flatMap`, `peek` | Yes — pass elements one at a time |
| **Stateful, bounded** | `distinct`, `limit`, `skip` | Partially — `distinct` can emit as it goes |
| **Stateful, full barrier** | `sorted` | **No** — must consume the entire stream first |

So a `limit(2)` placed *after* `sorted()` does **not** save the sort: `sorted` is a barrier that must pull and buffer *all* upstream elements (forcing `filter`/`distinct` before it to run fully) before it can emit even one element in order. `limit` only trims how many sorted elements get pushed downstream — the expensive consume-and-sort already happened.

**Performance takeaway:** put `filter` and `limit` **as early as possible**, before `sorted`/`distinct`, so you sort/dedup fewer elements. And order `distinct` *after* any normalizing `map` (e.g. lowercase) so that `"Quick"` and `"quick"` collapse correctly.

### Diagram

```mermaid
flowchart TD
    A["Upstream elements"] --> SL["Stateless ops<br/>filter / map / flatMap / peek<br/>(decide per element)"]
    SL --> SB["Stateful bounded<br/>distinct / limit / skip<br/>(small memory: set or counter)"]
    SB --> BAR["sorted = FULL BARRIER<br/>must buffer ALL before emitting"]
    BAR --> DOWN["Downstream<br/>(limit here cannot save the sort)"]
    NOTE["map: 1 -&gt; 1 (length unchanged)<br/>flatMap: 1 -&gt; N, N &ge; 0 (length can grow/shrink)"]
```

### Code Examples

Recap — from the conversation (sorted, distinct, lowercased words longer than 3, with well-ordered ops):

```java
List<String> sentences = List.of(
    "The quick brown fox",
    "the lazy Dog sleeps",
    "Quick foxes jump"
);

List<String> out = sentences.stream()
    .flatMap(line -> Arrays.stream(line.split(" ")))  // 1:N expand to words
    .filter(word -> word.length() > 3)                 // shrink early
    .map(String::toLowerCase)                          // normalize BEFORE distinct
    .distinct()
    .sorted()
    .collect(Collectors.toList());
// [brown, foxes, jump, lazy, quick, sleeps]
```

New — added to extend the concept (`flatMap` over a nested structure, plus demonstrating that `flatMap` can be 1→0):

```java
// Flatten a nested collection AND drop empties in one pass (1 -> N where N can be 0)
List<List<Integer>> nested = List.of(
    List.of(1, 2),
    List.of(),          // contributes nothing
    List.of(3, 4, 5)
);

List<Integer> flat = nested.stream()
    .flatMap(List::stream)          // each List<Integer> -> Stream<Integer>, concatenated
    .collect(Collectors.toList());
// [1, 2, 3, 4, 5]

// flatMap to expand-or-drop: keep only valid integers parsed from raw tokens
List<String> tokens = List.of("10", "x", "20", "");
List<Integer> ints = tokens.stream()
    .flatMap(t -> {
        try { return Stream.of(Integer.parseInt(t)); }   // 1 -> 1
        catch (NumberFormatException e) { return Stream.empty(); } // 1 -> 0
    })
    .collect(Collectors.toList());
// [10, 20]
```

### Q&A (from the conversation)

- **Q: I have a stream of sentences and want a single stream of all words. Which op, and what lambda?**
  **A:** `flatMap`, with `line -> Arrays.stream(line.split(" "))`.

- **Q: For a `Stream<List<Integer>>`, what's the output type of `.map(list -> list.stream())` vs `.flatMap(list -> list.stream())`?**
  **A:** `map` → `Stream<Stream<Integer>>` (nested); `flatMap` → `Stream<Integer>` (flat).

- **Q: In `filter → distinct → sorted → skip → limit(2)`, will `distinct`/`sorted` be optimized away by `limit(2)`, or run over all elements?**
  **A:** They run over **all** elements. `sorted` is a stateful **full barrier**: it can't emit anything until it has consumed and buffered every upstream element, so `filter` and `distinct` are forced to process everything too. `limit(2)`, sitting downstream of `sorted`, only trims how many sorted elements flow on — it can't prevent the full materialization that already happened. (A `limit` placed *before* `sorted`, or in an all-stateless pipeline, short-circuits beautifully.)

- **Q: Why does `map` never change the element *count* while `flatMap` can?**
  **A:** `map` applies a `T → R` function once per element (1:1). `flatMap` maps each element to a *stream* and concatenates them, so one element can yield many or zero outputs (1:N, N ≥ 0).

- **Q: Is `skip(5)` stateful or stateless, and what's its state?**
  **A:** Stateful (bounded) — it keeps a running counter of how many elements it has discarded so it knows when to start letting them through.

### Practice Problems

1. `[easy]` Given `List<String> words = List.of("bb","a","ccc","a","bb")`, produce a sorted list of distinct words. What is the result?
2. `[easy]` Which of these are stateful: `filter`, `map`, `flatMap`, `peek`, `distinct`, `sorted`, `limit`, `skip`?
3. `[medium]` You have `Stream<String> csvLines` where each line is `"id,name,age"`. Produce a flat `Stream<String>` of every individual field across all lines. Write the pipeline.
4. `[medium]` Reorder this pipeline for performance and justify: `.sorted().filter(x -> x.score > 90).limit(10)` over a large list.
5. `[hard]` Explain precisely why `stream.sorted().findFirst()` still has to consume the entire stream, while `stream.filter(p).findFirst()` may consume only one element. Tie your answer to the "barrier" concept.

<details>
<summary>Solutions</summary>

1. `[a, bb, ccc]` — `distinct` removes the duplicate `"a"` and `"bb"`, `sorted` orders by natural (length-independent) String order.
2. Stateful: `distinct`, `sorted`, `limit`, `skip`. Stateless: `filter`, `map`, `flatMap`, `peek`.
3. `csvLines.flatMap(line -> Arrays.stream(line.split(",")))` → a flat `Stream<String>` of fields.
4. Better: `.filter(x -> x.score > 90).limit(10).sorted()` if any order is fine *after* trimming — but if you need the top-10 *by sorted order* you must sort the filtered set: `.filter(x -> x.score > 90).sorted(...).limit(10)`. Key point: filter first to shrink the input to the expensive `sorted`; never sort the whole list before filtering.
5. `sorted` is a full barrier: the element that sorts first might be the last to arrive, so it must pull and buffer **every** upstream element before emitting the smallest — `findFirst` downstream can't get an answer until the whole stream is consumed and sorted. With `filter`, elements flow one at a time and `findFirst` stops as soon as the first passes, so the source may be asked for only one element.

</details>

---

## Module 4: Terminal Operations & Reduction

### Summary

Intuition first: terminal operations are where pipelines **produce results**. The conceptual heart is **reduction** — repeatedly combining elements into one accumulated result.

**`reduce` has three overloads:**

```java
// 1. No identity -> Optional (empty stream -> empty Optional)
Optional<T> reduce(BinaryOperator<T> accumulator);

// 2. Identity + accumulator -> T  (most common)
T reduce(T identity, BinaryOperator<T> accumulator);

// 3. Identity + accumulator + COMBINER -> U  (the full form)
<U> U reduce(U identity,
             BiFunction<U, ? super T, U> accumulator,
             BinaryOperator<U> combiner);
```

- **identity**: the starting accumulator *and* the result for an empty stream (`0` for sum, `1` for product, `""` for concat). It must be a **true identity** — `identity op x == x` — or results silently corrupt (`0` is **not** a valid identity for `max`!).
- **combiner**: merges *partial results* in **parallel** streams (the data is split into chunks, each reduced with the accumulator, then merged with the combiner). In sequential mode the combiner is essentially unused. The 3-arg form also lets the result type `U` differ from the element type `T`.

**Short-circuiting matchers / finders** return as soon as the answer is known:

| Op | Returns | Short-circuits when |
|---|---|---|
| `anyMatch` | `boolean` | first element matches |
| `allMatch` | `boolean` | first element *fails* |
| `noneMatch` | `boolean` | first element matches |
| `findFirst` | `Optional<T>` | first element arrives |
| `findAny` | `Optional<T>` | any element arrives (parallel-friendly) |

**Vacuous truth (interview trap):** on an **empty** stream, `allMatch` returns `true` and `anyMatch` returns `false`, regardless of the predicate.

**`reduce` vs `collect`:**

- `reduce` is **immutable** reduction — each step combines values into a *new* value. Great for scalars (sum, product, min). Terrible for building collections/strings (would create a new object every step → O(n²)).
- `collect` is **mutable** reduction — it folds elements into a *mutable container* (`ArrayList`, `StringBuilder`, `HashMap`) updated in place. A `Collector` has the same shape as the 3-arg reduce over a mutable container: `supplier` (new container), `accumulator` (fold one element in), `combiner` (merge two containers for parallel), `finisher` (optional final transform).

**Can every terminal be a `reduce`?** Conceptually many can (`count`, `sum`, `min`, `max`). But **short-circuiting ops cannot** be expressed as `reduce` without losing their benefit, because `reduce` *always* consumes the entire stream — it has no early exit. And `forEach` isn't a reduction at all (pure side-effect, no value).

### Diagram

```mermaid
flowchart TD
    EL["Stream elements"] --> RED{"What kind of<br/>terminal?"}
    RED -->|"scalar aggregate"| IMM["reduce<br/>(immutable: combine values)<br/>identity, accumulator, combiner"]
    RED -->|"build container"| MUT["collect<br/>(mutable: fold into ArrayList/<br/>StringBuilder/Map)"]
    RED -->|"answer known early"| SC["anyMatch / findFirst<br/>SHORT-CIRCUIT<br/>(cannot be a reduce)"]
    RED -->|"side effect only"| FE["forEach<br/>(no value produced)"]
    IMM --> NOTE4["combiner only used in PARALLEL;<br/>identity must be a true identity"]
```

### Code Examples

Recap — from the conversation (max via the identity-free overload, and a type-changing 3-arg reduce):

```java
List<Integer> nums = List.of(4, 2, 7, 1, 9, 3);

// Empty-safe, correct for negatives too: identity-free reduce -> Optional
Optional<Integer> max = nums.stream().reduce((a, b) -> Math.max(a, b));   // Optional[9]
// (NOTE: reduce(0, (a,b)->Math.max(a,b)) is a BUG for all-negative inputs — 0 isn't a valid max identity.)

// 3-arg reduce: element type String, result type Integer (sum of lengths)
List<String> words = List.of("data", "stream", "java");
int totalLen = words.stream()
    .reduce(0, (acc, w) -> acc + w.length(), (l1, l2) -> l1 + l2);   // 4 + 6 + 4 = 14
```

New — added to extend the concept (idiomatic short-circuit vs a `reduce` that wastes work, and a string-join via reduce vs the right tool):

```java
List<Integer> nums = List.of(3, 8, 1, 999, 2);

// Fraud check on (potentially huge) data: anyMatch short-circuits at the first hit.
boolean hasHuge = nums.stream().anyMatch(n -> n > 100);   // stops at 999 (idiomatic, fast)

// The WRONG way (works, but consumes EVERY element — no early exit):
boolean hasHugeSlow = nums.stream()
    .reduce(false, (flag, n) -> flag || n > 100, (a, b) -> a || b);

// reduce for strings is O(n^2) (new String each step) -> prefer Collectors.joining
String bad  = Stream.of("a","b","c").reduce("", (a, b) -> a + b);          // "abc" but allocates a lot
String good = Stream.of("a","b","c").collect(Collectors.joining(", "));    // "a, b, c" (mutable reduction)
```

### Q&A (from the conversation)

- **Q: In `reduce(0, (acc, n) -> acc + n)`, what is `0`, and what if you used `1`?**
  **A:** `0` is the identity/initial accumulator (and the result for an empty stream). Using `1` would give `expected + 1` here — a wrong-identity bug.

- **Q: Why does identity-free `reduce((a,b) -> a+b)` return `Optional<Integer>`?**
  **A:** An empty stream has no value to return, so the result is wrapped in an `Optional` (empty for an empty stream).

- **Q: What does `Stream.<Integer>of().allMatch(n -> n > 100)` return on the empty stream?**
  **A:** `true`, by vacuous truth — there is no element to fail the predicate.

- **Q: What's the "full form" of `reduce`, and is the third argument always used?**
  **A:** The 3-arg form `reduce(identity, accumulator, combiner)`. The **combiner** merges partial results and is only meaningfully used in **parallel** streams; sequential streams essentially ignore it. The 3-arg form also lets the result type differ from the element type.

- **Q: Can every terminal be implemented with `reduce`? Where do Collectors fit?**
  **A:** Many scalar terminals can (`count`, `sum`, `min`, `max`), but **short-circuiting** ones (`findFirst`, `anyMatch`, `limit`) cannot without losing early-exit, since `reduce` always consumes the whole stream. `forEach` isn't a reduction. Collectors are **mutable reduction**: `collect` generalizes `reduce` to a mutable container (`supplier`/`accumulator`/`combiner`/`finisher`), which is why it's the right tool for building lists/maps/strings.

- **Q: For "does any of 10M transactions exceed $1M?", a colleague used `reduce(false, (f,a) -> f || a>1e6, (a,b)->a||b)`. Correct? Efficient?**
  **A:** Correct boolean, but it processes **all** 10M records (no early exit). `anyMatch(a -> a > 1_000_000)` short-circuits at the first match — idiomatic and dramatically faster on average.

- **Q: On an empty stream, what do `reduce(0, Integer::sum)` and `reduce(Integer::sum)` return?**
  **A:** `reduce(0, Integer::sum)` → `0` (the identity); `reduce(Integer::sum)` → empty `Optional`.

### Practice Problems

1. `[easy]` Use `reduce` to compute the product of `List.of(1,2,3,4)`. What identity do you pass?
2. `[easy]` On `Stream.<String>of()` (empty), what do `anyMatch(s -> true)` and `allMatch(s -> false)` return?
3. `[medium]` Explain why `nums.stream().reduce(Integer.MAX_VALUE, Integer::min)` works for min but `nums.stream().reduce(0, Integer::min)` is buggy. For which inputs does the second silently fail?
4. `[medium]` Write a 3-arg `reduce` that concatenates the first letters of a `List<String>` names into a single `String` (e.g. `["Ann","Bob"] -> "AB"`). Then say why `Collectors.joining` would be better.
5. `[hard]` You need the **first** element of a 100M-element stream satisfying a predicate, in a **parallel** stream, and you don't care which match you get. Which terminal do you use and why, and what changes if you *do* care about encounter order?

<details>
<summary>Solutions</summary>

1. `nums.stream().reduce(1, (a,b) -> a*b)` → `24`; identity for product is `1`.
2. `anyMatch(...)` → `false`; `allMatch(...)` → `true` (vacuous truth on the empty stream).
3. `min`'s identity must be `≤` every possible element; `Integer.MAX_VALUE` satisfies that, so `min` works for all inputs. `0` is not a valid min identity — for any all-positive input like `[5,9]`, `reduce(0, Integer::min)` returns `0`, which isn't even in the list. It fails whenever every element is greater than `0`.
4. `names.stream().reduce("", (acc, n) -> acc + n.charAt(0), (a,b) -> a + b)` → `"AB"`. `Collectors.joining` is better because string concatenation in `reduce` is an *immutable* reduction (a new `String` per step → O(n²)); `joining` uses a mutable `StringBuilder` internally.
5. Use `findAny()` — in a parallel stream it lets any thread return the first match it finds, avoiding the coordination cost of preserving order. If you *do* care about encounter order, use `findFirst()`, which forces the result to be the earliest matching element and therefore adds ordering overhead in parallel.

</details>

---

## Module 5: Collectors Deep-Dive

### Summary

Intuition first: `collect(...)` takes a `Collector` that performs **mutable reduction** into a container. The factory methods live in `java.util.stream.Collectors`.

Basics: `toList()`, `toSet()`, `joining(", ")`, `counting()`. (Modern Java: `stream.toList()` is shorthand for `collect(Collectors.toList())`, returning an unmodifiable list.)

**`groupingBy` — the headline collector.** It partitions elements into a `Map<K, List<T>>` keyed by a **classifier function** (which returns the *key*; elements with the same key land in the same bucket). The real power is the **downstream collector** — the second argument — which decides what each bucket becomes:

```
groupingBy(  classifier  ,  downstream  )
              |                |
              |                +-- runs over the elements INSIDE one bucket
              +-- decides which bucket each element goes to
```

Common downstreams: `counting()`, `toSet()`, `mapping(fn, toList())`, `summingInt(...)`, `averagingInt/Double(...)`, `joining(...)`, `reducing(...)`.

**`partitioningBy`** is the boolean special-case of `groupingBy`: it takes a **`Predicate`** and always produces exactly **two** keys, `true` and `false` (both present even if a bucket is empty). Contrast: `groupingBy` takes a **classifier function** and produces *N* keys, one per distinct classifier output.

**`toMap`** builds a map from key + value functions over the *whole* stream — it's an *alternative* to `groupingBy`, not something you nest inside it. Its famous gotcha: if two elements produce the **same key**, `toMap` throws `IllegalStateException: Duplicate key`. Supply a **merge function** to resolve collisions:

```java
.collect(Collectors.toMap(keyFn, valFn, (existing, replacement) -> existing));  // keep first
```

Two genuinely different fixes when keys collide: (1) `toMap` + merge function → **one winner** per key; (2) `groupingBy` → **all elements retained** per key (`Map<K, List<T>>`). The choice depends on whether duplicates are *collisions to resolve* or *data to keep*.

**Ordering:** `groupingBy` defaults to a `HashMap` (unordered). For sorted keys use the 3-arg form, and mind the **argument order**: `groupingBy(classifier, mapFactory, downstream)` — the map supplier is **second**, the downstream is **third**.

### Diagram

```mermaid
flowchart TD
    S["Stream&lt;Employee&gt;"] --> C{"classifier<br/>e -&gt; e.dept()"}
    C -->|"ENG"| B1["bucket ENG"]
    C -->|"SALES"| B2["bucket SALES"]
    B1 --> D1["downstream<br/>counting() / toList() /<br/>mapping(...) / summingInt(...)"]
    B2 --> D2["downstream<br/>(same collector,<br/>per bucket)"]
    D1 --> M["Map&lt;Dept, V&gt;"]
    D2 --> M
    NOTE["toMap = alternative top-level collector<br/>(needs merge fn on key clash),<br/>NOT a downstream"]
```

### Code Examples

Recap — from the conversation (the four grouping/partitioning tasks over an `Employee` record):

```java
record Employee(String name, String dept, int salary, String city) {}

// 1. count per department -> {ENG=3, SALES=2}
Map<String, Long> countByDept = staff.stream()
    .collect(Collectors.groupingBy(Employee::dept, Collectors.counting()));

// 2. names per department -> {ENG=[Alice,Bob,Eve], SALES=[Cara,Dan]}
Map<String, List<String>> namesByDept = staff.stream()
    .collect(Collectors.groupingBy(Employee::dept,
             Collectors.mapping(Employee::name, Collectors.toList())));

// 3. partition high earners (salary >= 100) -> {false=[...], true=[...]}
Map<Boolean, List<Employee>> earners = staff.stream()
    .collect(Collectors.partitioningBy(e -> e.salary() >= 100));

// 4. total salary per city -> {NYC=320, SF=190}
Map<String, Integer> salaryByCity = staff.stream()
    .collect(Collectors.groupingBy(Employee::city, Collectors.summingInt(Employee::salary)));
```

New — added to extend the concept (sorted-key grouping with the 3-arg form, nested grouping, and the `toMap` merge fix):

```java
// Sorted keys: TreeMap via the 3-arg form (classifier, mapFactory, downstream)
Map<String, Long> sortedCount = staff.stream()
    .collect(Collectors.groupingBy(Employee::dept, TreeMap::new, Collectors.counting()));
// {ENG=3, SALES=2} with keys in sorted order

// Nested grouping: dept -> (city -> headcount)
Map<String, Map<String, Long>> byDeptThenCity = staff.stream()
    .collect(Collectors.groupingBy(Employee::dept,
             Collectors.groupingBy(Employee::city, Collectors.counting())));

// toMap with collision: "one representative per dept" needs a merge function
Map<String, Employee> repByDept = staff.stream()
    .collect(Collectors.toMap(Employee::dept, e -> e,
             (existing, replacement) -> existing.salary() >= replacement.salary()
                 ? existing : replacement));   // keep the higher earner
```

### Q&A (from the conversation)

- **Q: For `Map<Dept, Long>` = employees per department, which collector and downstream?**
  **A:** `groupingBy(Employee::getDepartment, Collectors.counting())`. The downstream is **`counting()`** — *not* `toMap`. A downstream collector runs over the elements **inside each bucket** and decides that bucket's value; `toMap` is a top-level alternative to `groupingBy`, not a nested downstream.

- **Q: For `Map<Dept, Double>` = average salary per department?**
  **A:** `groupingBy(Employee::dept, Collectors.averagingInt(Employee::salary))` (or `averagingDouble`). `averagingInt/Long/Double` all return `Double`.

- **Q: In `groupingBy(Employee::getCity, toSet())`, what does `toSet()` apply to?**
  **A:** Per group — the set of employees that share a city — not the whole stream.

- **Q: Difference between `partitioningBy` and `groupingBy` in terms of keys?**
  **A:** `partitioningBy(Predicate)` → exactly two keys, `true`/`false` (both always present). `groupingBy(Function)` → N keys, one per distinct classifier output. `partitioningBy` is the boolean special case.

- **Q: `toMap(Employee::getName, e -> e)` when two employees share a name — what happens, and how to fix?**
  **A:** `IllegalStateException: Duplicate key`. Fix #1: supply a merge function (`(a,b) -> a` keeps first, `-> b` keeps last) → one winner per key. Fix #2: if the intent was "all employees per key," switch to `groupingBy(Employee::name)` → `Map<String, List<Employee>>`.

- **Q: Why does `toMap` sometimes need a merge function but `groupingBy` never does?**
  **A:** `toMap` derives a key + value **per element**, so two elements can map to the same key and collide. `groupingBy` deliberately collects same-key elements into one collection, so there's never a collision to resolve.

- **Q: Default map of `groupingBy`, and how to get a `TreeMap`?**
  **A:** Default is `HashMap`. Use the 3-arg form `groupingBy(classifier, TreeMap::new, downstream)` — note the order: classifier → **mapFactory** → downstream.

### Practice Problems

1. `[easy]` From `Stream<String>` words, build a `Map<Integer, List<String>>` keyed by word length. Which collector?
2. `[easy]` What keys are guaranteed to exist in the result of `partitioningBy(s -> s.startsWith("a"))` even if no string starts with `"a"`?
3. `[medium]` Given `staff` (the `Employee` record), produce `Map<String, Double>` = average salary per city. Write the pipeline.
4. `[medium]` `toMap(Employee::dept, Employee::name)` throws on the sample data. Give two fixes with different semantics and state what each returns.
5. `[hard]` Produce a `Map<String, String>` where the key is the department and the value is a comma-separated, alphabetically sorted list of employee names in that department (e.g. `ENG -> "Alice, Bob, Eve"`). Write it using a single collector expression.

<details>
<summary>Solutions</summary>

1. `words.collect(Collectors.groupingBy(String::length))` — default downstream is `toList()`, giving `Map<Integer, List<String>>`.
2. Both `true` and `false` — `partitioningBy` always creates both buckets (the `true` bucket would simply be empty).
3. `staff.stream().collect(Collectors.groupingBy(Employee::city, Collectors.averagingInt(Employee::salary)))`.
4. (a) Merge function: `toMap(Employee::dept, Employee::name, (a,b) -> a + ", " + b)` → `Map<String,String>` with concatenated names per dept. (b) `groupingBy`: `groupingBy(Employee::dept, mapping(Employee::name, toList()))` → `Map<String, List<String>>` keeping all names. The first resolves collisions into one combined value; the second keeps them as a list.
5. `staff.stream().collect(Collectors.groupingBy(Employee::dept, Collectors.mapping(Employee::name, Collectors.collectingAndThen(Collectors.toCollection(TreeSet::new), set -> String.join(", ", set)))));` — group by dept, map to names, collect into a `TreeSet` (sorted, unique), then join. (A simpler variant: collect names to a list, sort, and join.)

</details>

---

## Module 6: Primitive Streams & `Optional`

### Summary

**The boxing problem → primitive streams.** A `Stream<Integer>` holds **boxed** `Integer` objects; every arithmetic step unboxes and re-boxes — heap churn per element. `IntStream`, `LongStream`, `DoubleStream` are specialized streams of **primitives** — no boxing — and they unlock convenient numeric terminals:

```java
IntStream.of(1,2,3,4).sum();                       // 10
IntStream.of(1,2,3,4).average();                   // OptionalDouble[2.5]
IntStream.rangeClosed(1,4).summaryStatistics();    // count/sum/min/max/avg in one pass
```

Creating & converting:

- `IntStream.range(0, 5)` → `0..4` (end-exclusive); `IntStream.rangeClosed(1, 5)` → `1..5` (inclusive).
- Object → primitive: `mapToInt` / `mapToLong` / `mapToDouble` (e.g. `Stream.of("ab","cde").mapToInt(String::length).sum()`).
- Primitive → object: `boxed()` (needed because a `List` can only hold objects, not primitive `int`).

Interview line: *"I use `mapToInt(...).sum()` instead of `map(...).reduce(0, Integer::sum)` to avoid boxing overhead and because the primitive stream exposes `sum()` directly."*

**`Optional` — done right.** `Optional<T>` is a container that holds **either a value or nothing**, making absence explicit in the type system instead of relying on `null`. Streams hand you `Optional` from `findFirst`, identity-free `reduce`, `min`, `max` (and `OptionalInt`/`OptionalDouble` from primitive streams).

Create: `Optional.of(value)` (NPE if null), `Optional.ofNullable(value)` (null → empty), `Optional.empty()` (always empty).

Consume **without** `get()`: `orElse(default)`, `orElseGet(supplier)`, `orElseThrow(...)`, `ifPresent(consumer)`, `map(...)`, `filter(...)`.

Anti-patterns interviewers probe:

- `opt.get()` unguarded → `NoSuchElementException`; treats `Optional` as a value.
- `if (opt.isPresent()) opt.get()` → a null check in disguise; prefer `map`/`orElse`/`ifPresent`.
- **`Optional` as a field or method parameter** → it's designed as a **return type**, not for storage/parameters (overhead, serialization issues; awkward call sites). (Also avoid `List<Optional<T>>`.)

**`orElse` vs `orElseGet` (classic trap):** `orElse(x)` **always evaluates `x`**, even when the Optional has a value. `orElseGet(supplier)` only calls the supplier when empty. Use `orElseGet` for expensive/side-effecting defaults.

### Diagram

```mermaid
flowchart TD
    OBJ["Stream&lt;Integer&gt; (boxed)<br/>unbox/rebox each step"] -->|"mapToInt(...)"| PRIM["IntStream (primitive)<br/>no boxing"]
    PRIM -->|"sum() / average() /<br/>summaryStatistics()"| RES["primitive result or<br/>OptionalInt / OptionalDouble"]
    PRIM -->|"boxed()"| BACK["Stream&lt;Integer&gt;<br/>(to collect into List)"]
    RES --> OPT{"present?"}
    OPT -->|"orElse(d)"| EAGER["d ALWAYS evaluated"]
    OPT -->|"orElseGet(() -&gt; d())"| LAZY["d() only if EMPTY"]
```

### Code Examples

Recap — from the conversation (primitive aggregations and `boxed`):

```java
record Product(String name, double price, String category) {}

// average price via primitive stream; average() -> OptionalDouble, extract safely
double avg = products.stream()
    .mapToDouble(Product::price)
    .average()
    .orElse(0.0);

// sum of name lengths via mapToInt
int totalLen = products.stream().mapToInt(p -> p.name().length()).sum();

// squares of 1..5 as List<Integer> (boxed before collect)
List<Integer> squares = IntStream.rangeClosed(1, 5).map(i -> i * i).boxed().collect(Collectors.toList());
// [1, 4, 9, 16, 25]
```

New — added to extend the concept (`summaryStatistics` in one pass, and `orElse` vs `orElseGet` side-effect demonstration):

```java
// One pass: count/sum/min/max/average together
DoubleSummaryStatistics stats = products.stream()
    .mapToDouble(Product::price)
    .summaryStatistics();
System.out.printf("count=%d min=%.2f max=%.2f avg=%.2f%n",
    stats.getCount(), stats.getMin(), stats.getMax(), stats.getAverage());

// orElse vs orElseGet: the eager-evaluation trap
java.util.function.Supplier<String> expensive = () -> {
    System.out.println("computing default...");   // side effect
    return "DEFAULT";
};
Optional<String> present = Optional.of("value");
present.orElse(expensive.get());          // PRINTS "computing default..." even though present!
present.orElseGet(expensive);             // prints NOTHING — supplier skipped when present

// Safe wrap of a maybe-null value
String maybeNull = lookup();              // could return null
Optional<String> safe = Optional.ofNullable(maybeNull);   // empty if null, never throws
```

### Q&A (from the conversation)

- **Q: Why is `IntStream.range(0,1000).sum()` preferable to `Stream.iterate(...).limit(1000).reduce(0, Integer::sum)`?**
  **A:** Same result, but the `IntStream` works on raw `int`s — no boxing/unboxing churn — so it's more efficient for numeric work, and it exposes `sum()` directly.

- **Q: What's the difference between `orElse(getDefault())` and `orElseGet(() -> getDefault())` when the Optional is present and `getDefault()` prints?**
  **A:** `orElse(getDefault())` still **calls** `getDefault()` (so it prints / does wasted work), even though the value is present. `orElseGet(...)` **skips** the supplier entirely when a value is present.

- **Q: Why is `opt.get()` discouraged, and what do you use instead?**
  **A:** It throws `NoSuchElementException` on empty. Use `orElse` / `orElseGet` / `orElseThrow` for a safe fallback.

- **Q: What does `IntStream.average()` return, and why not just `double`?**
  **A:** `OptionalDouble` — an empty stream has no average, so the result must represent absence.

- **Q: `Stream<Product>` → total price as a `double` with no boxing — full call chain?**
  **A:** `products.stream().mapToDouble(Product::price).sum()`. `mapToDouble` alone only yields a lazy `DoubleStream`; `.sum()` produces the value.

- **Q: `IntStream` → `List<Integer>` — what's the missing step?**
  **A:** `.boxed()` (converts `IntStream` → `Stream<Integer>`), because collections hold objects, not primitives.

- **Q: Two places `Optional` should NOT be used?**
  **A:** As a **class field** (overhead, serialization issues — use a nullable field) and as a **method parameter** (forces callers to wrap arguments — overload or accept nullable instead). It's a return-type tool.

- **Q: `Optional.of(null)` — what happens, and which factory for a maybe-null value?**
  **A:** `NullPointerException`. Use `Optional.ofNullable(value)` (returns empty if null). `Optional.empty()` is always empty and ignores any value, so it's wrong for wrapping a possibly-present value.

### Practice Problems

1. `[easy]` Convert `Stream<String> words` to the total number of characters across all words, with no boxing. Write the chain.
2. `[easy]` What does `OptionalInt` `IntStream.of().max()` return on the empty stream, and how do you extract a fallback of `-1`?
3. `[medium]` You have `List<Integer> ids`. Build a `List<Integer>` of only the even ids, doubled, using a primitive stream where it makes sense. Where do you need `boxed()`?
4. `[medium]` Rewrite safely without `get()`: `Optional<User> u = find(id); String name = u.get().name();` — return `"unknown"` if absent.
5. `[hard]` Explain a concrete bug caused by using `orElse(loadFromDb())` where `loadFromDb()` mutates state or is slow, and how `orElseGet` fixes it. Then explain why `Optional` as a method parameter is considered worse than an overload.

<details>
<summary>Solutions</summary>

1. `words.mapToInt(String::length).sum()`.
2. `IntStream.of().max()` returns an empty `OptionalInt`; extract with `.orElse(-1)`.
3. `List<Integer> out = ids.stream().mapToInt(Integer::intValue).filter(n -> n % 2 == 0).map(n -> n * 2).boxed().collect(Collectors.toList());` — `boxed()` is required just before `collect`, because `IntStream` has no `collect(toList())` for objects.
4. `String name = find(id).map(User::name).orElse("unknown");`.
5. With `orElse(loadFromDb())`, `loadFromDb()` runs **every** call even when the Optional already has a value — so a present value still triggers a slow/stateful DB hit (wasted work, or a spurious side effect). `orElseGet(this::loadFromDb)` only runs it when the Optional is empty. As a parameter, `Optional<T>` forces every caller to wrap arguments (`Optional.of(x)`/`Optional.empty()`), clutters call sites, and still allows a `null` `Optional` — an overloaded method (`foo()` and `foo(T x)`) or a nullable parameter expresses "optional argument" more cleanly.

</details>

---

## Module 7: Parallel Streams & Common Pitfalls

### Summary

Intuition first: `.parallel()` (or `parallelStream()`) splits the source into chunks processed on **multiple threads**, then combines partial results. Under the hood it uses the **common ForkJoinPool** — shared JVM-wide, sized to ~#CPU cores. The model is **split → process each chunk → combine** (this is where the `reduce` *combiner* and the `Collector` *combiner* earn their keep).

**Parallel is not automatically faster.** It tends to help only when *all* of these hold:

- **Large** dataset (enough work to outweigh coordination overhead).
- **Cheaply splittable** source — arrays, `ArrayList`, `IntStream.range` split in O(1); `LinkedList`, `Iterator`/`BufferedReader`-based sources split poorly.
- **CPU-bound, independent** per-element work (no shared state, no blocking I/O).
- **Stateless, associative** operations.

The correctness pitfalls (the important part):

1. **Shared mutable state → race conditions.** `parallelStream().forEach(list::add)` on a plain `ArrayList` is a data race (corruption, lost updates, exceptions). Use `collect(...)`, which merges per-thread partial containers safely.
2. **Non-associative reduction → wrong answers.** Parallel reduction **regroups** operations: `(a∘b)∘(c∘d)` instead of `((a∘b)∘c)∘d`. The combiner must be **associative** (`(a op b) op c == a op (b op c)`). Addition is associative ✔; subtraction is not ✘. Identity must be a true identity, and the combiner must be compatible with the accumulator.
3. **Ordering.** `forEach` gives no order guarantee in parallel (use `forEachOrdered` if you need encounter order); `findAny` may return a different element than `findFirst`. Ordered ops (`limit`, `sorted`) cost more in parallel.
4. **Blocking I/O in the common pool.** Blocking calls tie up the shared ForkJoinPool threads, starving the whole JVM's parallel work — a major server-side footgun.

**Correctness vs performance (the trap):** "stateless + associative" guarantees *correct* parallel results, **not** *fast* ones. Even a large collection may be slower in parallel if the source splits poorly (`LinkedList`), per-element work is trivial, the merge step is expensive (`groupingBy`/`sorted`), the work is memory-bound, or the pool is contended. **Default to sequential; parallelize only a measured bottleneck and benchmark.**

### Diagram

```mermaid
flowchart TD
    SRC["Source"] -->|".parallel()"| SPLIT["Split into chunks<br/>(common ForkJoinPool, ~#cores)"]
    SPLIT --> C1["chunk 1 -&gt; accumulator"]
    SPLIT --> C2["chunk 2 -&gt; accumulator"]
    C1 --> COMB["combiner merges<br/>partial results<br/>(MUST be associative)"]
    C2 --> COMB
    COMB --> OUT["result"]
    BAD["forEach(sharedList::add)<br/>= DATA RACE"] -.->|"use instead"| GOOD["collect(toList())<br/>= safe per-thread merge"]
```

### Code Examples

Recap — from the conversation (the buggy parallel mutation and its fix):

```java
// BUGGY: shared non-thread-safe ArrayList mutated from many threads -> data race
List<Integer> evens = new ArrayList<>();
IntStream.rangeClosed(1, 1000).boxed()
    .parallel()
    .filter(n -> n % 2 == 0)
    .forEach(evens::add);            // race: lost updates / corruption / exceptions

// FIXED: collect accumulates per-thread partials and merges them safely
List<Integer> evensSafe = IntStream.rangeClosed(1, 1000).boxed()
    .parallel()
    .filter(n -> n % 2 == 0)
    .collect(Collectors.toList());
```

New — added to extend the concept (non-associative reduction diverging, and `forEach` vs `forEachOrdered`):

```java
// Non-associative op: subtraction can differ between sequential and parallel
int seq = Stream.of(1, 2, 3, 4).reduce(0, (a, b) -> a - b);            // 0-1-2-3-4 = -10
int par = Stream.of(1, 2, 3, 4).parallel().reduce(0, (a, b) -> a - b); // regrouped -> may NOT be -10
// Lesson: only use associative combiners in parallel.

// Ordering: forEach (no order) vs forEachOrdered (encounter order) in parallel
IntStream.rangeClosed(1, 8).parallel()
    .forEach(n -> System.out.print(n + " "));        // e.g. "5 6 7 8 1 2 3 4 " (any order)
System.out.println();
IntStream.rangeClosed(1, 8).parallel()
    .forEachOrdered(n -> System.out.print(n + " "));  // always "1 2 3 4 5 6 7 8 "
```

### Q&A (from the conversation)

- **Q: Why is `parallelStream().forEach(list::add)` on an `ArrayList` a bug, and what should you use?**
  **A:** `ArrayList` isn't thread-safe; concurrent `add` from multiple threads races → corruption/lost updates/exceptions. Use `collect(Collectors.toList())`, which merges per-thread containers safely.

- **Q: Give a reduction that differs in parallel vs sequential.**
  **A:** Subtraction — it's non-associative, so the regrouping parallel reduction performs changes the result.

- **Q: Two characteristics that make parallel likely faster?**
  **A:** A splittable source + stateless ops + an associative combiner — and ideally a large, CPU-bound workload.

- **Q: What pool do parallel streams use, and why does it matter in a server app?**
  **A:** The shared common ForkJoinPool (~#cores threads). All parallel streams in the JVM share it, so blocking work in one request starves every other parallel task — a global slowdown.

- **Q: Why must a `reduce` combiner be associative for correct parallel results?**
  **A:** Parallel execution **regroups** the operations (`(a∘b)∘(c∘d)` rather than strictly left-to-right). If the op isn't associative, different groupings yield different results.

- **Q: `forEach` vs `forEachOrdered` in a parallel stream?**
  **A:** `forEach` processes elements as soon as any thread has them — no order guarantee (fast). `forEachOrdered` forces the action to run in the source's encounter order regardless of which thread finished first (slower).

- **Q: True/False — `parallelStream()` always improves performance for large collections?**
  **A:** **False.** Stateless/associative are *correctness* conditions, not *performance* ones. Speedup also depends on source splittability (a large `LinkedList` splits terribly), per-element cost (trivial work loses to overhead), merge cost, and whether the work is CPU-bound. You must measure; size alone isn't sufficient.

- **Q: Why is `collect` safe in parallel while `forEach(sharedList::add)` is not?**
  **A:** `collect` accumulates into per-thread containers then merges them via the collector's combiner; `forEach(sharedList::add)` mutates one shared non-thread-safe list concurrently → race.

- **Q: 10M elements in a `LinkedList<Integer>` with a cheap `filter(n -> n > 0)` — is parallel reliably faster?**
  **A:** No. A `LinkedList` has a poor spliterator (no random access, can't be cheaply halved) and the per-element work is trivial, so splitting/merging overhead dominates. The same data in an `ArrayList`/`IntStream.range` could be a different story.

### Practice Problems

1. `[easy]` Name the thread pool parallel streams use by default and roughly how many threads it has.
2. `[easy]` Which of these reductions are safe in parallel: addition, subtraction, multiplication, string concatenation, max?
3. `[medium]` Rewrite this safely while keeping parallelism: `Map<String,Integer> m = new HashMap<>(); items.parallelStream().forEach(i -> m.merge(i.key(), 1, Integer::sum));`.
4. `[medium]` You parallelize a stream that does a blocking REST call per element inside a busy web server and latency gets *worse* across the whole app. Explain the mechanism and a safer alternative.
5. `[hard]` Give a checklist (at least five criteria) you'd verify before adding `.parallel()` to a production pipeline, and explain why "the collection is large" alone is insufficient.

<details>
<summary>Solutions</summary>

1. The common `ForkJoinPool` (`ForkJoinPool.commonPool()`), sized to roughly the number of available CPU cores (typically `#cores − 1` worker threads).
2. Safe (associative): addition, multiplication, string concatenation, max. Unsafe: subtraction (non-associative).
3. `Map<String,Long> m = items.parallelStream().collect(Collectors.groupingBy(Item::key, Collectors.counting()));` — `groupingBy` merges per-thread maps safely, avoiding the shared-`HashMap` race. (Alternatively `Collectors.toConcurrentMap` with a concurrent collector.)
4. Each blocking REST call parks a worker thread of the **shared** common ForkJoinPool; with enough parallel elements you exhaust the pool, so unrelated parallel work elsewhere in the JVM is starved → global latency rise. Safer: use a dedicated bounded executor / `CompletableFuture` with its own thread pool for I/O, keep streams sequential, or run the parallel stream inside a custom `ForkJoinPool` you submit to.
5. Checklist: (a) source is cheaply splittable (array/`ArrayList`/`IntStream.range`, not `LinkedList`/iterator); (b) dataset is large enough to amortize coordination overhead; (c) per-element work is non-trivial and CPU-bound (no blocking I/O); (d) operations are stateless, side-effect-free, and any reduction/combiner is associative with a true identity; (e) you don't depend on encounter order (or you accept the cost of `forEachOrdered`/`findFirst`/`sorted`); (f) you've **benchmarked** sequential vs parallel on representative data. "Large" alone is insufficient because a large but poorly-splittable source, trivial per-element work, expensive merges, or a contended/blocked common pool can all make parallel slower than sequential.

</details>

---

## Key Concepts Glossary

| Term | Meaning |
|------|---------|
| Functional interface (SAM) | An interface with exactly one abstract method; the target type a lambda implements. |
| Lambda | An object holding behavior; instance of a functional interface, type decided by context. |
| Method reference (`::`) | Shorthand for a lambda that just calls one method; **bound** (`obj::m`) vs **unbound** (`Type::m`, arg becomes receiver). |
| Effectively final | A captured local variable that is never reassigned; required for lambda capture. |
| Source / intermediate / terminal | The three pipeline parts; only the terminal triggers execution. |
| Laziness | Intermediate ops build a recipe; nothing runs until a terminal op. |
| Vertical (element-at-a-time) flow | Each element traverses the whole pipeline before the next is sourced, enabling short-circuiting. |
| Single-use | A stream can be traversed once; reuse throws `IllegalStateException`. |
| `map` vs `flatMap` | `map` is 1:1 (length unchanged); `flatMap` is 1:N (N ≥ 0), flattening sub-streams. |
| Stateless vs stateful op | Stateless decides per element (`filter`/`map`); stateful retains info (`distinct`/`sorted`/`limit`/`skip`). |
| Full barrier (`sorted`) | Must consume & buffer all upstream elements before emitting any; blocks upstream short-circuiting. |
| `reduce` (3 overloads) | Immutable reduction; identity must be a true identity; combiner used only in parallel. |
| `collect` / `Collector` | Mutable reduction into a container (`supplier`/`accumulator`/`combiner`/`finisher`). |
| Short-circuiting terminal | `anyMatch`/`allMatch`/`noneMatch`/`findFirst`/`findAny` — stop once the answer is known. |
| Vacuous truth | On an empty stream `allMatch` → `true`, `anyMatch` → `false`, regardless of predicate. |
| `groupingBy(classifier, downstream)` | Buckets by key; downstream reduces the elements *inside each bucket*. |
| `partitioningBy(predicate)` | Boolean special case of grouping; always `true`/`false` keys. |
| `toMap` + merge function | Builds a map from key/value functions; needs a merge function on duplicate keys. |
| Primitive streams | `IntStream`/`LongStream`/`DoubleStream` — no boxing; expose `sum`/`average`/`summaryStatistics`. |
| `boxed()` / `mapToInt` etc. | Convert primitive ↔ object streams. |
| `Optional` | Return-type container for "value or nothing"; avoid as field/parameter; prefer `map`/`orElse`/`orElseGet` over `get()`. |
| `orElse` vs `orElseGet` | `orElse(x)` always evaluates `x`; `orElseGet(supplier)` evaluates only when empty. |
| Common ForkJoinPool | Shared JVM-wide pool (~#cores) used by all parallel streams; blocking I/O starves it. |
| Associativity (parallel) | Required for correct parallel reduction because operations are regrouped. |
| Spliterator / splittability | How cheaply a source divides for parallelism; arrays split well, `LinkedList` poorly. |

## Further Practice / Next Steps

- **Capstone — Log Analytics Engine:** implement ~8 single-pipeline analytics over a `List<LogEntry>` (count per level via `groupingBy`+`counting`; average response time per endpoint via `averagingInt`; top-N slowest endpoints via sorting the entrySet + `limit`; ERROR messages per endpoint via `mapping`; one-pass `summaryStatistics`; slow/fast partition via `partitioningBy`+`counting`; `findAny` for an error; distinct endpoints with errors). This exercises Modules 3–6 together. Stretch goals: error *rate* per endpoint, reimplement count-by-level with `toMap`+merge, and make every method handle an empty list gracefully.
- **Interview drill:** practice *explaining out loud* the three `reduce` arguments and the `collect` supplier/accumulator/combiner/finisher — verbalizing is a different skill than coding.
- **Memorization gaps to close (flashcards):** `groupingBy` argument order (`classifier, mapFactory, downstream`); `toMap` is a top-level collector, not a downstream; record accessors are `name()` not `getName()`; `Optional.ofNullable` vs `Optional.empty`.
- **Go deeper later:** custom `Collector.of(...)`, `Collectors.teeing` (Java 12+), `Stream.iterate`/`generate` for infinite streams, and `Spliterator` internals (which explain *why* `LinkedList` parallelizes poorly).
