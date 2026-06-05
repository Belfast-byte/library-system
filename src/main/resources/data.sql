INSERT INTO reader(name, student_id, password, salt, phone, status)
VALUES ('张三', '20260001', 'a39f85791232f41e404fafa1f3c4660baecca6e74ab9ec843665e9b6cfa8787d', 'demo-reader-salt', '13800000000', 1);

INSERT INTO admin(username, password, salt, role)
VALUES ('admin', 'a9bd8ff7046243b69453447b1494eb93c5b11c365f202b1cccf4f69a367d87b1', 'demo-admin-salt', 'admin');

INSERT INTO book(isbn, title, author, publisher, category, total_stock, current_stock)
VALUES
('9787111213826', '软件体系结构原理', '张友生', '机械工业出版社', '计算机', 3, 3),
('9787115546081', 'Python编程：从入门到实践', 'Eric Matthes', '人民邮电出版社', '编程', 5, 5),
('9787302423287', '数据库系统概论', '王珊', '高等教育出版社', '数据库', 2, 2),
('9787115428028', '计算机网络', '谢希仁', '电子工业出版社', '网络', 1, 1);
