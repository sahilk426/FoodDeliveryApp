-- restaurants table
CREATE TABLE restaurants (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(255) NOT NULL,
    description  VARCHAR(1000),
    cuisine_type VARCHAR(100),
    owner_id     BIGINT NOT NULL,
    address_line VARCHAR(255),
    city         VARCHAR(100),
    latitude     DOUBLE,
    longitude    DOUBLE,
    `open`       BOOLEAN NOT NULL DEFAULT TRUE,
    rating       DOUBLE DEFAULT 0
);

-- menu_items table
CREATE TABLE menu_items (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    restaurant_id BIGINT NOT NULL,
    name          VARCHAR(255) NOT NULL,
    description   VARCHAR(1000),
    price         DECIMAL(10,2) NOT NULL,
    category      VARCHAR(100),
    available     BOOLEAN NOT NULL DEFAULT TRUE,
    vegetarian    BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_menu_items_restaurant
        FOREIGN KEY (restaurant_id) REFERENCES restaurants(id)
);

-- indexes: make searching by these columns FAST
CREATE INDEX idx_restaurants_city         ON restaurants(city);
CREATE INDEX idx_restaurants_cuisine_type ON restaurants(cuisine_type);
CREATE INDEX idx_menu_items_restaurant_id ON menu_items(restaurant_id);