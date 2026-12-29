Bilkul bhai. Ab practice rok ke ek proper **Java 8 Streams Master Notes** banaate hain. Tu ise revise kar. Har question ke saath answer, syntax aur expected output rahega.

Main questions ko pattern-wise arrange kar raha hoon, taaki tujhe samajh aaye ki kis requirement mein kaunsa Collector use karna hai.

# **Java 8 Streams – Complete Question Bank with Answers**

## **1. Sample Employee class and data**

Saare examples isi Employee class par based hain.

```java
class Employee {
    int id;
    String name;
    String department;
    double salary;

    Employee(int id, String name, String department, double salary) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.salary = salary;
    }
}
```

```java
List<Employee> employees = Arrays.asList(
    new Employee(1, "Amit", "IT", 60000),
    new Employee(2, "Sneha", "IT", 80000),
    new Employee(3, "Raj", "IT", 70000),
    new Employee(4, "Rahul", "HR", 40000),
    new Employee(5, "Priya", "HR", 50000),
    new Employee(6, "Neha", "Finance", 90000),
    new Employee(7, "Karan", "Finance", 70000)
);
```

## **2. Basic filter, map and collect**

### **Q1. Salary greater than 50,000 employees**

```java
List<Employee> result = employees.stream()
    .filter(e -> e.salary > 50000)
    .collect(Collectors.toList());
```

### **Q2. Get only employee names**

```java
List<String> result = employees.stream()
    .map(e -> e.name)
    .collect(Collectors.toList());
```

### **Q3. Get employees whose department is IT**

```java
List<Employee> result = employees.stream()
    .filter(e -> e.department.equals("IT"))
    .collect(Collectors.toList());
```

### **Q4. Convert all names to uppercase**

```java
List<String> result = employees.stream()
    .map(e -> e.name.toUpperCase())
    .collect(Collectors.toList());
```

### **Q5. Find total salary of all employees**

```java
double result = employees.stream()
    .mapToDouble(e -> e.salary)
    .sum();
```

### **Q6. Find average salary**

```java
double result = employees.stream()
    .mapToDouble(e -> e.salary)
    .average()
    .orElse(0);
```

## **3. Sorting questions**

### **Q7. Sort employees by salary ascending**

```java
List<Employee> result = employees.stream()
    .sorted(Comparator.comparingDouble(e -> e.salary))
    .collect(Collectors.toList());
```

### **Q8. Sort employees by salary descending**

```java
List<Employee> result = employees.stream()
    .sorted(Comparator.comparingDouble((Employee e) -> e.salary).reversed())
    .collect(Collectors.toList());
```

### **Q9. Sort employees by name**

```java
List<Employee> result = employees.stream()
    .sorted(Comparator.comparing(e -> e.name))
    .collect(Collectors.toList());
```

### **Q10. Sort by department, then salary descending**

```java
List<Employee> result = employees.stream()
    .sorted(
        Comparator.comparing((Employee e) -> e.department)
            .thenComparing(Comparator.comparingDouble(
                (Employee e) -> e.salary
            ).reversed())
    )
    .collect(Collectors.toList());
```

## **4. Maximum, minimum and second highest**

### **Q11. Find highest salary**

```java
Optional<Employee> result = employees.stream()
    .max(Comparator.comparingDouble(e -> e.salary));
```

### **Q12. Find lowest salary**

```java
Optional<Employee> result = employees.stream()
    .min(Comparator.comparingDouble(e -> e.salary));
```

### **Q13. Find second-highest distinct salary**

```java
Optional<Double> result = employees.stream()
    .map(e -> e.salary)
    .distinct()
    .sorted(Comparator.reverseOrder())
    .skip(1)
    .findFirst();
```

### **Q14. Find third-highest distinct salary**

```java
Optional<Double> result = employees.stream()
    .map(e -> e.salary)
    .distinct()
    .sorted(Comparator.reverseOrder())
    .skip(2)
    .findFirst();
```

### **Q15. Find second-highest salary without sorting**

```java
double max = employees.stream()
    .mapToDouble(e -> e.salary)
    .max()
    .orElseThrow();

OptionalDouble result = employees.stream()
    .mapToDouble(e -> e.salary)
    .filter(s -> s < max)
    .max();
```

## **5. GroupingBy questions**

### **Q16. Group employees by department**

