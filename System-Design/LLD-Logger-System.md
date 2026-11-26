
<img width="1536" height="1024" alt="Logger LLD Design Infographic" src="https://github.com/user-attachments/assets/af0fa094-60e5-4052-abcd-0af0c333a39c" />


Haan bhai! Ab ekdum properly karte hain. ❤️

Main tujhe Logger LLD aise samjhaunga jaise tu MNC interview mein whiteboard par design kar raha hai. Sirf class diagram nahi, balki **kaunsi class banayi, kyun banayi, uski responsibility kya hai, kis class se relation hai aur kaunsa design pattern use kiya hai** — sab explain karunga.

# **Logger LLD – Complete Design in Java**

## **1. Problem statement samajh**

Imagine kar hum ek banking application bana rahe hain.

Application mein multiple services hain:

- UserService
- PaymentService
- AccountService
- TransactionService

Har service ko logs generate karne hain.

Example:

```
logger.info("User created");
logger.debug("Fetching user details");
logger.warn("Low balance");
logger.error("Payment failed");
```

Humein ek aisa Logger design karna hai jo:

1. Different log levels support kare.
2. Logs console aur file dono mein save kar sake.
3. Minimum log level configure kar sake.
4. Ek shared Logger instance provide kare.
5. Future mein DatabaseAppender ya EmailAppender add kar sake.
6. Formatting logic separate rakhe.

## **2. Sabse pehle class diagram**

Ye humara complete class diagram hai.

