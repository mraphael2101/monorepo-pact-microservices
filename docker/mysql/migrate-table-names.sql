CREATE TABLE IF NOT EXISTS APIDevelopSpringBoot.storage2 LIKE APIDevelopSpringBoot.Storage2;
INSERT IGNORE INTO APIDevelopSpringBoot.storage2 (id, book_name, isbn, aisle, author)
SELECT id, book_name, isbn, aisle, author FROM APIDevelopSpringBoot.Storage2;

CREATE TABLE IF NOT EXISTS Courses.storage2 LIKE Courses.Storage2;
INSERT IGNORE INTO Courses.storage2 (course_name, id, price, category)
SELECT course_name, id, price, category FROM Courses.Storage2;