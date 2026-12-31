# Respawn Games (full practice version)
## Run in VS Code
1. Install the "Extension Pack for Java" (JDK 17+).
2. In MySQL Workbench, run `database/create_database.sql` (it rebuilds `easyshop_practice`).
3. Put your MySQL password in `src/main/resources/application.properties`.
4. Open this folder, open `App.java`, click Run, then visit http://localhost:8080.

Logins: `user`, `george`, `admin` (all `password`). Admin actions are done from Insomnia.

## Where things are (`src/main/java/store`)
`AuthController` register/login/roles · `CategoriesController` · `ProductsController` + `ProductDao` · `ShopController` cart/profile/checkout · `Models` data shapes

## Your bugs to fix
1. Product search and filtering returns incorrect results.
2. Editing a product creates a duplicate.

Write a failing test in `src/test/java` for each before fixing it.

## Differences from the real capstone
Simple random tokens instead of JWT and Spring Security, plain-text passwords, anyone can register as admin, and some SQL sits in controllers instead of DAOs. For local practice only.
