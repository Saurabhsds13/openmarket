CREATE DATABASE openmarket CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE USER 'openmarket'@'localhost' IDENTIFIED BY 'root';
GRANT ALL PRIVILEGES ON openmarket.* TO 'openmarket'@'localhost';

SELECT user, host FROM mysql.user WHERE user = 'openmarket';
SHOW DATABASES LIKE 'openmarket';

ALTER USER 'openmarket'@'localhost' IDENTIFIED BY 'ROOT';
GRANT ALL PRIVILEGES ON openmarket.* TO 'openmarket'@'localhost';
FLUSH PRIVILEGES;

