# Business Context

## Domain
Time tracking system for a professional services company. Employees record time spent on projects for billing and reporting purposes.

## Business Rules
- A timesheet entry records time spent by an employee on a project for a specific date.
- Duration is recorded in hours (decimal, minimum 0.25h, maximum 24h).
- An employee cannot have more than 24h of total entries for a single date.
- Each entry must have a description of the work performed.
- Entries can be in DRAFT or SUBMITTED status.
- Only DRAFT entries can be modified or deleted.
- Submitted entries are immutable.

## Key Stakeholders
- Employees: create and submit timesheet entries
- Project managers: view time spent on their projects
- Finance: use submitted entries for billing

## Out of Scope (for this example)
- Authentication and authorization
- Project management (projects are referenced by ID only)
- Approval workflows
- Reporting and aggregation
