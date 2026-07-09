<p align="center">
  <img src="https://avatars.githubusercontent.com/u/102406248?v=4" width="120" height="120" style="border-radius: 50%;" alt="Manu577228"/>
</p>

<h1 align="center">🌲 Advanced Tree-Based Algorithms — Java !</h1>

<p align="center">
  A curated collection of advanced, competition-grade tree data structures implemented from scratch in Java.
  <br/>
  Built for competitive programmers, systems engineers, and anyone who wants to go beyond the basics.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Language-Java-orange?style=for-the-badge&logo=java"/>
  <img src="https://img.shields.io/badge/Level-Advanced-red?style=for-the-badge"/>
  <img src="https://img.shields.io/badge/Algorithms-10-blueviolet?style=for-the-badge"/>
  <img src="https://img.shields.io/github/license/Manu577228/Advanced-Tree-Based-Algorithms-Java?style=for-the-badge"/>
</p>

---

## 📁 Project Structure

```
Advanced-Tree-Based-Algorithms-Java/
└── src/
    └── main/
        └── java/
            └── org/bharadwaj/
                ├── BinaryTrieAlgorithm/
                ├── ImplicitPersistentSegmentTree/
                ├── KineticHeapAlgorithm/
                ├── LiChaoTreeAlgorithm/
                ├── PersistentBalancedBST/
                ├── SegmentTreeBeatsAlgorithm/
                ├── VanEmdeBoasTreeAlgorithm/
                ├── WaveletMatrixAlgorithm/
                ├── XFastTrieAlgorithm/
                ├── YFastTrieAlgorithm/
                └── Main.java
```

---

## 🧠 Algorithms Covered

### 1. 🔡 Binary Trie
A bitwise trie that stores integers bit-by-bit from the most significant bit. Extremely efficient for XOR queries, maximum XOR pair problems, and bit-manipulation heavy competitive programming problems.

- **Time Complexity:** O(W) per insert/query, where W = word length (typically 32 or 64)
- **Use Cases:** Maximum XOR subarray, XOR with all elements, IP routing

---

### 2. 📦 Implicit Persistent Segment Tree
A memory-efficient persistent segment tree that creates nodes lazily (only when needed). Each update creates a new root while sharing unchanged nodes from prior versions — enabling full version history.

- **Time Complexity:** O(log N) per query/update
- **Space Complexity:** O(N log N) across all versions
- **Use Cases:** Range sum/min/max over historical versions, offline range kth-smallest queries

---

### 3. ⚡ Kinetic Heap
A priority queue that handles elements whose keys change continuously over time (as linear functions of time). Efficiently re-orders elements as the "winner" changes without reprocessing everything.

- **Time Complexity:** O(log² N) amortized per event
- **Use Cases:** Computational geometry, dynamic convex hull, simulation problems

---

### 4. 📐 Li Chao Tree
A segment tree over the x-axis that efficiently maintains a set of lines (or line segments) and answers minimum/maximum y-value queries at any given x. Each node lazily stores the "dominant" line for its interval, enabling fast insertion and point queries without evaluating every line.

- **Time Complexity:** O(log N) per line insertion and per query
- **Space Complexity:** O(N) nodes for N lines over a coordinate range
- **Use Cases:** Convex hull trick (CHT) queries online, line minimum/maximum in dynamic programming optimizations (e.g., slope trick), geometry problems requiring envelope queries

---

### 5. 🌳 Persistent Balanced BST
A fully persistent balanced binary search tree (based on AVL or treap principles) where every update returns a new version of the tree without destroying the old one. All previous states remain queryable.

- **Time Complexity:** O(log N) per operation
- **Space:** O(log N) extra per update via path copying
- **Use Cases:** Functional data structures, undo/redo systems, offline queries requiring rollback

---

### 6. 🥊 Segment Tree Beats (Ji Driver Segmentation)
An advanced segment tree supporting "break if" and "tag if" operations — particularly powerful for the "Chtholly tree" style range updates like *set all elements > x to x* in O(N log² N) amortized.

- **Time Complexity:** O(N log² N) amortized for range chmin/chmax
- **Use Cases:** Range min/max updates with range sum queries (Codeforces Chtholly-type problems)

---

