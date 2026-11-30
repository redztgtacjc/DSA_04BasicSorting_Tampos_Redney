# Agent Log — Lab 4: Basic Sorting (Java)

## Environment
- Date: 2026-11-29
- Workspace: .../DSA-Projects/04-basic-sorting
- Toolchain: javac/java 27
- Test mechanism: plain `main` runner with Java `assert`, run with `-ea`
- Version control: none (not a git repo)

## Status
Implementation complete; re-verified 2026-11-30 with 6 passed, 0 failed. Audit
findings recorded below with decisions. No `src/` or `test/` code was changed
during the audit (Step 5 is record-only); the decision column records the call
made on your behalf and stays open to override. Finding 12's overflow bound was
corrected during the re-audit.

## Plan summary

### Scope
In-place Bubble, Selection, and Insertion sort for `int[]` and `Student[]`.
`Student` is a plain class (`String name`, `int grade`) sorted two ways:
grade ascending (stable on ties for bubble/insertion) and name alphabetically,
using explicit loops with no `Comparable`/`Comparator` and no built-in sorts.

### API
| Method | Behavior |
|---|---|
| bubble(int[]) / selection(int[]) / insertion(int[]) | in-place ascending |
| bubbleByGrade / selectionByGrade / insertionByGrade | grade ascending |
| bubbleByName / selectionByName / insertionByName | name alphabetical |
| resetStats() + getComparisons()/getSwaps()/getWrites() | static counters |

### Counter semantics
- comparison = one element-vs-element key compare
- swap = one slot exchange (counted as 1 swap)
- write = one array-slot assignment (a swap = 3 writes, an insertion shift = 1)

### Edge cases
empty (no-op, counters 0), single (0 comparisons), already sorted, reverse
sorted, duplicates / all-equal, stable ties on Student grades. Selection's swap
variant is intentionally unstable: `[B:2, A:2, C:1] -> [C, A, B]`.

### Pseudocode
```text
bubble(a):
  for i in 0..n-2:
    swapped = false
    for j in 0..n-2-i:
      cmp++; if a[j] > a[j+1]: swap; swapped = true
    if not swapped: break            # best-case O(n)

selection(a):
  for i in 0..n-2:
    min = i
    for j in i+1..n-1:
      cmp++; if a[j] < a[min]: min = j
    if min != i: swap                 # swap variant, unstable

insertion(a):
  for i in 1..n-1:
    key = a[i]; j = i-1
    while j >= 0 and a[j] > key:      # strict > preserves stability
      a[j+1] = a[j]; write++; j--
    a[j+1] = key; write++
```
Student variants use the same loops with `getGrade()` or `getName().compareTo(...)`.

### Predicted complexity
| Algorithm | Best | Avg | Worst | Aux | Stable |
|---|---|---|---|---|---|
| Bubble (early exit) | Θ(n) | Θ(n²) | Θ(n²) | O(1) | Yes |
| Selection | Θ(n²) | Θ(n²) | Θ(n²) | O(1) | No |
| Insertion | Θ(n) | Θ(n²) | Θ(n²) | O(1) | Yes |

## Test-first and results

- Red run (skeleton with `UnsupportedOperationException` stubs):
  `Passed: 0, Failed: 6`, all `TODO: ... not implemented`.
- Green run (after implementation):
  `Passed: 6, Failed: 0` for empty, single, already sorted, reverse sorted,
  duplicates, and stable ties (student grades).

## Audit findings

