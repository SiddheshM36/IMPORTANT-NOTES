Bhai, aaj ke saare Java 8 Streams questions ka revision sheet bana diya hai. Isko interview se pehle revise karna. 🔥

# **Java 8 Streams – Today's Revision**

## **1. Find even numbers**

**Input:** `[10, 15, 20, 25, 30, 35, 40]`

**Output:** `[10, 20, 30, 40]`

```
List<Integer> result = nums.stream()
    .filter(n -> n % 2 == 0)
    .collect(Collectors.toList());
```

## **2. Find numbers starting with 1**

**Input:** `[10, 15, 20, 115, 130, 25, 145, 50]`

**Output:** `[10, 15, 115, 130, 145]`

```
List<Integer> result = nums.stream()
    .filter(n -> String.valueOf(n).startsWith("1"))
    .collect(Collectors.toList());
```

## **3. Find duplicate numbers**

**Input:** `[10, 20, 30, 20, 40, 10, 50, 30]`

**Output:** `[10, 20, 30]`

```
Set<Integer> seen = new HashSet<>();

List<Integer> result = nums.stream()
    .filter(n -> !seen.add(n))
    .distinct()
    .collect(Collectors.toList());
```

Alternative using groupingBy:

```
List<Integer> result = nums.stream()
    .collect(Collectors.groupingBy(
        n -> n, Collectors.counting()
    ))
    .entrySet()
    .stream()
    .filter(e -> e.getValue() > 1)
    .map(Map.Entry::getKey)
    .collect(Collectors.toList());
```

## **4. Find second highest number**

**Input:** `[10, 50, 30, 80, 80, 60, 70]`

**Output:** `70`

```
Integer result = nums.stream()
    .sorted(Comparator.reverseOrder())
    .distinct()
    .skip(1)
    .findFirst()
    .orElse(null);
```

## **5. Find frequency of each character**

**Input:** `"programming"`

**Output:**

```
p=1, r=2, o=1, g=2, a=1, m=2, i=1, n=1
```

```
Map<String, Long> result = str.chars()
    .mapToObj(c -> String.valueOf((char) c))
    .collect(Collectors.groupingBy(
        Function.identity(),
        Collectors.counting()
    ));
```

## **6. First non-repeating character**

**Input:** `"swiss"`

**Output:** `w`

```
String result = str.chars()
    .mapToObj(c -> String.valueOf((char) c))
    .collect(Collectors.groupingBy(
        Function.identity(),
        LinkedHashMap::new,
        Collectors.counting()
    ))
    .entrySet()
    .stream()
    .filter(e -> e.getValue() == 1)
    .map(Map.Entry::getKey)
    .findFirst()
    .orElse(null);
```

Alternative using indexOf and lastIndexOf:

```
String result = str.chars()
    .mapToObj(c -> String.valueOf((char) c))
    .filter(c -> str.indexOf(c) == str.lastIndexOf(c))
    .findFirst()
    .orElse(null);
```

## **7. Find longest string**

**Input:** `["Java", "SpringBoot", "Microservices", "AWS", "Hibernate"]`

**Output:** `Microservices`

```
String result = names.stream()
    .max(Comparator.comparingInt(String::length))
    .orElse(null);
```

Alternative using groupingBy:

```
String result = names.stream()
    .collect(Collectors.groupingBy(String::length))
    .entrySet()
    .stream()
    .max(Map.Entry.comparingByKey())
    .map(e -> e.getValue().get(0))
    .orElse(null);
```

## **8. Sort employees by salary**

**Input:**

```
A 50000
B 30000
C 70000
D 40000
```

**Output:**

```
B 30000
D 40000
A 50000
C 70000
```

```
employees.stream()
    .sorted(Comparator.comparingInt(e -> e.salary))
    .forEach(e ->
        System.out.println(e.name + " " + e.salary)
    );
```

## **9. Find highest-paid employee**

**Input:** Same employee list.

**Output:** `C 70000`

```
Employee result = employees.stream()
    .max(Comparator.comparingInt(e -> e.salary))
    .orElse(null);
```

## **10. Group employees by department**

**Input:**

```
A IT
B HR
C IT
D Finance
E HR
```

**Output:**

```
IT = [A, C]
HR = [B, E]
Finance = [D]
```

```
Map<String, List<String>> result = employees.stream()
    .collect(Collectors.groupingBy(
        e -> e.department,
        Collectors.mapping(
            e -> e.name,
            Collectors.toList()
        )
    ));
```

## **11. Second highest salary without duplicates**

**Input:** `50000, 30000, 80000, 80000, 60000`

**Output:** `60000`

```
Integer result = employees.stream()
    .map(e -> e.salary)
    .sorted(Comparator.reverseOrder())
    .distinct()
    .skip(1)
    .findFirst()
    .orElse(null);
```

## **12. Highest-paid employee from each department**

**Output:**

```
IT = C 80000
HR = D 60000
Finance = F 90000
```

