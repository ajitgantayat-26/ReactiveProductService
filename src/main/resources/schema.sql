CREATE TABLE IF NOT EXISTS product (
   id BIGINT  PRIMARY KEY,
   name VARCHAR(255) NOT NULL,
    price DOUBLE NOT NULL,
    quantity INT NOT NULL
    );

CREATE TABLE IF NOT EXISTS  users
(
    id          serial primary key,
    username    varchar(255) not null unique,
    password    varchar(255) not null,
    first_name  varchar(255) not null,
    last_name   varchar(255) not null
);