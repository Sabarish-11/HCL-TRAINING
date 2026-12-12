\# Day 25 - Kanban Spring Bean Architecture Plan



**Project:** JFS-28 Kanban Application

**Module:** Auth Service

**Java Version:** 21

**Framework:** Spring Boot



\## 1. Objective



The objective of this document is to identify the Spring-managed beans required by the existing Kanban Auth Service and plan their dependency injection.



This exercise applies the following Spring Core concepts:



\- Inversion of Control (IoC)

\- Dependency Injection (DI)

\- Spring Beans

\- Constructor Injection

\- Component Annotations

\- @Configuration and @Bean

\- @Primary and @Qualifier

\- Singleton and Prototype Scopes

\- Bean Lifecycle



This document describes existing implementations and proposed future bean registrations separately. No existing application code is modified.



\## 2. Existing Project Structure



```text

auth-service/

└── src/main/java/auth\_service/

&#x20;   ├── AuthServiceApplication.java

&#x20;   ├── entity/

&#x20;   │   ├── AppUser.java

&#x20;   │   └── BaseEntity.java

&#x20;   ├── exception/

&#x20;   │   ├── DuplicateUserException.java

&#x20;   │   └── InvalidUserStateException.java

&#x20;   ├── repository/

&#x20;   │   ├── CrudRepository.java

&#x20;   │   ├── AppUserRepository.java

&#x20;   │   ├── InMemoryRepository.java

&#x20;   │   └── CsvUserLoader.java

&#x20;   ├── role/

&#x20;   │   ├── Role.java

&#x20;   │   ├── AdminRole.java

&#x20;   │   └── UserRole.java

&#x20;   ├── service/

&#x20;   │   ├── AppUserService.java

&#x20;   │   ├── CollectionService.java

&#x20;   │   └── MapService.java

&#x20;   └── strategy/

&#x20;       ├── Strategy.java

&#x20;       ├── AdminStrategy.java

&#x20;       └── DefaultStrategy.java

```



\## 3. Existing Spring Beans



The following components are already integrated with Spring.



| Class | Annotation or mechanism | Responsibility |

|---|---|---|

| AuthServiceApplication | @SpringBootApplication | Starts the Spring Boot application |

| AppUserService | @Service | Handles user registration and activation |

| CollectionService | @Service | Manages users using List, Set and Queue |

| MapService | @Service | Provides user lookup and reporting |

| AppUserRepository | Spring Data JPA | Handles persistent user data access |



\### AppUserService



AppUserService already uses constructor injection.



```java

@Service

public class AppUserService {



&#x20;   private final AppUserRepository userRepository;



&#x20;   public AppUserService(AppUserRepository userRepository) {

&#x20;       this.userRepository = userRepository;

&#x20;   }

}

```



Spring automatically supplies the AppUserRepository dependency.



\### CollectionService



CollectionService is a Spring-managed service using in-memory collections.



It maintains:

\- List of users.

\- Set of usernames.

\- Queue of users waiting for activation.



It currently has no external dependencies.



\### MapService



MapService is a Spring-managed service that uses a Map for username lookup and reporting.



It currently has no external dependencies.



\## 4. Repository Bean Plan



| Component | Current status | Responsibility |

|---|---|---|

| AppUserRepository | Spring Data JPA repository | Database operations |

| CrudRepository | Generic interface | Defines CRUD operations |

| InMemoryRepository | Plain Java class | In-memory data storage |

| CsvUserLoader | Plain Java class | Loads users from CSV data |



\### AppUserRepository



AppUserRepository extends JpaRepository.



Spring Data JPA automatically provides its repository implementation.



It is injected into AppUserService through constructor injection.



\### InMemoryRepository



InMemoryRepository is a generic repository implementation.



It currently requires a Function to extract entity identifiers.



It can be registered explicitly using @Bean if the application needs a Spring-managed in-memory repository.



It should remain separate from the persistent JPA repository because they serve different storage purposes.



\### CsvUserLoader



CsvUserLoader currently receives an InMemoryRepository through its loadUsers method.



It can be registered as a Spring component in a future implementation if CSV loading becomes a Spring-managed application responsibility.



\## 5. Strategy Bean Plan



The existing strategy interface is:



```java

public interface Strategy {

&#x20;   String execute();

}

```



It has two implementations:



\- AdminStrategy

\- DefaultStrategy



Both are currently ordinary Java classes without Spring component annotations.



\### Proposed Spring Bean Registration



AdminStrategy:



```java

@Component("adminStrategy")

public class AdminStrategy implements Strategy {

&#x20;   // Existing implementation remains unchanged.

}

```



DefaultStrategy:



```java

@Component("defaultStrategy")

public class DefaultStrategy implements Strategy {

&#x20;   // Existing implementation remains unchanged.

}

```



These annotations are proposed changes, not currently implemented features.



\### Strategy Injection Using Qualifier



When a service needs both strategy implementations, constructor injection can be used:



```java

@Service

public class StrategyExecutor {



&#x20;   private final Strategy adminStrategy;

&#x20;   private final Strategy defaultStrategy;



&#x20;   public StrategyExecutor(

&#x20;           @Qualifier("adminStrategy") Strategy adminStrategy,

&#x20;           @Qualifier("defaultStrategy") Strategy defaultStrategy) {



&#x20;       this.adminStrategy = adminStrategy;

&#x20;       this.defaultStrategy = defaultStrategy;

&#x20;   }

}

```



StrategyExecutor is an illustrative future component and does not currently exist in the project.



