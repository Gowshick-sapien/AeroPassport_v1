# AeroPassport: Flight Hardware Traceability and Lifecycle Management System

## 1. Project Title

**AeroPassport: Flight Hardware Traceability and Lifecycle Management System**

## 2. Project One-Liner

A console-based MongoDB application that tracks the complete lifecycle of aerospace components—from acquisition and inspection to integration, mission usage, and final status—using structured CRUD operations and relationship mapping.

## 3. Project Abstract

Aerospace hardware cannot be treated as ordinary inventory. Every critical component must be traceable throughout its lifecycle, including who supplied it, which batch it belongs to, whether it passed inspection, where it was integrated, and what mission events it experienced. This project models that traceability problem in a lightweight and practical way using MongoDB.

AeroPassport stores and manages flight-hardware-related data such as component details, supplier information, batch numbers, certification status, inspection records, mission module assignments, and lifecycle events. Instead of using a frontend interface, the application is implemented as a console-based backend system with API support through Postman or Swagger. The project demonstrates how MongoDB can efficiently handle document-oriented storage, nested and referenced data, and multiple relationship types while fulfilling the certification requirements for connection handling, CRUD operations, insert/update/delete/drop actions, and mapping between entities.

The final outcome is a usable mini traceability system where each part has a digital identity and a complete history, making it easy to query the status and lifecycle of any aerospace component.

## 4. Brief Overview of the Domain

In aerospace systems, every component must be accounted for from procurement to flight. For example, a sensor, battery, GPS module, or recovery device may pass through multiple stages before being used in a flight-ready subsystem. These stages often include supplier registration, part receipt, inspection, test verification, module integration, and mission or recovery history.

This project abstracts that real-world need into a simple but meaningful system. It does not assume the user already knows aerospace engineering. Instead, it presents the domain as a traceability and lifecycle management problem: parts are acquired, verified, assigned to modules, used in missions, and tracked through events. This is a strong use case for MongoDB because the data is semi-structured, highly related, and often grows in a timeline-like form.

## 5. Problem Statement

Traditional inventory-style systems only store item names and quantities, which is not sufficient for aerospace-grade hardware. In a flight hardware environment, it is important to know not just what the part is, but where it came from, what tests it passed, which subsystem used it, and whether it has already flown or failed.

The problem addressed by this project is the absence of a compact but realistic system that demonstrates how MongoDB can be used to store, manipulate, and relate aerospace hardware data in a traceable and auditable format.

## 6. Project Objective

The objective of AeroPassport is to demonstrate effective MongoDB usage through a console-based application with API testing support while covering the certification provider’s required areas:

1. **Database connection and console-based execution** using a backend framework connected to MongoDB.
2. **No frontend stack requirement**, since all major interactions occur through console commands and/or API endpoints.
3. **API validation through Postman or Swagger** for testing operations.
4. **Create operations** for the main entities in the system.
5. **Drop, update, insert, and delete operations** for collections and records.
6. **Insert functionality** for adding new records and related nested data.
7. **Relationship mapping** between entities using one-to-one, one-to-many, many-to-one, and many-to-many models.

At a higher level, the project aims to show how MongoDB can be used not merely as a storage engine, but as a flexible traceability system for mission-critical hardware.

## 7. Core Concept

Each aerospace component receives a digital identity, or “passport.” This passport stores the life cycle of the component, from the moment it is received to the moment it is integrated, tested, flown, or retired.

The core idea is not simple inventory tracking. The core idea is **hardware lineage**:

* Who supplied the part?
* Which batch did it belong to?
* What tests were performed?
* Which mission module used it?
* What events happened to it over time?
* What is its current status?

This makes the project feel unique, realistic, and more professional than a standard management system.

## 8. Scope of the Project

### In Scope

* Managing aerospace parts and their traceability records
* Managing suppliers of components
* Managing mission modules or subsystems
* Recording inspection and test results
* Maintaining lifecycle events for every part
* Performing CRUD operations on all major entities
* Demonstrating MongoDB relationships and document design
* Testing all operations via console and Postman/Swagger

### Out of Scope

* Frontend UI development
* Real-time telemetry integration
* Actual hardware communication
* Authentication for multi-user enterprise access
* Cloud deployment requirements
* Advanced analytics or AI-based decision making

## 9. What Data Will Be Stored

The system will store a compact but realistic set of aerospace traceability data.

### 9.1 Supplier Data

* Supplier ID
* Supplier name
* Country or location
* Certification level
* Contact details (optional for MVP)
* Supplier status

