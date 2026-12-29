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





Bhai, done. **Ek bhi question skip nahi karenge.** Neeche tere upar wale 40 additional coding questions ke complete Java 8 Stream solutions hain.

Har question ka code diya hai. Jahan extra class ya input chahiye, woh bhi include kiya hai. Inhe apne existing 60 questions ke saath rakhna.

# **Java 8 Streams – 40 additional interview questions with solutions**

## **Common imports and employee data**

Ye imports aur sample data examples mein use honge.

```java
import java.util.*;
import java.util.function.*;
import java.util.stream.*;
```

```java
List<Employee> employees = Arrays.asList(
    new Employee(1, "Amit", "IT", "Developer", "Male", 60000),
    new Employee(2, "Sneha", "IT", "Developer", "Female", 80000),
    new Employee(3, "Raj", "IT", "Tester", "Male", 70000),
    new Employee(4, "Rahul", "HR", "Manager", "Male", 40000),
    new Employee(5, "Priya", "HR", "Manager", "Female", 50000),
    new Employee(6, "Neha", "Finance", "Analyst", "Female", 90000),
    new Employee(7, "Karan", "Finance", "Analyst", "Male", 70000)
);
```

```java
class Employee {
    int id;
    String name;
    String department;
    String designation;
    String gender;
    double salary;

    Employee(int id, String name, String department,
             String designation, String gender, double salary) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.designation = designation;
        this.gender = gender;
        this.salary = salary;
    }
}
```

## **Part 1 – Frequency and duplicate questions**

### **Q1. Find the most repeated element in a list**

```java
List<Integer> numbers = Arrays.asList(1, 2, 3, 2, 4, 2, 3);

Map.Entry<Integer, Long> result = numbers.stream()
    .collect(Collectors.groupingBy(
        n -> n,
        Collectors.counting()
    ))
    .entrySet()
    .stream()
    .max(Map.Entry.comparingByValue())
    .orElseThrow();

System.out.println(result);
```

Output: `2=3`

### **Q2. Find the first duplicate element**

```java
List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 2, 5, 3);

Set<Integer> seen = new HashSet<>();

Integer result = numbers.stream()
    .filter(n -> !seen.add(n))
    .findFirst()
    .orElse(null);

System.out.println(result);
```

Output: `2`

### **Q3. Find all duplicate elements with frequency**

```java
List<Integer> numbers = Arrays.asList(1, 2, 3, 2, 4, 3, 2);

Map<Integer, Long> result = numbers.stream()
    .collect(Collectors.groupingBy(
        n -> n,
        Collectors.counting()
    ));

Map<Integer, Long> duplicates = result.entrySet().stream()
    .filter(e -> e.getValue() > 1)
    .collect(Collectors.toMap(
        Map.Entry::getKey,
        Map.Entry::getValue
    ));

System.out.println(duplicates);
```

Output: `{2=3, 3=2}`

### **Q4. Sort elements by frequency descending**

```java
List<Integer> numbers = Arrays.asList(1, 2, 3, 2, 4, 3, 2);

List<Integer> result = numbers.stream()
    .collect(Collectors.groupingBy(
        n -> n,
        Collectors.counting()
    ))
    .entrySet()
    .stream()
    .sorted(Map.Entry.<Integer, Long>comparingByValue().reversed())
    .map(Map.Entry::getKey)
    .collect(Collectors.toList());

System.out.println(result);
```

Output: `[2, 3, 1, 4]` (equal-frequency elements ka relative order guaranteed nahi hai).

### **Q5. Find top 3 most frequent elements**

```java
List<Integer> numbers = Arrays.asList(1, 2, 3, 2, 4, 3, 2, 5, 5, 5);

List<Integer> result = numbers.stream()
    .collect(Collectors.groupingBy(
        n -> n,
        Collectors.counting()
    ))
    .entrySet()
    .stream()
    .sorted(Map.Entry.<Integer, Long>comparingByValue().reversed())
    .limit(3)
    .map(Map.Entry::getKey)
    .collect(Collectors.toList());

System.out.println(result);
```

Output: `[2, 5, 3]`

### **Q6. Find common elements between two lists**

```java
List<Integer> list1 = Arrays.asList(1, 2, 3, 4, 5);
List<Integer> list2 = Arrays.asList(3, 4, 5, 6, 7);

Set<Integer> set = new HashSet<>(list2);

List<Integer> result = list1.stream()
    .filter(set::contains)
    .distinct()
    .collect(Collectors.toList());

System.out.println(result);
```

Output: `[3, 4, 5]`

### **Q7. Merge two lists and remove duplicates**

