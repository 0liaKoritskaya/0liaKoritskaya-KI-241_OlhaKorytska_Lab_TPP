CREATE TABLE IF NOT EXISTS drivers (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    full_name varchar(120) NOT NULL,
    nationality varchar(80) NOT NULL,
    car_number integer NOT NULL CHECK (car_number BETWEEN 1 AND 99)
);

CREATE TABLE IF NOT EXISTS seasons (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    year integer NOT NULL UNIQUE CHECK (year BETWEEN 1950 AND 2100),
    description varchar(240) NOT NULL
);