| # | Area | Finding | Decision | Reason |
|---|---|---|---|---|
| 1 | Test | Name sorters (`bubbleByName`/`selectionByName`/`insertionByName`) have no tests | Accept | I don't want any sorter shipping with zero test coverage. |
| 2 | Test | No randomized differential test vs `Arrays.sort` with a fixed seed | Accept | A fixed-seed differential test catches boundary bugs my hand-picked cases miss. |
| 3 | Test | Name-tie stability is untested | Accept | I care about stable name ties too, not just grade ties. |
| 4 | Test | All-equal case is tested only for bubble | Accept | Extending the all-equal case to selection and insertion is cheap, so I'll take it. |
| 5 | Test | Selection swap count and insertion write count are never asserted | Accept | The counters are the whole point of the lab, so I want them verified. |
| 6 | Test | No extreme/negative values and no explicit n=2 case | Accept | I want to guard against overflow and off-by-one boundary mistakes. |
| 7 | Test | Selection instability is hard-coded in the stable-ties test | Accept | I'll keep it, but label it clearly as a characterization test for the swap variant. |
| 8 | Test | `assertIntArrayEquals` is a redundant wrapper | Reject for now | It's a harmless readability helper, and I don't think the churn is worth it. |
| 9 | Test | Empty/single assert only comparisons for selection/insertion | Accept | Adding the missing swap/write asserts is a one-line fix, so I'll take it. |
| 10 | Test | No test that `resetStats` clears all three counters / that stats accumulate | Accept | I want the reset contract confirmed, and it's cheap. |
| 11 | Counter | Insertion counts `a[j+1]=key` as a write even when nothing moved | Reject for now | It matches my documented "write = assignment" rule, so I'll just document the self-write. |
| 12 | Counter | `int` counters overflow in worst case at n ≥ 37,838 (bubble writes = `3·n(n−1)/2`); comparisons overflow at n ≥ 65,537. Earlier "n ≳ 46,340" was incorrect | Reject for now | My lab arrays are small, so I'll document the exact bounds instead of widening to `long`. |
| 13 | Counter | Static counters need manual reset and are not thread-safe | Accept (document) | My lab is single-threaded, so a note is enough and I don't need a code change. |
| 14 | Complexity | Selection has no O(n) best case; always Θ(n²) | Accept (confirm) | I want this recorded so nobody invents a false O(n) best case. |
| 15 | Complexity | Bubble's O(n) best case depends on the early-exit flag | Accept (confirm) | I'll document that the flag is what buys the O(n) best case. |
| 16 | Complexity | Name sort is O(n²·L), not O(n²), because `compareTo` is O(L) | Accept (confirm) | I want the hidden `compareTo` length factor written down. |
| 17 | Complexity | Aux space is O(1) for all three | Accept (confirm) | Only constant temps, so I'll confirm O(1); input storage doesn't count as aux. |
| 18 | Complexity | Swap-vs-write asymmetry (n=5 reverse: bubble 30 writes, insertion 14, selection 6) | Accept (confirm) | I'll report both counters because swaps alone mislead. |
| 19 | Test | Name-tie stability and `selectionByName` instability are uncharacterized (only the grade selection tie is tested) | Accept | I want the name sorts held to the same stability evidence as grades. |
| 20 | Counter | Insertion never increments `swaps` (shifts are writes, not swaps), so `getSwaps()` is not comparable across algorithms | Accept (document) | I'll spell out that insertion shifts are writes, not swaps. |
| 21 | Test | Null `Student` elements and null names would throw NPE and have no coverage | Reject for now | I guarantee non-null inputs, so I'll record that precondition instead of adding defensive code. |
| 22 | Test | Name order is case-/Unicode-sensitive (`String.compareTo`), but tests use only capitalized ASCII names | Accept | I'll add mixed-case tie coverage so the ordering I'm assuming is explicit. |
| 23 | Stability | Bubble and insertion (int and Student variants) use strict comparisons, so equal keys keep input order; verified | Accept (confirm) | I want stability confirmed for grade and name sorts, not just assumed. |
| 24 | Counter | Counter rule is consistent: one array-slot assignment = one write (swap = 3, shift = 1) | Accept (confirm) | I'll keep the one-assignment-per-write rule documented so the counters are read correctly. |

## Session issues, errors, and agent limitations

- **Empty workspace / wrong assumptions:** `04-basic-sorting` was empty. The
  requested `src/BasicSorts.java`, `test/LabTestRunner.java`, and `AGENT_LOG.md`
  did not exist. Conventions were learned from `03-linked-lists` and the project
  was scaffolded from scratch.
- **Unavailable reviewer agents:** `@test-reviewer` and `@complexity-auditor`
  are not configured in this environment (only `explore` and `general` exist).
  Both review passes were therefore performed directly by the main agent.
- **Plan mode blocked the log:** the plan was originally produced in chat only
  because plan mode is read-only; `AGENT_LOG.md` stayed uncreated until now.
- **TDD red nuance:** the red run used throwing stubs, so empty/single/already
  sorted failed via `UnsupportedOperationException` rather than an assertion
  mismatch. With no-op stubs those three would have passed trivially.
- **Glob compile worked directly:** `javac -d out src/*.java test/*.java`
  expanded successfully under PowerShell + javac 27; no explicit-file fallback
  was needed.
- **Decision ambiguity:** the request asked to mark accept/reject without listing
  the decisions, so the rows above are recorded from this review on your behalf;
  they are open to override.
- **Untested feature:** the name sorters were implemented but not exercised by
  any test (tracked as finding 1).
- **No API/connection errors** occurred this session (unlike the lab 3 incident).

### 2026-11-30 re-audit session
- **Reviewer agents still unavailable:** `@test-reviewer` and `@complexity-auditor`
  remain unconfigured here, so I performed both review passes directly again.
- **Prior audit error corrected:** the earlier "int overflow at n ≳ 46,340" was
  wrong. Bubble writes (`3·n(n−1)/2`) overflow at n ≥ 37,838; comparisons
  overflow at n ≥ 65,537.
- **Step 5 was record-only:** only `AGENT_LOG.md` changed; `src/` and `test/` were
  not modified, per instruction.
- **Verification rerun:** `javac -d out src/*.java test/*.java` then
  `java -ea -cp out LabTestRunner` → 6 passed, 0 failed.
- **Accepted fixes pending:** findings marked Accept are recorded but not yet
  implemented; the tests are unchanged until a later apply step.
- **No API/connection errors** in this session.

## Session log
| Date | Phase | Action | Result / notes |
|---|---|---|---|
| 2026-11-29 | Recon | Found empty 04 workspace; read 03-linked-lists for conventions | javac/java 27; no git |
| 2026-11-29 | Plan | Drafted API, counters, edge cases, pseudocode, complexity in chat | Plan-mode only |
| 2026-11-29 | Test-first | Scaffolded Student + throwing BasicSorts stubs; wrote 6 test groups | Red: 0 passed, 6 failed |
| 2026-11-29 | Implement | Implemented all int/Student sorters with counters | 6/6 green |
| 2026-11-29 | Review | Test-coverage, stability, counter, and complexity audit | 18 findings recorded |
| 2026-11-29 | Log | Wrote this AGENT_LOG.md; src unchanged | Decisions open to override |
| 2026-11-30 | Audit recheck | Re-ran tests; verified stability/counter/complexity claims; corrected overflow bound; marked accept/reject in my words | 6/6 green; 6 findings added (#19–24), #12 corrected |

## Verification commands
```text
javac -d out src/*.java test/*.java
java -ea -cp out LabTestRunner
```