```java
List<Integer> list1 = Arrays.asList(1, 2, 3);
List<Integer> list2 = Arrays.asList(3, 4, 5);

List<Integer> result = Stream.concat(
        list1.stream(),
        list2.stream()
    )
    .distinct()
    .collect(Collectors.toList());

System.out.println(result);
```

Output: `[1, 2, 3, 4, 5]`

### **Q8. Flatten List of Lists**

```java
List<List<Integer>> numbers = Arrays.asList(
    Arrays.asList(1, 2),
    Arrays.asList(3, 4),
    Arrays.asList(5, 6)
);

List<Integer> result = numbers.stream()
    .flatMap(List::stream)
    .collect(Collectors.toList());

System.out.println(result);
```

Output: `[1, 2, 3, 4, 5, 6]`

### **Q9. Flatten nested employee data**

```java
List<List<Employee>> teams = Arrays.asList(
    employees.subList(0, 2),
    employees.subList(2, 4),
    employees.subList(4, 7)
);

List<String> result = teams.stream()
    .flatMap(List::stream)
    .map(e -> e.name)
    .collect(Collectors.toList());

System.out.println(result);
```

Output: `[Amit, Sneha, Raj, Rahul, Priya, Neha, Karan]`

### **Q10. Convert List to Map handling duplicate keys**

```java
List<Employee> list = Arrays.asList(
    new Employee(1, "Amit", "IT", "Developer", "Male", 60000),
    new Employee(1, "Amit Updated", "IT", "Developer", "Male", 65000),
    new Employee(2, "Sneha", "IT", "Developer", "Female", 80000)
);

Map<Integer, String> result = list.stream()
    .collect(Collectors.toMap(
        e -> e.id,
        e -> e.name,
        (oldValue, newValue) -> newValue
    ));

System.out.println(result);
```

Output: `{1=Amit Updated, 2=Sneha}`

`(oldValue, newValue) -> newValue` duplicate key aane par new value rakhta hai.

### **Q11. Sort a Map by values**

```java
Map<String, Integer> map = new HashMap<>();

map.put("Amit", 60000);
map.put("Sneha", 80000);
map.put("Raj", 70000);

Map<String, Integer> result = map.entrySet()
    .stream()
    .sorted(Map.Entry.comparingByValue())
    .collect(Collectors.toMap(
        Map.Entry::getKey,
        Map.Entry::getValue,
        (a, b) -> a,
        LinkedHashMap::new
    ));

System.out.println(result);
```

Output: `{Amit=60000, Raj=70000, Sneha=80000}`

## **Part 2 – Grouping and employee questions**

### **Q12. Group employees by department and gender**

```java
Map<String, Map<String, List<Employee>>> result =
    employees.stream()
        .collect(Collectors.groupingBy(
            e -> e.department,
            Collectors.groupingBy(e -> e.gender)
        ));

System.out.println(result);
```

Output structure:

```plaintext
IT:
  Male   = [Amit, Raj]
  Female = [Sneha]

HR:
  Male   = [Rahul]
  Female = [Priya]

Finance:
  Male   = [Karan]
  Female = [Neha]
```

### **Q13. Group words by their length**

```java
List<String> words = Arrays.asList(
    "java", "sql", "spring", "api", "boot"
);

Map<Integer, List<String>> result = words.stream()
    .collect(Collectors.groupingBy(String::length));

System.out.println(result);
```

Output:

```plaintext
4 = [java, boot]
3 = [sql, api]
6 = [spring]
```

### **Q14. Find prime numbers using Streams**

```java
List<Integer> numbers = Arrays.asList(2, 3, 4, 5, 6, 7, 8, 9, 11);

List<Integer> result = numbers.stream()
    .filter(n -> n > 1)
    .filter(n -> IntStream.rangeClosed(2, (int) Math.sqrt(n))
        .noneMatch(i -> n % i == 0))
    .collect(Collectors.toList());

System.out.println(result);
```

Output: `[2, 3, 5, 7, 11]`

### **Q15. Find sum and average in one pass**

```java
DoubleSummaryStatistics result = employees.stream()
    .collect(Collectors.summarizingDouble(e -> e.salary));

System.out.println("Sum = " + result.getSum());
System.out.println("Average = " + result.getAverage());
```

Output:

```plaintext
Sum = 460000.0
Average = 65714.285...
```

### **Q16. Find character having maximum frequency**

```java
String input = "programming";

Character result = input.chars()
    .mapToObj(c -> (char) c)
    .collect(Collectors.groupingBy(
        c -> c,
        Collectors.counting()
    ))
    .entrySet()
    .stream()
    .max(Map.Entry.comparingByValue())
    .map(Map.Entry::getKey)
    .orElse(null);

System.out.println(result);
```

