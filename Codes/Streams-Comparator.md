Bhai, aaj ka session kaafi productive tha! 🔥 Aaj humne basic Streams se lekar complex Employee-based interview questions tak practice ki.

Main tere liye complete revision notes bana raha hoon, jisme **questions, answers, syntax, important methods, mistakes aur interview concepts** sab honge.

# **Java 8 Streams – Today's Master Revision Notes**

**Today's coverage**

# **15+**

Stream concepts

# **20+**

Practice variations

# **2**

Major sorting patterns

# **2**

Second-highest approaches

## **1. Stream pipeline – sabse important**

Java Stream ka general structure:

```java
list.stream()
    .filter(...)
    .map(...)
    .sorted(...)
    .collect(Collectors.toList());
```

| Operation     | Meaning                | Return           |
| ------------- | ---------------------- | ---------------- |
| `stream()`    | Stream create          | Stream           |
| `filter()`    | Condition check        | Stream           |
| `map()`       | Transform elements     | Stream           |
| `sorted()`    | Sorting                | Stream           |
| `distinct()`  | Duplicates remove      | Stream           |
| `limit()`     | First N elements       | Stream           |
| `skip()`      | First N skip           | Stream           |
| `collect()`   | Collect result         | Collection       |
| `reduce()`    | Combine elements       | Optional / value |
| `findFirst()` | First matching element | Optional         |
| `count()`     | Count elements         | long             |

**Important:** `filter`, `map`, `sorted`, `distinct`, `limit`, `skip` intermediate operations hain. `collect`, `reduce`, `count`, `findFirst` terminal operations hain.

## **2. Employee class – common practice data**

```java
class Employee {
    private int id;
    private String name;
    private String department;
    private int age;
    private double salary;

    // Constructor, getters and setters
}
```

## **3. Basic Stream questions and answers**

**Q1. Salary greater than 50,000 wale employees ke names find karo.**

```java
List<String> result = employees.stream()
    .filter(e -> e.salary > 50000)
    .map(e -> e.name)
    .collect(Collectors.toList());
```

**Q2. Employees ko salary descending mein sort karo.**

```java
List<Employee> result = employees.stream()
    .sorted(
        Comparator.comparingDouble((Employee e) -> e.salary)
            .reversed()
    )
    .collect(Collectors.toList());
```

**Q3. Top 3 highest-paid employees ke names.**

```java
List<String> result = employees.stream()
    .sorted(Comparator.comparingDouble(
        (Employee e) -> e.salary
    ).reversed())
    .limit(3)
    .map(e -> e.name)
    .collect(Collectors.toList());
```

**Q4. Multiple-level sorting:**

- Department ascending
- Salary descending
- Age ascending

```java
List<Employee> result = employees.stream()
    .sorted(
        Comparator.comparing((Employee e) -> e.department)
            .thenComparing(
                Comparator.comparingDouble(
                    (Employee e) -> e.salary
                ).reversed()
            )
            .thenComparingInt(e -> e.age)
    )
    .collect(Collectors.toList());
```

### **Comparator syntax cheat sheet**

| Requirement        | Syntax                                      |
| ------------------ | ------------------------------------------- |
| Integer ascending  | `comparingInt(e -> e.age)`                  |
| Integer descending | `comparingInt(e -> e.age).reversed()`       |
| Double ascending   | `comparingDouble(e -> e.salary)`            |
| Double descending  | `comparingDouble(e -> e.salary).reversed()` |
| String ascending   | `comparing(e -> e.name)`                    |
| Secondary sorting  | `thenComparing(...)`                        |

**Golden rule:** `reversed()` jis comparator par lagta hai, us comparator ka order reverse hota hai. Agar multiple comparators hain, toh placement carefully karna.

## **4. GroupingBy – must master**

**Q5. Department-wise employees group karo.**

```java
Map<String, List<Employee>> result =
    employees.stream()
        .collect(Collectors.groupingBy(e -> e.department));
```

**Q6. Department-wise employee count.**

```java
Map<String, Long> result =
    employees.stream()
        .collect(Collectors.groupingBy(
            e -> e.department,
            Collectors.counting()
        ));
```

**Q7. Department-wise average salary.**

```java
Map<String, Double> result =
    employees.stream()
        .collect(Collectors.groupingBy(
            e -> e.department,
            Collectors.averagingDouble(e -> e.salary)
        ));
```

**Q8. Department-wise highest salary employee.**

```java
Map<String, Optional<Employee>> result =
    employees.stream()
        .collect(Collectors.groupingBy(
            e -> e.department,
            Collectors.maxBy(
                Comparator.comparingDouble(e -> e.salary)
            )
        ));
```

**Q9. Department-wise lowest salary employee.**

