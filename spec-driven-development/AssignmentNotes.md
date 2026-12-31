# AI Assisted Assignment

## First Prompt & Response

### Prompt:

Read SPEC.md and AGENTS.md. Summarize the required architecture and business rules in maximum 10 bullet points. Do not write code yet.

(note that SPEC.md and AGENTS.md have been attached as context)

### Response:

- Architecture: Use a layered Spring Boot API: controller, service, repository, entity, DTO, and exception-handling layers. Use constructor injection and Java 17, Spring Data JPA/Hibernate, H2, and Maven.
- Product entity: Include an automatically generated Long ID, String name, description, and category, Double price, and Integer quantity.
- RULE-001 — Name: Required; after trimming leading/trailing whitespace, length must be 3–50 characters.
- RULE-002 — Price: Must be greater than 0 and at most 100,000; both limits are inclusive as specified.
- RULE-003 — Quantity: Must be between 0 and 1,000, inclusive.
- RULE-004 — Category: Required and must be ELECTRONICS, BOOKS, CLOTHING, or GROCERY.
- RULE-005 — Duplicates: Reject products with the same name (case-insensitive) and category with HTTP 409 Conflict.
- RULE-006–008 — Operations: Return 404 for missing products on retrieve, update, or delete; successful deletion returns 204. Create, list, retrieve, and update return 201, 200, 200, and 200 respectively.
- RULE-007 & RULE-009 — Validation and integrity: Updates must satisfy all validation rules and preserve the product ID. Rejected create/update requests must leave database data unchanged.
- RULE-010 — Listing: Return all products, or HTTP 200 with an empty JSON array when none exist. Invalid input returns 400.

## Second Prompt and Response:

### Prompt:

Implement the Student Management API strictly according to SPEC.md and AGENTS.md. Create only the required model, repository, service and controller classes. Keep the code simple. Do not generate tests yet. Do not add unnecessary files or features.

### Response:

In agent mode, the LLM created all the specified files and they do at least compile. At a glance, at least, it all looks like it should work. It did ask for clarification about the Student Management API part, given that the instructions in the SPEC and AGENTS documents are for an entirely different project, and I told it to proceed with the product management system.

## Third Prompt and Response

### Prompt:

Generate integration tests for all rules in SPEC.md. Follow AGENTS.md. Derive expected values only from SPEC.md. Include rule IDs in test display names. Test both sides of limits and verify storage remains unchanged after every rejected request. Do not modify production code or weaken assertions. Run the tests and report failures.

### Response:

The model generated the test file, then ran the test three times after making some modifications each time. The tests all worked, at the very least (SuccessfulTests.png should be in the same folder as this file).

## Instruction file explanation

The model seemed to refer to the two instruction files frequently, with the "chain-of-thought" referring many times to the documents. It seemed to put an especially large focus on the rules in the SPEC file, perhaps because they were in bold.