Output: `r` or `g` (both occur twice; tie result is unspecified).

### **Q17. Find second most repeated character**

```java
String input = "programming";

Optional<Character> result = input.chars()
    .mapToObj(c -> (char) c)
    .collect(Collectors.groupingBy(
        c -> c,
        Collectors.counting()
    ))
    .entrySet()
    .stream()
    .sorted(Map.Entry.<Character, Long>comparingByValue().reversed())
    .skip(1)
    .map(Map.Entry::getKey)
    .findFirst();

System.out.println(result.orElse(null));
```

Note: Agar multiple characters ki frequency same ho, distinct frequency ke basis par second highest chahiye toh `distinct()` frequency values par lagana hoga. Ye solution second entry deta hai, second distinct frequency nahi.

### **Q18. Find first non-repeating character preserving insertion order**

```java
String input = "swiss";

Character result = input.chars()
    .mapToObj(c -> (char) c)
    .collect(Collectors.groupingBy(
        c -> c,
        LinkedHashMap::new,
        Collectors.counting()
    ))
    .entrySet()
    .stream()
    .filter(e -> e.getValue() == 1)
    .map(Map.Entry::getKey)
    .findFirst()
    .orElse(null);

System.out.println(result);
```

Output: `w`

### **Q19. Sort characters by frequency**

```java
String input = "programming";

List<Character> result = input.chars()
    .mapToObj(c -> (char) c)
    .collect(Collectors.groupingBy(
        c -> c,
        Collectors.counting()
    ))
    .entrySet()
    .stream()
    .sorted(Map.Entry.<Character, Long>comparingByValue().reversed())
    .map(Map.Entry::getKey)
    .collect(Collectors.toList());

System.out.println(result);
```

Output: characters ordered by descending frequency. Ties have unspecified order.

### **Q20. Find length of every word in a sentence**

```java
String sentence = "Java Spring Boot Microservices";

Map<String, Integer> result = Arrays.stream(sentence.split("\\s+"))
    .collect(Collectors.toMap(
        word -> word,
        String::length
    ));

System.out.println(result);
```

Output:

```plaintext
Java = 4
Spring = 6
Boot = 4
Microservices = 13
```

### **Q21. Find longest word in a sentence**

```java
String sentence = "Java Spring Boot Microservices";

String result = Arrays.stream(sentence.split("\\s+"))
    .max(Comparator.comparingInt(String::length))
    .orElse(null);

System.out.println(result);
```

Output: `Microservices`

### **Q22. Find palindrome words from a list**

```java
List<String> words = Arrays.asList(
    "madam", "java", "level", "spring", "radar"
);

List<String> result = words.stream()
    .filter(word -> word.equals(
        new StringBuilder(word).reverse().toString()
    ))
    .collect(Collectors.toList());

System.out.println(result);
```

Output: `[madam, level, radar]`

### **Q23. Remove null and empty strings**

```java
List<String> words = Arrays.asList(
    "Java", null, "", "Spring", " ", "Boot"
);

List<String> result = words.stream()
    .filter(Objects::nonNull)
    .filter(s -> !s.trim().isEmpty())
    .collect(Collectors.toList());

System.out.println(result);
```

Output: `[Java, Spring, Boot]`

### **Q24. Find all even numbers and square them**

```java
List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5, 6);

List<Integer> result = numbers.stream()
    .filter(n -> n % 2 == 0)
    .map(n -> n * n)
    .collect(Collectors.toList());

System.out.println(result);
```

Output: `[4, 16, 36]`

### **Q25. Find product of all numbers using reduce**

```java
List<Integer> numbers = Arrays.asList(2, 3, 4);

int result = numbers.stream()
    .reduce(1, (a, b) -> a * b);

System.out.println(result);
```

Output: `24`

### **Q26. Count total characters across all strings**

```java
List<String> words = Arrays.asList("Java", "Spring", "Boot");

int result = words.stream()
    .mapToInt(String::length)
    .sum();

System.out.println(result);
```

Output: `14`

### **Q27. Replace negative numbers with zero**

```java
List<Integer> numbers = Arrays.asList(-5, 10, -2, 20, 0);

List<Integer> result = numbers.stream()
    .map(n -> n < 0 ? 0 : n)
    .collect(Collectors.toList());

System.out.println(result);
```

Output: `[0, 10, 0, 20, 0]`

## **Part 3 – Real-world backend and advanced employee questions**

### **Q28. Find maximum transaction amount per user**

Sample transaction class:

