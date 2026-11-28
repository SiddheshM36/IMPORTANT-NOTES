Spring Data JPA mein **`Page<T>`** aur **`Slice<T>`** dono `Pageable` ke saath kaam karte hain, lekin sabse bada farak **`COUNT(*)` query** aur **metadata** ka hai.

---

### 1. Core Difference: `COUNT` Query aur Metadata

* **`Page<T>`:** Ye poori duniya ka hisaab rakhta hai—kitne total records hain (`totalElements`) aur kitne total pages banenge (`totalPages`). Iske liye Spring Data JPA **2 queries** chalata hai: ek data ke liye (`LIMIT`/`OFFSET`) aur ek `SELECT count(*)` ke liye.
* **`Slice<T>`:** Ye sirf itna batata hai ki kya aage aur data hai (`hasNext()`) ya pichhe data hai (`hasPrevious()`). Ye `COUNT(*)` query **nahi** chalata; iske bajay `limit + 1` records fetch karke `hasNext` decide karta hai.

---

### 2. Comparison Table

| Feature | `Page<T>` | `Slice<T>` |
| --- | --- | --- |
| **SQL Queries** | Data query + `COUNT(*)` query | Sirf data query (`size + 1` rows) |
| **`totalElements` & `totalPages**` | Available | **Not available** (`Slice` mein ye info nahi hoti) |
| **`hasNext()` & `hasPrevious()**` | Available | Available |
| **Database Load** | Bade tables ya complex filters par `COUNT(*)` costly ho sakta hai | Light-weight, extra count overhead nahi hota |
| **Typical UI** | Numbered pages (`1, 2, 3 ... 25`, "Page 2 of 25") | "Load More" button ya basic next/prev navigation |

---

### 3. Spring Boot Code Example

```java
public interface OrderRepository extends JpaRepository<Order, Long> {

    // Total count + total pages chahiye toh Page
    Page<Order> findAllByOrderByCreatedAtDescIdDesc(Pageable pageable);

    // Sirf next/prev chahiye aur COUNT query bachani hai toh Slice
    Slice<Order> findAllByOrderByCreatedAtDescIdDesc(Pageable pageable);
}

```

Service ya Controller mein usage:

```java
Pageable pageable = PageRequest.of(page, size);

Page<Order> pageResult = orderRepository.findAllByOrderByCreatedAtDescIdDesc(pageable);
long total = pageResult.getTotalElements();
int pages = pageResult.getTotalPages();

Slice<Order> sliceResult = orderRepository.findAllByOrderByCreatedAtDescIdDesc(pageable);
boolean hasMore = sliceResult.hasNext();

```

---

### 4. Kab Kisko Use Karein?

* **`Page<T>` tab use karo** jab UI ya business logic ko **exact total count** ya **total pages** chahiye—jaise admin tables, reports, ya export/search summaries jahan user ko dikhana ho ki *"Showing 1–10 of 4,320 orders"*.
* **`Slice<T>` tab use karo** jab aapko **total count ki zaroorat nahi hai** aur bas ye jaanna hai ki next batch available hai ya nahi—jaise "Load More" button ya large datasets jahan har call par `COUNT(*)` chalana bewajah DB load badhata hai.

*(Ek practical point: `Slice` abhi bhi `OFFSET` use karta hai, isliye bahut deep pages par offset ka slowness wahi rahega—`Slice` sirf `COUNT(*)` query bachata hai.)*
