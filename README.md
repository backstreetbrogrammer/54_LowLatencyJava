# Low-Latency High-Performance Java

> This tutorial series is an attempt to teach low-latency high-performance concepts in Java and limited to finance
> or trading applications used in investment banks or HFT firms.
> Various open-source projects like Disruptor, Aeron, Sequencer, Chronicle etc. are discussed.

## Table of contents

1. [Introduction to low latency and high performance](https://github.com/backstreetbrogrammer/54_LowLatencyJava?tab=readme-ov-file#chapter-1-introduction-to-low-latency-and-high-performance)
    - [Back-Of-The-Envelope Estimation](https://github.com/backstreetbrogrammer/54_LowLatencyJava?tab=readme-ov-file#chapter-1-introduction-to-low-latency-and-high-performance)
    - [Latency Numbers](https://github.com/backstreetbrogrammer/54_LowLatencyJava?tab=readme-ov-file#chapter-1-introduction-to-low-latency-and-high-performance)
    - [Availability Numbers](https://github.com/backstreetbrogrammer/54_LowLatencyJava?tab=readme-ov-file#chapter-1-introduction-to-low-latency-and-high-performance)
2. Performance Benchmarking using JMH
3. Introduction to Disruptor
4. Introduction to Aeron
5. Introduction to Chronicle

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

### Latency numbers

Google researchers did some benchmarking in year 2010 for the following latency numbers.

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

- Memory is fast, but the disk is slow
- Avoid disk seeks if possible
- Simple compression algorithms are fast
- Compress data before sending it over the internet if possible
- Data centers are usually in different regions, and it takes time to send data between them

### Availability numbers

High availability is the ability of a system to be continuously operational for a desirably long period of time.

High availability is measured as a percentage, with 100% means a service that has 0 downtime.

Most services fall between 99% and 100%.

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

---

## Chapter 2. Performance Benchmarking using JMH

---

## Chapter 3. Introduction to Disruptor

---

## Chapter 4. Introduction to Aeron

[Aeron Repo](https://github.com/backstreetbrogrammer/43_AeronDeepDive)

--- 

## Chapter 5. Introduction to Chronicle

[Chronicle Repo](https://github.com/backstreetbrogrammer/03_UseChronicleApiEffectively)