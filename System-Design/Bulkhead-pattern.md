Bhai, Bulkhead Pattern microservices ka important resilience pattern hai. Isko ek real banking example se samajhte hain.

1. Bulkhead Pattern kya hai?

Bulkhead ka simple meaning hai ek service ki failure ya slow processing ko doosri services tak spread hone se rokna.

Iska naam ship ke bulkhead compartments se aaya hai. Ship ke andar alag-alag compartments hote hain. Agar ek compartment mein paani bhar jaaye, toh poora ship flood nahi hota.

Microservices mein bhi hum resources isolate karte hain.

2. Real-world banking example

Maan lo tumhare paas Payment Service hai. Ye 3 services ko call karti hai:

* Customer Service
* Account Service
* Notification Service

Ab maan lo Notification Service slow ho gayi. SMS provider response nahi de raha.

Bulkhead ke bina:

Payment Service

Shared Thread Pool – 20 Threads

Account

Requests

Customer

Requests

Notification

Slow / stuck

Risk: Shared threads exhausted

Notification ke slow calls saare 20 threads occupy kar sakte hain. Account aur Customer requests bhi wait karengi.

Bulkhead ke saath:

Hum har downstream dependency ke liye separate resource pool rakhte hain.

Payment Service

Account

5 threads

Healthy

Customer

5 threads

Healthy

Notification

10 threads

Exhausted

Account and Customer remain isolated

Ab Notification ke 10 threads busy hain, lekin Account aur Customer ke 5-5 threads available hain.

Yahi Bulkhead Pattern hai.

3. Spring Boot mein Bulkhead kaise implement karenge?

Hum Resilience4j use kar sakte hain.

Maven dependency:

<dependency>
    <groupId>io.github.resilience4j</groupId>
    <artifactId>resilience4j-spring-boot3</artifactId>
</dependency>

Configuration:

resilience4j:
  bulkhead:
    instances:
      notificationService:
        maxConcurrentCalls: 10
        maxWaitDuration: 0
      accountService:
        maxConcurrentCalls: 5
        maxWaitDuration: 0

Service code:

@Service
public class PaymentService {
    @Bulkhead(
        name = "notificationService",
        type = Bulkhead.Type.SEMAPHORE
    )
    public void sendNotification() {
        // Call notification service
    }
    @Bulkhead(
        name = "accountService",
        type = Bulkhead.Type.SEMAPHORE
    )
    public void fetchAccount() {
        // Call account service
    }
}

Yahan:

* maxConcurrentCalls = 10: Maximum 10 concurrent calls.
* maxWaitDuration = 0: Capacity full hone par immediately reject.
* SEMAPHORE: Concurrent calls limit karta hai, separate thread pool create nahi karta.

4. Bulkhead ke 2 types

Type	Working
Semaphore Bulkhead	Concurrent calls limit karta hai
Thread Pool Bulkhead	Separate thread pool aur queue provide karta hai

Semaphore example: Maximum 10 requests ek saath execute hongi.

Thread Pool example: Notification ke liye separate 10 threads aur limited queue hogi.

Thread Pool Bulkhead blocking operations ko isolate karne mein useful hai.

5. Bulkhead vs Circuit Breaker vs Retry

Ye interview mein bahut important hai.

Pattern	Purpose
Bulkhead	Resources isolate karna
Circuit Breaker	Failing service ko calls rokna
Retry	Temporary failure par dobara try karna
Rate Limiter	Request frequency limit karna
Timeout	Maximum waiting time limit karna

Inhe combine bhi kar sakte ho.

Example:

Payment Service → Bulkhead → Circuit Breaker → Timeout → Notification Service.

Har pattern ka role alag hai.

6. Interview mein scenario

Interviewer: Suppose your Notification Service is taking 30 seconds to respond. Payment Service ke threads exhaust ho rahe hain. How will you solve this?

Your answer:

“I will implement the Bulkhead Pattern using Resilience4j to isolate Notification Service calls from other downstream services. I will configure separate concurrency limits or thread pools so that slow notification calls cannot exhaust resources required by critical operations like payment processing. I will also configure timeouts and Circuit Breaker to handle prolonged failures.”

Ab ek interview question

Suppose Payment Service has 20 threads. Notification Service takes 30 seconds, and all 20 threads are occupied by notification calls. Now Account Service requests arrive.

Bulkhead lagane ke baad kya hoga?

Account Service ke liye isolated resources available rahenge.

Account Service bhi automatically down ho jayegi.

Bulkhead Notification Service ko restart karega.

Bulkhead database connection pool increase karega.

Check answer