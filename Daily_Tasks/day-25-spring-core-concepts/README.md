\# Day 25 – Spring Core Concepts



**Project:** NotificationLab

**Language:** Java 21

**Framework:** Spring Framework 7.1.0

**Build Tool:** Maven



\## 1. Overview



This project demonstrates the core concepts of the Spring Framework, including Inversion of Control (IoC), Dependency Injection (DI), Spring Beans, bean lifecycle, bean scopes and annotation-based configuration.



A NotificationLab application was developed with Email and SMS notification implementations managed by the Spring IoC container.



\## 2. Technologies Used



\- Java 21

\- Spring Framework 7.1.0

\- Maven

\- Jakarta Annotation API 3.0.0

\- IntelliJ IDEA / Visual Studio Code

\- PowerShell



\## 3. Project Structure



```text

day-25-spring-core-concepts/

|

|-- README.md

|

|-- NotificationLab/

|   |-- pom.xml

|   |

|   |-- src/main/java/com/hcl/day25/

|       |

|       |-- NotificationLabApplication.java

|       |

|       |-- config/

|       |   |-- AppConfig.java

|       |

|       |-- notification/

|       |   |-- NotificationSender.java

|       |   |-- EmailNotificationSender.java

|       |   |-- SmsNotificationSender.java

|       |

|       |-- service/

|       |   |-- NotificationService.java

|       |

|       |-- repository/

|       |   |-- NotificationHistoryRepository.java

|       |

|       |-- support/

|       |   |-- NotificationFormatter.java

|       |

|       |-- scope/

|           |-- SingletonTracker.java

|           |-- PrototypeTracker.java

|           |-- ScopeDemo.java

|

|-- evidence/

&#x20;   |-- notification-lab-console-output.png

```



\## 4. Spring IoC and Dependency Injection



\### Inversion of Control (IoC)



IoC means that object creation and dependency management are controlled by the Spring Framework rather than being handled manually by application classes.



\### ApplicationContext



Used `AnnotationConfigApplicationContext` to start the Spring IoC container using the AppConfig configuration class.



The container discovers, creates and manages Spring beans and their dependencies.



\### Dependency Injection



Constructor injection was used throughout the application.



Dependencies are supplied through constructors instead of being created directly inside service classes.



Constructor injection helps achieve:



\- Loose coupling.

\- Immutable dependencies using final fields.

\- Better testability.

\- Fully initialized objects.



\## 5. Notification Implementations



Created a common interface:



`NotificationSender`



Implemented two notification providers:



1\. EmailNotificationSender

2\. SmsNotificationSender



Both implementations use the same interface but provide different notification behaviours.



The implementations demonstrate abstraction and loose coupling.



\## 6. Spring Annotations



| Annotation | Purpose |

|---|---|

| @Component | Registers a class as a Spring-managed bean |

| @Service | Identifies the business logic component |

| @Repository | Identifies the data-access component |

| @Configuration | Declares Java-based Spring configuration |

| @ComponentScan | Discovers annotated components |

| @Bean | Registers the object returned by a configuration method |

| @Primary | Selects the default bean when multiple candidates exist |

| @Qualifier | Explicitly selects a particular bean |

| @Scope | Specifies the bean scope |

| @PostConstruct | Executes initialization logic |

| @PreDestroy | Executes destruction logic |



\## 7. @Primary and @Qualifier



Both Email and SMS implement NotificationSender.



EmailNotificationSender uses @Primary, so Spring chooses Email when no explicit selection is provided.



SmsNotificationSender is selected using:



`@Qualifier("smsNotificationSender")`



This demonstrates how Spring resolves multiple implementations of the same interface.



\## 8. Annotations vs Java Configuration



\### Annotation-based component registration



Used @Component, @Service and @Repository for automatic component scanning.



\### Java-based configuration



Used @Configuration and @Bean in AppConfig.java.



NotificationFormatter is registered as a Spring bean using a @Bean method rather than @Component.



Both approaches were demonstrated in the same application.



\## 9. Constructor Injection



