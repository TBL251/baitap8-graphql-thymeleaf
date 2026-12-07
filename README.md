# BaiTap 8 - Spring Boot 3 GraphQL API & Thymeleaf AJAX

Spring Boot 3 (Java 21) project for Part 5:
- GraphQL API (`/graphql`, GraphiQL UI at `/graphiql`) for `Category` and `Product`.
- Thymeleaf views rendered via jQuery AJAX:
  - Home (`/`): lists all products ordered by `unitPrice` ascending, and lets the user filter all products of any single category on the home page.
  - Category Management (`/categories`): GraphQL CRUD, keyword search, and pagination.
  - Product Management (`/products`): GraphQL CRUD, keyword search, category filter, price sort, and pagination.

## Quick start

```bash
mvn spring-boot:run
```

Default database is in-memory H2 (no external setup required). Templates for SQL Server and MySQL are commented in `src/main/resources/application.properties`.

## URLs

- Home: `http://localhost:8083/`
- Manage Categories: `http://localhost:8083/categories`
- Manage Products: `http://localhost:8083/products`
- GraphiQL Explorer: `http://localhost:8083/graphiql`
- GraphQL Endpoint: `http://localhost:8083/graphql`
- H2 Console: `http://localhost:8083/h2-console` (JDBC URL: `jdbc:h2:mem:baitap8_graphql`, user `sa`, empty password)
