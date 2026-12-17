Bhai, uploaded “Multithreading Sikho Questions Lo.txt” maine poori read kar li hai. Is file mein Object Lock vs Class Lock ka complete topic aur end mein 3 interview MCQs hain. Main teeno ke answers aur unke concepts ek saath de raha hoon. Is file mein Java ke saare Core topics ka question bank nahi hai.

Object Lock vs Class Lock — Complete Answers

1. Object Lock kya hota hai?

Jab hum kisi non-static synchronized method ko call karte hain, Java current object ka monitor lock acquire karti hai.

class Bank {
    public synchronized void withdraw() {
        System.out.println("Withdraw started");
    }
}

Internally iska conceptual equivalent:

class Bank {
    public void withdraw() {
        synchronized (this) {
            System.out.println("Withdraw started");
        }
    }
}

this = current object.

Matlab jis object se method call hua, usi object ka lock acquire hoga.

Case 1: Same object

Bank b1 = new Bank();
Thread t1 = new Thread(() -> b1.withdraw());
Thread t2 = new Thread(() -> b1.withdraw());
t1.start();
t2.start();

Dono threads b1 par method call kar rahe hain.

Same object: b1

b1

One shared object lock

Thread 1

Lock acquired

Thread 2

Waiting

Ek time par ek hi thread synchronized section execute karega.

Execution:

* T1 lock acquire karega.
* T1 method execute karega.
* T2 lock ke liye wait karega.
* T1 method complete karega.
* T1 lock release karega.
* T2 lock acquire karega.

Case 2: Different objects

Bank b1 = new Bank();
Bank b2 = new Bank();
Thread t1 = new Thread(() -> b1.withdraw());
Thread t2 = new Thread(() -> b2.withdraw());
t1.start();
t2.start();

Object b1

Lock A

Thread 1

Execute

Object b2

Lock B

Thread 2

Execute

Dono simultaneously execute kar sakte hain, kyunki b1 aur b2 ke monitor locks alag hain.

Interview answer: Instance synchronized method current object (this) ka monitor lock acquire karta hai. Different objects ke locks independent hote hain.

2. Class Lock kya hota hai?

Jab hum static synchronized method call karte hain, Java object ka lock nahi, balki us class ke Class object ka monitor lock acquire karti hai.

class Bank {
    public static synchronized void display() {
        System.out.println("Display");
    }
}

Conceptually equivalent:

class Bank {
    public static void display() {
        synchronized (Bank.class) {
            System.out.println("Display");
        }
    }
}

Bank.class us class ko represent karne wala Class object hai.

Different objects, same class lock

Bank b1 = new Bank();
Bank b2 = new Bank();
Thread t1 = new Thread(() -> b1.display());
Thread t2 = new Thread(() -> b2.display());
t1.start();
t2.start();

Dono alag objects hain, lekin dono Bank.class ka same monitor lock acquire karenge.

Shared class monitor

Bank.class

One shared class lock

Thread 1 → b1.display()

Lock acquired

Thread 2 → b2.display()

Waiting

Interview answer: Static synchronized method class-level monitor (ClassName.class) acquire karta hai. Same class ke objects static synchronized method ke liye same class lock share karte hain.

3. Object Lock vs Class Lock

Point	Object Lock	Class Lock
Used with	Instance synchronized method	Static synchronized method
Lock target	this	Bank.class
Lock scope	Per object	Per class
Different objects	Different locks	Same class lock
Simultaneous execution	Different objects par possible	Same class ke static synchronized methods mein nahi

4. Kya instance aur static synchronized methods simultaneously execute ho sakte hain?

class Demo {
    public synchronized void method1() {
        System.out.println("Instance method");
    }
    public static synchronized void method2() {
        System.out.println("Static method");
    }
}
Demo obj = new Demo();
Thread t1 = new Thread(() -> obj.method1());
Thread t2 = new Thread(() -> Demo.method2());
t1.start();
t2.start();

Yes — simultaneously execute ho sakte hain

Kyun?

* method1() → obj ka lock.
* method2() → Demo.class ka lock.

Dono different monitors hain.

Important: Same class hone ka matlab same lock nahi hota.

5. Tricky example: synchronized block with Class lock

class Demo {
    public synchronized void method1() {
        System.out.println("Method 1");
    }
    public void method2() {
        synchronized (Demo.class) {
            System.out.println("Method 2");
        }
    }
}
Demo obj = new Demo();
Thread t1 = new Thread(() -> obj.method1());
Thread t2 = new Thread(() -> obj.method2());
t1.start();
t2.start();

Answer: Yes, dono simultaneously execute ho sakte hain.

* method1() → obj monitor.
* method2() → Demo.class monitor.

Different locks hain.

Lekin agar method1() bhi synchronized(Demo.class) use karta, toh dono same lock ke liye compete karte.

6. Spring Boot mein iska real-world use

@Service
public class AccountService {
    public synchronized void updateAccount() {
        // Update account
    }
}

Spring beans by default singleton scope mein hote hain. Isliye normally multiple requests same AccountService instance share karti hain.

Agar multiple threads same bean ke updateAccount() method ko call karengi, toh same bean object ke monitor lock ke liye compete karengi.

Lekin dhyan rakh:

* Ye synchronization ek particular JVM ke andar hai.
* Agar application ki 2 instances/pods chal rahi hain, toh unke locks alag honge.
* Distributed locking ke liye Redis lock ya database-level locking jaise solutions ki zaroorat ho sakti hai.

7. File ke teeno MCQs — Answers with explanation

Q1. Bank b1 = new Bank(); Bank b2 = new Bank(); Dono objects par instance synchronized withdraw() call hota hai. Kya dono execute kar sakte hain?

Correct answer: Option B

Haan, different object locks hain. b1 aur b2 apne-apne monitor locks use karte hain.

Q2. Bank b1 aur b2 different objects hain. Dono static synchronized display() call karte hain. Kya hoga?

Correct answer: Option C

Same class monitor par compete karenge. Dono Bank.class ka lock acquire karna chahte hain.

Q3. Instance synchronized method aur static synchronized method same class mein hain. Kya dono concurrently execute ho sakte hain?

Correct answer: Option B

Yes, because they use different monitors:

* Instance method → object monitor.
* Static method → class monitor.

Final revision — yaad rakhne wali 4 lines

* synchronized instance method = this ka lock.
* static synchronized method = ClassName.class ka lock.
* Different objects = different object locks.
* Same class ke static synchronized methods = same class lock.

Teeno MCQs ke answers: B, C, B.

Ek baat clear kar doon: tumne jis complete Java Core interview question bank ki baat ki thi, uski list is uploaded file mein nahi hai. Is file ke saare questions yahan cover kar diye hain; poora Java Core bank alag se cover karna hoga.