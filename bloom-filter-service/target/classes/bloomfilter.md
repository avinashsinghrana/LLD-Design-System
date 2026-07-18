# Complete Bloom Filter Explanation (Interview Guide)

This guide provides a comprehensive breakdown of the Bloom Filter system we built, designed specifically to help you explain it clearly in a system design or low-level design interview.

## 1. Core Concept: What is a Bloom Filter?
A Bloom Filter is a highly space-efficient probabilistic data structure used to test whether an element is a member of a set.

> [!IMPORTANT]  
> **The Golden Rule of Bloom Filters:**
> - It may produce **false positives** (saying an element is present when it isn't).
> - It will **NEVER** produce **false negatives** (if it says an element is NOT present, it is 100% definitely not present).

### Why use one instead of a HashSet?
A `HashSet` stores the actual elements. If you have 1 billion URLs in a blacklist, storing them in a `HashSet` would take dozens of gigabytes of RAM. A Bloom filter can answer "Is this URL in the blacklist?" using only a few hundred megabytes, at the cost of occasionally incorrectly blocking a safe URL (a false positive).

---

## 2. Low-Level Architecture Breakdown

To demonstrate strong Object-Oriented Design (OOD) skills, we structured the project using clear abstractions, delegating responsibilities rather than creating a massive "God class".

### A. The Storage: `BitArray`
The foundation is simply a fixed-size array of bits (`boolean[]`). It encapsulates the raw storage so the main class doesn't have to deal with low-level array manipulation.
- We use a custom wrapper rather than exposing the `boolean[]` directly to ensure encapsulation.

### B. The Algorithms: `HashStrategy` (Strategy Pattern)
A Bloom filter requires passing an element through $k$ different hash functions. We used the **Strategy Pattern** to make hashing pluggable.
- **Why?** Different use cases require different algorithms. A fast web firewall might prioritize speed (`FNVHashStrategy` or `DJB2HashStrategy`), while a highly sensitive database might prioritize perfect distribution to minimize collisions (`MurmurHashStrategy`).
- We simulate $k$ different hash functions by using a single algorithm but passing a different `seed` (from $0$ to $k-1$) on each iteration.

### C. The Math: `BloomFilterConfig`
A Bloom filter's accuracy depends entirely on finding the optimal ratio between expected elements ($n$), bit array size ($m$), and the number of hash functions ($k$).
- We made this class **immutable** (all fields `final`). It takes the caller's inputs ($n$ and desired false positive rate) and calculates the optimal $m$ and $k$ only once during construction.
- **The Formulas (Good to know for interviews):**
    - Bit Array Size ($m$): $m = -(n * \ln(p)) / (\ln(2)^2)$
    - Hash Functions ($k$): $k = (m / n) * \ln(2)$

### D. The Coordinator: `BloomFilter` (Builder Pattern)
This is the main class that ties it all together. It delegates hashing to the `HashStrategy` and storage to the `BitArray`.
- **Builder Pattern:** Because constructing a Bloom filter involves optional parameters (like specific Hash Strategies or varying false positive rates) alongside required ones (expected elements), we used a `Builder` class. It makes the API clean: `new BloomFilter.Builder(1000).falsePositiveRate(0.01).build();`

---

## 3. How the Operations Work

### `add(element)`
1. The element is passed through the `HashStrategy` $k$ times (using seeds $0$ to $k-1$).
2. This generates $k$ integer positions.
3. We set the bits at all $k$ positions in the `BitArray` to `true`.

### `mightContain(element)`
1. The element is passed through the `HashStrategy` $k$ times, generating the exact same $k$ positions.
2. We check the `BitArray` at those positions.
3. **Early Return Optimization:** If *even a single bit* is `false`, we immediately know the element was never added, and we return `false`.
4. If *all* $k$ bits are `true`, we return `true` (meaning it is *probably* in the set, but could be a false positive caused by other elements flipping those same bits).

---

## 4. Concurrency and Thread Safety
In real-world scenarios (like our Spring Boot Web app), multiple threads will hit the Bloom Filter simultaneously.

> [!WARNING]  
> **The Race Condition:**
> Imagine Thread A is adding "malicious.com" (which sets bits 3, 7, and 11). It sets bit 3.
> At that exact millisecond, Thread B checks `mightContain("malicious.com")`. It checks bits 3, 7, and 11. Bit 3 is true, but bit 7 is false (because Thread A hasn't set it yet).
> Thread B returns `false`. A known malicious URL just slipped through the filter! This is a **false negative**, which a Bloom Filter is never supposed to have.

**The Solution:**
We made the `add` and `mightContain` methods `synchronized`. This ensures that when an element is being added, all $k$ bits are written *atomically* before any other thread can read them, preventing partial writes from causing false negatives.

---

## 5. The Spring Boot Use Case (Username Availability)
We built a `UsernameService` to demonstrate a classic real-world application.

1. **Registration:** When a user registers, we add their username to the Database, and then immediately add it to the Bloom Filter.
2. **Checking Availability:** When a user types a username in the UI, we hit the `/api/usernames/check` endpoint.
    - We check the Bloom Filter first.
    - If it says `false`, we return "Available" immediately. We saved a slow Database query!
    - If it says `true`, it *might* be taken. We must fall back to querying the actual Database to confirm if it's truly taken or if it was just a false positive.
