CREATE TABLE hotel
(
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    name         VARCHAR(50)  NOT NULL,
    description  TEXT,
    brand        VARCHAR(30)  NOT NULL,
    house_number INT          NOT NULL,
    street       VARCHAR(30)  NOT NULL,
    city         VARCHAR(30)  NOT NULL,
    country      VARCHAR(30)  NOT NULL,
    post_code    VARCHAR(10)  NOT NULL,
    phone        VARCHAR(20)  NOT NULL,
    email        VARCHAR(255) NOT NULL,
    check_in     VARCHAR(10)  NOT NULL,
    check_out    VARCHAR(10)
);