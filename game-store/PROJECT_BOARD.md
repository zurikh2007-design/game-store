# Project board
## Done
- [x] Create a public GitHub repo 
- [x] Add the starter code, commit and push
- [x] Run the video game store's create_database.sql
- [x] Set the database login (don't push your real password)
- [x] Run the API and website
- [x] Write user stories and diagram the plan
- [x] Import the Insomnia collections
## To do: setup
- [ ] Test register, login and the Bearer token

## To do: categories
- [ ] Add controller annotations, including @CrossOrigin
- [ ] Write the DAO methods
- [ ] As a shopper, I can view all categories or one by id
- [ ] As an admin, I can add, update and delete categories
- [ ] Non-admins are blocked from changing categories

## To do: bugs
- [ ] Search filters return the correct products
- [ ] Updating a product doesn't create a duplicate
- [ ] Only admins can add, update or delete products
- [ ] Unit tests for both bugs

## To do: (optional) features
- [ ] As a shopper, I can view, add to and clear my cart
- [ ] As a shopper, I can change a quantity in my cart
- [ ] As a user, I can view and update my profile
- [ ] As a shopper, I can check out and my cart is cleared

## To do: testing
- [ ] Run Insomnia tests and unit tests
- [ ] Go through the website as a user
- [ ] Extra challenge: fix front-end bugs

## To do: wrap-up
- [ ] README with description, screenshots and interesting code
- [ ] Rank future features and the changes they need
- [ ] Confirm everything is pushed and the repo is public

## To do: demo
- [ ] Show the ordering process
- [ ] Show API tests
- [ ] Explain your code
- [ ] Practice with a 10-minute timer

## In progress


## How a request travels
```mermaid
flowchart LR
  A[Website or Insomnia] --> B[Controller]
  B --> C[DAO]
  C --> D[(easyshop database)]
```

## Add to cart
```mermaid
flowchart TD
  A[POST /cart/products/id] --> B{Logged in?}
  B -- No --> C[Reject]
  B -- Yes --> D{Already in cart?}
  D -- Yes --> E[Increase quantity by 1]
  D -- No --> F[Insert with quantity 1]
  E --> G[Return the cart]
  F --> G
```

## Checkout
```mermaid
flowchart TD
  A[POST /orders] --> B{Logged in?}
  B -- No --> C[Reject]
  B -- Yes --> D{Cart empty?}
  D -- Yes --> C
  D -- No --> E[Save the order]
  E --> F[Save each line item]
  F --> G[Clear the cart]
```