Yahan **`Window<T>` / `ScrollPosition**` aur **Bidirectional Pagination (`NEXT` + `PREV`)** ka code aur comparison table Romanized Hinglish + Spring Boot ke saath diya gaya hai.

---

### 1. Difference Table: `Window<T>` (`ScrollPosition`) vs Bidirectional Pagination

| Parameter | `Window<T>` & `ScrollPosition` (Spring Data 3.1+) | Bidirectional Cursor Pagination (`NEXT` / `PREV`) |
| --- | --- | --- |
| **Kya hai?** | Spring Data JPA ka built-in scroll result aur position abstraction | Custom cursor design jo forward (`NEXT`) aur backward (`PREV`) dono directions support kare |
| **Direction Support** | Primarily forward scrolling (`hasNext()`, `positionAt(index)`) | Explicit `NEXT` aur `PREV` dono (`nextCursor` + `prevCursor`) |
| **Opaque Token String** | Khud se HTTP cursor string generate nahi karta (`ScrollPosition` object/map deta hai) | Aap khud Base64/encrypted cursor token banate aur parse karte hain |
| **Boilerplate Code** | Kam — repository method signature se kaam chal jata hai | Thoda zyada — DTO, codec, `ASC`/`DESC` queries, aur `PREV` mein list reverse karni padti hai |
| **Best Kab Hai?** | Internal services, reactive/JPA scroll queries, ya jab aapko custom cursor token khud wrap karna ho | UI jahan **Next** aur **Previous** dono buttons hon (chat, logs, tables) |

---

### 2. Code 1: Spring Data JPA `Window<T>` & `ScrollPosition`

#### Repository

```java
public interface OrderWindowRepository extends JpaRepository<Order, Long> {

    // Spring Data 3.1+ Window return type with ScrollPosition
    Window<Order> findFirst10ByOrderByCreatedAtDescIdDesc(ScrollPosition position);
}

```

#### Service & Controller

```java
@Service
@RequiredArgsConstructor
public class OrderWindowService {

    private final OrderWindowRepository repository;

    public Window<Order> fetchWindow(LocalDateTime lastCreatedAt, Long lastId) {
        ScrollPosition position = (lastCreatedAt != null && lastId != null)
                ? ScrollPosition.keyset(Map.of("createdAt", lastCreatedAt, "id", lastId))
                : ScrollPosition.keyset();

        return repository.findFirst10ByOrderByCreatedAtDescIdDesc(position);
    }
}

@RestController
@RequestMapping("/api/orders/window")
@RequiredArgsConstructor
public class OrderWindowController {

    private final OrderWindowService service;

    @GetMapping
    public Window<Order> getWindow(
            @RequestParam(required = false) LocalDateTime lastCreatedAt,
            @RequestParam(required = false) Long lastId) {
        return service.fetchWindow(lastCreatedAt, lastId);
    }
}

```

---

### 3. Code 2: Bidirectional Pagination (`NEXT` aur `PREV` Dono)

Maan lo default display order `createdAt DESC, id DESC` hai:

* **`NEXT`:** Last item ke `(createdAt, id)` se purane records (`<`, `ORDER BY createdAt DESC, id DESC`).
* **`PREV`:** First item ke `(createdAt, id)` se naye records (`>`, `ORDER BY createdAt ASC, id ASC`), aur phir list ko **reverse** karke wapas `DESC` order mein bhejte hain.

#### Cursor DTO & Response Wrapper

```java
public enum ScrollDirection {
    NEXT, PREV
}

public record BidirCursor(LocalDateTime createdAt, Long id, ScrollDirection direction) {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    public String encode() {
        try {
            String json = MAPPER.writeValueAsString(this);
            return Base64.getUrlEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to encode cursor", e);
        }
    }

    public static BidirCursor decode(String cursor) {
        try {
            byte[] decoded = Base64.getUrlDecoder().decode(cursor);
            return MAPPER.readValue(decoded, BidirCursor.class);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid cursor", e);
        }
    }
}

public record BidirPageResponse<T>(
        List<T> data,
        String nextCursor,
        String prevCursor,
        boolean hasNext,
        boolean hasPrevious
) {}

```

#### Repository (`DESC` for Next, `ASC` for Prev)

```java
public interface BidirOrderRepository extends JpaRepository<Order, Long> {

    List<Order> findAllByOrderByCreatedAtDescIdDesc(Pageable pageable);

    @Query("""
        SELECT o FROM Order o
        WHERE o.createdAt < :createdAt
           OR (o.createdAt = :createdAt AND o.id < :id)
        ORDER BY o.createdAt DESC, o.id DESC
    """)
    List<Order> findNextRecords(
            @Param("createdAt") LocalDateTime createdAt,
            @Param("id") Long id,
            Pageable pageable
    );

    @Query("""
        SELECT o FROM Order o
        WHERE o.createdAt > :createdAt
           OR (o.createdAt = :createdAt AND o.id > :id)
        ORDER BY o.createdAt ASC, o.id ASC
    """)
    List<Order> findPrevRecords(
            @Param("createdAt") LocalDateTime createdAt,
            @Param("id") Long id,
            Pageable pageable
    );
}

```

#### Service & Controller

```java
@Service
@RequiredArgsConstructor
public class BidirOrderService {

    private final BidirOrderRepository repository;

    public BidirPageResponse<Order> getOrders(String cursorToken, int limit) {
        Pageable limitPlusOne = PageRequest.of(0, limit + 1);
        List<Order> rows;
        boolean hasNext = false;
        boolean hasPrevious = false;

        if (cursorToken == null || cursorToken.isBlank()) {
            rows = new ArrayList<>(repository.findAllByOrderByCreatedAtDescIdDesc(limitPlusOne));
            hasNext = rows.size() > limit;
            if (hasNext) rows.remove(limit);
        } else {
            BidirCursor cursor = BidirCursor.decode(cursorToken);
            if (cursor.direction() == ScrollDirection.NEXT) {
                rows = new ArrayList<>(repository.findNextRecords(cursor.createdAt(), cursor.id(), limitPlusOne));
                hasNext = rows.size() > limit;
                if (hasNext) rows.remove(limit);
                hasPrevious = !rows.isEmpty();
            } else {
                rows = new ArrayList<>(repository.findPrevRecords(cursor.createdAt(), cursor.id(), limitPlusOne));
                hasPrevious = rows.size() > limit;
                if (hasPrevious) rows.remove(limit);
                Collections.reverse(rows);
                hasNext = !rows.isEmpty();
            }
        }

        String nextCursor = (hasNext && !rows.isEmpty())
                ? new BidirCursor(rows.get(rows.size() - 1).getCreatedAt(), rows.get(rows.size() - 1).getId(), ScrollDirection.NEXT).encode()
                : null;

        String prevCursor = (hasPrevious && !rows.isEmpty())
                ? new BidirCursor(rows.get(0).getCreatedAt(), rows.get(0).getId(), ScrollDirection.PREV).encode()
                : null;

        return new BidirPageResponse<>(rows, nextCursor, prevCursor, hasNext, hasPrevious);
    }
}

@RestController
@RequestMapping("/api/orders/bidir")
@RequiredArgsConstructor
public class BidirOrderController {

    private final BidirOrderService service;

    @GetMapping
    public ResponseEntity<BidirPageResponse<Order>> list(
            @RequestParam(required = false) String cursor,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(service.getOrders(cursor, limit));
    }
}

```