```java
Map<String, Optional<Employee>> result =
    employees.stream()
        .collect(Collectors.groupingBy(
            e -> e.department,
            Collectors.minBy(
                Comparator.comparingDouble(e -> e.salary)
            )
        ));
```

**Q10. Department-wise total salary.**

```java
Map<String, Double> result =
    employees.stream()
        .collect(Collectors.groupingBy(
            e -> e.department,
            Collectors.summingDouble(e -> e.salary)
        ));
```

## **5. Mapping and collectingAndThen**

Ye dono aaj ke important concepts the.

### **Collectors.mapping()**

Syntax:

```java
Collectors.mapping(
    mappingFunction,
    downstreamCollector
)
```

**Q11. Department-wise employee names.**

```java
Map<String, List<String>> result =
    employees.stream()
        .collect(Collectors.groupingBy(
            e -> e.department,
            Collectors.mapping(
                e -> e.name,
                Collectors.toList()
            )
        ));
```

**Q12. Department-wise unique employee names.**

```java
Map<String, Set<String>> result =
    employees.stream()
        .collect(Collectors.groupingBy(
            e -> e.department,
            Collectors.mapping(
                e -> e.name,
                Collectors.toSet()
            )
        ));
```

### **Collectors.collectingAndThen()**

Syntax:

```java
Collectors.collectingAndThen(
    downstreamCollector,
    finisherFunction
)
```

Pehle collect karo, phir collected result process karo.

**Q13. Department-wise unique employee names ka count.**

```java
Map<String, Long> result =
    employees.stream()
        .collect(Collectors.groupingBy(
            e -> e.department,
            Collectors.mapping(
                e -> e.name,
                Collectors.collectingAndThen(
                    Collectors.toSet(),
                    set -> (long) set.size()
                )
            )
        ));
```

**Q14. Department-wise highest-paid employee ka name.**

```java
Map<String, String> result =
    employees.stream()
        .collect(Collectors.groupingBy(
            e -> e.department,
            Collectors.collectingAndThen(
                Collectors.maxBy(
                    Comparator.comparingDouble(e -> e.salary)
                ),
                optional -> optional
                    .map(e -> e.name)
                    .orElse("Not Found")
            )
        ));
```

**Important difference:**

| Method                | Purpose                                  |
| --------------------- | ---------------------------------------- |
| `mapping()`           | Employee ko name/salary mein transform   |
| `collectingAndThen()` | Collection ke baad additional processing |
| `counting()`          | Count elements                           |
| `toSet()`             | Unique elements                          |
| `averagingDouble()`   | Average                                  |
| `summingDouble()`     | Total sum                                |
| `maxBy()`             | Maximum element                          |
| `minBy()`             | Minimum element                          |

## **6. PartitioningBy**

**Q15. Salary >= 50,000 ke basis par employees divide karo.**

```java
Map<Boolean, List<Employee>> result =
    employees.stream()
        .collect(Collectors.partitioningBy(
            e -> e.salary >= 50000
        ));
```

**Q16. Same condition par employee count.**

```java
Map<Boolean, Long> result =
    employees.stream()
        .collect(Collectors.partitioningBy(
            e -> e.salary >= 50000,
            Collectors.counting()
        ));
```

Difference:

- `groupingBy()` → Multiple groups bana sakta hai.
- `partitioningBy()` → Exactly two Boolean groups: true and false.

## **7. Second-highest salary – Important interview question**

### **Q17. Overall second-highest distinct salary using sorting**

```java
Optional<Double> result = employees.stream()
    .map(e -> e.salary)
    .distinct()
    .sorted(Comparator.reverseOrder())
    .skip(1)
    .findFirst();
```

Dry run:

```plaintext
90000, 80000, 90000, 60000, 70000

distinct:
90000, 80000, 60000, 70000

reverseOrder:
90000, 80000, 70000, 60000

skip(1):
80000, 70000, 60000

findFirst:
80000
```

### **Q18. Without sorting – Two-pass approach**

```java
double max = employees.stream()
    .mapToDouble(e -> e.salary)
    .max()
    .orElseThrow();

OptionalDouble secondHighest = employees.stream()
    .mapToDouble(e -> e.salary)
    .filter(s -> s < max)
    .max();
```

- First pass: Highest salary.
- Second pass: Highest salary strictly smaller than maximum.
- Duplicate highest salary automatically excluded.

### **Q19. Department-wise second-highest distinct salary using sorting**

```java
Map<String, Optional<Double>> result =
    employees.stream()
        .collect(Collectors.groupingBy(
            e -> e.department,
            Collectors.collectingAndThen(
                Collectors.mapping(
                    e -> e.salary,
                    Collectors.toList()
                ),
                salaries -> salaries.stream()
                    .distinct()
                    .sorted(Comparator.reverseOrder())
                    .skip(1)
                    .findFirst()
            )
        ));
```

