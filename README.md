# Low-Latency High-Performance Java

> This tutorial series is an attempt to teach low-latency high-performance concepts in Java and limited to finance
> or trading applications used in investment banks or HFT firms.
> Various open-source projects like Disruptor, Aeron, Sequencer, Chronicle etc. are discussed.

## Table of contents

1. Introduction to low latency and high performance
2. Performance Benchmarking using JMH
3. Introduction to Aeron

---

## Chapter 1. Introduction to low latency and high performance

**Latency** refers to the delay in data transmission between point A and point B, where A and B are two computers or
servers or applications.

**Low latency Java** refers to designing and optimizing Java applications to achieve minimal delay in response times,
often
targeting response times in the micro-seconds range.

**High performance Java** aims to maximize the overall efficiency and throughput (ex Transactions/Operations/Bytes in a
sec).

To put it simply, **low latency** aims to process a single request as quickly as possible, while **high performance**
aims to handle as many requests as possible within the same amount of time.