NotificationService receives four dependencies through its constructor:



1\. Email NotificationSender.

2\. SMS NotificationSender.

3\. NotificationFormatter.

4\. NotificationHistoryRepository.



ScopeDemo also uses constructor injection with ObjectProvider to retrieve scoped beans.



No field injection or setter injection was used.



\## 10. Bean Scopes



\### Singleton Scope



Singleton is the default Spring bean scope.



The container returns the same instance for repeated requests of the same bean definition.



Verified using System.identityHashCode().



Result:



\- Both requests produced the same object identity.

\- Object comparison returned true.



\### Prototype Scope



Prototype scope creates a new bean instance each time the container is asked for that bean.



Verified using System.identityHashCode().



Result:



\- Two different object identities were displayed.

\- Object comparison returned false.



ObjectProvider was used to request instances from the container.



\## 11. Bean Lifecycle



Implemented lifecycle callbacks using Jakarta annotations.



\### @PostConstruct



Called after the bean has been initialized and its dependencies have been provided.



\### @PreDestroy



Called when Spring destroys managed singleton beans during application context shutdown.



The EmailNotificationSender, SmsNotificationSender and SingletonTracker displayed initialization and destruction messages.



PrototypeTracker demonstrated initialization, but Spring does not automatically invoke its destruction callback.



\## 12. Notification History Repository



Created NotificationHistoryRepository using @Repository.



It maintains notification history using an in-memory ArrayList.



The NotificationService uses constructor injection to save and retrieve notification details.



This is a demonstration repository and does not persist records in an external database.



\## 13. Application Execution



The application performs these operations:



1\. Starts the Spring ApplicationContext.

2\. Discovers and initializes Spring beans.

3\. Injects required dependencies through constructors.

4\. Sends an Email notification using the @Primary implementation.

5\. Sends an SMS notification using @Qualifier.

6\. Formats notification messages with timestamps.

7\. Saves notification history in the repository.

8\. Displays the stored notification history.

9\. Demonstrates Singleton and Prototype scopes.

10\. Closes the ApplicationContext and executes destruction callbacks.



\## 14. Build and Run



Open PowerShell inside the NotificationLab directory.



Compile the application:



```powershell

mvn compile

```



Run the application:



```powershell

mvn exec:java "-Dexec.mainClass=com.hcl.day25.NotificationLabApplication"

```



\## 15. Execution Results



The application executed successfully.



| Test | Expected Result | Actual Result |

|---|---|---|

| Spring ApplicationContext | Starts successfully | SUCCESS |

| Email notification | Email implementation selected | SUCCESS |

| SMS notification | SMS implementation selected | SUCCESS |

| Notification history | Two records stored and displayed | SUCCESS |

| Singleton scope | Same object instance | SUCCESS |

| Prototype scope | Different object instances | SUCCESS |

| @PostConstruct | Initialization callbacks executed | SUCCESS |

| @PreDestroy | Singleton destruction callbacks executed | SUCCESS |



**Maven Build:** BUILD SUCCESS



\## 16. Planned Application Beans



The planned services, repositories and supporting components are:



| Bean | Responsibility | Injection |

|---|---|---|

| NotificationService | Business logic | Constructor |

| NotificationHistoryRepository | Notification history | Constructor |

| EmailNotificationSender | Email notification strategy | Constructor |

| SmsNotificationSender | SMS notification strategy | Constructor |

| NotificationFormatter | Message formatting | Constructor |

| SingletonTracker | Singleton demonstration | ObjectProvider |

| PrototypeTracker | Prototype demonstration | ObjectProvider |



\## 17. Conclusion



The NotificationLab project successfully demonstrates Spring Core concepts using Java 21 and Spring Framework.



Constructor injection was used throughout the application. Multiple implementations were selected using @Primary and @Qualifier. Bean registration was demonstrated using component annotations and Java configuration.



Singleton and Prototype scopes were verified using object identity comparisons. Bean initialization and destruction were demonstrated through @PostConstruct and @PreDestroy.



The application executed successfully with Maven BUILD SUCCESS.