### 9.2 Part Data

* Part ID
* Part name
* Category (sensor, power, communication, recovery, structural, etc.)
* Supplier reference
* Batch number
* Received date
* Current status
* Certification or test readiness

### 9.3 Passport / Traceability Data

* Passport ID
* Part reference
* Batch history
* Certification references
* Inspection references
* Current mission readiness
* Remarks or notes

### 9.4 Module Data

* Module ID
* Module name
* Subsystem type
* Associated part references
* Mission or build version
* Status

### 9.5 Test and Inspection Data

* Inspection ID
* Part or module reference
* Inspector name
* Test type
* Test result
* Date of inspection
* Remarks

### 9.6 Lifecycle Event Data

* Event ID
* Related part reference
* Event type such as received, inspected, integrated, launched, recovered, failed
* Timestamp
* Remarks
* Status after event

This data structure keeps the project realistic while remaining small enough for a short-duration certification project.

## 10. Major Modules of the Application

### 10.1 Supplier Management

Handles creation, reading, updating, deleting, and dropping supplier records.

### 10.2 Part Management

Handles part registration, editing, removal, and status updates.

### 10.3 Passport Management

Creates and maintains the digital traceability record for each component.

### 10.4 Module Management

Stores subsystem or mission module information and links parts to modules.

### 10.5 Inspection Management

Stores test and inspection outcomes and connects them with parts or modules.

### 10.6 Event Logging

Stores lifecycle events for traceability and history tracking.

## 11. MongoDB Usage Strategy

The project is specifically designed to show proper use of MongoDB rather than forcing it to behave like a relational database.

### 11.1 Document-Oriented Storage

Records are stored as documents, allowing part details, supplier details, and inspection details to be maintained flexibly without rigid schema constraints.

### 11.2 Embedded Documents

Useful for nested information such as inspection details inside a part passport or event logs inside a lifecycle document.

### 11.3 Referenced Documents

Used where separate collections are more practical, such as linking a part to a supplier or linking a part to a module.

### 11.4 Query-Friendly Structure

The document model supports fast retrieval of a part’s traceability history, module association, and inspection records.

### 11.5 CRUD Demonstration

The project demonstrates how MongoDB supports insert, read, update, delete, and drop operations through a practical aerospace use case.

## 12. Data Model and Entity Relationships

### 12.1 One-to-Many

**One supplier provides many parts.**

* One supplier document can be linked to multiple part documents.

### 12.2 Many-to-One

**Many parts can belong to one supplier.**

* Multiple components reference the same supplier.

### 12.3 One-to-One

**One part has one passport.**

* Each component has one primary traceability identity record.

### 12.4 One-to-Many

**One part has many lifecycle events.**

* A component may go through receive, inspect, test, integrate, and fly events.

### 12.5 Many-to-Many

**One module contains many parts, and one part may be relevant to multiple module contexts across missions or builds.**

* This can be represented using arrays of references.

These mappings directly satisfy the certification requirement related to table/entity relationships.

## 13. CRUD Operations Plan

The project will include full CRUD functionality for the core entities.

### 13.1 Create

* Add new suppliers
* Add new parts
* Create passports
* Add modules
* Log inspections
* Add lifecycle events

### 13.2 Read

* View all suppliers
* View all parts
* View a single part passport
* View parts by supplier
* View parts by module
* View all events for a part
* View inspection history

### 13.3 Update

* Update supplier details
* Update part status
* Update passport remarks
* Update module assignment
* Update inspection result
* Update event notes

### 13.4 Delete

* Remove supplier records
* Remove part records
* Remove inspection records
* Remove event records
* Remove module records when needed

### 13.5 Drop

* Drop selected collections for cleanup or demonstration
* Drop all test data collections as part of reset operations

## 14. Key Functional Requirements

1. The system shall connect to MongoDB and perform all data operations through the backend.
2. The system shall run without a frontend UI.
3. The system shall allow API testing through Postman or Swagger.
4. The system shall support create operations for all main entities.
5. The system shall support update, delete, insert, and drop operations.
6. The system shall maintain relationships between entities using MongoDB document references or embedded structures.
7. The system shall allow users to query the full history of any part.
8. The system shall allow users to identify which module or subsystem a part belongs to.
9. The system shall allow users to inspect whether a part is flight-ready or not.
10. The system shall provide a clean and meaningful demonstration of MongoDB’s document model.

## 15. Non-Functional Requirements

### 15.1 Simplicity

The application must remain compact and easy to implement within a short project duration.