```java
Map<String, List<Employee>> result = employees.stream()
    .collect(Collectors.groupingBy(e -> e.department));
```

### **Q17. Count employees department-wise**

```java
Map<String, Long> result = employees.stream()
    .collect(Collectors.groupingBy(
        e -> e.department,
        Collectors.counting()
    ));
```

Expected output:

```plaintext
IT = 3
HR = 2
Finance = 2
```

### **Q18. Department-wise average salary**

```java
Map<String, Double> result = employees.stream()
    .collect(Collectors.groupingBy(
        e -> e.department,
        Collectors.averagingDouble(e -> e.salary)
    ));
```

Expected output:

```plaintext
IT = 70000.0
HR = 45000.0
Finance = 80000.0
```

### **Q19. Department-wise total salary**

```java
Map<String, Double> result = employees.stream()
    .collect(Collectors.groupingBy(
        e -> e.department,
        Collectors.summingDouble(e -> e.salary)
    ));
```

### **Q20. Department-wise highest salary**

```java
Map<String, Optional<Employee>> result = employees.stream()
    .collect(Collectors.groupingBy(
        e -> e.department,
        Collectors.maxBy(Comparator.comparingDouble(e -> e.salary))
    ));
```

### **Q21. Department-wise lowest salary**

```java
Map<String, Optional<Employee>> result = employees.stream()
    .collect(Collectors.groupingBy(
        e -> e.department,
        Collectors.minBy(Comparator.comparingDouble(e -> e.salary))
    ));
```

### **Q22. Department with highest average salary**

```java
Map.Entry<String, Double> result = employees.stream()
    .collect(Collectors.groupingBy(
        e -> e.department,
        Collectors.averagingDouble(e -> e.salary)
    ))
    .entrySet()
    .stream()
    .max(Map.Entry.comparingByValue())
    .orElseThrow();
```

Expected output: `Finance = 80000.0`

## **6. Mapping and collectingAndThen**

### **Q23. Department-wise employee names**

```java
Map<String, List<String>> result = employees.stream()
    .collect(Collectors.groupingBy(
        e -> e.department,
        Collectors.mapping(
            e -> e.name,
            Collectors.toList()
        )
    ));
```

### **Q24. Department-wise unique employee names**

```java
Map<String, Set<String>> result = employees.stream()
    .collect(Collectors.groupingBy(
        e -> e.department,
        Collectors.mapping(
            e -> e.name,
            Collectors.toSet()
        )
    ));
```

### **Q25. Department-wise unique employee count**

```java
Map<String, Integer> result = employees.stream()
    .collect(Collectors.groupingBy(
        e -> e.department,
        Collectors.collectingAndThen(
            Collectors.mapping(e -> e.name, Collectors.toSet()),
            set -> set.size()
        )
    ));
```

### **Q26. Department-wise highest-paid employee name**

```java
Map<String, String> result = employees.stream()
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

### **Q27. Department-wise second-highest distinct salary**

```java
Map<String, Optional<Double>> result = employees.stream()
    .collect(Collectors.groupingBy(
        e -> e.department,
        Collectors.collectingAndThen(
            Collectors.mapping(e -> e.salary, Collectors.toList()),
            salaries -> salaries.stream()
                .distinct()
                .sorted(Comparator.reverseOrder())
                .skip(1)
                .findFirst()
        )
    ));
```

## **7. PartitioningBy questions**

### **Q28. Separate employees with salary greater than or equal to 50,000**

```java
Map<Boolean, List<Employee>> result = employees.stream()
    .collect(Collectors.partitioningBy(e -> e.salary >= 50000));
```

`true` means salary >= 50,000; `false` means below 50,000.

### **Q29. Count employees in both partitions**

```java
Map<Boolean, Long> result = employees.stream()
    .collect(Collectors.partitioningBy(
        e -> e.salary >= 50000,
        Collectors.counting()
    ));
```

## **8. More interview-oriented questions**

### **Q30. Find employees whose names start with A**

```java
List<Employee> result = employees.stream()
    .filter(e -> e.name.startsWith("A"))
    .collect(Collectors.toList());
```

### **Q31. Find employees whose names contain 'a'**

```java
List<Employee> result = employees.stream()
    .filter(e -> e.name.toLowerCase().contains("a"))
    .collect(Collectors.toList());
```

### **Q32. Find duplicate names**

```java
Set<String> seen = new HashSet<>();

