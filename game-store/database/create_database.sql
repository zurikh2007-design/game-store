-- Run in MySQL Workbench. WARNING: this erases and rebuilds the gamestore database.
DROP DATABASE IF EXISTS gamestore;
CREATE DATABASE gamestore;
USE gamestore;
CREATE TABLE users (username VARCHAR(50) PRIMARY KEY, password VARCHAR(100) NOT NULL);
CREATE TABLE games (id INT AUTO_INCREMENT PRIMARY KEY, title VARCHAR(100) NOT NULL,
  platform VARCHAR(30) NOT NULL, price DECIMAL(8,2) NOT NULL, stock INT NOT NULL);
CREATE TABLE cart (username VARCHAR(50), game_id INT, quantity INT NOT NULL,
  PRIMARY KEY (username, game_id),
  FOREIGN KEY (username) REFERENCES users(username),
  FOREIGN KEY (game_id) REFERENCES games(id));
CREATE TABLE orders (id INT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(50) NOT NULL,
  total DECIMAL(10,2) NOT NULL, created TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (username) REFERENCES users(username));
INSERT INTO users VALUES ('player1','password'), ('george','password');
INSERT INTO games (title, platform, price, stock) VALUES
  ('Star Drifter','PC',29.99,5), ('Dungeon Bakery','Switch',39.99,3),
  ('Turbo Llama Racing','PlayStation',59.99,4), ('Moss Knight','Switch',24.99,2),
  ('Neon Heist','PC',49.99,6), ('Kaiju Gardener','PlayStation',19.99,8);
