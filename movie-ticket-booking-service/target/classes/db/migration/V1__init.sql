CREATE TABLE users (
    id VARCHAR(255) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(255)
);

CREATE TABLE movies (
    id VARCHAR(255) PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    genre VARCHAR(255),
    language VARCHAR(255),
    duration_in_mins INT
);

CREATE TABLE cinemas (
    id VARCHAR(255) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    location VARCHAR(255) NOT NULL
);

CREATE TABLE cinema_halls (
    id VARCHAR(255) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    cinema_id VARCHAR(255),
    FOREIGN KEY (cinema_id) REFERENCES cinemas(id)
);

CREATE TABLE seats (
    id VARCHAR(255) PRIMARY KEY,
    row_no INT NOT NULL,
    seat_no INT NOT NULL,
    seat_type VARCHAR(50) NOT NULL,
    cinema_hall_id VARCHAR(255),
    FOREIGN KEY (cinema_hall_id) REFERENCES cinema_halls(id)
);

CREATE TABLE shows (
    id VARCHAR(255) PRIMARY KEY,
    movie_id VARCHAR(255),
    cinema_hall_id VARCHAR(255),
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    FOREIGN KEY (movie_id) REFERENCES movies(id),
    FOREIGN KEY (cinema_hall_id) REFERENCES cinema_halls(id)
);

CREATE TABLE show_seats (
    id VARCHAR(255) PRIMARY KEY,
    seat_id VARCHAR(255),
    show_id VARCHAR(255),
    status VARCHAR(50) NOT NULL,
    price DOUBLE PRECISION,
    FOREIGN KEY (seat_id) REFERENCES seats(id),
    FOREIGN KEY (show_id) REFERENCES shows(id)
);

CREATE TABLE bookings (
    id VARCHAR(255) PRIMARY KEY,
    user_id VARCHAR(255),
    show_id VARCHAR(255),
    status VARCHAR(50) NOT NULL,
    total_amount DOUBLE PRECISION,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (show_id) REFERENCES shows(id)
);

CREATE TABLE booking_seats (
    booking_id VARCHAR(255),
    show_seat_id VARCHAR(255),
    PRIMARY KEY (booking_id, show_seat_id),
    FOREIGN KEY (booking_id) REFERENCES bookings(id),
    FOREIGN KEY (show_seat_id) REFERENCES show_seats(id)
);