```java
class Transaction {
    String user;
    String category;
    double amount;

    Transaction(String user, String category, double amount) {
        this.user = user;
        this.category = category;
        this.amount = amount;
    }
}
```

```java
List<Transaction> transactions = Arrays.asList(
    new Transaction("Amit", "UPI", 5000),
    new Transaction("Raj", "NEFT", 8000),
    new Transaction("Amit", "NEFT", 10000),
    new Transaction("Raj", "UPI", 3000)
);
```

Solution:

```java
Map<String, Double> result = transactions.stream()
    .collect(Collectors.groupingBy(
        t -> t.user,
        Collectors.collectingAndThen(
            Collectors.maxBy(
                Comparator.comparingDouble(t -> t.amount)
            ),
            optional -> optional.map(t -> t.amount).orElse(0.0)
        )
    ));

System.out.println(result);
```

Output:

```plaintext
Amit = 10000.0
Raj = 8000.0
```

### **Q29. Group transactions by category and calculate total**

```java
Map<String, Double> result = transactions.stream()
    .collect(Collectors.groupingBy(
        t -> t.category,
        Collectors.summingDouble(t -> t.amount)
    ));

System.out.println(result);
```

Output:

```plaintext
UPI = 8000.0
NEFT = 18000.0
```

### **Q30. Find employees above their department's average salary**

```java
Map<String, Double> averageSalary = employees.stream()
    .collect(Collectors.groupingBy(
        e -> e.department,
        Collectors.averagingDouble(e -> e.salary)
    ));

List<Employee> result = employees.stream()
    .filter(e -> e.salary > averageSalary.get(e.department))
    .collect(Collectors.toList());

result.forEach(e -> System.out.println(e.name));
```

Output:

```plaintext
Sneha
Neha
```

### **Q31. Find highest-paid employee in each department**

```java
Map<String, Employee> result = employees.stream()
    .collect(Collectors.groupingBy(
        e -> e.department,
        Collectors.collectingAndThen(
            Collectors.maxBy(
                Comparator.comparingDouble(e -> e.salary)
            ),
            Optional::get
        )
    ));

result.forEach((dept, emp) ->
    System.out.println(dept + " = " + emp.name)
);
```

Output:

```plaintext
IT = Sneha
HR = Priya
Finance = Neha
```

### **Q32. Find second-highest salary in each department**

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

System.out.println(result);
```

Output:

```plaintext
IT = Optional[70000.0]
HR = Optional[40000.0]
Finance = Optional[70000.0]
```

### **Q33. Group employees by department, then designation**

```java
Map<String, Map<String, List<Employee>>> result =
    employees.stream()
        .collect(Collectors.groupingBy(
            e -> e.department,
            Collectors.groupingBy(e -> e.designation)
        ));

System.out.println(result);
```

Output structure:

```plaintext
IT:
  Developer = [Amit, Sneha]
  Tester = [Raj]

HR:
  Manager = [Rahul, Priya]

Finance:
  Analyst = [Neha, Karan]
```

### **Q34. Convert employee list to Map with duplicate employee IDs**

```java
Map<Integer, Employee> result = employees.stream()
    .collect(Collectors.toMap(
        e -> e.id,
        e -> e,
        (oldEmployee, newEmployee) -> newEmployee
    ));

System.out.println(result);
```

Duplicate ID hone par latest employee object retain hoga.

### **Q35. Find department with maximum employees**

```java
Map.Entry<String, Long> result = employees.stream()
    .collect(Collectors.groupingBy(
        e -> e.department,
        Collectors.counting()
    ))
    .entrySet()
    .stream()
    .max(Map.Entry.comparingByValue())
    .orElseThrow();

System.out.println(result);
```

Output: `IT = 3`

### **Q36. Find department with minimum average salary**

```java
Map.Entry<String, Double> result = employees.stream()
    .collect(Collectors.groupingBy(
        e -> e.department,
        Collectors.averagingDouble(e -> e.salary)
    ))
    .entrySet()
    .stream()
    .min(Map.Entry.comparingByValue())
    .orElseThrow();

System.out.println(result);
```

Output: `HR = 45000.0`

### **Q37. Find top 2 employees per department**

```java
Map<String, List<Employee>> result = employees.stream()
    .collect(Collectors.groupingBy(
        e -> e.department,
        Collectors.collectingAndThen(
            Collectors.toList(),
            list -> list.stream()
                .sorted(
                    Comparator.comparingDouble(
                        (Employee e) -> e.salary
                    ).reversed()
                )
                .limit(2)
                .collect(Collectors.toList())
        )
    ));

result.forEach((dept, list) -> {
    System.out.println(dept);
    list.forEach(e -> System.out.println(e.name + " " + e.salary));
});
```

Output:

```plaintext
IT:
Sneha 80000
Raj 70000

