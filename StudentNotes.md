# Student Notes: LGVT Voting Service

This document provides a detailed explanation of the LGVT Voting Service project, designed for students who are new to Spring Boot and microservices development. The project is a backend service that handles voting operations for local government elections.

---

## Table of Contents

1. [Project Overview](#project-overview)
2. [Technology Stack](#technology-stack)
3. [Project Structure](#project-structure)
4. [Understanding Spring Boot](#understanding-spring-boot)
5. [The Main Application Entry Point](#the-main-application-entry-point)
6. [Entity Classes (Database Models)](#entity-classes-database-models)
7. [Repository Layer (Data Access Object - DAO)](#repository-layer-data-access-object---dao)
8. [Service Layer (Business Logic)](#service-layer-business-logic)
9. [Controller Layer (REST API Endpoints)](#controller-layer-rest-api-endpoints)
10. [Security Configuration and JWT Authentication](#security-configuration-and-jwt-authentication)
11. [Feign Clients (Inter-Service Communication)](#feign-clients-inter-service-communication)
12. [Data Transfer Objects (DTOs)](#data-transfer-objects-dtos)
13. [Application Configuration](#application-configuration)
14. [Docker and Containerization](#docker-and-containerization)
15. [Key Concepts Summary](#key-concepts-summary)

---

## Project Overview

The LGVT Voting Service is a microservice that manages voting operations for local government elections in Bhutan. It handles:

- Election management (creating, updating, retrieving elections)
- Vote casting and recording
- Vote counting and demographics analysis
- Electronic Voting Machine (EVM) vote processing

The service is part of a larger microservices architecture where different services communicate with each other using Feign clients and service discovery (Eureka).

---

## Technology Stack

### Core Technologies

| Technology | Purpose |
|------------|---------|
| Java 21 | Programming language |
| Spring Boot 3.3.5 | Application framework |
| Spring Data JPA | Database operations |
| Spring Security | Authentication and authorization |
| PostgreSQL | Database |
| Maven | Build and dependency management |
| Docker | Containerization |

### Key Dependencies Explained

**Spring Boot Starter Web**: Provides everything needed to build web applications, including embedded Tomcat server and REST API support.

**Spring Boot Starter Data JPA**: Simplifies database operations by providing an abstraction layer over JDBC. JPA (Java Persistence API) allows you to work with databases using Java objects instead of writing SQL queries manually.

**Spring Boot Starter Security**: Adds authentication and authorization capabilities to protect your API endpoints.

**Lombok**: A library that reduces boilerplate code by automatically generating getters, setters, constructors, and other common methods using annotations.

**JJWT (Java JWT)**: A library for creating and validating JSON Web Tokens, used for authentication.

**Spring Cloud OpenFeign**: Enables easy HTTP communication between microservices using declarative REST clients.

**Spring Cloud Netflix Eureka Client**: Allows this service to register with a service discovery server and discover other services.

---

## Project Structure

```
voting-service/
├── src/
│   ├── main/
│   │   ├── java/com/lgvt/voting_service/
│   │   │   ├── VotingServiceApplication.java    # Entry point
│   │   │   ├── client/                          # Feign clients
│   │   │   ├── controller/                      # REST controllers
│   │   │   ├── dao/                             # Data access (repositories)
│   │   │   ├── dto/                             # Data transfer objects
│   │   │   ├── entity/                          # Database entities
│   │   │   ├── security/                        # Security configuration
│   │   │   └── service/                         # Business logic
│   │   └── resources/
│   │       └── application.properties           # Configuration
│   └── test/                                    # Test files
├── pom.xml                                      # Maven configuration
└── Dockerfile                                   # Docker build instructions
```

This structure follows the standard layered architecture pattern:
- **Controllers** receive HTTP requests
- **Services** contain business logic
- **Repositories** handle database operations
- **Entities** represent database tables

---

## Understanding Spring Boot

Spring Boot is a framework that simplifies the development of Java applications. It provides:

1. **Auto-configuration**: Automatically configures your application based on the dependencies you add
2. **Embedded Server**: Runs your application without needing a separate web server
3. **Dependency Injection**: Manages object creation and dependencies automatically
4. **Convention over Configuration**: Provides sensible defaults so you write less configuration code

### Dependency Injection

Dependency Injection (DI) is a core concept in Spring. Instead of creating objects manually, Spring creates and manages them for you. This is done using annotations:

- `@Component`: Marks a class as a Spring-managed component
- `@Service`: A specialized `@Component` for business logic
- `@Repository`: A specialized `@Component` for database access
- `@Controller`/`@RestController`: A specialized `@Component` for handling HTTP requests
- `@Autowired`: Tells Spring to inject a dependency automatically

---

## The Main Application Entry Point

```java
package com.lgvt.voting_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class VotingServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(VotingServiceApplication.class, args);
    }
}
```

### Explanation

**`@SpringBootApplication`**: This is a convenience annotation that combines three annotations:
- `@Configuration`: Indicates this class contains configuration
- `@EnableAutoConfiguration`: Tells Spring Boot to automatically configure the application
- `@ComponentScan`: Tells Spring to scan for components in the current package and its sub-packages

**`@EnableFeignClients`**: Enables Feign client functionality, allowing this service to communicate with other microservices.

**`SpringApplication.run()`**: This method starts the Spring Boot application. It:
1. Creates the Spring application context
2. Registers all beans (components, services, etc.)
3. Starts the embedded web server
4. Makes the application ready to receive requests

---

## Entity Classes (Database Models)

Entities are Java classes that represent database tables. Each instance of an entity corresponds to a row in the table.

### Vote Entity

```java
package com.lgvt.voting_service.entity;

import java.time.LocalDateTime;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "vote")
public class Vote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int voteId;

    private int electionId;
    private int candidateId;
    private int voterId;
    private int ballotId;
    private String dzongkhag;
    private String gewog;
    private String name;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Enumerated(EnumType.STRING)
    private CandidateType candidateType;

    public enum CandidateType {
        GUP,
        MANGMI,
        TSHOGPA,
        THROMPON
    }
}
```

### Annotation Breakdown

**`@Data`** (Lombok): Automatically generates:
- Getters for all fields
- Setters for all fields
- `toString()` method
- `equals()` and `hashCode()` methods
- A constructor for all required fields

**`@Entity`**: Marks this class as a JPA entity that maps to a database table.

**`@Table(name = "vote")`**: Specifies the table name in the database. If omitted, the table name defaults to the class name.

**`@Id`**: Marks the primary key field of the entity.

**`@GeneratedValue(strategy = GenerationType.IDENTITY)`**: Tells the database to auto-generate the ID value. `IDENTITY` strategy uses the database's auto-increment feature.

**`@Enumerated(EnumType.STRING)`**: Stores the enum value as a string in the database (e.g., "GUP" instead of 0).

### Election Entity

```java
@Data
@Entity
@Table(name = "election")
public class Election {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int electionId;

    private String name;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer year;

    @Enumerated(EnumType.STRING)
    private Status status;

    private int userId;

    public enum Status {
        COMPLETED,
        ACTIVE,
        SCHEDULED
    }
}
```

This entity tracks elections with their status (COMPLETED, ACTIVE, or SCHEDULED) and the date range during which voting is allowed.

### EVMVotes Entity

```java
@Entity
@Data
@Table(name = "evm_vote")
public class EVMVotes {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private int electionId;
    private int candidateId;
    private String dzongkhag;
    private String gewog;
    private String name;
    private int evmVotes;
    private String position;
}
```

This entity stores aggregated vote counts from Electronic Voting Machines. Unlike the `Vote` entity (which stores one row per vote), this stores total vote counts per candidate from EVMs.

---

## Repository Layer (Data Access Object - DAO)

Repositories are interfaces that provide methods to interact with the database. Spring Data JPA automatically implements these interfaces at runtime.

### VoteRepository

```java
package com.lgvt.voting_service.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import com.lgvt.voting_service.entity.Vote;
import java.util.List;

public interface VoteRepository extends JpaRepository<Vote, Integer> {
    List<Vote> findByCandidateId(int candidateId);
    List<Vote> findByElectionId(int electionId);
    List<Vote> findByVoterId(int voterId);
    int countByCandidateId(int candidateId);
    boolean existsByElectionIdAndVoterIdAndCandidateType(
        int electionId, int voterId, Vote.CandidateType candidateType);
    boolean existsByVoterId(int voterId);
}
```

### Understanding JpaRepository

`JpaRepository<Vote, Integer>` extends Spring Data JPA's base repository:
- `Vote`: The entity type this repository manages
- `Integer`: The type of the entity's ID field

By extending `JpaRepository`, you automatically get these methods without writing any code:
- `save(entity)`: Insert or update an entity
- `findById(id)`: Find an entity by its ID
- `findAll()`: Get all entities
- `deleteById(id)`: Delete an entity by ID
- `count()`: Count total entities
- And many more

### Query Methods

Spring Data JPA can generate database queries from method names:

| Method Name | Generated SQL |
|-------------|---------------|
| `findByCandidateId(int candidateId)` | `SELECT * FROM vote WHERE candidate_id = ?` |
| `findByElectionId(int electionId)` | `SELECT * FROM vote WHERE election_id = ?` |
| `countByCandidateId(int candidateId)` | `SELECT COUNT(*) FROM vote WHERE candidate_id = ?` |
| `existsByVoterId(int voterId)` | `SELECT CASE WHEN COUNT(*) > 0 THEN true ELSE false END FROM vote WHERE voter_id = ?` |

### Custom Queries with @Query

For complex queries, you can use the `@Query` annotation:

```java
public interface DemographicsRepository extends JpaRepository<Vote, Integer> {

    @Query(value = """
        SELECT
            res.candidate_id,
            res.candidate_type,
            res.name,
            res.dzongkhag,
            res.gewog,
            SUM(res.ballot_votes),
            SUM(res.evm_votes),
            SUM(res.ballot_votes + res.evm_votes)
        FROM (
            SELECT
                v.candidate_id,
                CAST(v.candidate_type AS text) AS candidate_type,
                v.name,
                v.dzongkhag,
                v.gewog,
                1 AS ballot_votes,
                0 AS evm_votes
            FROM vote v
            WHERE v.election_id = :electionId
              AND v.dzongkhag = :dzongkhag
              AND v.gewog = :gewog

            UNION ALL

            SELECT
                e.candidate_id,
                e.position AS candidate_type,
                e.name,
                e.dzongkhag,
                e.gewog,
                0 AS ballot_votes,
                e.evm_votes AS evm_votes
            FROM evm_vote e
            WHERE e.election_id = :electionId
              AND e.dzongkhag = :dzongkhag
              AND e.gewog = :gewog
        ) res
        GROUP BY res.candidate_id, res.candidate_type, res.name, res.dzongkhag, res.gewog
        """, nativeQuery = true)
    List<Object[]> getCandidateVoteResults(
        @Param("electionId") int electionId,
        @Param("dzongkhag") String dzongkhag,
        @Param("gewog") String gewog);
}
```

**`nativeQuery = true`**: Uses raw SQL instead of JPQL (Java Persistence Query Language).

**`@Param`**: Binds method parameters to named parameters in the query (`:electionId`, `:dzongkhag`, `:gewog`).

This query combines ballot votes and EVM votes to get total vote counts per candidate, grouped by location.

---

## Service Layer (Business Logic)

Services contain the business logic of your application. They sit between controllers and repositories.

### VoteService

```java
package com.lgvt.voting_service.service;

import com.lgvt.voting_service.entity.Vote;
import com.lgvt.voting_service.entity.Vote.CandidateType;
import com.lgvt.voting_service.client.BallotClient;
import com.lgvt.voting_service.client.CandidateClient;
import com.lgvt.voting_service.client.UserClient;
import com.lgvt.voting_service.dao.VoteRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class VoteService {

    private final VoteRepository voteRepository;
    private final CandidateClient candidateClient;
    private final BallotClient ballotClient;
    private final UserClient userClient;

    public VoteService(VoteRepository voteRepository, 
                       CandidateClient candidateClient, 
                       BallotClient ballotClient,
                       UserClient userClient) {
        this.voteRepository = voteRepository;
        this.candidateClient = candidateClient;
        this.ballotClient = ballotClient;
        this.userClient = userClient;
    }

    public List<Vote> castVotes(
            int electionId,
            int voterId,
            Integer ballotId,
            Map<String, Map<String, Object>> votesJson) {

        List<Vote> saved = new ArrayList<>();

        votesJson.forEach((typeStr, candidateInfo) -> {
            CandidateType type = CandidateType.valueOf(typeStr);
            int candidateId = ((Number) candidateInfo.get("candidateId")).intValue();
            String dzongkhag = (String) candidateInfo.get("dzongkhag");
            String gewog = (String) candidateInfo.get("gewog");
            String name = (String) candidateInfo.get("name");

            // Check for duplicate votes
            if (voteRepository.existsByElectionIdAndVoterIdAndCandidateType(
                    electionId, voterId, type)) {
                return; // Skip duplicate
            }

            Vote vote = new Vote();
            vote.setElectionId(electionId);
            vote.setCandidateId(candidateId);
            vote.setVoterId(voterId);
            vote.setBallotId(ballotId == null ? 0 : ballotId);
            vote.setCandidateType(type);
            vote.setDzongkhag(dzongkhag);
            vote.setGewog(gewog);
            vote.setName(name);
            vote.setCreatedAt(LocalDateTime.now());

            saved.add(voteRepository.save(vote));
        });

        return saved;
    }

    public List<Vote> getAllVotes() {
        return voteRepository.findAll();
    }

    public Optional<Vote> getVoteById(int voteId) {
        return voteRepository.findById(voteId);
    }

    public void deleteVote(int voteId) {
        voteRepository.deleteById(voteId);
    }

    public List<Vote> getVotesByCandidateId(int candidateId) {
        return voteRepository.findByCandidateId(candidateId);
    }

    public int getVoteCountByCandidateId(int candidateId) {
        return voteRepository.countByCandidateId(candidateId);
    }

    public boolean existsByVoterId(int voterId) {
        return voteRepository.existsByVoterId(voterId);
    }
}
```

### Key Concepts in Services

**`@Service`**: Marks this class as a service component. Spring will create and manage an instance of this class.

**Constructor Injection**: Dependencies (VoteRepository, clients) are passed through the constructor. This is the preferred way to inject dependencies because:
- It makes dependencies explicit
- It makes testing easier
- It ensures all dependencies are provided when the object is created

**Business Logic**: The `castVotes` method demonstrates business logic:
1. Iterates through the votes JSON
2. Checks if the voter has already voted for this candidate type
3. Creates and saves the vote if valid
4. Returns the list of saved votes

### ElectionService

```java
@Service
public class ElectionService {

    private final ElectionRepository electionRepository;
    private final UserClient userClient;

    public ElectionService(ElectionRepository electionRepository, UserClient userClient) {
        this.electionRepository = electionRepository;
        this.userClient = userClient;
    }

    public Optional<Election> getActiveElection() {
        return electionRepository.findByStatus(Election.Status.ACTIVE);
    }

    public Election createElection(Election election) {
        boolean isUserExists = userClient.isUserExists(election.getUserId());
        if (!isUserExists) {
            throw new RuntimeException("User not found");
        }

        election.setCreatedAt(java.time.LocalDateTime.now());
        election.setUpdatedAt(java.time.LocalDateTime.now());
        return electionRepository.save(election);
    }

    public Election updateElection(int id, Election updatedElection) {
        return electionRepository.findById(id)
            .map(election -> {
                election.setName(updatedElection.getName());
                election.setStartDate(updatedElection.getStartDate());
                election.setEndDate(updatedElection.getEndDate());
                election.setStatus(updatedElection.getStatus());
                election.setUpdatedAt(java.time.LocalDateTime.now());
                return electionRepository.save(election);
            })
            .orElseThrow(() -> new RuntimeException("Election not found"));
    }
}
```

This service demonstrates:
- **Inter-service communication**: Uses `userClient` to verify a user exists before creating an election
- **Optional handling**: Uses `map()` and `orElseThrow()` to handle cases where an election might not exist

---

## Controller Layer (REST API Endpoints)

Controllers handle incoming HTTP requests and return responses. They define the API endpoints of your application.

### VoteController

```java
package com.lgvt.voting_service.controller;

import com.lgvt.voting_service.entity.Vote;
import com.lgvt.voting_service.service.VoteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/voting/vote")
public class VoteController {

    private final VoteService voteService;

    public VoteController(VoteService voteService) {
        this.voteService = voteService;
    }

    @PostMapping("/cast")
    public ResponseEntity<List<Vote>> castVotes(
            @RequestParam int electionId,
            @RequestParam int voterId,
            @RequestParam(required = false) Integer ballotId,
            @RequestBody Map<String, Map<String, Object>> votesJson
    ) {
        List<Vote> saved = voteService.castVotes(electionId, voterId, ballotId, votesJson);
        return ResponseEntity.ok(saved);
    }

    @GetMapping
    public ResponseEntity<List<Vote>> getAllVotes() {
        return ResponseEntity.ok(voteService.getAllVotes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Vote> getVoteById(@PathVariable int id) {
        return voteService.getVoteById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVote(@PathVariable int id) {
        voteService.deleteVote(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count/candidate/{id}")
    public ResponseEntity<Integer> getVoteCountByCandidate(@PathVariable int id) {
        int count = voteService.getVoteCountByCandidateId(id);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/exists/voter/{voterId}")
    public ResponseEntity<Boolean> existsByVoterId(@PathVariable int voterId) {
        boolean exists = voteService.existsByVoterId(voterId);
        return ResponseEntity.ok(exists);
    }
}
```

### Controller Annotations Explained

**`@RestController`**: Combines `@Controller` and `@ResponseBody`. It tells Spring that:
- This class handles HTTP requests
- Return values should be written directly to the HTTP response body (usually as JSON)

**`@RequestMapping("/api/voting/vote")`**: Sets the base URL path for all endpoints in this controller. All methods will be accessible under `/api/voting/vote/...`

**HTTP Method Annotations**:
- `@GetMapping`: Handles HTTP GET requests (used for retrieving data)
- `@PostMapping`: Handles HTTP POST requests (used for creating data)
- `@PutMapping`: Handles HTTP PUT requests (used for updating data)
- `@DeleteMapping`: Handles HTTP DELETE requests (used for deleting data)

**Parameter Annotations**:
- `@RequestParam`: Extracts query parameters from the URL (e.g., `/api/vote/cast?electionId=1&voterId=5`)
- `@PathVariable`: Extracts values from the URL path (e.g., `/api/vote/123` where 123 is the ID)
- `@RequestBody`: Deserializes the request body (usually JSON) into a Java object

**`ResponseEntity`**: A class that represents the entire HTTP response, including:
- Status code (200 OK, 404 Not Found, 204 No Content, etc.)
- Headers
- Body

### Example API Calls

Here are some example API calls you could make to this controller:

```
GET /api/voting/vote
Returns: List of all votes

GET /api/voting/vote/5
Returns: Vote with ID 5, or 404 if not found

POST /api/voting/vote/cast?electionId=1&voterId=10&ballotId=100
Body: {"GUP": {"candidateId": 1, "dzongkhag": "Thimphu", "gewog": "Kawang", "name": "Candidate A"}}
Returns: List of saved votes

DELETE /api/voting/vote/5
Returns: 204 No Content

GET /api/voting/vote/count/candidate/3
Returns: Number of votes for candidate ID 3

GET /api/voting/vote/exists/voter/10
Returns: true or false
```

### ElectionController

```java
@RestController
@RequestMapping("/api/voting")
public class ElectionController {

    private final ElectionService electionService;

    public ElectionController(ElectionService electionService) {
        this.electionService = electionService;
    }

    @GetMapping("/active")
    public ResponseEntity<Election> getActiveElection() {
        return electionService.getActiveElection()
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/create")
    public ResponseEntity<Election> createElection(@RequestBody Election election) {
        return ResponseEntity.ok(electionService.createElection(election));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Election> updateElection(
            @PathVariable int id, 
            @RequestBody Election election) {
        return ResponseEntity.ok(electionService.updateElection(id, election));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteElection(@PathVariable int id) {
        electionService.deleteElection(id);
        return ResponseEntity.noContent().build();
    }
}
```

---

## Security Configuration and JWT Authentication

This application uses JSON Web Tokens (JWT) for authentication and Spring Security for authorization.

### What is JWT?

JWT (JSON Web Token) is a compact, URL-safe token format used for authentication. A JWT contains three parts:

1. **Header**: Contains the token type and signing algorithm
2. **Payload**: Contains claims (user information, roles, expiration time)
3. **Signature**: Verifies the token has not been tampered with

Example JWT structure:
```
eyJhbGciOiJIUzI1NiJ9.eyJyb2xlcyI6WyJVU0VSIl0sInN1YiI6ImpvaG4iLCJpYXQiOjE2OTk5OTk5OTksImV4cCI6MTcwMDAwMDAwMH0.abc123signature
```

### JwtService

```java
package com.lgvt.voting_service.service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.crypto.SecretKey;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
    private String secretKey = "thisismysecret19897donottouctouchit8329373743hhdjssmma89202";

    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", userDetails.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .collect(Collectors.toList()));

        return Jwts.builder()
            .claims().add(claims)
            .subject(userDetails.getUsername())
            .issuedAt(new Date(System.currentTimeMillis()))
            .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 30))
            .and()
            .signWith(getKey())
            .compact();
    }

    private SecretKey getKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String extractUserName(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimResolver) {
        final Claims claims = extractAllClaims(token);
        return claimResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
            .verifyWith(getKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        final String userName = extractUserName(token);
        return (userName.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public List<String> extractRoles(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("roles", List.class);
    }
}
```

### JwtService Methods Explained

**`generateToken()`**: Creates a new JWT containing:
- User roles (from Spring Security's UserDetails)
- Username as the subject
- Issue time and expiration time (30 hours from now)
- Signature using the secret key

**`extractUserName()`**: Retrieves the username from the token's subject claim.

**`extractRoles()`**: Retrieves the list of roles stored in the token.

**`validateToken()`**: Checks if a token is valid by:
1. Comparing the username in the token with the provided UserDetails
2. Checking if the token has expired

**`getKey()`**: Converts the Base64-encoded secret key into a SecretKey object for signing/verification.

### JwtFilter

```java
@Component
public class JwtFilter extends OncePerRequestFilter {
    @Autowired
    private JwtService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response, 
                                    FilterChain filterChain)
            throws ServletException, IOException {
        
        String authHeader = request.getHeader("Authorization");
        String token = null;
        String userName = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
            userName = jwtService.extractUserName(token);
        }

        if (userName != null && 
            SecurityContextHolder.getContext().getAuthentication() == null) {
            
            List<String> roles = jwtService.extractRoles(token);
            List<GrantedAuthority> authorities = roles.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());

            UsernamePasswordAuthenticationToken authToken = 
                new UsernamePasswordAuthenticationToken(userName, null, authorities);

            authToken.setDetails(
                new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authToken);
        }

        filterChain.doFilter(request, response);
    }
}
```

### How the JWT Filter Works

1. **Extract Token**: Checks if the request has an `Authorization` header with a `Bearer` token
2. **Extract Username**: Uses JwtService to get the username from the token
3. **Set Authentication**: If valid, creates an authentication token with the user's roles and sets it in Spring Security's context
4. **Continue Chain**: Passes the request to the next filter in the chain

### SecurityConfig

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private JwtFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/api/voting/update/{id}",
                    "/api/voting/create",
                    "/api/voting/delete/{id}", 
                    "/api/voting/get/{id}", 
                    "/api/voting/get/all")
                .hasAuthority("SUPER_ADMIN")
                .requestMatchers(
                    "/api/voting/active", 
                    "/api/voting/exists/{id}", 
                    "/api/voting/vote/**", 
                    "/api/voting/vote",
                    "/api/voting/evm-votes/**", 
                    "/api/voting/demographics/**")
                .permitAll()
                .anyRequest().authenticated());
        
        http.addFilterBefore(jwtAuthenticationFilter,
            AnonymousAuthenticationFilter.class);
        
        return http.build();
    }
}
```

### Security Rules Explained

| Endpoint Pattern | Access Rule |
|-----------------|-------------|
| `/api/voting/create`, `/api/voting/update/{id}`, `/api/voting/delete/{id}` | Only SUPER_ADMIN |
| `/api/voting/active`, `/api/voting/vote/**` | Public (no authentication) |
| All other endpoints | Authenticated users |

**`csrf().disable()`**: Disables Cross-Site Request Forgery protection. This is common for REST APIs that use tokens instead of cookies.

**`addFilterBefore()`**: Adds the JWT filter before Spring Security's anonymous authentication filter, ensuring JWT authentication happens first.

---

## Feign Clients (Inter-Service Communication)

In a microservices architecture, services need to communicate with each other. Feign is a declarative HTTP client that makes this easy.

### UserClient

```java
package com.lgvt.voting_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "USER-SERVICE")
public interface UserClient {
    @GetMapping("/api/auth/userexists/{id}")
    boolean isUserExists(@PathVariable("id") int id);

    @GetMapping("/api/auth/exists/{id}")
    boolean isVoterExists(@PathVariable("id") int id);
}
```

### How Feign Works

1. **`@FeignClient(name = "USER-SERVICE")`**: Declares this interface as a Feign client. The `name` matches the service name registered in Eureka (service discovery).

2. **Interface Methods**: Each method represents an HTTP request to the remote service:
   - `@GetMapping("/api/auth/userexists/{id}")` becomes a GET request to `http://USER-SERVICE/api/auth/userexists/{id}`
   - The return type (`boolean`) is automatically deserialized from the response

3. **Service Discovery**: Feign uses Eureka to find the actual URL of USER-SERVICE, allowing for:
   - Load balancing across multiple instances
   - Dynamic service location (no hardcoded URLs)

### CandidateClient

```java
@FeignClient(name = "CANDIDATE-SERVICE")
public interface CandidateClient {
    @GetMapping("/api/candidate/exists/{id}")
    boolean isCandidateExists(@PathVariable("id") Long id);
}
```

### BallotClient

```java
@FeignClient(name = "BALLOT-SERVICE")
public interface BallotClient {
    @GetMapping("/api/ballot/exists/{id}")
    boolean isBallotExists(@PathVariable("id") int id);
}
```

### Using Feign Clients in Services

```java
@Service
public class ElectionService {
    private final UserClient userClient;

    public ElectionService(ElectionRepository electionRepository, UserClient userClient) {
        this.userClient = userClient;
    }

    public Election createElection(Election election) {
        // Call the USER-SERVICE to check if user exists
        boolean isUserExists = userClient.isUserExists(election.getUserId());
        if (!isUserExists) {
            throw new RuntimeException("User not found");
        }
        // ... rest of the method
    }
}
```

---

## Data Transfer Objects (DTOs)

DTOs are objects used to transfer data between layers or services. They help decouple your API response from your database entities.

### CandidateVoteDTO

```java
package com.lgvt.voting_service.dto;

public class CandidateVoteDTO {

    private final Integer candidateId;
    private final String position;
    private final String candidateName;
    private final String dzongkhag;
    private final String gewog;
    private final Long ballotVotes;
    private final Long evmVotes;
    private final Long totalVotes;

    public CandidateVoteDTO(Integer candidateId,
                            String position,
                            String candidateName,
                            String dzongkhag,
                            String gewog,
                            Long ballotVotes,
                            Long evmVotes,
                            Long totalVotes) {
        this.candidateId = candidateId;
        this.position = position;
        this.candidateName = candidateName;
        this.dzongkhag = dzongkhag;
        this.gewog = gewog;
        this.ballotVotes = ballotVotes;
        this.evmVotes = evmVotes;
        this.totalVotes = totalVotes;
    }

    // Getters only - immutable object
    public Integer getCandidateId() { return candidateId; }
    public String getPosition() { return position; }
    public String getCandidateName() { return candidateName; }
    public String getDzongkhag() { return dzongkhag; }
    public String getGewog() { return gewog; }
    public Long getBallotVotes() { return ballotVotes; }
    public Long getEvmVotes() { return evmVotes; }
    public Long getTotalVotes() { return totalVotes; }
}
```

### Why Use DTOs?

1. **API Stability**: You can change your database schema without affecting your API
2. **Security**: You control exactly what data is exposed (no accidental exposure of sensitive fields)
3. **Flexibility**: You can combine data from multiple entities into one response
4. **Immutability**: Using `final` fields and only getters makes the object immutable, which is safer

### CandidateVoteProjection (Interface-based Projection)

```java
public interface CandidateVoteProjection {
    Integer getCandidateId();
    String getPosition();
    String getCandidateName();
    String getDzongkhag();
    String getGewog();
    Long getBallotVotes();
    Long getEvmVotes();
    Long getTotalVotes();
}
```

This is a Spring Data JPA projection interface. Instead of returning full entities or Object arrays from queries, Spring can automatically create proxy objects that implement this interface. This provides type safety without creating full DTO classes.

---

## Application Configuration

### application.properties

```properties
# Application name
spring.application.name=voting-service

# Database configuration
spring.datasource.url=jdbc:postgresql://<your-database-host>/<database-name>?sslmode=require
spring.datasource.username=<your-database-username>
spring.datasource.password=<your-database-password>
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA/Hibernate configuration
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Service discovery
spring.cloud.gateway.discovery.locator.enabled=true
eureka.client.serviceUrl.defaultZone=http://lgvt-service-discovery:8761/eureka/

# Server port
server.port=8084

# Logging
logging.level.org.springframework.web=DEBUG
```

### Configuration Properties Explained

**Database Settings**:
- `spring.datasource.url`: JDBC connection string to PostgreSQL database
- `spring.datasource.username/password`: Database credentials
- `spring.datasource.driver-class-name`: The JDBC driver class

**JPA/Hibernate Settings**:
- `spring.jpa.database-platform`: Tells Hibernate which SQL dialect to use
- `spring.jpa.hibernate.ddl-auto=update`: Automatically updates the database schema to match entities (useful for development, not recommended for production)
- `spring.jpa.show-sql=true`: Logs SQL queries to the console
- `spring.jpa.properties.hibernate.format_sql=true`: Formats SQL for readability

**Service Discovery**:
- `eureka.client.serviceUrl.defaultZone`: URL of the Eureka server for service registration and discovery

**Server Settings**:
- `server.port=8084`: The port the application runs on

---

## Docker and Containerization

Docker allows you to package your application with all its dependencies into a standardized unit called a container.

### Dockerfile

```dockerfile
# Use official lightweight JDK 21 base image
FROM eclipse-temurin:21-jre-alpine

# Set the working directory inside the container
WORKDIR /app

# Copy the built JAR file into the container
COPY target/voting-service-0.0.1-SNAPSHOT.jar app.jar

# Expose the application's port
EXPOSE 8084

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### Dockerfile Instructions Explained

**`FROM eclipse-temurin:21-jre-alpine`**: 
- Uses Eclipse Temurin's Java 21 JRE as the base image
- Alpine is a minimal Linux distribution, making the image smaller
- JRE (Java Runtime Environment) is sufficient since we only need to run the application

**`WORKDIR /app`**: 
- Creates and sets `/app` as the working directory
- All subsequent commands run from this directory

**`COPY target/voting-service-0.0.1-SNAPSHOT.jar app.jar`**:
- Copies the compiled JAR file from your local machine into the container
- The JAR must be built with Maven before running Docker build

**`EXPOSE 8084`**:
- Documents that the container listens on port 8084 (matching the server.port in application.properties)
- This does not actually publish the port; you still need `-p` when running the container

**`ENTRYPOINT ["java", "-jar", "app.jar"]`**:
- The command that runs when the container starts
- Runs your Spring Boot application

### DevContainer Configuration

The project includes a devcontainer configuration for VS Code:

```json
{
  "name": "lgvt-voting-service",
  "dockerComposeFile": "./docker-compose.yml",
  "service": "lgvt-voting-service",
  "workspaceFolder": "/workspaces",
  "features": {
    "ghcr.io/devcontainers/features/java:1": {
      "version": "none",
      "installMaven": "true"
    },
    "ghcr.io/devcontainers/features/docker-in-docker:2": {},
    "ghcr.io/devcontainers-extra/features/springboot-sdkman:2": {}
  }
}
```

This configuration:
- Sets up a development environment inside a Docker container
- Installs Java and Maven
- Allows running Docker commands from within the container
- Provides Spring Boot support

### docker-compose.yml

```yaml
version: "3.8"
services:
  lgvt-voting-service:
    image: mcr.microsoft.com/devcontainers/java:1-21-bullseye
    container_name: lgvt-voting-service
    networks:
      - lgvt-network
    volumes:
      - ..:/workspaces:cached
    command: sleep infinity

networks:
  lgvt-network:
    external: true
```

This docker-compose file:
- Uses Microsoft's Java 21 development container image
- Connects to a shared network (`lgvt-network`) for inter-service communication
- Mounts the project directory into the container
- Keeps the container running with `sleep infinity`

---

## Key Concepts Summary

### Layered Architecture

The application follows a layered architecture pattern:

```
Request -> Controller -> Service -> Repository -> Database
                |
                v
           Other Services (via Feign)
```

Each layer has a specific responsibility:
- **Controllers**: Handle HTTP requests and responses
- **Services**: Contain business logic
- **Repositories**: Handle database operations

### Dependency Injection

Spring manages object creation and dependencies:

```java
@Service
public class VoteService {
    private final VoteRepository voteRepository;  // Injected by Spring

    public VoteService(VoteRepository voteRepository) {
        this.voteRepository = voteRepository;
    }
}
```

### RESTful API Design

The API follows REST conventions:
- GET for reading data
- POST for creating data
- PUT for updating data
- DELETE for removing data

### Microservices Communication

Services communicate using:
- **Feign Clients**: Declarative HTTP clients
- **Eureka**: Service discovery

### Security

The application uses:
- **JWT**: For authentication tokens
- **Spring Security**: For authorization rules

### Database Access

Uses Spring Data JPA:
- Entities map to database tables
- Repositories provide CRUD operations
- Query methods are generated from method names

---

## Running the Application

1. Make sure you have Java 21 and Maven installed
2. Navigate to the `voting-service` directory
3. Run the application:

```bash
./mvnw spring-boot:run
```

Or using Docker:

```bash
./mvnw clean package
docker build -t voting-service .
docker run -p 8084:8084 voting-service
```

The application will be accessible at `http://localhost:8084`.

---

## Common Tasks

### Adding a New Endpoint

1. Create or modify a method in the appropriate controller
2. Add corresponding service method
3. Add repository method if database access is needed

### Adding a New Entity

1. Create the entity class with JPA annotations
2. Create a repository interface extending JpaRepository
3. Update the service layer to use the new repository
4. Add controller endpoints as needed

### Adding a New Feign Client

1. Create an interface with `@FeignClient` annotation
2. Define methods matching the remote service's endpoints
3. Inject the client into your service

---

## Additional Resources

- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Spring Data JPA Documentation](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/)
- [Spring Security Documentation](https://docs.spring.io/spring-security/reference/)
- [Spring Cloud OpenFeign](https://spring.io/projects/spring-cloud-openfeign)
- [JWT Introduction](https://jwt.io/introduction)
- [Docker Documentation](https://docs.docker.com/)
