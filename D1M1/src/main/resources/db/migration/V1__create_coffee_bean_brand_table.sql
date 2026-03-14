CREATE TABLE coffee_bean_brand (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(255) NOT NULL UNIQUE,
    origin      VARCHAR(255) NOT NULL,
    roast_level VARCHAR(50)  NOT NULL,
    organic     BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE coffee_bean_flavor_notes (
    brand_id    BIGINT       NOT NULL,
    flavor_note VARCHAR(255) NOT NULL,
    CONSTRAINT fk_flavor_notes_brand FOREIGN KEY (brand_id) REFERENCES coffee_bean_brand (id)
);