### 15.2 Maintainability

The code structure should separate models, services, controllers, and repository layers.

### 15.3 Reliability

Data operations should be validated so that records are not inserted with missing critical fields.

### 15.4 Scalability

Although the project is small, the data model should support expansion into a larger mission traceability system.

### 15.5 Usability

All operations must be easy to test through console commands or API tools.

## 16. Suggested Technical Stack

### Backend

* Java Spring Boot
* Spring Data MongoDB

### Database

* MongoDB

### API Testing

* Postman or Swagger UI

### Optional Tools

* Lombok for boilerplate reduction
* Maven for dependency management
* MongoDB Compass for visual verification

## 17. Suggested Collections

1. `suppliers`
2. `parts`
3. `part_passports`
4. `modules`
5. `inspections`
6. `events`

## 18. Example Document Structures

### 18.1 Supplier

```json
{
  "_id": "SUP001",
  "name": "OrbitForge Components",
  "country": "India",
  "certificationLevel": "AS9100",
  "status": "Active"
}
```

### 18.2 Part

```json
{
  "_id": "PAR001",
  "name": "MPU6050 IMU",
  "category": "Sensor",
  "supplierId": "SUP001",
  "batchNumber": "B2026-01",
  "status": "Received"
}
```

### 18.3 Passport

```json
{
  "_id": "PAS001",
  "partId": "PAR001",
  "certifications": ["Inspection Pending"],
  "currentModuleId": "MOD001",
  "flightReadiness": "Not Ready",
  "remarks": "Awaiting vibration test"
}
```

### 18.4 Module

```json
{
  "_id": "MOD001",
  "name": "Flight Computer Module",
  "type": "Avionics",
  "partIds": ["PAR001", "PAR002"],
  "status": "Assembly In Progress"
}
```

### 18.5 Inspection

```json
{
  "_id": "INSP001",
  "targetId": "PAR001",
  "targetType": "Part",
  "testType": "Functional Check",
  "result": "Passed",
  "inspector": "Gowshick",
  "remarks": "Ready for integration"
}
```

### 18.6 Event

```json
{
  "_id": "EVT001",
  "partId": "PAR001",
  "eventType": "Integrated",
  "timestamp": "2026-06-11T10:30:00Z",
  "remarks": "Installed in flight computer module"
}
```

## 19. System Workflow

1. A supplier is created in the database.
2. A part is inserted and linked to that supplier.
3. A passport record is created for the part.
4. The part is assigned to a module.
5. Inspection and test results are recorded.
6. Lifecycle events are logged as the part moves through the system.
7. The user queries the passport to see the full traceability chain.
8. The part’s final readiness status is displayed.

## 20. Expected Output / Final Achievement

At the end of the project, the system will function as a mini aerospace traceability platform. A user will be able to:

* create and manage records,
* trace the origin of a part,
* review its test and inspection history,
* see where it is used,
* track its lifecycle events,
* and determine whether it is ready for mission use.

This demonstrates the practical power of MongoDB for managing interconnected, evolving, and semi-structured aerospace data.

## 21. Why This Project Is a Good MongoDB Certification Project

This project is suitable for the certification because it:

* is small enough for quick completion,
* avoids unnecessary frontend complexity,
* demonstrates all required database operations,
* uses relationships in a meaningful way,
* stores realistic structured and nested data,
* and presents MongoDB as a flexible solution for traceability-centric applications.

## 22. Conclusion

AeroPassport is a compact yet professional project that models the traceability needs of aerospace hardware using MongoDB. It transforms a common CRUD assignment into a meaningful domain-specific system and clearly demonstrates MongoDB concepts such as document modeling, embedded data, references, lifecycle tracking, and relationship mapping. The result is a certification-friendly project that is technically relevant, easy to explain, and distinct from conventional management systems.

---

# Software Requirements Specification (SRS)

## 1. Introduction

### 1.1 Purpose

This SRS defines the functional and non-functional requirements for AeroPassport, a console-based flight hardware traceability system built using a backend framework and MongoDB.

### 1.2 Scope

The system manages aerospace parts, suppliers, modules, inspections, passports, and events. It supports CRUD operations and demonstrates MongoDB relationships without requiring any frontend interface.

### 1.3 Intended Audience

* Project evaluator
* Faculty guide
* Certification reviewer
* Developer implementing the project

### 1.4 Definitions

* **Part**: A flight-related hardware component.
* **Passport**: A traceability record containing the complete lifecycle information of a part.
* **Module**: A subsystem or assembly that contains one or more parts.
* **Event**: A lifecycle action recorded for a part.
* **Inspection**: A test or verification record.

