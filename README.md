# Low-Latency High-Performance Java

> This tutorial series is an attempt to teach low-latency high-performance concepts in Java and limited to finance
> or trading applications used in investment banks or HFT firms.
> Various open-source projects like Disruptor, Aeron, Sequencer, Chronicle etc. are discussed.

![LowLatencyJava](LowLatencyJava.PNG)

## Table of contents

1. [Introduction to low latency and high performance](https://github.com/backstreetbrogrammer/54_LowLatencyJava?tab=readme-ov-file#chapter-1-introduction-to-low-latency-and-high-performance)
    - [High Performance Java](https://github.com/backstreetbrogrammer/54_LowLatencyJava?tab=readme-ov-file#high-performance-java)
    - [Back-Of-The-Envelope Estimation](https://github.com/backstreetbrogrammer/54_LowLatencyJava?tab=readme-ov-file#back-of-the-envelope-estimation)
    - [Performance Benchmarking using JMH](https://github.com/backstreetbrogrammer/54_LowLatencyJava?tab=readme-ov-file#performance-benchmarking-using-jmh)
2. [Sequencers](https://github.com/backstreetbrogrammer/54_LowLatencyJava?tab=readme-ov-file#chapter-2-sequencers)
    - [Message Bus architecture](https://github.com/backstreetbrogrammer/54_LowLatencyJava?tab=readme-ov-file#message-bus-architecture)
    - [Sequenced stream architecture](https://github.com/backstreetbrogrammer/54_LowLatencyJava?tab=readme-ov-file#sequenced-stream-architecture)

---

## Part 2: One Year Interview Preparation Plan

1. [Week 1: Object Layout & Compression]()

---

## Chapter 1. Introduction to low latency and high performance

**Latency** refers to the delay in data transmission between point A and point B, where A and B are two computers or
servers or applications.

**Low latency Java** refers to designing and optimizing Java applications to achieve minimal delay in response times,
often targeting response times in the micro-seconds range.

**High performance Java** aims to maximize the overall efficiency and throughput (ex Transactions/Operations/Bytes in a
sec).

To put it simply, **low latency** aims to process a single request as quickly as possible, while **high performance**
aims to handle as many requests as possible within the same amount of time.

**Water Analogy**

![ThroughputLatency](ThroughputLatency.PNG)

- **Latency** is the amount of time it takes to travel through the tube
- **Bandwidth** is how wide the tube is
- The rate of water flow is the **Throughput**

**Vehicle Analogy**

- Vehicle travel time from source to destination is **latency**
- Types of Roadways are **bandwidth**
- Number of Vehicles traveling is **throughput**

Building a low latency-oriented service in Java is indeed challenging and has faced a lot of criticism.

For example, garbage collection (GC) typically consumes `2` to `4` or more CPU cores and can account for `20%` to `40%`
of performance overhead.

Despite these challenges, there has been an increase in the use of Java for building low latency services recently.

This is largely due to significant improvements in Java itself, including advancements in garbage collection (GC) and
other critical areas.

For example, if we want to get a commercial product, we can go with `Azul’s C4` **(Continuously Concurrent Compacting
Collector)** which is renowned for its pause-less GC, and allows concurrent garbage collection throughout the entire gc
process, eliminating the notorious **‘stop the world’** gc pauses.

Or, we can go with `OpenJDK with ZGC` if looking for open source product.

### High Performance Java

Examining several frameworks related to low latency reveals that they are implemented and operated in a manner quite
different from general-purpose frameworks.

Low latency frameworks are tailored for performance-critical applications where every microsecond counts.

They sacrifice some of the ease of use and flexibility found in general-purpose frameworks to achieve their performance
goals.

Even though the language is the same **‘Java’**, low latency frameworks and applications differ significantly from
typical enterprise Java programs.

They require meticulous attention to detail in coding and extensive testing to ensure optimal performance.

- **Avoid standard Java collections**

Most standard Java collections use a companion `Entry` or `Node` object, that is created and destroyed as items are
added/removed.

Also, every iteration through these collections creates a new `Iterator` object, which contributes to garbage.

Lastly, when used with primitive data types (e.g., a map of `long` → `Object`), garbage will be produced with almost
every operation due to boxing/unboxing.

When possible, we should use collections from `Agrona` / `fastutil` / `guava`.

- **Use single threads for critical path of code**

Java has perfectly usable concurrency primitives, but keeping things single-threaded is not only safer (no
synchronization bugs), but also much more performant.

A simple thread-context-switch resulting from a call to `Object.wait()` can cost as much as `20ms` in Linux.

If we must use multiple threads for some reason, we should use a `Disruptor`-based ring buffer to pass messages across
threads.

- **Avoid garbage collection**

Java is infamous for unpredictable **stop-the-world** garbage collections.

The best way to avoid GC is to not create garbage in the first place.

This topic could fill a book, but the primary ways to do that are:

- Do not create new objects in the critical path of processing. Create all the objects upfront and cache them in object
  pools.
- Do not use Java `Strings`. Java Strings are **immutable** objects that are a common source of garbage. We should use
  pooled custom strings that are based on `java.lang.StringBuilder`
- Careful about **boxing/unboxing** of primitive types, which can happen when using standard collections or during
  logging.
- Consider using **off-heap** memory buffers where appropriate (we can use some utilities available in
  `chronicle-core`).

- **Write deterministic code**

By deterministic code, we mean that the code should produce the exact same output each time it is presented with a given
sequenced stream, down to even the timestamps.

This is easier said than done, because it means that the code may not use constructs such as external threads, or
timers, or even the local system clock.

The very passage of time must be derived from **timestamps** seen on the sequenced stream.

Its technically complex to write deterministic code, e.g., the iteration order of some collections (e.g.
`java.util.HashMap`) is non-deterministic because it relies on the `hashCode` of the entry keys.

Other open source frameworks / libraries which are used to build HFT systems:

- **LMAX Disruptor**

A high-performance inter-thread messaging library which uses a **ring buffer** to pass data between threads, which
eliminates the need for traditional locking mechanisms and reduces latency.

- **Aeron**

A multi-language library maintained by Adaptive Financial Consulting, designed for efficient UDP messaging between
applications.

- **OpenHFT Chronicle Queue/Map, etc**

Collection of software products like Chronicle Queue, Chronicle Map, Chronicle FIX, Chronicle Matching Engine, etc.
managed by OpenHFT.

- **Simple Binary Encoding (SBE)**

We want to use a binary encoding for our internal communication, and preferably, one that has fields at a fixed position
for ease of random access.

SBE is blazing fast, supports direct field access, supports versioning, and provides a message processor that can
generate Java encoder/decoder classes.

We will also look at `Cap’n Proto` or `Flatbuffers` and compare the performance with `SBE`.

### Back-Of-The-Envelope Estimation

Back-Of-The-Envelope calculations are estimates we create using a combination of thought experiments and common
performance numbers to get a good feel for which designs will meet our requirements.

**_Power of two_**

To obtain the correct calculations, it is critical to know the data volume unit using the power of two.

`1 byte = 8 bits`

An ASCII character uses `1 byte` of memory.

| Name           | Value (10^) | Value (2^) |
|----------------|-------------|------------|
| kilobyte (KB)  | 10^3        | 2^10       |
| megabyte (MB)  | 10^6        | 2^20       |
| gigabyte (GB)  | 10^9        | 2^30       |
| terabyte (TB)  | 10^12       | 2^40       |
| petabyte (PB)  | 10^15       | 2^50       |
| exabyte (EB)   | 10^18       | 2^60       |
| zettabyte (ZB) | 10^21       | 2^70       |
| yottabyte (YB) | 10^24       | 2^80       |

**_Latency numbers_**

Google researchers did some benchmarking in the year 2010 for the following latency numbers.

| Operation Name                                   | Time                  | 
|--------------------------------------------------|-----------------------|
| CPU L1 cache reference                           | 0.5 ns (nano-seconds) | 
| Branch mis-predict                               | 5 ns                  | 
| CPU L2 cache reference                           | 7 ns                  | 
| Mutex lock / unlock                              | 100 ns                | 
| Main memory reference                            | 100 ns                | 
| Compress 1 KB with Zippy                         | 10 us (micro-seconds) | 
| Send 2 KB over 1 Gbps network                    | 20 us                 | 
| Read 1 MB sequentially from memory               | 250 us                | 
| Round trip within the same datacenter            | 500 us                | 
| Disk seek                                        | 10 ms (milli-seconds) | 
| Read 1 MB sequentially from network              | 10 ms                 | 
| Read 1 MB sequentially from disk                 | 30 ms                 | 
| Send packet CA (California) -> Netherlands -> CA | 150 ms                | 

**Conclusions**

- CPU is fast, but the memory is slow
- Memory is fast, but the disk is slow
- Avoid disk seeks if possible
- Simple compression algorithms are fast
- Compress data before sending it over the internet if possible
- Data centers are usually in different regions, and it takes time to send data between them

**_Availability numbers_**

High availability is the ability of a system to be continuously operational for a desirably long period of time.

High availability is measured as a percentage, with `100%` means a service that has `0` downtime.

Most services fall between `99%` and `100%`.

A **service level agreement (SLA)** is an agreement between the service provider and the customer to define the level of
**uptime** the service will deliver.

**Uptime** is measured in **nines**, more the nines, the better.

| Availability % | Downtime per day   | Downtime per week   | Downtime per month | Downtime per year |
|----------------|--------------------|---------------------|--------------------|-------------------|
| 99%            | 14.40 minutes      | 1.68 hours          | 7.31 hours         | 3.65 days         |
| 99.9%          | 1.44 minutes       | 10.08 minutes       | 43.83 minutes      | 8.77 hours        |
| 99.99%         | 8.64 seconds       | 1.01 minutes        | 4.38 minutes       | 52.60 minutes     |
| 99.999%        | 864 milliseconds   | 6.05 seconds        | 26.30 seconds      | 5.26 minutes      |
| 99.9999%       | 86.40 milliseconds | 604.80 milliseconds | 2.63 seconds       | 31.56 seconds     |

### Performance Benchmarking using JMH

**Java Microbenchmark Harness (JMH)** is a Java harness for building, running, and analyzing nano/micro/milli/macro
benchmarks written in Java and other languages targeting the JVM.

**Micro-benchmarking** is a focused approach in performance testing where specific, small units of code are measured for
their execution time or memory usage.

This contrasts with traditional performance testing, which often examines the overall performance of a software system
or large components of it.

Micro-benchmarking is particularly useful in identifying performance bottlenecks in critical sections of the code, such
as algorithms, individual methods, or specific functions.

JMH handles the intricacies of the Java runtime, including JIT compilation and warm-up, to provide accurate and reliable
benchmarking results.

It is a response to the need for an accurate way to measure the performance of small pieces of Java code in the face of
the JVM’s complexity and sophistication.

[JMH with parallel streams](https://github.com/backstreetbrogrammer/35_ParallelStreams)

---

## Chapter 2. Sequencers

### Message Bus architecture

Message Bus Architecture is a model that facilitates communication between different software components by using a
message-oriented communication protocol.

It is based on the principle of **decoupling** different components of a system by using a **message broker** for
communication.

There are three common types of message bus architecture:

- **Publish-Subscribe**

Messages are sent to a **topic**, and any application or service **subscribed** to that topic will receive the message.
This type of architecture is useful for scenarios where multiple applications need to receive the same message.

- **Message Queue**

Messages are stored in a **queue** until they can be processed by a recipient. This type of architecture is useful for
scenarios where messages need to be processed in a specific order or at a specific time.

- **Event-Driven**

Events are generated by applications or components and then sent to other components that have subscribed to receive
those events. This type of architecture is useful for scenarios where applications need to react to specific events in
real-time.

Before we learn about **"Sequenced stream"** architecture, let's understand **Lamport scalar clocks** and the **Event
Sourcing pattern**.

**Lamport scalar clocks**

The Lamport timestamp algorithm is a simple logical clock algorithm used to determine the order of events in a
distributed computer system.

As different nodes or processes will typically not be perfectly synchronized, this algorithm is used to provide a
partial ordering of events with minimal overhead.

The algorithm follows some simple rules:

- A process increments its counter before each local event (e.g., message sending event);
- When a process **sends** a message, it includes its counter value with the message after executing step 1;

```
# event is known
time = time + 1;

# event happens
send(message, time);
```

- On **receiving** a message, the counter of the recipient is updated, if necessary, to the greater of its current
  counter and the timestamp in the received message. The counter is then incremented by 1 before the message is
  considered received.

```
(message, timestamp) = receive();

time = max(timestamp, time) + 1;
```

**Event Sourcing pattern**

Event Sourcing ensures that all changes to application state are stored as a sequence of events.

Not just can we query these events, we can also use the event log to reconstruct past states, and as a foundation to
automatically adjust the state to cope with retroactive changes.

The fundamental idea of Event Sourcing is that of ensuring every change to the state of an application is captured in an
event object.

And that these event objects are themselves stored in the sequence they were applied for the same lifetime as the
application state itself.

### Sequenced stream architecture

In designing low latency trading systems, this is a very popular architectural pattern.

It combines **Lamport scalar clocks** and the **Event Sourcing pattern** to create a distributed system where all nodes
can have a perfectly synchronized state by virtue of having processed identical inputs in identical order.

Every input into the system is assigned a **globally unique monotonic sequence number** and timestamp by a central
component known as a **_sequencer_**.

This sequenced stream of events is disseminated to the nodes/applications in the system, which only operate on these
sequenced inputs, and never on any other external inputs that have not been sequenced.

Any **outputs** from the applications must also first be sequenced before they can be consumed by other applications or
the external world.

Since all nodes in the distributed system are presented with the exact same sequence of events, it is relatively
straight-forward for them to arrive at the same logical state after each event, without incurring any overhead or issues
related to inter-node communication.

The **core sequencer** is a single-threaded application using a **selector** to receive **unsequenced** messages from
the various trading system resource applications.

These messages are validated, acted upon within the core sequencer to update state if necessary and then contributed as
**sequenced** messages to be consumed by the system applications.

---

## Week 1: Object Layout & Compression

## Copilot

Understanding object layout is one of the most important foundations for JVM performance tuning.

Many performance issues around memory footprint, cache locality, GC pressure, and object allocation become much clearer
once you understand how Java objects are physically represented in memory.

In this tutorial you'll learn:

- What a Java object looks like in memory
- Object headers
- Mark Word
- Klass Word
- Compressed OOPs (Ordinary Object Pointers)
- Compressed Class Pointers
- Field alignment
- Padding
- Object size calculation
- Using JOL (Java Object Layout) to inspect layouts
- Practical optimization examples

### JVM Object Memory Layout

A Java object typically consists of three parts:

```
+-------------------+
| Object Header     |
+-------------------+
| Instance Fields   |
+-------------------+
| Padding           |
+-------------------+
```

Example:

```java
class User {
    int id;
    long balance;
    boolean active;
}
```

The JVM stores:

```
Object Header
id
balance
active
Padding
```

The actual order may differ because the JVM reorders fields for alignment.

### Object Header

The object header contains metadata about the object.

```
Header =
    Mark Word
    Klass Word
```

On 64-bit JVMs with compressed pointers enabled:

```
Mark Word  = 8 bytes
Klass Word = 4 bytes

Total Header = 12 bytes
```

Due to alignment, objects are usually rounded to multiples of 8 bytes.

```
Header = 16 bytes effectively
```

### Mark Word

The Mark Word stores runtime information.

```
+----------------------+
| HashCode             |
| Lock State           |
| GC Info              |
| Age                  |
+----------------------+
```

It occupies: 8 bytes.

```
63                          0
+----------------------------+
| hash | age | lock | flags  |
+----------------------------+
```

The exact layout changes depending on JVM version and locking state.

Information stored:

- Identity hash code
- Object age
- Lock state
- Bias information (older JVMs)
- GC metadata

**Identity Hash Code Example**

```
Object obj = new Object();

System.out.println(
        System.identityHashCode(obj));
```

After hash code generation, bits inside the Mark Word are modified.

### Klass Word

Every object must know: `Which class created me?`

The Klass Word points to JVM class metadata.

Example:

```
String s = "hello";
```

The object contains a pointer to: `java.lang.String metadata`.

Through this pointer JVM can determine:

- Field definitions
- Method tables
- Reflection metadata
- Type information

### Why Compression Exists

A 64-bit pointer requires: 8 bytes.

Without compression: 1 Billion pointers = 8 GB.

With compression: 1 Billion pointers = 4 GB.

Memory savings are enormous.

Therefore, HotSpot introduced: **Compressed OOPs** **(Compressed Ordinary Object Pointers)**

### Compressed OOPs

Suppose JVM heap is: 32 GB.

Instead of storing 64-bit address, JVM stores 32-bit offset and reconstruts the real address.

Formula:

```
Real Address = Compressed Value << 3
```

Because objects are 8-byte aligned.

Example:

```
Stored value = 1000

Actual address = 1000 * 8 = 8000
```

Thus, 4-byte reference acts like 8-byte reference.

Verify Compression:

```
java -XX:+PrintFlagsFinal -version | grep UseCompressedOops
java version "23.0.2" 2025-01-21
Java(TM) SE Runtime Environment (build 23.0.2+7-58)
Java HotSpot(TM) 64-Bit Server VM (build 23.0.2+7-58, mixed mode, sharing)
     bool UseCompressedOops                        = true                           {product lp64_product} {ergonomic}
```

### Compressed Class Pointers

JVM can also compress: Klass pointers.

Verify Compression:

```
ava -XX:+PrintFlagsFinal -version | grep ClassPointers
java version "23.0.2" 2025-01-21
Java(TM) SE Runtime Environment (build 23.0.2+7-58)
Java HotSpot(TM) 64-Bit Server VM (build 23.0.2+7-58, mixed mode, sharing)
     bool UseCompressedClassPointers               = true                           {product lp64_product} {default}
```

### Object Alignment

Modern HotSpot generally aligns objects to: 8-byte boundaries.

Why?

CPU efficiency.

Example:

```
Object Size = 13 bytes

Actual size: 16 bytes

Because 13 -> 16.
```

Alignment rule: `roundUp(size, 8)`

### Padding

Padding is unused memory inserted by the JVM.

Example:

```java
class Example {
    long a;
    boolean b;
}
```

Memory:

```
a = 8 bytes
b = 1 byte

Total = 9 bytes
```

Alignment requires: `16 bytes`.

Therefore, `7 bytes padding` added.

### Field Alignment

Fields are often rearranged internally.

Consider:

```java
class BadLayout {
    boolean a;
    long b;
    boolean c;
}
```

Naive layout: `1 + 8 + 1`.

Huge padding required.

HotSpot may reorder to reduce wasted space:

```
long b
boolean a
boolean c
```

Better example:

```java
class User {
    long balance;
    int age;
    boolean active;
}
```

Layout:

```
balance 8
age     4
active  1
pad     3
```

Total: `16 bytes fields`.

### JOL (Java Object Layout)

```java
import org.openjdk.jol.info.ClassLayout;

public class Main {

    static class User {
        int id;
        long salary;
        boolean active;
    }

    public static void main(String[] args) {

        final User user = new User();

        System.out.println(
                ClassLayout.parseInstance(user)
                           .toPrintable());
    }
}
```

Output:

```
OFF  SZ      TYPE DESCRIPTION               VALUE
  0   8           (object header: mark)     0x0000000000000001 (non-biasable; age: 0)
  8   4           (object header: class)    0x01003000
 12   4       int User.id                   0
 16   8      long User.salary               0
 24   1   boolean User.active               false
 25   7           (object alignment gap)    
Instance size: 32 bytes
Space losses: 0 bytes internal + 7 bytes external = 7 bytes total
```

**Comparing different field orders**

HotSpot optimises to get minimum padding by reordering instance variables.

```java
import org.openjdk.jol.info.ClassLayout;

public class Main {
    static class A {
        boolean a;
        long b;
        boolean c;
    }

    static class B {
        long b;
        boolean a;
        boolean c;
    }

    public static void main(final String[] args) {
        System.out.println(ClassLayout.parseClass(A.class)
                                      .toPrintable());

        System.out.println(ClassLayout.parseClass(B.class)
                                      .toPrintable());
    }
}
```

Output:

```
com.backstreetbrogrammer.week1.copilot.JolMain$A object internals:
OFF  SZ      TYPE DESCRIPTION               VALUE
  0   8           (object header: mark)     N/A
  8   4           (object header: class)    N/A
 12   1   boolean A.a                       N/A
 13   1   boolean A.c                       N/A
 14   2           (alignment/padding gap)   
 16   8      long A.b                       N/A
Instance size: 24 bytes
Space losses: 2 bytes internal + 0 bytes external = 2 bytes total

com.backstreetbrogrammer.week1.copilot.JolMain$B object internals:
OFF  SZ      TYPE DESCRIPTION               VALUE
  0   8           (object header: mark)     N/A
  8   4           (object header: class)    N/A
 12   1   boolean B.a                       N/A
 13   1   boolean B.c                       N/A
 14   2           (alignment/padding gap)   
 16   8      long B.b                       N/A
Instance size: 24 bytes
Space losses: 2 bytes internal + 0 bytes external = 2 bytes total
```

**Arrays Layout**

```
Header
Length
Elements
```

Example:

```
System.out.println(
    ClassLayout.parseInstance(new int[10])
                                          .toPrintable());
```

Output:

```
OFF  SZ   TYPE DESCRIPTION               VALUE
  0   8        (object header: mark)     0x0000000000000001 (non-biasable; age: 0)
  8   4        (object header: class)    0x00166058
 12   4        (array length)            10
 16  40    int [I.<elements>             N/A
Instance size: 56 bytes
Space losses: 0 bytes internal + 0 bytes external = 0 bytes total
```

**Measure Entire Object Graph**

Class layout only shows one object.

Example:

```
import org.openjdk.jol.info.GraphLayout;

List<String> list = new ArrayList<>();

list.add("A");
list.add("B");

System.out.println(
        GraphLayout.parseInstance(list)
                .toFootprint());
```

Output:

```
java.util.ArrayList@378fd1acd footprint:
     COUNT       AVG       SUM   DESCRIPTION
         2        24        48   [B
         1        56        56   [Ljava.lang.Object;
         2        24        48   java.lang.String
         1        24        24   java.util.ArrayList
         6                 176   (total)
```

**Investigating String Memory**

String layout:

```
String
char[] / byte[]
Header
Array header
Data
```

Example:

```
String str = "Hello JVM";

System.out.println(
    GraphLayout.parseInstance(str)
        .toPrintable());
```

Output:

```
java.lang.String@68be2bc2d object externals:
          ADDRESS       SIZE TYPE             PATH                           VALUE
        711715198         24 java.lang.String                                (object)
        7117151b0         32 [B               .value                         [72, 101, 108, 108, 111, 32, 74, 86, 77]
```

---

## Gemini 1

Every Java object in the HotSpot JVM heap is laid out in three contiguous regions: the Object Header, Instance Data, and
Alignment Padding.

Because object headers and references repeat across millions of instances, understanding how HotSpot packs fields and
compresses pointers directly determines heap footprint, cache locality, and garbage collection (GC) frequency.

```
+-------------------+
| Object Header     |
|     Mark Word     |
|     Klass Word    |
+-------------------+
| Instance Fields   |
+-------------------+
| Padding           | <---- 8-byte alignment
+-------------------+
```



