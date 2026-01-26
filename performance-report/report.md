## **MongoDB Query Performance Report**

### **1. Executive Summary**
The analysis confirms that the introduction of the compound index `{ content: 1, createdAt: -1 }` significantly improved query efficiency. By moving from a **Collection Scan (COLLSCAN)** to an **Index Scan (IXSCAN)**, the database avoided scanning the entire collection, reducing the `totalDocsExamined` and improving resource utilization.

---

### **2. Performance Comparison**

| Metric | Without Index (COLLSCAN) | With Index (IXSCAN) | Improvement |
| :--- | :--- | :--- | :--- |
| **Execution Stage** | `COLLSCAN` | `IXSCAN` / `FETCH` | **High** |
| **Documents Examined** | 20 | 1 | **95% Reduction** |
| **Keys Examined** | 0 | 1 | N/A (Index Used) |
| **Execution Time** | 0ms* | 0ms* | Stable |

*\*Note: While both show 0ms due to the small dataset size, the IXSCAN is algorithmically superior and will prevent linear performance degradation as the collection grows.*

---

### **3. Detailed Analysis**

#### **Unoptimized Query (Screenshots 7 & 8)**
* **Query:** `db.posts.find({ content: "..." })`
* **Winning Plan:** The database was forced to use a `COLLSCAN`.
* **Efficiency Issue:** To find **1** matching document, the engine had to look at **20** documents (`totalDocsExamined: 20`).
* **Scalability:** If the collection grows to 1 million documents, this query would scan all 1 million, causing a massive performance bottleneck.



#### **Optimized Query (Screenshots 4 & 5)**
* **Query:** `db.posts.find({ content: "..." })`
* **Winning Plan:** The engine utilized the custom index `content_1_createdAt_-1`.
* **Efficiency Gain:** The `IXSCAN` identified the exact document location immediately. The engine only examined **1** index key and **1** document (`totalDocsExamined: 1`) to return the result.
* **Ratio:** Achieved a perfect **1:1 ratio** of documents examined to documents returned.

---

### **4. Recommendations**
* **Maintain Compound Index:** The `{ content: 1, createdAt: -1 }` index remains highly effective for filtering by content and sorting by date.
* **Monitor "covered" queries:** When only the `content` and `createdAt` fields are required, a **Covered Query** is achievable. This avoids the `FETCH` stage entirely by reading directly from the index.
* **Check for Index Bloat:** Avoid maintaining a simple index on `{ content: 1 }` in addition to the compound version. The compound index renders a standalone index on the prefix field redundant.