\#chatgpt-mermaid-\_r_67f\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,"Segoe UI",Helvetica,"Apple Color Emoji",Arial,sans-serif,"Segoe UI Emoji","Segoe UI Symbol";font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_67f\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_67f\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_67f\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_67f\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_67f\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_67f\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_67f\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_67f\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_67f\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_67f\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_67f\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_67f\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_67f\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,"Segoe UI",Helvetica,"Apple Color Emoji",Arial,sans-serif,"Segoe UI Emoji","Segoe UI Symbol";font-size:16px;}#chatgpt-mermaid-\_r_67f\_ p{margin:0;}#chatgpt-mermaid-\_r_67f\_ g.classGroup text{fill:rgb(31, 78, 148);stroke:none;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,"Segoe UI",Helvetica,"Apple Color Emoji",Arial,sans-serif,"Segoe UI Emoji","Segoe UI Symbol";font-size:10px;}#chatgpt-mermaid-\_r_67f\_ g.classGroup text .title{font-weight:bolder;}#chatgpt-mermaid-\_r_67f\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_67f\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_67f\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_67f\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_67f\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_67f\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_67f\_ .nodeLabel,#chatgpt-mermaid-\_r_67f\_ .edgeLabel{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_67f\_ .noteLabel .nodeLabel,#chatgpt-mermaid-\_r_67f\_ .noteLabel .edgeLabel{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_67f\_ .edgeLabel .label rect{fill:rgb(9, 23, 44);}#chatgpt-mermaid-\_r_67f\_ .label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_67f\_ .labelBkg{background:rgb(9, 23, 44);}#chatgpt-mermaid-\_r_67f\_ .edgeLabel .label span{background:rgb(9, 23, 44);}#chatgpt-mermaid-\_r_67f\_ .classTitle{font-weight:bolder;}#chatgpt-mermaid-\_r_67f\_ .node rect,#chatgpt-mermaid-\_r_67f\_ .node circle,#chatgpt-mermaid-\_r_67f\_ .node ellipse,#chatgpt-mermaid-\_r_67f\_ .node polygon,#chatgpt-mermaid-\_r_67f\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1;}#chatgpt-mermaid-\_r_67f\_ .divider{stroke:rgb(31, 78, 148);stroke-width:1;}#chatgpt-mermaid-\_r_67f\_ g.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_67f\_ g.classGroup rect{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_67f\_ g.classGroup line{stroke:rgb(31, 78, 148);stroke-width:1;}#chatgpt-mermaid-\_r_67f\_ .classLabel .box{stroke:none;stroke-width:0;fill:rgb(9, 23, 44);opacity:0.5;}#chatgpt-mermaid-\_r_67f\_ .classLabel .label{fill:rgb(31, 78, 148);font-size:10px;}#chatgpt-mermaid-\_r_67f\_ .relation{stroke:rgb(175, 175, 175);stroke-width:1;fill:none;}#chatgpt-mermaid-\_r_67f\_ .dashed-line{stroke-dasharray:3;}#chatgpt-mermaid-\_r_67f\_ .dotted-line{stroke-dasharray:1 2;}#chatgpt-mermaid-\_r_67f\_ [id$="-compositionStart"],#chatgpt-mermaid-\_r_67f\_ .composition{fill:rgb(175, 175, 175)!important;stroke:rgb(175, 175, 175)!important;stroke-width:1;}#chatgpt-mermaid-\_r_67f\_ [id$="-compositionEnd"],#chatgpt-mermaid-\_r_67f\_ .composition{fill:rgb(175, 175, 175)!important;stroke:rgb(175, 175, 175)!important;stroke-width:1;}#chatgpt-mermaid-\_r_67f\_ [id$="-dependencyStart"],#chatgpt-mermaid-\_r_67f\_ .dependency{fill:rgb(175, 175, 175)!important;stroke:rgb(175, 175, 175)!important;stroke-width:1;}#chatgpt-mermaid-\_r_67f\_ [id$="-dependencyEnd"],#chatgpt-mermaid-\_r_67f\_ .dependency{fill:rgb(175, 175, 175)!important;stroke:rgb(175, 175, 175)!important;stroke-width:1;}#chatgpt-mermaid-\_r_67f\_ [id$="-extensionStart"],#chatgpt-mermaid-\_r_67f\_ .extension{fill:transparent!important;stroke:rgb(175, 175, 175)!important;stroke-width:1;}#chatgpt-mermaid-\_r_67f\_ [id$="-extensionEnd"],#chatgpt-mermaid-\_r_67f\_ .extension{fill:transparent!important;stroke:rgb(175, 175, 175)!important;stroke-width:1;}#chatgpt-mermaid-\_r_67f\_ [id$="-aggregationStart"],#chatgpt-mermaid-\_r_67f\_ .aggregation{fill:transparent!important;stroke:rgb(175, 175, 175)!important;stroke-width:1;}#chatgpt-mermaid-\_r_67f\_ [id$="-aggregationEnd"],#chatgpt-mermaid-\_r_67f\_ .aggregation{fill:transparent!important;stroke:rgb(175, 175, 175)!important;stroke-width:1;}#chatgpt-mermaid-\_r_67f\_ [id$="-lollipopStart"],#chatgpt-mermaid-\_r_67f\_ .lollipop{fill:rgb(9, 23, 44)!important;stroke:rgb(175, 175, 175)!important;stroke-width:1;}#chatgpt-mermaid-\_r_67f\_ [id$="-lollipopEnd"],#chatgpt-mermaid-\_r_67f\_ .lollipop{fill:rgb(9, 23, 44)!important;stroke:rgb(175, 175, 175)!important;stroke-width:1;}#chatgpt-mermaid-\_r_67f\_ .edgeTerminals{font-size:11px;line-height:initial;}#chatgpt-mermaid-\_r_67f\_ .classTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_67f\_ .edgeLabel[data-look="neo"]{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_67f\_ .edgeLabel[data-look="neo"] p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_67f\_ .edgeLabel[data-look="neo"] rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_67f\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_67f\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_67f\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_67f\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_67f\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_67f\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_67f\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_67f\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_67f\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_67f\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_67f\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_67f\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_67f\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_67f\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_67f\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_67f\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_67f\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_67f\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_67f\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_67f\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,"Segoe UI",Helvetica,"Apple Color Emoji",Arial,sans-serif,"Segoe UI Emoji","Segoe UI Symbol";}Main+main(String[] args)Logger-static volatile Logger instance-LoggerConfig config-Logger(LoggerConfig config)+getInstance(LoggerConfig config) : Logger+log(LogLevel level, String message)+debug(String message)+info(String message)+warn(String message)+error(String message)LoggerConfig-LogLevel minimumLogLevel-List\<Appender> appenders+getMinimumLogLevel()+getAppenders()«enum»LogLevelDEBUGINFOWARNERRORLogMessage-LogLevel level-String message-LocalDateTime timestamp+getLevel()+getMessage()+getTimestamp()«interface»Appender+append(LogMessage message)ConsoleAppender-Formatter formatter+append(LogMessage message)FileAppender-Formatter formatter-String filePath+append(LogMessage message)«interface»Formatter+format(LogMessage message) : StringSimpleFormatter+format(LogMessage message) : String