### 7. 🚀 Van Emde Boas Tree
A tree-based data structure built on universe size U rather than number of elements N. Achieves O(log log U) for all operations — insert, delete, successor, predecessor.

- **Time Complexity:** O(log log U) per operation
- **Space:** O(U) — best for dense integer universes
- **Use Cases:** Integer sorting, dynamic predecessor/successor queries, network routing tables

---

### 8. 🌊 Wavelet Matrix
A compact, static data structure built on bitwise decomposition of values. Answers range frequency and range kth-smallest queries blazingly fast without sorting or offline tricks.

- **Time Complexity:** O(log V) per query, where V = value range
- **Space:** O(N log V)
- **Use Cases:** Range kth smallest, range frequency count, range mode queries

---

### 9. ⚡ X-Fast Trie
A bitwise trie over all possible keys with hash tables at each level. Optimized for predecessor/successor queries using binary search over the trie levels.

- **Time Complexity:** O(log W) for successor/predecessor, O(W) for insert/delete
- **Space:** O(N log W)
- **Use Cases:** Fast predecessor queries on sparse integer sets, used as building block for Y-Fast Trie

---

### 10. 🏎️ Y-Fast Trie
An improvement over X-Fast Trie using a combination of an X-Fast Trie for representative keys and balanced BSTs (treaps) for local clusters. Achieves O(log log U) operations with O(N) space.

- **Time Complexity:** O(log log U) expected per operation
- **Space:** O(N) — major improvement over X-Fast Trie
- **Use Cases:** Dynamic integer sets with fast predecessor/successor, replacement for Van Emde Boas when space is constrained

---

## ⚙️ Getting Started

### Prerequisites

- Java 11 or higher
- Maven (optional, for build management)

### Clone the Repository

```bash
git clone https://github.com/Manu577228/Advanced-Tree-Based-Algorithms-Java.git
cd Advanced-Tree-Based-Algorithms-Java
```

### Compile and Run

```bash
# Compile everything
javac -d out src/main/java/org/bharadwaj/**/*.java src/main/java/org/bharadwaj/Main.java

# Run the main driver
java -cp out org.bharadwaj.Main
```

---

## 📊 Complexity Cheat Sheet

| Algorithm | Insert | Query | Space | Best For |
|---|---|---|---|---|
| Binary Trie | O(W) | O(W) | O(N·W) | XOR queries |
| Implicit Persistent Seg Tree | O(log N) | O(log N) | O(N log N) | Versioned range queries |
| Kinetic Heap | O(log²N) amortized | O(log N) | O(N) | Time-varying priorities |
| Li Chao Tree | O(log N) | O(log N) | O(N) | Line minimum/maximum (CHT) |
| Persistent Balanced BST | O(log N) | O(log N) | O(N log N) | Rollback / history |
| Segment Tree Beats | O(log²N) amortized | O(log N) | O(N) | Range chmin/chmax + sum |
| Van Emde Boas Tree | O(log log U) | O(log log U) | O(U) | Dense integer universes |
| Wavelet Matrix | Static | O(log V) | O(N log V) | Range kth smallest |
| X-Fast Trie | O(W) | O(log W) | O(N log W) | Predecessor (sparse sets) |
| Y-Fast Trie | O(log log U) | O(log log U) | O(N) | All-around integer set |

*W = bit-width (32/64), U = universe size, V = value range, N = number of elements*

---

## 🧪 Test Coverage

Each algorithm package contains:
- A core implementation class
- Edge case handling (empty trees, single elements, duplicates)
- Sample driver code in `Main.java` demonstrating each structure

---

## 🤝 Contributing

Contributions are welcome! If you'd like to add more advanced structures (e.g., Link-Cut Trees, Top Trees, Euler Tour Trees), please open a PR.

1. Fork the repository
2. Create your feature branch: `git checkout -b feature/LinkCutTree`
3. Commit your changes: `git commit -m 'Add Link-Cut Tree implementation'`
4. Push and open a Pull Request

---

## 👨‍💻 Author

**Manu Bharadwaj** — [@Manu577228](https://github.com/Manu577228)

> *"Most developers know trees. Few know these trees."*

---

## 📄 License

This project is licensed under the MIT License. See [LICENSE](LICENSE) for details.
