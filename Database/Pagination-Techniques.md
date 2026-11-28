
**Offset pagination** sabse purana aur common pagination tareeka hai. Ismein hum page number (`page`) aur page size (`size`) ke basis par database se data nikalte hain.

Spring Boot aur SQL mein iske andar kya chalta hai, kab kaam aata hai, aur kaunse traps hain—sab detail mein dekhte hain.

---

### 1. Andar Se Kaise Kaam Karta Hai?

Maan lo `page = 3` (0-indexed mein `page = 2`) aur `size = 10`. Toh `offset = page * size = 20`.

```sql
SELECT * FROM orders
ORDER BY created_at DESC, id DESC
LIMIT 10 OFFSET 20;

```

Database isko aise execute karta hai:

1. Condition ke hisaab se matching rows nikalta hai aur `ORDER BY` ke according sort karta hai.
2. Shuru ki **20 rows** count karke discard karta hai.
3. Agli **10 rows** client ko bhejta hai.

Agar aap `Page<T>` use kar rahe ho, toh Spring Data JPA peeche se ek extra `COUNT` query bhi chalata hai taaki `totalElements` aur `totalPages` bata sake:

```sql
SELECT count(*) FROM orders;

```

---

### 2. Spring Boot Mein Offset Pagination (`Pageable` & `Page<T>`)

Spring Boot mein offset pagination bahut straight-forward hai kyunki `Spring Data JPA` mein built-in support milta hai.

#### Repository

```java
public interface OrderRepository extends JpaRepository<Order, Long> {
    Page<Order> findAllByOrderByCreatedAtDescIdDesc(Pageable pageable);
}

```

#### Controller & Service

```java
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderRepository orderRepository;

    @GetMapping
    public Page<Order> getOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return orderRepository.findAllByOrderByCreatedAtDescIdDesc(pageable);
    }
}

```

Response mein aapko `content`, `totalElements`, `totalPages`, `number` (current page), aur `last` jaisi fields ready-made mil jaati hain.

---

### 3. Offset Pagination Ke Bade Problems (Production Mein)

1. **Deep Offset Slow Hota Hai:**
`OFFSET 500000` par database ko 5 lakh rows skip karni padti hain. Agar sorting non-indexed column par hai toh filesort/temp table bhi ban sakti hai, jisse latency shoot up ho jaati hai.
2. **Slow `SELECT count(*)`:**
Bade tables (jaise 50 lakh+ rows) mein `COUNT(*)` har request par chalana costly hota hai—khaas kar jab `WHERE` filter laga ho.
3. **Data Shift (Duplicates / Skips):**
User jab Page 1 se Page 2 par jaata hai aur beech mein naye rows insert ya delete hote hain, toh offset shift ho jaata hai. Isse ek hi item do baar dikh sakta hai ya koi item miss ho sakta hai.
4. **Non-deterministic Sort:**
Agar `ORDER BY created_at DESC` mein sirf timestamp hai aur multiple rows ka timestamp same hai, toh alag-alag calls mein order thoda hila hua dikh sakta hai. Hamesha unique tie-breaker (`id`) saath mein rakho.

---

### 4. Kab Offset Best Choice Hai?

* **Admin dashboards, back-office tools, reports** jahan users ko exact page number (`Page 4 of 12`) ya total count chahiye.
* **Small to medium datasets** jahan pages zyada deep nahi jaate (jaise top 20–50 pages).
* **Search / filter tables** jahan user direct page jump karta hai.

**Tip:** Agar aapko `totalPages` nahi chahiye aur sirf `hasNext` chahiye, toh `Page<T>` ki jagah `Slice<T>` use karne se extra `COUNT(*)` query bach jaati hai.







==========================================================================================================================================================================================

**Cursor-based pagination** ek **API design pattern** hai (client ko kya dikhta hai), jabki **Keyset pagination** uska **Database implementation** hai (SQL query kaise chalti hai).