```
Map<String, Employee> result = employees.stream()
    .collect(Collectors.groupingBy(
        e -> e.department,
        Collectors.collectingAndThen(
            Collectors.maxBy(
                Comparator.comparingInt(e -> e.salary)
            ),
            Optional::get
        )
    ));
```

## **13. Count employees department-wise**

**Output:**

```
IT = 2
HR = 2
Finance = 1
```

```
Map<String, Long> result = employees.stream()
    .collect(Collectors.groupingBy(
        e -> e.department,
        Collectors.counting()
    ));
```

## **14. Partition employees by salary**

**Condition:** Salary >= 50000

**Output:**

```
true = [A, C, D, E]
false = [B]
```

```
Map<Boolean, List<Employee>> result = employees.stream()
    .collect(Collectors.partitioningBy(
        e -> e.salary >= 50000
    ));
```

## **15. Sum salary department-wise**

**Output:**

```
IT = 130000
HR = 90000
Finance = 70000
```

```
Map<String, Integer> result = employees.stream()
    .collect(Collectors.groupingBy(
        e -> e.department,
        Collectors.summingInt(e -> e.salary)
    ));
```

## **16. Average salary department-wise**

**Output:**

```
IT = 65000.0
HR = 45000.0
Finance = 70000.0
```

```
Map<String, Double> result = employees.stream()
    .collect(Collectors.groupingBy(
        e -> e.department,
        Collectors.averagingDouble(e -> e.salary)
    ));
```

## **17. Department with highest average salary**

**Output:** `IT = 65000.0`

```
Map.Entry<String, Double> result = employees.stream()
    .collect(Collectors.groupingBy(
        e -> e.department,
        Collectors.averagingDouble(e -> e.salary)
    ))
    .entrySet()
    .stream()
    .max(Map.Entry.comparingByValue())
    .orElse(null);
```

## **18. Flatten nested List using flatMap**

**Input:**

```
[[1,2,3], [4,5], [6,7,8]]
```

**Output:** `[1,2,3,4,5,6,7,8]`

```
List<Integer> result = nums.stream()
    .flatMap(List::stream)
    .collect(Collectors.toList());
```

## **19. Top 3 highest salaries**

**Input:** `50000, 30000, 90000, 80000, 70000, 90000`

**Output:** `[90000, 80000, 70000]`

```
List<Integer> result = employees.stream()
    .map(e -> e.salary)
    .sorted(Comparator.reverseOrder())
    .distinct()
    .limit(3)
    .collect(Collectors.toList());
```

## **20. Employees earning more than department average**

**Output:**

```
B 80000
E 70000
F 90000
```

```
Map<String, Double> avgSalary = employees.stream()
    .collect(Collectors.groupingBy(
        e -> e.department,
        Collectors.averagingInt(e -> e.salary)
    ));

List<Employee> result = employees.stream()
    .filter(e -> e.salary > avgSalary.get(e.department))
    .collect(Collectors.toList());
```

## **21. Find duplicate employee names**

**Input:** `Rahul, Amit, Rahul, Sneha, Amit`

**Output:** `[Rahul, Amit]`

```
List<String> result = employees.stream()
    .collect(Collectors.groupingBy(
        e -> e.name,
        Collectors.counting()
    ))
    .entrySet()
    .stream()
    .filter(e -> e.getValue() > 1)
    .map(Map.Entry::getKey)
    .collect(Collectors.toList());
```

## **22. Department having maximum employees**

**Output:** `IT = 3`

```
Map.Entry<String, Long> result = employees.stream()
    .collect(Collectors.groupingBy(
        e -> e.department,
        Collectors.counting()
    ))
    .entrySet()
    .stream()
    .max(Map.Entry.comparingByValue())
    .orElse(null);
```

# **Important Java 8 Collectors revision**

| Method                | Purpose              | Return type |
| --------------------- | -------------------- | ----------- |
| `groupingBy()`        | Group elements       | Map         |
| `partitioningBy()`    | True/False groups    | Map         |
| `counting()`          | Count elements       | Long        |
| `summingInt()`        | Sum                  | Integer     |
| `averagingInt()`      | Average              | Double      |
| `mapping()`           | Transform elements   | Collector   |
| `maxBy()`             | Maximum              | Optional    |
| `minBy()`             | Minimum              | Optional    |
| `collectingAndThen()` | Final transformation | Collector   |
| `toList()`            | Convert to List      | List        |
| `joining()`           | Join strings         | String      |

# **Aaj ka final assessment**

# **22 Questions**

Covered in today's practice

**Strong areas**

- filter, map, distinct, sorted
- groupingBy, counting
- summingInt, averagingDouble
- flatMap, partitioningBy

**More practice required**

- Comparator
- collectingAndThen
- mapping
- reduce
- toMap
- Optional

**Mera suggestion:** Kal isi sheet se 20-question mock interview karenge. Solutions nahi dunga, sirf input-output. Target hoga bina hints ke 80% solve karna.

Ek important baat: Question 12 mein `Optional::get` tabhi safe hai jab har department group non-empty ho. Production code mein empty case handle karna better hai.
