\# NexusOps Project Checkpoint



\## Current Phase



Identity and Tenant Service development.



\## Environment



\- Java 21

\- Spring Boot 4.1.0

\- Maven Wrapper

\- MySQL 8

\- IntelliJ IDEA Ultimate

\- Service port: 8081

\- Database: identity\_db



\## Identity Service Packages



\- config

\- controller

\- dto

\- entity

\- exception

\- repository

\- security

\- service



\## Implemented Files



\### Entity

\- Tenant.java



\### Repository

\- TenantRepository.java



\### DTO

\- CreateTenantRequest.java

\- UpdateTenantRequest.java

\- UpdateTenantStatusRequest.java

\- TenantResponse.java



\### Service

\- TenantService.java



\### Controller

\- TenantController.java



\### Exceptions

\- DuplicateResourceException.java

\- ResourceNotFoundException.java

\- GlobalExceptionHandler.java



\### Configuration

\- SecurityConfig.java



\## Implemented Endpoints



\- POST /api/v1/tenants

\- GET /api/v1/tenants

\- GET /api/v1/tenants/{id}

\- PUT /api/v1/tenants/{id}

\- PATCH /api/v1/tenants/{id}/status



\## Verified Behaviour



\- Tenant stored in MySQL

\- Duplicate checks work

\- Validation works

\- 404 handling works

\- Tenant activation/deactivation works

\- createdAt and updatedAt work

\- Actuator health returns UP



\## Next Step



1\. Deeply revise the complete request flow

2\. Understand every annotation and method

3\. Add pagination

4\. Add sorting

5\. Add filtering

6\. Commit the completed tenant module

7\. Begin User, Role and Authentication development