**Important:** Department mein sirf ek distinct salary hui toh `Optional.empty()` milega.

## **8. Important mistakes to remember**

| Mistake                                 | Correct concept                          |
| --------------------------------------- | ---------------------------------------- |
| `distinct()` on Employee                | Salary uniqueness ke liye pehle `map()`  |
| `map()` ke baad Employee field access   | Stream type change ho chuka hai          |
| `counting(e -> e.name)`                 | `counting()` no-argument collector hai   |
| `thenComparing()` outside `sorted()`    | Comparator ke andar lagao                |
| `collectingAndThen(e -> e.salary, ...)` | First argument Collector hona chahiye    |
| `Optional.get()` blindly                | `orElse()` / `orElseThrow()`             |
| `Comparator.reverseOrder()` on Employee | Comparable ya custom Comparator required |

## **9. Optional – Must remember**

| Method          | Purpose            | Example                           |
| --------------- | ------------------ | --------------------------------- |
| `findFirst()`   | First element      | `.findFirst()`                    |
| `findAny()`     | Any element        | `.findAny()`                      |
| `orElse()`      | Default value      | `.orElse(0.0)`                    |
| `orElseGet()`   | Lazy default       | `.orElseGet(() -> 0.0)`           |
| `orElseThrow()` | Throw exception    | `.orElseThrow()`                  |
| `isPresent()`   | Check value exists | `.isPresent()`                    |
| `ifPresent()`   | Execute if present | `.ifPresent(System.out::println)` |

**Interview difference:**

- `orElse()` default expression eagerly evaluate karta hai.
- `orElseGet()` supplier lazily execute karta hai.
- `orElseThrow()` value absent hone par exception deta hai.

## **10. Remaining topics for next sessions**

Ye topics abhi properly practice karne baaki hain.

| Topic          | Important questions                     |
| -------------- | --------------------------------------- |
| `flatMap()`    | Nested list flatten, duplicate elements |
| `reduce()`     | Sum, multiplication, maximum            |
| `toMap()`      | List to Map, duplicate keys             |
| `joining()`    | Join employee names                     |
| `mapToInt()`   | Sum, average, primitive streams         |
| `anyMatch()`   | Check matching employee                 |
| `allMatch()`   | Check all employees                     |
| `noneMatch()`  | Check no employee                       |
| `findFirst()`  | First matching employee                 |
| `frequency`    | Count repeated elements                 |
| String Streams | First non-repeating character           |
| Two Lists      | Common and merged elements              |

## **11. Interview revision cheat sheet**

Ye syntax roz 5 minute revise karna:

```java
// Filter
.filter(e -> e.salary > 50000)

// Map
.map(e -> e.name)

// Sort ascending
.sorted(Comparator.comparingDouble(e -> e.salary))

// Sort descending
.sorted(Comparator.comparingDouble(e -> e.salary).reversed())

// Distinct
.distinct()

// Top 3
.limit(3)

// Skip first
.skip(1)

// Grouping
Collectors.groupingBy(e -> e.department)

// Counting
Collectors.counting()

// Average
Collectors.averagingDouble(e -> e.salary)

// Sum
Collectors.summingDouble(e -> e.salary)

// Maximum
Collectors.maxBy(Comparator.comparingDouble(e -> e.salary))

// Mapping
Collectors.mapping(e -> e.name, Collectors.toList())

// Collect then process
Collectors.collectingAndThen(
    Collectors.toList(),
    list -> list.size()
)

// Partition
Collectors.partitioningBy(e -> e.salary >= 50000)
```

## **12. Today's self-assessment**

**Topics to revise before next session**

**Revision progress**

## **0/11**

filter, map and collect

Comparator and reversed

thenComparing multiple conditions

groupingBy and counting

averagingDouble and summingDouble

mapping and collectingAndThen

partitioningBy

maxBy and minBy

Optional methods

Second-highest salary overall

Second-highest salary department-wise

## **My advice for your Java interview preparation**

Bhai, ek important observation: Tujhe Streams ka logic samajh aa raha hai, lekin syntax recall aur nested collectors mein abhi practice chahiye.

Especially ye 3 combinations strong kar:

1. `groupingBy() + mapping()`
2. `groupingBy() + collectingAndThen()`
3. `groupingBy() + maxBy()`

Aur second-highest salary ka sorting aur without-sorting dono approaches yaad rakh.

**Next session ka target:** `flatMap()`, `reduce()`, `toMap()` aur String-based Stream interview questions.

Aaj ke liye bas. Achha kaam kiya bhai! 💪
