# RevTalent Performance Evaluation Service

The **Performance Service** facilitates review cycles, peer/manager evaluations, goals management, and skill rating scoring using a flexible, document-based MongoDB storage solution in the **RevTalent** microservices ecosystem.

---

## 🔄 Appraisal & Evaluation Workflow

The performance appraisal process utilizes synchronous inter-service communication via Feign Clients and document updates in MongoDB:

```mermaid
sequenceDiagram
    autonumber
    actor Reviewer as Manager/Reviewer
    participant Service as Performance Service
    participant Registry as Employee Service (via Feign)
    participant Mongo as MongoDB
    actor Employee

    Reviewer->>Service: Create Performance Review (EmployeeId, ReviewerId, Ratings)
    activate Service
    Service->>Registry: Fetch Employee Name (getEmployeeById)
    Registry-->>Service: Return EmployeeName
    Service->>Registry: Fetch Reviewer Name (getEmployeeById)
    Registry-->>Service: Return ReviewerName
    
    Note over Service: Calculates overallRating<br/>(Average of non-zero skills scores)
    
    Service->>Mongo: Save Review (Status: SUBMITTED)
    deactivate Service
    
    Reviewer->>Service: Update Appraisal Comments
    Service->>Mongo: Recalculate Average & Save

    Employee->>Service: Acknowledge Completed Review
    Service->>Mongo: Save Review (Status: ACKNOWLEDGED)
```

### 1. Creation of Review (Appraisal Initiation)
- The reviewer (manager) creates an appraisal form containing the employee's ID, reviewer's ID, and scores for various professional dimensions (Technical Skills, Communication, Teamwork, Problem Solving, Leadership, and Punctuality).
- The service calls the **Employee Service** via an OpenFeign client interface to retrieve the names of the employee and reviewer.
- It calculates the `overallRating` based on the average of all non-zero skill scores, sets the status to `SUBMITTED`, and commits the document to the database.

### 2. Rating & Comments Updates
- Reviewers can update individual score attributes or write detailed textual feedback (e.g. `strengths`, `improvements`, `goals`, and `managerComments`).
- On update, the service dynamically recalculates the average score.

### 3. Employee Acknowledgment
- The employee views their completed appraisal sheet and acknowledges it, which sets the status to `ACKNOWLEDGED`.

---

## 🛠️ Dependencies Added

The following packages are declared in this service's `pom.xml`:

- **Spring Cloud OpenFeign** (`spring-cloud-starter-openfeign`): Declares synchronous HTTP clients (`EmployeeClient`) to communicate directly with downstream services like the Employee Service.
- **Spring Data MongoDB** (`spring-boot-starter-data-mongodb`): Configures and maps Java models into document-based collections in MongoDB.
- **Spring Boot Security & JJWT**: Configures JWT filters to extract authenticated user tokens at the gateway context.
- **Spring Boot Web** (`spring-boot-starter-web`): Exposes controllers for appraisal API mapping.
- **Netflix Eureka Client** (`spring-cloud-starter-netflix-eureka-client`): Registers with Eureka Discovery registry.
- **Spring Cloud Config Client** (`spring-cloud-starter-config`): Pulls active MongoDB parameters from the config server.
- **Lombok** (`lombok`): Generates boilerplate fields (getters, setters, constructors).
- **Jacoco Testing Quality Gate** (`jacoco-maven-plugin`): Monitors unit testing coverage.