HR:
Priya 50000
Rahul 40000

Finance:
Neha 90000
Karan 70000
```

### **Q38. Find employees whose salary is greater than company average**

```java
double average = employees.stream()
    .mapToDouble(e -> e.salary)
    .average()
    .orElse(0);

List<Employee> result = employees.stream()
    .filter(e -> e.salary > average)
    .collect(Collectors.toList());

result.forEach(e -> System.out.println(e.name));
```

Output:

```plaintext
Sneha
Neha
```

### **Q39. Find common characters between two strings**

```java
String s1 = "programming";
String s2 = "gaming";

Set<Character> set = s2.chars()
    .mapToObj(c -> (char) c)
    .collect(Collectors.toSet());

List<Character> result = s1.chars()
    .mapToObj(c -> (char) c)
    .filter(set::contains)
    .distinct()
    .collect(Collectors.toList());

System.out.println(result);
```

Output: `[r, a, m, i, n, g]`

### **Q40. Find word frequency in a paragraph, ignoring case**

```java
String paragraph = "Java is good. Java is powerful. Spring is powerful.";

Map<String, Long> result = Arrays.stream(
        paragraph.toLowerCase()
            .replaceAll("[^a-z\\s]", "")
            .split("\\s+")
    )
    .collect(Collectors.groupingBy(
        word -> word,
        Collectors.counting()
    ));

System.out.println(result);
```

Output:

```plaintext
java = 2
is = 2
good = 1
powerful = 2
spring = 1
```

# **5. Important interview theory – answers bhi revise kar**

| Question                             | Short answer                                                                                  |
| ------------------------------------ | --------------------------------------------------------------------------------------------- |
| `map()` vs `flatMap()`               | Map transforms one element; flatMap transforms and flattens nested results.                   |
| Intermediate vs terminal             | Intermediate returns Stream; terminal produces result or side effect.                         |
| Why lazy?                            | Intermediate operations execute only when terminal operation is invoked.                      |
| `findFirst()` vs `findAny()`         | First respects encounter order; findAny may return any matching element.                      |
| `reduce()` vs `collect()`            | Reduce aggregates into a value; collect accumulates into mutable containers.                  |
| `groupingBy()` vs `partitioningBy()` | Grouping creates multiple keys; partitioning creates true/false groups.                       |
| Sequential vs parallel               | Sequential uses one stream pipeline thread; parallel can process partitions concurrently.     |
| `peek()`                             | Mainly useful for debugging/observing elements in a pipeline.                                 |
| Can we reuse Stream?                 | No, a consumed or operated-on stream cannot be reused.                                        |
| `forEach()` vs `forEachOrdered()`    | Parallel streams may not preserve order in forEach; forEachOrdered preserves encounter order. |
| Duplicate keys in `toMap()`          | Without merge function, duplicate keys cause `IllegalStateException`.                         |
| `Optional`                           | Container representing a possibly absent value.                                               |
| `IntStream`                          | Primitive integer stream, avoiding Integer boxing for many operations.                        |
| Shared mutable state                 | Can cause race conditions in parallel streams.                                                |

## **6. Kuch important traps jo interview mein pakad sakte hain**

**1.&#x20;**`distinct()`**&#x20;and custom objects**

`distinct()` uses `equals()` and `hashCode()`. Employee class mein proper implementation nahi hoga toh duplicate employees expected way mein remove nahi honge.

**2.&#x20;**`toMap()`**&#x20;duplicate keys**

```java
Collectors.toMap(
    e -> e.department,
    e -> e.salary,
    (oldValue, newValue) -> oldValue
)
```

Merge function decide karta hai duplicate key par kya retain hoga.

**3.&#x20;**`Optional::get`

Empty Optional par `get()` exception de sakta hai. Safer approach:

```java
optional.map(e -> e.name).orElse("Not Found");
```

**4. Parallel Streams**

Parallel stream automatically faster nahi hota. Shared mutable collections mein direct modification avoid kar.

## **Final revision target**

# **40 / 40**

**Additional coding questions covered**

Inhe pehle tere existing 60 questions ke saath combine kar. Total 100 coding questions ka revision bank ban gaya.

**Mera recommended order:**

1. Q1–11: Frequency, duplicate, Map
2. Q12–27: Grouping, strings, numbers
3. Q28–40: Backend-oriented employee and transaction problems
4. Theory: 15 concepts

**Ek important baat:** Ye 40 solutions padhne ke baad bhi code yaad na aaye toh tension mat lena. Har solution ko band karke khud likhna. Interview mein wahi skill kaam aayegi.
