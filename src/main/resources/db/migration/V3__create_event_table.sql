CREATE TABLE event
(
    id      INT PRIMARY KEY NOT NULL AUTO_INCREMENT,
    user_id INT,
    file_id INT,
    FOREIGN KEY (user_id) REFERENCES user (id) ON DELETE RESTRICT,
    FOREIGN KEY (file_id) REFERENCES file (id) ON DELETE RESTRICT
);
