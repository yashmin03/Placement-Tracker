# Placement Tracker (Java + ANSI SQL + HTML/CSS/JS + Gen AI)

A mini placement portal: students apply to companies, recruiters shortlist, stats are computed in SQL.

## Run
    mvn compile exec:java
    open http://localhost:8080
Optional Gen AI: `export ANTHROPIC_API_KEY=...` before running.

## Skill map
| Skill | Where |
|---|---|
| Java OOP, exceptions | `EligibilityException`, DAO/layered design |
| Java 17 features | switch expressions, pattern matching `instanceof`, streams in `Json` |
| JDBC | `Dao.java` (PreparedStatement, try-with-resources, SQLState 23505) |
| ANSI SQL | `schema.sql` (PK, FK, CHECK, UNIQUE, IDENTITY), `queries.sql`, `Dao.stats()` |
| HTML/CSS/JS | `static/` (fetch API, DOM, dark mode, grid) |
| Gen AI | `AiService.java` (calls the Claude API) |

## Interview talking points
- Why PreparedStatement over Statement? (SQL injection, precompilation)
- Why checked `EligibilityException`? (forces callers to handle a business rule)
- How does the UNIQUE constraint back up the "already applied" rule at DB level?
- INNER vs LEFT JOIN: why stats uses LEFT JOIN (companies with 0 applicants still appear).
- RANK vs DENSE_RANK vs ROW_NUMBER.

## Extend (to impress)
Add JUnit tests for `Dao.apply`, a `Student` record + `Comparator` sorting, pagination, and Spring Boot port.
