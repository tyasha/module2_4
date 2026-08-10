CREATE TABLE file
(
    id        INT PRIMARY KEY NOT NULL AUTO_INCREMENT,
    name      VARCHAR(30)        NOT NULL UNIQUE,
    file_path text               NOT NULL
);