Ab ek-ek class ko samajhte hain.

# **3. LogLevel – Enum**

```
public enum LogLevel {
    DEBUG(1),
    INFO(2),
    WARN(3),
    ERROR(4);

    private final int severity;

    LogLevel(int severity) {
        this.severity = severity;
    }

    public int getSeverity() {
        return severity;
    }
}
```

**Ye class kyun banayi?**

Logger mein different types ke logs hote hain.

Example:

| Level | Meaning              | Example                    |
| ----- | -------------------- | -------------------------- |
| DEBUG | Detailed information | User ID = 101              |
| INFO  | Normal event         | User created               |
| WARN  | Potential issue      | Low disk space             |
| ERROR | Actual failure       | Database connection failed |

Hum Enum kyun use kar rahe hain?

Agar String use karte:

```
logger.log("ERORR", "Payment failed");
```

Toh spelling mistake ho sakti hai.

Enum use karne se predefined values milti hain aur type safety milti hai.

**Severity kyun rakhi?**

Taaki hum compare kar sakein ki incoming log allowed hai ya nahi.

# **4. LogMessage – Model class**

```
public class LogMessage {

    private final LogLevel level;
    private final String message;
    private final LocalDateTime timestamp;

    public LogMessage(LogLevel level, String message) {
        this.level = level;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }

    public LogLevel getLevel() {
        return level;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
```

**Ye class kyun banayi?**

Suppose humein ek log generate karna hai.

Us log mein kya-kya information chahiye?

- Log level
- Actual message
- Timestamp

Agar hum ye sab alag-alag parameters mein har Appender ko bhejte toh method complicated ho jata.

Isliye humne ek object banaya `LogMessage`.

Example:

```
LogMessage message = new LogMessage(
    LogLevel.ERROR,
    "Payment failed"
);
```

Object:

```
LogMessage
   |
   |-- level = ERROR
   |-- message = Payment failed
   |-- timestamp = Current time
```

**Important:** LogMessage ek data carrier hai. Iska kaam logging execute karna nahi hai.

# **5. Formatter – Interface**

```
public interface Formatter {

    String format(LogMessage message);

}
```

**Iski requirement kyun aayi?**

Suppose ek LogMessage hai:

```
Level = INFO
Message = User created
```

Humein isko String format mein convert karna hai.

Lekin different systems mein different formatting ho sakti hai.

Normal format:

```
[INFO] User created
```

JSON format:

```
{
  "level": "INFO",
  "message": "User created"
}
```

Agar formatting ka logic Appender ke andar likhenge toh duplication ho sakta hai.

Isliye separate Formatter interface banaya.

### **SimpleFormatter**

```
public class SimpleFormatter implements Formatter {

    @Override
    public String format(LogMessage message) {

        return "[" + message.getTimestamp() + "] "
                + "[" + message.getLevel() + "] "
                + message.getMessage();
    }
}
```

**Design pattern:** Strategy Pattern ka use.

Kal JSON formatting chahiye toh `JsonFormatter` implement kar sakte hain.

Existing Logger modify nahi karna padega.

# **6. Appender – Interface**

```
public interface Appender {

    void append(LogMessage message);

}
```

Bhai, ye Logger design ka sabse important abstraction hai.

