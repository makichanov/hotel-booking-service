CREATE TABLE hotel_amenity
(
    hotel_id   BIGINT NOT NULL,
    amenity_id BIGINT NOT NULL,

    PRIMARY KEY (hotel_id, amenity_id),
    FOREIGN KEY (hotel_id) REFERENCES hotel (id) ON DELETE CASCADE,
    FOREIGN KEY (amenity_id) REFERENCES amenity (id) ON DELETE CASCADE
);