@Primary can be applied to DefaultStrategy only if the application requires it to be the default implementation.



@Qualifier is used when a particular strategy must be selected explicitly.



\## 6. Constructor Dependency Injection Plan



Constructor injection is the preferred dependency injection method for required dependencies.



| Component | Dependency | Injection method |

|---|---|---|

| AppUserService | AppUserRepository | Existing constructor injection |

| StrategyExecutor | AdminStrategy | Constructor with @Qualifier |

| StrategyExecutor | DefaultStrategy | Constructor with @Qualifier |

| CsvUserLoader | In-memory repository, if made managed | Proposed constructor injection |



Benefits of constructor injection:



1\. Required dependencies are explicit.

2\. Fields can be declared final.

3\. Objects cannot be created without their required dependencies.

4\. Unit testing becomes easier.

5\. It encourages loose coupling.



Field injection will not be used for required dependencies.



\## 7. IoC Container and ApplicationContext



AuthServiceApplication uses @SpringBootApplication.



Spring Boot starts the application through:



```java

SpringApplication.run(AuthServiceApplication.class, args);

```



The Spring IoC container is responsible for:



\- Creating Spring beans.

\- Managing their dependencies.

\- Configuring beans.

\- Managing bean scopes.

\- Executing bean lifecycle callbacks.



ApplicationContext provides the main application-level Spring container functionality.



\## 8. Spring Component Annotations



| Annotation | Purpose |

|---|---|

| @Component | Registers a general Spring-managed component |

| @Service | Identifies a business logic component |

| @Repository | Identifies a data-access component |

| @Configuration | Declares Java-based configuration |

| @Bean | Explicitly registers an object as a bean |

| @Primary | Selects the preferred bean when multiple candidates exist |

| @Qualifier | Explicitly selects a particular bean |

| @Scope | Defines a bean scope |



The annotations will be used according to the responsibility of each component.



\## 9. Bean Scope Plan



Spring uses Singleton as its default bean scope.



\### Singleton Scope



One instance is maintained per bean definition in a Spring container.



Recommended for:



\- AppUserService

\- CollectionService

\- MapService

\- AppUserRepository

\- Stateless strategy implementations



CollectionService and MapService maintain mutable in-memory data. Their shared state must be considered when handling concurrent requests.



\### Prototype Scope



Prototype creates a new bean instance whenever the container is asked for that bean.



It is appropriate for objects that genuinely require independent instances.



It is not necessary for the current services and repositories.



Singleton and Prototype behavior has already been demonstrated in the separate Day 25 NotificationLab project.



\## 10. Bean Lifecycle



The main bean lifecycle stages are:



1\. Bean instantiation.

2\. Dependency injection.

3\. Bean initialization.

4\. Bean usage.

5\. Bean destruction.



\### @PostConstruct



Executes initialization logic after dependency injection.



\### @PreDestroy



Executes cleanup logic before Spring destroys a managed bean.



These callbacks should be introduced into Kanban components when actual initialization or cleanup operations are necessary.



Prototype beans do not receive automatic Spring-managed destruction callbacks.



\## 11. Classes That Remain Ordinary Java Objects



Not every Java class needs to be a Spring bean.



| Class | Reason |

|---|---|

| AppUser | JPA entity |

| BaseEntity | Base entity class |

| Role | Domain abstraction |

| AdminRole | Domain role implementation |

| UserRole | Domain role implementation |

| DuplicateUserException | Custom exception |

| InvalidUserStateException | Custom exception |

| CrudRepository | Generic interface |

| Strategy | Strategy interface |



Entities are managed through JPA, while exceptions and ordinary domain objects do not require Spring component registration simply because they exist.



\## 12. Proposed Dependency Architecture



```text

&#x20;             Spring ApplicationContext

&#x20;                        |

&#x20;               AuthServiceApplication

&#x20;                        |

&#x20;             -----------------------

&#x20;             |                     |

&#x20;        Service Layer         Strategy Beans

&#x20;             |                     |

&#x20;        AppUserService          Strategy

&#x20;             |                /          \\

&#x20;             |          AdminStrategy  DefaultStrategy

&#x20;             |

&#x20;       AppUserRepository

&#x20;             |

&#x20;        Spring Data JPA

&#x20;             |

&#x20;         PostgreSQL





&#x20;       Other Existing Services



&#x20;       CollectionService

&#x20;       MapService

```



The diagram distinguishes existing application components from proposed strategy bean registration.



\## 13. Implementation Status



| Feature | Status |

|---|---|

| Spring Boot application | Implemented |

| @Service annotations | Implemented |

| AppUserService constructor injection | Implemented |

| Spring Data JPA repository | Implemented |

| CollectionService | Implemented |

| MapService | Implemented |

| Strategy interface | Implemented |

| Strategy implementations | Implemented as plain Java classes |

| Strategy Spring bean registration | Proposed |

| @Qualifier-based strategy injection | Proposed |

| Custom InMemoryRepository bean | Optional proposal |

| Singleton and Prototype demonstration | Completed in NotificationLab |

| Bean lifecycle demonstration | Completed in NotificationLab |



\## 14. Conclusion



The Kanban Auth Service already uses Spring IoC, service components, Spring Data JPA and constructor-based dependency injection.



The Day 25 architecture planning exercise identifies existing Spring beans, proposed strategy registrations, repository integration options and suitable bean scopes.



The plan promotes constructor injection, separation of responsibilities and maintainable Spring application architecture.



No existing Kanban application functionality is modified by this document.
