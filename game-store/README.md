# Respawn Games
A small video game store: a Spring Boot API plus a web page that calls it.

## Run it
1. In IntelliJ: File > Open, pick this folder, and let Maven download (needs internet, JDK 17+).
2. In MySQL Workbench, run `database/create_database.sql`.
3. Put your MySQL password in `src/main/resources/application.properties`, then run `StoreApplication`.
4. Open http://localhost:8080. Log in with `player1` / `password`.

## The pieces
| File | Job |
|---|---|
| `index.html` | **Frontend**: what you see. It asks for data and draws it. |
| `StoreApplication.java` | **Backend**: holds the data, applies the rules, checks who you are. |
| `pom.xml` | Lists the libraries Maven downloads. |

## Follow one click: "Add to cart"
1. The button calls `changeCart('/cart/2','POST')`.
2. `api()` sends the request with your token in the `Authorization` header.
3. `@PostMapping("/cart/{id}")` matches it, and `@PathVariable` reads the `2`.
4. `userFrom` turns the token into a username (or answers 401, "who are you?").
5. The `cart` table is updated and returned as JSON.
6. `showCart` redraws the page.

## Ideas to check
- **HTTP methods:** GET reads, POST creates or adds, DELETE removes.
- **Status codes:** 200 OK, 400 bad request, 401 not logged in, 404 not found.
- **Never trust the frontend:** anyone can call the API directly, so rules belong in the backend.

## Make it yours (easiest first)
1. Change the colors in `:root` and the store name.
2. Add a row to the `games` table in Workbench and refresh the page.
3. Add a `genre` field: record, data, card, then a filter. This touches every layer.

## API
`GET /games` · `POST /login` · `GET /cart` · `POST /cart/{id}` · `DELETE /cart` · `POST /checkout`

## Limits (on purpose, to keep it small)
No registration, profiles or admin editing. Logins reset on restart; carts and orders are saved.
Passwords are plain text and tokens never expire, so don't put this online.

## For your submission
Add screenshots and a short description of your favorite piece of code.