**Appender ka matlab kya hai?**

Appender decide karta hai ki log kahan write hoga.

Possible destinations:

- Console
- File
- Database
- Kafka
- Remote logging server

Hum directly Logger mein console aur file ka code nahi likhenge.

Kyun?

Agar kal interviewer bole:

"Database mein bhi logs save karne hain."

Toh kya Logger modify karenge?

Nahi!

Sirf new Appender implement karenge.

### **ConsoleAppender**

```
public class ConsoleAppender implements Appender {

    private final Formatter formatter;

    public ConsoleAppender(Formatter formatter) {
        this.formatter = formatter;
    }

    @Override
    public void append(LogMessage message) {

        String formattedMessage =
                formatter.format(message);

        System.out.println(formattedMessage);
    }
}
```

Iski responsibility:

1. LogMessage receive karna.
2. Formatter se String banana.
3. Console mein print karna.

### **FileAppender**

```
public class FileAppender implements Appender {

    private final Formatter formatter;
    private final String filePath;

    public FileAppender(
            String filePath,
            Formatter formatter) {

        this.filePath = filePath;
        this.formatter = formatter;
    }

    @Override
    public synchronized void append(LogMessage message) {

        String formattedMessage =
                formatter.format(message);

        try (BufferedWriter writer = Files.newBufferedWriter(
                Paths.get(filePath),
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {

            writer.write(formattedMessage);
            writer.newLine();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
```

Iski responsibility:

1. LogMessage receive karna.
2. Formatter se format karna.
3. File mein append karna.

Yahan `synchronized` same FileAppender instance par concurrent writes ko serialize karta hai.

**Design concept:** Polymorphism + interface-based extensibility.

# **7. LoggerConfig – Configuration class**

```
public class LoggerConfig {

    private final LogLevel minimumLogLevel;
    private final List<Appender> appenders;

    public LoggerConfig(
            LogLevel minimumLogLevel,
            List<Appender> appenders) {

        this.minimumLogLevel = minimumLogLevel;

        this.appenders = Collections.unmodifiableList(
                new ArrayList<>(appenders)
        );
    }

    public LogLevel getMinimumLogLevel() {
        return minimumLogLevel;
    }

    public List<Appender> getAppenders() {
        return appenders;
    }
}
```

**Ye class kyun banayi?**

Imagine interviewer bole:

- Minimum level INFO rakho.
- Console aur File dono mein logs bhejo.

Agar ye configuration Logger ke andar hardcode karenge toh Logger tightly coupled ho jayega.

Isliye separate LoggerConfig banayi.

Ismein do important cheezein hain:

**1. Minimum LogLevel**

Decide karega kaunse logs accept karne hain.

**2. List of Appenders**

Decide karega logs kahan bhejne hain.

Example:

```
LoggerConfig config = new LoggerConfig(
    LogLevel.INFO,
    Arrays.asList(
        consoleAppender,
        fileAppender
    )
);
```

# **8. Logger – Main class (Singleton)**

Ab humari sabse important class.

Iski responsibility hai sabko coordinate karna.

```
class Logger {

    private static volatile Logger instance;

    private final LoggerConfig config;

    private Logger(LoggerConfig config) {
        this.config = config;
    }

    public static Logger getInstance(LoggerConfig config) {

        if (instance == null) {

            synchronized (Logger.class) {

                if (instance == null) {
                    instance = new Logger(config);
                }
            }
        }

        return instance;
    }

    public void log(LogLevel level, String message) {

        // Check minimum level

        if (level.getSeverity() <
                config.getMinimumLogLevel().getSeverity()) {
            return;
        }

        // Create LogMessage

        LogMessage logMessage =
                new LogMessage(level, message);

        // Send to all appenders

        for (Appender appender : config.getAppenders()) {

            appender.append(logMessage);
        }
    }

    public void debug(String message) {
        log(LogLevel.DEBUG, message);
    }

    public void info(String message) {
        log(LogLevel.INFO, message);
    }

    public void warn(String message) {
        log(LogLevel.WARN, message);
    }

    public void error(String message) {
        log(LogLevel.ERROR, message);
    }
}
```