Isko **Spring Boot** ke context mein step-by-step samajhte hain.

---

### 1. Real-World Analogy (Book Example)

Maan lo aap ek 1,000 pages ki book padh rahe ho:

* **Traditional Offset Pagination (`OFFSET 500`):** Aap har baar Page 1 se count karna shuru karte ho *"1, 2, 3... 500"* aur phir 501 se padhte ho. Jitna aage jaoge, utna slow hoga.
* **Keyset Pagination:** Aapne last jo line padhi thi uska **Timestamp aur ID** yaad rakha, aur seedha index dekh kar uske aage se padhna shuru kiya.
* **Cursor-Based Pagination:** Aapne us Timestamp aur ID ko ek **Bookmark (opaque token)** mein chhupa diya. Reader ko bas bookmark dikhta hai, uske andar kya likha hai yeh nahi pata.

---

### 2. Keyset Pagination (Database Level)

Keyset mein hum `OFFSET` use nahi karte. Hum database ko bolte hain: *"Jo last record maine dekha tha, usse chhote (ya bade) records le kar aao."*

#### SQL Query kaisi dikhti hai:

Maan lo `orders` table ko hum `created_at` aur `id` ke hisaab se sort kar rahe hain. Last record jo frontend ko mila tha uska `created_at = '2026-11-28 10:00:00'` aur `id = 5042` hai.

```sql
SELECT * FROM orders
WHERE (created_at, id) < ('2026-11-28 10:00:00', 5042)
ORDER BY created_at DESC, id DESC
LIMIT 10;

```

* **Tie-breaker kyun zaroori hai (`id`)?** Agar do orders ek hi exact millisecond par create hue, toh sirf `created_at` check karne se doosra order skip ho jayega. Isliye unique `id` saath mein lagana mandatory hai.
* **Performance:** Database mein `(created_at, id)` par composite index hoga, toh query **$O(\log N)$** time mein seedha us row par jump karegi—chahe table mein 10 crore rows hi kyun na hon.

---

### 3. Cursor-Based Pagination (API Contract Level)

Agar aap client ko bolo ki URL mein `?lastCreatedAt=2026-11-28&lastId=5042` bhejo, toh aap apne database ke column names expose kar rahe ho. Kal ko agar sorting logic change karna pada, toh frontend bhi todna padega.

Isliye hum **Cursor** banate hain:

1. Backend `created_at` aur `id` ko ek JSON mein daalta hai: `{"createdAt": "2026-11-28T10:00:00", "id": 5042}`.
2. Isko **Base64 encode** karke ek string bana deta hai: `"eyJjcmVhdGVkQXQiOiIyMDI2LTExLTI4VDEwOjAwOjAwIiwiaWQiOjUwNDJ9"`.
3. Client ko bas ye string milti hai (`nextCursor`). Client next page ke liye bas `GET /api/orders?cursor=eyJjcm...` call karta hai.

> **Important:** Cursor ke peeche backend mein Keyset query chal sakti hai, ya Redis cache ka pointer ho sakta hai, ya DB cursor ho sakta hai. Most scalable tareeka **Keyset-backed Cursor** hi hai.

---

### 4. Spring Boot Implementation Example

Yahan dekhte hain Spring Boot (JPA) mein dono ko milakar clean production-ready code kaise likhte hain.

#### Step 1: Cursor DTO & Encoding Utility

Ek helper class jo object ko Base64 string mein convert kare aur wapas decode kare.

```java
public record OrderCursor(LocalDateTime createdAt, Long id) {

    private static final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    public String encode() {
        try {
            String json = mapper.writeValueAsString(this);
            return Base64.getUrlEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to encode cursor", e);
        }
    }

    public static OrderCursor decode(String cursor) {
        try {
            byte[] decodedBytes = Base64.getUrlDecoder().decode(cursor);
            return mapper.readValue(decodedBytes, OrderCursor.class);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid cursor format", e);
        }
    }
}

```