## 2. Overall Description

### 2.1 Product Perspective

The system is a standalone backend application connected to MongoDB. It is designed for educational demonstration and certification compliance.

### 2.2 Product Functions

* Create, read, update, delete, and drop records
* Track part traceability
* Store supplier and module information
* Record inspection outcomes
* Log lifecycle events
* Retrieve full history of a part

### 2.3 User Classes

* **Administrator/Operator**: Performs CRUD and management operations
* **Evaluator**: Tests APIs through Postman or Swagger

### 2.4 Operating Environment

* Java runtime environment
* Spring Boot application
* MongoDB server
* Swagger UI or Postman
* Console-based execution

### 2.5 Design Constraints

* No frontend framework should be used.
* The project must remain simple and submission-friendly.
* The database layer must be MongoDB.

### 2.6 Assumptions and Dependencies

* MongoDB is installed and running.
* The backend can connect successfully to the database.
* Postman or Swagger is available for endpoint testing.

## 3. Specific Requirements

### 3.1 Functional Requirements

#### FR1: Database Connection

The system shall connect to MongoDB and maintain database connectivity.

#### FR2: Supplier Management

The system shall allow creation, viewing, updating, deletion, and dropping of supplier records.

#### FR3: Part Management

The system shall allow creation, viewing, updating, deletion, and dropping of part records.

#### FR4: Passport Management

The system shall create and maintain traceability passports for parts.

#### FR5: Module Management

The system shall manage mission modules and their linked parts.

#### FR6: Inspection Management

The system shall store and update inspection/test results.

#### FR7: Event Logging

The system shall store lifecycle events for each part.

#### FR8: Relationship Queries

The system shall support queries that retrieve related documents across collections.

#### FR9: Full History Retrieval

The system shall allow the user to view the complete lifecycle of a part.

#### FR10: Collection Reset

The system shall permit dropping selected collections for testing and cleanup.

### 3.2 Non-Functional Requirements

#### NFR1: Performance

Operations should return quickly for a small-to-medium dataset.

#### NFR2: Usability

The API structure should be simple and easy to test.

#### NFR3: Reliability

The system should not corrupt linked records during updates or deletes.

#### NFR4: Maintainability

The codebase should be modular and easy to extend.

#### NFR5: Portability

The application should run on any environment supporting Java and MongoDB.

## 4. External Interface Requirements

### 4.1 User Interface

No graphical user interface is required. Interaction will occur through console logs and API tools.

### 4.2 Software Interfaces

* MongoDB driver
* Spring Boot framework
* Swagger/OpenAPI or Postman

### 4.3 Hardware Interfaces

No special hardware interface is required.

## 5. Database Requirements

### 5.1 Collections

* suppliers
* parts
* part_passports
* modules
* inspections
* events

### 5.2 Relationship Handling

The database must support:

* one-to-one
* one-to-many
* many-to-one
* many-to-many

### 5.3 Data Integrity

The database should maintain valid references or embedded links between related documents.

## 6. Use Cases

### Use Case 1: Add New Part

**Actor:** Operator
**Description:** The operator creates a new part record and links it to a supplier.

### Use Case 2: Create Passport

**Actor:** Operator
**Description:** The operator creates a traceability passport for a part.

### Use Case 3: Record Inspection

**Actor:** Operator
**Description:** The operator stores inspection results for a part or module.

### Use Case 4: Assign Part to Module

**Actor:** Operator
**Description:** The operator links a part to a mission module.

### Use Case 5: View Part History

**Actor:** Evaluator/Operator
**Description:** The user retrieves the complete lifecycle record of a part.

### Use Case 6: Update Status

**Actor:** Operator
**Description:** The operator updates the part or passport status after testing or integration.

## 7. Success Criteria

The project is successful if the following are achieved:

* MongoDB connection is established
* CRUD operations work for all main collections
* Relationship mapping is demonstrated clearly
* Console/API testing is possible
* The lifecycle of a part can be traced end-to-end
* The project satisfies all certification requirements

## 8. Future Enhancements

* Authentication and role-based access
* Real-time telemetry integration
* Dashboard UI
* More detailed qualification records
* Mission-level analytics
* Automated readiness scoring

## 9. Final Summary

AeroPassport is a professional, aerospace-themed MongoDB project that demonstrates traceability, lifecycle management, and relationship mapping in a compact and practical form. It is specifically designed to satisfy certification requirements while remaining manageable within a short project duration.
