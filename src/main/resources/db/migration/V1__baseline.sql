-- Esquema inicial derivado de las entidades JPA existentes.
-- No incluye datos: el seed de roles y permisos se gestiona en T-05.

CREATE TABLE image (
    id BIGINT NOT NULL AUTO_INCREMENT,
    url_image VARCHAR(255),
    PRIMARY KEY (id)
);

CREATE TABLE permission (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255),
    PRIMARY KEY (id)
);

CREATE TABLE product_category (
    id BIGINT NOT NULL AUTO_INCREMENT,
    description VARCHAR(255),
    name VARCHAR(255),
    PRIMARY KEY (id)
);

CREATE TABLE product (
    id BIGINT NOT NULL AUTO_INCREMENT,
    description VARCHAR(255),
    image VARCHAR(255),
    name VARCHAR(255),
    price DOUBLE,
    PRIMARY KEY (id)
);

CREATE TABLE role (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name ENUM ('ADMIN', 'CUSTOMER'),
    PRIMARY KEY (id)
);

CREATE TABLE user (
    id BIGINT NOT NULL AUTO_INCREMENT,
    account_expired BIT NOT NULL,
    account_locked BIT NOT NULL,
    credentials_expired BIT NOT NULL,
    enabled BIT NOT NULL,
    email VARCHAR(255),
    name VARCHAR(255),
    password VARCHAR(255),
    username VARCHAR(255),
    role_id BIGINT,
    PRIMARY KEY (id),
    CONSTRAINT FKn82ha3ccdebhokx3a8fgdqeyy FOREIGN KEY (role_id) REFERENCES role (id)
);

CREATE TABLE product_product_category (
    id BIGINT NOT NULL AUTO_INCREMENT,
    category_id BIGINT,
    product_id BIGINT,
    PRIMARY KEY (id),
    CONSTRAINT FK5k01e2rmfjxqijjnkkls2w30k FOREIGN KEY (category_id) REFERENCES product_category (id),
    CONSTRAINT FKcqsdes23dnnpy72dg9c9ksn0a FOREIGN KEY (product_id) REFERENCES product (id)
);

CREATE TABLE cart (
    id BIGINT NOT NULL AUTO_INCREMENT,
    completed BIT NOT NULL,
    created_date DATETIME(6),
    user_id BIGINT,
    PRIMARY KEY (id),
    CONSTRAINT FKl70asp4l4w0jmbm1tqyofho4o FOREIGN KEY (user_id) REFERENCES user (id)
);

CREATE TABLE cart_item (
    id BIGINT NOT NULL AUTO_INCREMENT,
    cart_id BIGINT,
    product_id BIGINT,
    quantity INTEGER NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT FK1uobyhgl1wvgt1jpccia8xxs3 FOREIGN KEY (cart_id) REFERENCES cart (id),
    CONSTRAINT FKjcyd5wv4igqnw413rgxbfu4nv FOREIGN KEY (product_id) REFERENCES product (id)
);

CREATE TABLE role_permission (
    id BIGINT NOT NULL AUTO_INCREMENT,
    permission_id BIGINT,
    role_id BIGINT,
    PRIMARY KEY (id),
    CONSTRAINT FKf8yllw1ecvwqy3ehyxawqa1qp FOREIGN KEY (permission_id) REFERENCES permission (id),
    CONSTRAINT FKa6jx8n8xkesmjmv6jqug6bg68 FOREIGN KEY (role_id) REFERENCES role (id)
);