### **Logger mein Singleton kyun?**

Imagine 100 services hain.

Agar har service apna Logger object banayegi toh multiple instances create ho sakte hain.

Hum chahte hain ki ek shared instance ho.

Isliye:

- Static instance
- Private constructor
- Public getInstance()
- Double-Checked Locking
- Volatile

Ye sab use kiya.

### **Logger ka actual kaam**

```
logger.info("User created");
```

Internally:

```
info()
  |
  v
log(INFO, message)
  |
  v
Minimum level check
  |
  v
LogMessage create
  |
  v
Appender loop
  |
  +---- ConsoleAppender
  |
  +---- FileAppender
```

# **9. Main class – Sabko connect karna**

```
public class Main {

    public static void main(String[] args) {

        // Step 1: Formatter
        Formatter formatter = new SimpleFormatter();

        // Step 2: Appenders
        Appender console =
                new ConsoleAppender(formatter);

        Appender file =
                new FileAppender("application.log", formatter);

        // Step 3: Configuration
        LoggerConfig config = new LoggerConfig(
                LogLevel.INFO,
                Arrays.asList(console, file)
        );

        // Step 4: Singleton Logger
        Logger logger = Logger.getInstance(config);

        // Step 5: Logging
        logger.debug("Fetching user");
        logger.info("User created");
        logger.warn("Low disk space");
        logger.error("Payment failed");
    }
}
```

Expected output:

```
[2026-11-27 10:00:00] [INFO] User created
[2026-11-27 10:00:00] [WARN] Low disk space
[2026-11-27 10:00:00] [ERROR] Payment failed
```

DEBUG print nahi hoga because minimum level INFO hai.

# **10. Ab complete design patterns revise kar**

| Pattern / Principle  | Kahan use kiya       | Kyun                                     |
| -------------------- | -------------------- | ---------------------------------------- |
| Singleton            | Logger               | One shared instance                      |
| Strategy             | Formatter            | Multiple formatting algorithms           |
| Polymorphism         | Appender             | Multiple destinations                    |
| Dependency Injection | LoggerConfig         | Dependencies externally dena             |
| SRP                  | All classes          | Separate responsibilities                |
| OCP                  | Appender interface   | New destination without modifying Logger |
| DIP                  | Appender abstraction | Concrete classes se coupling kam         |

Factory Pattern abhi implement nahi kiya hai. Future mein AppenderFactory bana sakte hain.

# **11. Interview mein kaise explain karega?**

Agar interviewer kahe "Design a Logger System", toh ye sequence follow kar:

1. Requirements identify karunga.
2. LogLevel enum define karunga.
3. LogMessage model banauga.
4. Formatter interface se formatting separate karunga.
5. Appender interface se destinations abstract karunga.
6. ConsoleAppender aur FileAppender implement karunga.
7. LoggerConfig mein configuration maintain karunga.
8. Logger ko Singleton banaunga.
9. Logger mein minimum level check karke message appenders ko dispatch karunga.

# **12. Ab tera actual LLD interview practice**

Bhai, ab main interviewer hoon.

**Question 1:**

Suppose interviewer bolta hai:

"Kal mujhe DatabaseAppender add karna hai. Tumhare current design mein kaunsi classes modify karni padengi aur kyun?"

Iska answer apne words mein de.

Main tera answer review karunga — class design, SOLID, coupling aur 3–5 years experience ke interview standard par.

**Uske baad hum Logger ka advanced version banayenge:** Async Logger + BlockingQueue + Producer-Consumer + Log Rotation.





CODE -


import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

// 1. LOG LEVEL
enum LogLevel {
    DEBUG(1),
    INFO(2),
    WARN(3),
    ERROR(4);

    private final int severity;

    LogLevel(int severity) {
        this.severity = severity;
    }

    public int getSeverity() {
        return severity;
    }
}

// 2. LOG MESSAGE
class LogMessage {

