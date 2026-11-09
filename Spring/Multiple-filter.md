Bhai, ye complete architecture dekh. Ismein Angular frontend se lekar Spring Boot, Specification, Hibernate SQL generation aur database response tak poora flow cover kiya hai.

Architecture + code infographic

Architecture infographic generated above.

Ab image ke code ko properly samajhte hain. Image conceptual reference hai; neeche exact Java implementation diya hai.

1. Request DTO

Frontend 10 filters bhej sakta hai. Isliye DTO use karenge.

@Data
public class EmployeeSearchRequest {
    private String search;
    private String department;
    private String city;
    private Double minSalary;
    private Double maxSalary;
    private String status;
    private String designation;
    private LocalDate fromDate;
    private LocalDate toDate;
    private int page = 0;
    private int size = 10;
}

2. Repository

public interface EmployeeRepository
        extends JpaRepository<Employee, Long>,
                JpaSpecificationExecutor<Employee> {
}

Yahan JpaSpecificationExecutor important hai. Ye Specification execute karega.

3. Specification — Main logic

Ismein do types ki conditions hongi:

* Search fields → OR
* Filters → AND

public class EmployeeSpecification {
    public static Specification<Employee> filter(
            EmployeeSearchRequest req) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            // Search condition
            if (req.getSearch() != null &&
                !req.getSearch().isBlank()) {
                String pattern =
                    "%" + req.getSearch().toLowerCase() + "%";
                Predicate searchPredicate = cb.or(
                    cb.like(cb.lower(root.get("name")), pattern),
                    cb.like(cb.lower(root.get("email")), pattern),
                    cb.like(cb.lower(root.get("designation")), pattern)
                );
                predicates.add(searchPredicate);
            }
            // Department filter
            if (req.getDepartment() != null) {
                predicates.add(
                    cb.equal(root.get("department"),
                             req.getDepartment())
                );
            }
            // City filter
            if (req.getCity() != null) {
                predicates.add(
                    cb.equal(root.get("city"),
                             req.getCity())
                );
            }
            // Minimum salary
            if (req.getMinSalary() != null) {
                predicates.add(
                    cb.greaterThanOrEqualTo(
                        root.get("salary"),
                        req.getMinSalary()
                    )
                );
            }
            // Maximum salary
            if (req.getMaxSalary() != null) {
                predicates.add(
                    cb.lessThanOrEqualTo(
                        root.get("salary"),
                        req.getMaxSalary()
                    )
                );
            }
            // Status
            if (req.getStatus() != null) {
                predicates.add(
                    cb.equal(root.get("status"),
                             req.getStatus())
                );
            }
            // Designation
            if (req.getDesignation() != null) {
                predicates.add(
                    cb.equal(root.get("designation"),
                             req.getDesignation())
                );
            }
            // Joining date range
            if (req.getFromDate() != null) {
                predicates.add(
                    cb.greaterThanOrEqualTo(
                        root.get("joiningDate"),
                        req.getFromDate()
                    )
                );
            }
            if (req.getToDate() != null) {
                predicates.add(
                    cb.lessThanOrEqualTo(
                        root.get("joiningDate"),
                        req.getToDate()
                    )
                );
            }
            return cb.and(
                predicates.toArray(new Predicate[0])
            );
        };
    }
}

4. Service layer

@Service
@RequiredArgsConstructor
public class EmployeeService {
    private final EmployeeRepository repository;
    public Page<Employee> search(EmployeeSearchRequest request) {
        Specification<Employee> spec =
            EmployeeSpecification.filter(request);
        Pageable pageable = PageRequest.of(
            request.getPage(),
            request.getSize(),
            Sort.by("id").descending()
        );
        return repository.findAll(spec, pageable);
    }
}

5. Controller

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {
    private final EmployeeService employeeService;
    @PostMapping("/search")
    public Page<Employee> search(
            @RequestBody EmployeeSearchRequest request) {
        return employeeService.search(request);
    }
}

6. Actual request

POST /api/employees/search
{
  "search": "sid",
  "department": "IT",
  "city": "Mumbai",
  "minSalary": 50000,
  "maxSalary": 150000,
  "status": "ACTIVE",
  "page": 0,
  "size": 10
}

Hibernate conceptually generates:

SELECT *
FROM employee
WHERE
(
    LOWER(name) LIKE '%sid%'
    OR LOWER(email) LIKE '%sid%'
    OR LOWER(designation) LIKE '%sid%'
)
AND department = 'IT'
AND city = 'Mumbai'
AND salary >= 50000
AND salary <= 150000
AND status = 'ACTIVE';

Actual SQL uses bound parameters rather than directly concatenating user values.

7. Complete execution flow

* Angular
    User selects filters and enters search text.
* POST API
    JSON request body sent to Spring Boot.
* Controller
    Request DTO receives all criteria.
* Service
    Creates Specification and Pageable.
* Repository
    findAll(spec, pageable) executes the query.
* Hibernate + Database
    Dynamic SQL executes and returns matching records.

Important production points:

* Page pagination may execute an additional COUNT query.
* For large tables, %keyword% searches can be expensive.
* Validate page size and date ranges.
* Add appropriate database indexes.
* Avoid returning JPA entities directly in production; use response DTOs.

8. Ab tera practical test

Suppose user sends:

{
  "search": "sid",
  "department": "IT",
  "city": null,
  "minSalary": 50000
}

What will be the SQL condition?

Name LIKE ‘%sid%’ AND department = ‘IT’ AND salary >= 50000

Name LIKE ‘%sid%’ OR department = ‘IT’ OR salary >= 50000

Name LIKE ‘%sid%’ AND city IS NULL AND department = ‘IT’

Bhai, ye pattern banking applications mein transaction search, customer search aur account search APIs ke liye bhi kaafi useful hai.