Set<String> duplicates = employees.stream()
    .map(e -> e.name)
    .filter(name -> !seen.add(name))
    .collect(Collectors.toSet());
```

### **Q33. Find distinct departments**

```java
List<String> result = employees.stream()
    .map(e -> e.department)
    .distinct()
    .collect(Collectors.toList());
```

### **Q34. Find top 3 highest-paid employees**

```java
List<Employee> result = employees.stream()
    .sorted(Comparator.comparingDouble(
        (Employee e) -> e.salary
    ).reversed())
    .limit(3)
    .collect(Collectors.toList());
```

### **Q35. Find employee with salary greater than department average**

```java
Map<String, Double> avgSalary = employees.stream()
    .collect(Collectors.groupingBy(
        e -> e.department,
        Collectors.averagingDouble(e -> e.salary)
    ));

List<Employee> result = employees.stream()
    .filter(e -> e.salary > avgSalary.get(e.department))
    .collect(Collectors.toList());
```

### **Q36. Find total salary using&#x20;**`reduce()`

```java
double result = employees.stream()
    .map(e -> e.salary)
    .reduce(0.0, (a, b) -> a + b);
```

### **Q37. Join all employee names with comma**

```java
String result = employees.stream()
    .map(e -> e.name)
    .collect(Collectors.joining(", "));
```

Expected output:

```plaintext
Amit, Sneha, Raj, Rahul, Priya, Neha, Karan
```

### **Q38. Convert employee list into Map (ID → Employee name)**

```java
Map<Integer, String> result = employees.stream()
    .collect(Collectors.toMap(
        e -> e.id,
        e -> e.name
    ));
```

### **Q39. Find employee whose salary is exactly 70,000**

```java
List<Employee> result = employees.stream()
    .filter(e -> e.salary == 70000)
    .collect(Collectors.toList());
```

### **Q40. Find whether any employee belongs to IT**

```java
boolean result = employees.stream()
    .anyMatch(e -> e.department.equals("IT"));
```

### **Q41. Check whether all employees earn more than 30,000**

```java
boolean result = employees.stream()
    .allMatch(e -> e.salary > 30000);
```

### **Q42. Check whether no employee earns below 20,000**

```java
boolean result = employees.stream()
    .noneMatch(e -> e.salary < 20000);
```

### **Q43. Find first employee from IT department**

```java
Optional<Employee> result = employees.stream()
    .filter(e -> e.department.equals("IT"))
    .findFirst();
```

### **Q44. Find any employee from Finance**

```java
Optional<Employee> result = employees.stream()
    .filter(e -> e.department.equals("Finance"))
    .findAny();
```

### **Q45. Skip first 2 employees and get remaining employees**

```java
List<Employee> result = employees.stream()
    .skip(2)
    .collect(Collectors.toList());
```

### **Q46. Find number of employees**

```java
long result = employees.stream()
    .count();
```

### **Q47. Get unique employee salaries**

```java
List<Double> result = employees.stream()
    .map(e -> e.salary)
    .distinct()
    .collect(Collectors.toList());
```

### **Q48. Find employees with salary between 40,000 and 70,000**

```java
List<Employee> result = employees.stream()
    .filter(e -> e.salary >= 40000 && e.salary <= 70000)
    .collect(Collectors.toList());
```

### **Q49. Find the highest salary in each department and return only salary**

```java
Map<String, Double> result = employees.stream()
    .collect(Collectors.groupingBy(
        e -> e.department,
        Collectors.collectingAndThen(
            Collectors.maxBy(
                Comparator.comparingDouble(e -> e.salary)
            ),
            optional -> optional.map(e -> e.salary).orElse(0.0)
        )
    ));
```

### **Q50. Find department-wise employee names in alphabetical order**

```java
Map<String, List<String>> result = employees.stream()
    .collect(Collectors.groupingBy(
        e -> e.department,
        Collectors.mapping(
            e -> e.name,
            Collectors.collectingAndThen(
                Collectors.toList(),
                names -> names.stream()
                    .sorted()
                    .collect(Collectors.toList())
            )
        )
    ));
```

## **9. String-based Streams questions**

In questions ke liye:

```java
List<String> names = Arrays.asList(
    "java", "spring", "boot", "java", "microservices", "api"
);
```

### **Q51. Find strings whose length is greater than 4**

```java
List<String> result = names.stream()
    .filter(s -> s.length() > 4)
    .collect(Collectors.toList());