#### Step 2: Spring Data JPA Repository (Keyset Query)

PostgreSQL aur MySQL modern versions tuple comparison `(o.createdAt, o.id) < (:createdAt, :id)` support karte hain. Lekin JPQL mein safe rehne ke liye standard OR condition likhna best rehta hai:

```java
public interface OrderRepository extends JpaRepository<Order, Long> {

    // First page fetch karne ke liye (jab cursor null ho)
    List<Order> findAllByOrderByCreatedAtDescIdDesc(Pageable pageable);

    // Next pages fetch karne ke liye (Keyset logic)
    @Query("""
        SELECT o FROM Order o
        WHERE o.createdAt < :createdAt
           OR (o.createdAt = :createdAt AND o.id < :id)
        ORDER BY o.createdAt DESC, o.id DESC
    """)
    List<Order> findNextPage(
            @Param("createdAt") LocalDateTime createdAt,
            @Param("id") Long id,
            Pageable pageable
    );
}

```

*(Note: `Pageable` yahan sirf `PageRequest.of(0, limit)` pass karne ke liye use ho raha hai taaki SQL mein `LIMIT` lag sake, `OFFSET` hamesha 0 hi rahega).*

#### Step 3: Service Layer (Fetching `limit + 1` trick)

`hasNext` check karne ke liye hum `limit + 1` records fetch karte hain. Agar 10 maange hain aur 11 mile, toh matlab next page exist karta hai.

```java
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    public CursorPageResponse<Order> getOrders(String cursorStr, int limit) {
        // Limit + 1 fetch karenge hasNext pata karne ke liye
        Pageable pageable = PageRequest.of(0, limit + 1);
        List<Order> orders;

        if (cursorStr == null || cursorStr.isBlank()) {
            orders = orderRepository.findAllByOrderByCreatedAtDescIdDesc(pageable);
        } else {
            OrderCursor cursor = OrderCursor.decode(cursorStr);
            orders = orderRepository.findNextPage(cursor.createdAt(), cursor.id(), pageable);
        }

        boolean hasNext = orders.size() > limit;
        if (hasNext) {
            orders.remove(limit); // Extra record hata do
        }

        String nextCursor = null;
        if (hasNext && !orders.isEmpty()) {
            Order lastOrder = orders.get(orders.size() - 1);
            nextCursor = new OrderCursor(lastOrder.getCreatedAt(), lastOrder.getId()).encode();
        }

        return new CursorPageResponse<>(orders, nextCursor, hasNext);
    }
}

```

#### Step 4: Controller & Response Wrapper

```java
public record CursorPageResponse<T>(
        List<T> data,
        String nextCursor,
        boolean hasNext
) {}

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    public ResponseEntity<CursorPageResponse<Order>> listOrders(
            @RequestParam(required = false) String cursor,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(orderService.getOrders(cursor, limit));
    }
}

```

---

### Quick Summary (Interview & Production Ready)

| Point | Keyset Pagination | Cursor-Based Pagination |
| --- | --- | --- |
| **Kya hai?** | SQL `WHERE` clause technique (`OFFSET` ki jagah). | API design jisme client ko ek opaque string token milta hai. |
| **Spring Boot mein role** | Repository layer (`@Query` with `createdAt` & `id`). | Controller & Service layer (Base64 encode/decode). |
| **Kab use karein?** | Infinite scroll, feeds, transaction history (jahan jump to page 50 nahi chahiye). | Jab aap chahte hain ki frontend ko DB schema na pata chale. |

Kya aap ismein **bidirectional pagination** (previous aur next dono buttons) ya **Spring Data JPA ke built-in `Window` / `ScrollPosition**` (jo Spring Boot 3.1+ mein aaya hai) ke baare mein bhi dekhna chahenge?



<img width="1010" height="429" alt="image" src="https://github.com/user-attachments/assets/b88e86fc-12ac-4aa8-8b6e-166f925e9310" />

