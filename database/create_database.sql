DROP DATABASE IF EXISTS easyshop_practice;
CREATE DATABASE easyshop_practice;
USE easyshop_practice;
CREATE TABLE users (user_id INT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(50) UNIQUE NOT NULL, password VARCHAR(100) NOT NULL, role VARCHAR(20) NOT NULL);
CREATE TABLE profiles (user_id INT PRIMARY KEY, first_name VARCHAR(50) DEFAULT '', last_name VARCHAR(50) DEFAULT '', phone VARCHAR(20) DEFAULT '', email VARCHAR(200) DEFAULT '', address VARCHAR(200) DEFAULT '', city VARCHAR(50) DEFAULT '', state VARCHAR(50) DEFAULT '', zip VARCHAR(20) DEFAULT '', FOREIGN KEY (user_id) REFERENCES users(user_id));
CREATE TABLE categories (category_id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100) NOT NULL, description TEXT);
CREATE TABLE products (product_id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100) NOT NULL, price DECIMAL(10,2) NOT NULL, category_id INT NOT NULL, description TEXT, sub_category VARCHAR(20), stock INT, image_url VARCHAR(200), featured BOOLEAN, FOREIGN KEY (category_id) REFERENCES categories(category_id));
CREATE TABLE shopping_cart (user_id INT, product_id INT, quantity INT NOT NULL, PRIMARY KEY (user_id, product_id), FOREIGN KEY (user_id) REFERENCES users(user_id), FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE);
CREATE TABLE orders (order_id INT AUTO_INCREMENT PRIMARY KEY, user_id INT NOT NULL, date DATETIME DEFAULT NOW(), address VARCHAR(200), city VARCHAR(50), state VARCHAR(50), zip VARCHAR(20), shipping_amount DECIMAL(10,2) DEFAULT 0);
CREATE TABLE order_line_items (order_line_item_id INT AUTO_INCREMENT PRIMARY KEY, order_id INT, product_id INT, sales_price DECIMAL(10,2), quantity INT, discount DECIMAL(10,2) DEFAULT 0, FOREIGN KEY (order_id) REFERENCES orders(order_id));
INSERT INTO users (username,password,role) VALUES ('user','password','USER'),('admin','password','ADMIN'),('george','password','USER');
INSERT INTO profiles (user_id) VALUES (1),(2),(3);
INSERT INTO categories (name,description) VALUES ('Action','Fast games'),('Adventure','Story games'),('Racing','Speed games');
INSERT INTO products (name,price,category_id,description,sub_category,stock,image_url,featured) VALUES
('Neon Heist',49.99,1,'Stealth action','Red',6,'',1),('Star Drifter',29.99,1,'Space shooter','Blue',5,'',0),
('Moss Knight',24.99,2,'Forest quest','Green',2,'',0),('Dungeon Bakery',39.99,2,'Cook and explore','Red',3,'',1),
('Turbo Llama Racing',59.99,3,'Kart racer','Blue',4,'',0),('Pocket Rally',14.99,3,'Tiny cars','Red',9,'',0);
