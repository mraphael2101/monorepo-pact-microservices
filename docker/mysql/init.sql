CREATE DATABASE IF NOT EXISTS APIDevelopSpringBoot;
CREATE DATABASE IF NOT EXISTS Courses;

CREATE USER 'pact'@'%' IDENTIFIED BY 'pact-local';
GRANT ALL PRIVILEGES ON APIDevelopSpringBoot.* TO 'pact'@'%';
GRANT ALL PRIVILEGES ON Courses.* TO 'pact'@'%';

CREATE TABLE APIDevelopSpringBoot.storage2 (
  id VARCHAR(255) PRIMARY KEY, book_name VARCHAR(255),
  isbn VARCHAR(255), aisle INT, author VARCHAR(255)
);
INSERT INTO APIDevelopSpringBoot.storage2 (id, book_name, isbn, aisle, author) VALUES
  ('hrtge43', 'Microservices', 'hrtge', 43, 'Shetty'),
  ('khuys21', 'Selenium', 'khuys', 21, 'Shetty'),
  ('ttefs36', 'Appium', 'ttefs', 36, 'Shetty');

CREATE TABLE Courses.storage2 (
  course_name VARCHAR(255) PRIMARY KEY, id VARCHAR(255),
  price INT, category VARCHAR(255)
);
INSERT INTO Courses.storage2 (course_name, id, price, category) VALUES
  ('Microservices testing', '2', 23, 'api'),
  ('Selenium', '3', 66, 'web'),
  ('Appium', '12', 13, 'mobile');