    private final LogLevel level;
    private final String message;
    private final LocalDateTime timestamp;

    public LogMessage(LogLevel level, String message) {
        this.level = level;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }

    public LogLevel getLevel() {
        return level;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}

// 3. FORMATTER
interface Formatter {
    String format(LogMessage message);
}

// 4. SIMPLE FORMATTER
class SimpleFormatter implements Formatter {

    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public String format(LogMessage message) {
        return "[" + message.getTimestamp().format(FORMAT)
                + "] [" + message.getLevel() + "] "
                + message.getMessage();
    }
}

// 5. APPENDER
interface Appender {
    void append(LogMessage message);
}

// 6. CONSOLE APPENDER
class ConsoleAppender implements Appender {

    private final Formatter formatter;

    public ConsoleAppender(Formatter formatter) {
        this.formatter = formatter;
    }

    @Override
    public void append(LogMessage message) {
        System.out.println(formatter.format(message));
    }
}

// 7. FILE APPENDER
class FileAppender implements Appender {

    private final Formatter formatter;
    private final String filePath;

    public FileAppender(String filePath, Formatter formatter) {
        this.filePath = filePath;
        this.formatter = formatter;
    }

    @Override
    public synchronized void append(LogMessage message) {

        try (BufferedWriter writer = Files.newBufferedWriter(
                Paths.get(filePath),
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {

            writer.write(formatter.format(message));
            writer.newLine();

        } catch (IOException e) {
            throw new RuntimeException("Unable to write log", e);
        }
    }
}

// 8. LOGGER CONFIG
class LoggerConfig {

    private final LogLevel minimumLogLevel;
    private final List<Appender> appenders;

    public LoggerConfig(
            LogLevel minimumLogLevel,
            List<Appender> appenders) {

        this.minimumLogLevel = minimumLogLevel;

        this.appenders = Collections.unmodifiableList(
                new ArrayList<>(appenders)
        );
    }

    public LogLevel getMinimumLogLevel() {
        return minimumLogLevel;
    }

    public List<Appender> getAppenders() {
        return appenders;
    }
}

// 9. LOGGER - SINGLETON
class Logger {

    // Single shared instance
    private static volatile Logger instance;

    private final LoggerConfig config;

    // Private constructor
    private Logger(LoggerConfig config) {
        this.config = config;
    }

    // Thread-safe Singleton using Double-Checked Locking
    public static Logger getInstance(LoggerConfig config) {

        if (instance == null) {

            synchronized (Logger.class) {

                if (instance == null) {
                    instance = new Logger(config);
                }
            }
        }

        return instance;
    }

    public void debug(String message) {
        log(LogLevel.DEBUG, message);
    }

    public void info(String message) {
        log(LogLevel.INFO, message);
    }

    public void warn(String message) {
        log(LogLevel.WARN, message);
    }

    public void error(String message) {
        log(LogLevel.ERROR, message);
    }

    public void log(LogLevel level, String message) {

        if (level.getSeverity() <
                config.getMinimumLogLevel().getSeverity()) {
            return;
        }

        LogMessage logMessage =
                new LogMessage(level, message);

        for (Appender appender : config.getAppenders()) {
            appender.append(logMessage);
        }
    }
}

// 10. MAIN CLASS
public class LoggerLLD {

    public static void main(String[] args) {

        Formatter formatter = new SimpleFormatter();

        Appender console =
                new ConsoleAppender(formatter);

        Appender file =
                new FileAppender("application.log", formatter);

        LoggerConfig config = new LoggerConfig(
                LogLevel.INFO,
                Arrays.asList(console, file)
        );

        // Get Singleton instance
        Logger logger1 = Logger.getInstance(config);

        logger1.info("User created successfully");
        logger1.debug("Fetching user");
        logger1.error("Database connection failed");

        // Get Logger again
        Logger logger2 = Logger.getInstance(config);

        // Both references point to same object
        System.out.println(logger1 == logger2);

        logger2.warn("Low disk space");
    }
}