```

### **Q52. Convert all strings to uppercase**

```java
List<String> result = names.stream()
    .map(String::toUpperCase)
    .collect(Collectors.toList());
```

### **Q53. Count occurrences of each string**

```java
Map<String, Long> result = names.stream()
    .collect(Collectors.groupingBy(
        s -> s,
        Collectors.counting()
    ));
```

### **Q54. Find duplicate strings**

```java
Map<String, Long> frequency = names.stream()
    .collect(Collectors.groupingBy(
        s -> s,
        Collectors.counting()
    ));

List<String> result = frequency.entrySet().stream()
    .filter(e -> e.getValue() > 1)
    .map(Map.Entry::getKey)
    .collect(Collectors.toList());
```

### **Q55. Find the longest string**

```java
Optional<String> result = names.stream()
    .max(Comparator.comparingInt(String::length));
```

### **Q56. Sort strings by length**

```java
List<String> result = names.stream()
    .sorted(Comparator.comparingInt(String::length))
    .collect(Collectors.toList());
```

### **Q57. Find the first non-repeated character in a string**

```java
String input = "swiss";

Character result = input.chars()
    .mapToObj(c -> (char) c)
    .filter(c -> input.indexOf(c) == input.lastIndexOf(c))
    .findFirst()
    .orElse(null);
```

Output: `w`

### **Q58. Find character frequency**

```java
String input = "programming";

Map<Character, Long> result = input.chars()
    .mapToObj(c -> (char) c)
    .collect(Collectors.groupingBy(
        c -> c,
        Collectors.counting()
    ));
```

### **Q59. Reverse each word in a list**

```java
List<String> result = names.stream()
    .map(s -> new StringBuilder(s).reverse().toString())
    .collect(Collectors.toList());
```

### **Q60. Find the second-longest distinct string**

```java
Optional<String> result = names.stream()
    .distinct()
    .sorted(Comparator.comparingInt(String::length).reversed())
    .skip(1)
    .findFirst();
```

## **10. Sabse important syntax revision sheet**

Is table ko daily revise karna. Interview mein question sunte hi pattern identify karna hai.

| Question mein kya bola?     | Kya use karna hai?    |
| --------------------------- | --------------------- |
| Filter employees            | `filter()`            |
| Extract name/salary         | `map()`               |
| Calculate sum               | `mapToDouble().sum()` |
| Calculate average           | `averagingDouble()`   |
| Highest / Lowest            | `max()` / `min()`     |
| Sort ascending              | `sorted()`            |
| Sort descending             | `reversed()`          |
| Remove duplicates           | `distinct()`          |
| First 3 records             | `limit(3)`            |
| Skip first 2                | `skip(2)`             |
| Group department-wise       | `groupingBy()`        |
| Count per department        | `counting()`          |
| Department-wise total       | `summingDouble()`     |
| Department-wise average     | `averagingDouble()`   |
| Department-wise max         | `maxBy()`             |
| Transform grouped values    | `mapping()`           |
| Collect, then transform     | `collectingAndThen()` |
| Divide into true/false      | `partitioningBy()`    |
| Join strings                | `joining()`           |
| Convert to Map              | `toMap()`             |
| Aggregate using accumulator | `reduce()`            |
| Any matching element        | `anyMatch()`          |
| All matching elements       | `allMatch()`          |
| No matching elements        | `noneMatch()`         |

## **11. Teri revision strategy**

60 questions ko ek saath ratta mat maarna.

- **Day 1:** Q1–15: Basic operations, sorting, max/min.
- **Day 2:** Q16–22: GroupingBy.
- **Day 3:** Q23–29: Mapping, collectingAndThen, partitioningBy.
- **Day 4:** Q30–50: Interview-level Employee questions.
- **Day 5:** Q51–60: String-based Streams.

**Ek important correction:** Q32 mein `HashSet` wala approach sequential stream ke liye hai. Interview mein duplicate detection ke liye Q54 ka `groupingBy + counting` approach zyada clean hai.

Meri advice: pehle ye 60 questions padh aur code khud type kar. Sirf code dekhne se syntax yaad nahi rahega.

**Goal:** 5-year Java developer interview mein question dekhkar 2–3 minutes mein correct Stream pipeline likh paana.
