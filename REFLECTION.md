# Reflection — Lab 4: Basic Sorting

## 1. The failure that was hardest to work through

The hardest one was the `testStableTiesForStudentGrades` case, specifically the
selection-sort part. I assumed "sort by grade" meant all three algorithms would
keep equal grades in input order, so I expected `[B:2, A:2, C:1]` to come out
stable. Instead selection produced `[C, A, B]`: it swaps the smallest element
across the array, which drags the tied `A` and `B` past each other. My mental
model was wrong, not the code. The real lesson was that stability is a property
of the *algorithm*, not of the key: bubble and insertion only move an element on
a strict `>` comparison, so ties never move, while the swap variant of selection
cannot promise that. Once I understood it, I stopped trying to "fix" selection
and turned that test into a characterization test that records the instability
on purpose.

## 2. Measured counters versus my complexity predictions

I ran a small harness against the real `BasicSorts` at n = 8, 32, and 128 on
sorted, reverse-sorted, and duplicate-heavy (`i % 3`) inputs. Each cell is
`comparisons / swaps / writes`; random seeded inputs behaved like the
duplicate-heavy averages and are not shown.

| Algorithm | Input | n = 8 | n = 32 | n = 128 |
|---|---|---|---|---|
| bubble | sorted | 7 / 0 / 0 | 31 / 0 / 0 | 127 / 0 / 0 |
| bubble | reverse | 28 / 28 / 84 | 496 / 496 / 1488 | 8128 / 8128 / 24384 |
| bubble | duplicates | 25 / 9 / 27 | 441 / 165 / 495 | 7225 / 2709 / 8127 |
| selection | sorted | 28 / 0 / 0 | 496 / 0 / 0 | 8128 / 0 / 0 |
| selection | reverse | 28 / 4 / 12 | 496 / 16 / 48 | 8128 / 64 / 192 |
| selection | duplicates | 28 / 3 / 9 | 496 / 21 / 63 | 8128 / 84 / 252 |
| insertion | sorted | 7 / 0 / 7 | 31 / 0 / 31 | 127 / 0 / 127 |
| insertion | reverse | 28 / 0 / 35 | 496 / 0 / 527 | 8128 / 0 / 8255 |
| insertion | duplicates | 16 / 0 / 16 | 196 / 0 / 196 | 2836 / 0 / 2836 |

What matched and what surprised me:

- **Bubble, sorted:** exactly n−1 comparisons and zero writes, so the Θ(n) best
  case is real and it comes entirely from the early-exit flag. On reverse it is
  exactly n(n−1)/2 comparisons and swaps with three writes each, which is the
  Θ(n²) worst case.
- **Selection:** comparisons are n(n−1)/2 for *every* shape, including already
  sorted input. That confirmed the "no O(n) best case" prediction. What I had not
  internalized is that selection's writes are only O(n) (three per swap: 192 at
  n=128), not Θ(n²). Its quadratic cost is almost all comparisons.
- **Insertion, sorted:** n−1 comparisons matches the Θ(n) best case, but writes
  are n−1 (127), not zero, because the implementation always writes `key` back
  even when nothing shifted. That is my documented "one assignment = one write"
  rule, but it does mean insertion's best-case writes are Θ(n).
- **Insertion, reverse:** n(n−1)/2 comparisons and (n²+n−2)/2 writes (8255 at
  n=128), which is the predicted Θ(n²) worst case. Insertion never reports a
  swap, because its work is shifted as writes.
- **Duplicate-heavy bubble:** 7225 comparisons at n=128, a little under the 8128
  worst case because the early exit stopped a pass early, but still solidly
  Θ(n²).

## 3. The agent recommendation I checked independently

I re-derived the counter-overflow finding myself instead of accepting it. The
first audit said `int` overflow begins around n ≈ 46,340, and that number did not
survive my own arithmetic: bubble writes are `3·n(n−1)/2`, which overflow at
n = 37,838, and comparisons `n(n−1)/2` only overflow at n = 65,537. I checked both
by direct calculation. I did this because the counters are the entire point of
this lab — a silently overflowing counter would make every measurement wrong,
and the original number was already off once. I also verified the "selection is
always Θ(n²)" claim by seeing the same 28/496/8128 comparisons on every input
shape, so I was not taking the reviewer's word for the behavior either.

## 4. What I would change for much larger datasets

- Use `long` counters (or a `Stats` object with `long` fields). My `int`
  counters overflow at n = 37,838 for bubble writes and n = 65,537 for
  comparisons.
- Stop using Θ(n²) sorts at scale. I would move to an O(n log n) sort (merge,
  heap, or a proper TimSort), keeping insertion only for nearly sorted data and
  selection only when write cost dominates.
- Drop the static mutable counters. They require manual resets, are not
  thread-safe, and one forgotten reset contaminates the next sort; per-sort
  stats would be safer.
- Stop counting every operation in the inner loop on huge inputs, because the
  counting overhead distorts the thing I am trying to measure. I would sample or
  use a profiler instead.
- For `Student` name sorting, cache normalized sort keys so `compareTo` is not
  re-walking the string in every one of the O(n²) comparisons, which would also
  address the hidden O(n²·L) cost.
- In real code I would call the library sort; these implementations are for
  learning the mechanics, not for production-sized data.

## 5. One remaining limitation

My numbers are operation counts on small arrays, not wall-clock time. They ignore
cache behavior, JIT effects, and allocation, and the `int` counters themselves
overflow once n gets large, so I have not actually *measured* the large-data
behavior I described in section 4. The name-based sorts are also still only
reasoned about (O(n²·L)), not benchmarked, which leaves the large-scale picture
argued rather than demonstrated.
