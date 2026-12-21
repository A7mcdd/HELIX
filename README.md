# 🧬 HELIX | Forensic DNA Matching

![Java 21](https://img.shields.io/badge/Java-21-102A43?style=for-the-badge&logo=openjdk&logoColor=white)
![JavaFX 21](https://img.shields.io/badge/JavaFX-21-007C78?style=for-the-badge)
![Maven](https://img.shields.io/badge/Build-Maven-102A43?style=for-the-badge&logo=apachemaven&logoColor=white)
![JUnit 5](https://img.shields.io/badge/Tests-JUnit_5-007C78?style=for-the-badge&logo=junit5&logoColor=white)
![COM336](https://img.shields.io/badge/Course-COM336-D99524?style=for-the-badge)

**Birzeit University · Design and Analysis of Algorithms · Project 1 · Fall 2026/2027**

HELIX compares a crime-scene DNA sample with a collection of suspect sequences. It ranks each match and lets you follow the **Longest Common Subsequence (LCS)** calculation from the first cell of the dynamic programming table to the final sequence.

[Quick start](#quick-start) · [Screenshots](#screenshots) · [How matching works](#how-matching-works) · [Testing](#testing) · [Project structure](#project-structure)

![HELIX ranked results with top matches and similarity scores](screenshots/results.png)

## Quick start

Open the folder containing [pom.xml](pom.xml) in **IntelliJ IDEA**, select **JDK 21**, and load the Maven project. Once the dependencies are ready, run [gui.Main](src/main/java/gui/Main.java).

1. Click **Load DNA file** and choose [crime_sample.txt](data/crime_sample.txt).
2. Click **Import CSV or TXT** and choose [suspects.csv](data/suspects.csv).
3. Review the import summary. Use **View rejected records** to inspect invalid rows and duplicate IDs.
4. Click **Start matching** to rank all accepted records.
5. Select a result and click **Visualize selected** to trace its LCS. Open **Performance** to compare timings or **Export all CSV** to save the full ranking.

## Screenshots

### 1 · Ranked results

The [main view](screenshots/results.png) above shows the top matches alongside the complete ranking. Equal scores share a rank. When many records tie, the cards are split across pages so the interface only needs to draw one page at a time.

### 2 · Dynamic programming walkthrough

Start with **Previous** and **Current**, the two arrays used for matching. The shorter sequence runs across the columns. Select **Full table (2D)** to enable backtracking. Step through the table with **Next** or run it with **Play**. Rows represent prefixes of the crime-scene sample and columns represent prefixes of the selected suspect’s sequence. Use **Trace LCS** to see which diagonal steps contribute a base to the result.

![Dynamic programming matrix with cell values and the LCS backtracking path](screenshots/dp.png)

### 3 · Performance

Compare the time spent matching sequences with the time spent sorting results. The total also includes rank assignment.

![HELIX performance view comparing matching and sorting times](screenshots/performance.png)

## How matching works

### Match with two rows

The application uses `DNAMatcher1D` and `LCS1D` for ranking. Each comparison keeps two rows with the shorter sequence across the columns. The original `DNAMatcher` remains available for comparison tests.

### Build the table

Each cell `dp[i][j]` stores the LCS length for the first `i` bases of the sample and the first `j` bases of the suspect sequence. Matched bases must appear in the same order, but gaps are allowed.

| Condition | Cell value | Backtracking direction |
| --- | --- | --- |
| Either prefix is empty | `0` | Stop |
| Bases match | `dp[i-1][j-1] + 1` | ↖ Save the base and move diagonally |
| Bases differ | `max(dp[i-1][j], dp[i][j-1])` | ↑ Move up on a tie, otherwise follow the larger value |

### Score and rank

**Similarity (%) = 200 × LCS length / (sample length + suspect length)**

For example, the sample `ACGT` and the suspect sequence `AGT` share `AGT`. Skipping the `C` gives an LCS of length 3 and a score of **85.71%**.

A custom **Merge Sort** orders scores from highest to lowest while preserving input order for ties. Ranks follow competition ranking. With scores ranked `1, 2, 3, 3, 5`, both third-place records appear in the top matches.

> **Why can a complete subsequence score only 40%?** If all 16 bases of a sample occur in order within a 64-base sequence, the maximum score is 200 × 16 / 80 = 40%. The formula accounts for both lengths. This classroom metric does not estimate the probability of identity.

### Complexity

For a sample of length `m`, a suspect sequence of length `n`, and `k` accepted records, the main costs are shown below.

| Operation | Time | Extra space |
| --- | --- | --- |
| Score one pair with two rows | O(m × n) | O(min(m, n)) |
| Build one full table on demand | O(m × n) | O(m × n) |
| Reconstruct one LCS | O(m + n) | O(min(m, n)) for the sequence |
| Sort all results | O(k log k) | O(k) |
| Assign ranks | O(k) | O(1) |

Rankings store lengths and scores. Top cards reconstruct sequences on demand and cache the text for visited pages. The visualizer builds a full table for the selected pair. The CSV save dialog defaults to rankings only. Select **Rankings with LCS sequences** to reconstruct each sequence during export. Matching times exclude these operations.

## Input files

| Crime-scene sample | Suspect database |
| --- | --- |
| TXT with one sequence across one or more lines | CSV or whitespace-separated TXT with one record per line |
| Lowercase bases are converted to uppercase | An optional header and blank lines are skipped |
| Only `A`, `C`, `G`, and `T` are accepted | The first valid record for each ID is kept |

Try this small database to check the import report.

```csv
ID,DNA
S001,ACGT
S002,agt
S001,TTTT
S003,ACXT
S004,ACGT
```

HELIX accepts **three records**, skips the second `S001` as a duplicate, and flags `S003` for the invalid base `X`. The identical sequences for `S001` and `S004` are valid because their IDs differ.

## Testing

Run the eight JUnit 5 test classes from [src/test/java/test](src/test/java/test) in IntelliJ, or use the included Maven Wrapper from the project root.

**Windows PowerShell**

```powershell
.\mvnw.cmd test
```

**macOS / Linux**

```bash
sh mvnw test
```

The [test data](data/TestData) includes **8 samples and 15 databases** for manual checks. Choose a sample from [samples](data/TestData/samples) and a database from [databases](data/TestData/databases).

| Check | Sample | Database | What to look for |
| --- | --- | --- | --- |
| LCS walkthrough | `01_valid.txt` | `01_demo.csv` | S002 scores 100% and S003 scores 85.71% |
| Import errors | `01_valid.txt` | `02_mixed.csv` | Valid rows remain available after rejected rows |
| No usable records | `01_valid.txt` | `03_all_invalid.csv` | The import is rejected |
| Equal scores | `01_valid.txt` | `10_all_tied.csv` | All tied records share first place |
| Larger inputs | `08_large.txt` | `15_large.csv` | Compare matching and sorting times |

## Project structure

| Path | Responsibility |
| --- | --- |
| [algorithm](src/main/java/algorithm) | `LCS` builds and traces the table, `DNAMatcher` scores and ranks records, and `MergeSort` orders them. |
| [datastructures](src/main/java/datastructures) | `SuspectList` grows a backing array as records arrive. `IdHashTable` uses linear probing to detect duplicate IDs. |
| [file](src/main/java/file) | `FileLoader` reads local files and records rejected lines. `DNAValidator` normalizes and checks input. |
| [model](src/main/java/model) | `Suspect` holds an ID and DNA sequence. `MatchResult` holds the comparison result and rank. |
| [gui](src/main/java/gui) | JavaFX entry point, main window, tables, top-match cards, DP visualizer, and performance view. |
| [resources](src/main/resources) | JavaFX stylesheet and HELIX artwork. |
| [data](data) | Demo inputs and additional test cases. |
| [screenshots](screenshots) | Results, DP walkthrough, and performance screenshots. |

