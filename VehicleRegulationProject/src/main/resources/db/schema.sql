DROP TABLE IF EXISTS deliveries CASCADE;
DROP TABLE IF EXISTS vehicles CASCADE;
DROP TABLE IF EXISTS customers CASCADE;
DROP TABLE IF EXISTS drivers CASCADE;
DROP TABLE IF EXISTS users CASCADE;
DROP TABLE IF EXISTS depots CASCADE;
DROP TABLE IF EXISTS scenario_deliveries CASCADE;
DROP TABLE IF EXISTS scenario_vehicles CASCADE;
DROP TABLE IF EXISTS scenarios CASCADE;

CREATE TABLE users (
                       id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                       name VARCHAR(150) NOT NULL,
                       email VARCHAR(150) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       role VARCHAR(50) NOT NULL,
                       phone VARCHAR(30) NOT NULL
);

CREATE TABLE depots (
                        id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                        name VARCHAR(150) NOT NULL,
                        latitude DOUBLE PRECISION NOT NULL,
                        longitude DOUBLE PRECISION NOT NULL
);

CREATE TABLE drivers (
                         id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                         user_id UUID NOT NULL UNIQUE,
                         CONSTRAINT fk_driver_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE customers (
                           id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                           user_id UUID NOT NULL UNIQUE,
                           address VARCHAR(255) NOT NULL,
                           latitude DOUBLE PRECISION NOT NULL,
                           longitude DOUBLE PRECISION NOT NULL,
                           CONSTRAINT fk_customer_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE vehicles (
                          id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                          name VARCHAR(100) NOT NULL,
                          capacity DOUBLE PRECISION NOT NULL CHECK (capacity > 0),
                          available BOOLEAN NOT NULL DEFAULT TRUE,
                          depot_id UUID NOT NULL,
                          driver_id UUID UNIQUE,
                          CONSTRAINT fk_vehicle_depot FOREIGN KEY (depot_id) REFERENCES depots(id) ON DELETE RESTRICT,
                          CONSTRAINT fk_vehicle_driver FOREIGN KEY (driver_id) REFERENCES drivers(id) ON DELETE SET NULL
);

CREATE TABLE deliveries (
                            id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                            customer_id UUID NOT NULL,
                            quantity DOUBLE PRECISION NOT NULL CHECK (quantity > 0),
                            notes TEXT,
                            timestamp TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            CONSTRAINT fk_delivery_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE
);

CREATE TABLE scenarios (
                           id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                           name VARCHAR(150) NOT NULL
);

-- Join table for Scenario <-> Vehicle
CREATE TABLE scenario_vehicles (
                                   scenario_id UUID NOT NULL,
                                   vehicle_id UUID NOT NULL,
                                   PRIMARY KEY (scenario_id, vehicle_id),
                                   CONSTRAINT fk_sv_scenario FOREIGN KEY (scenario_id) REFERENCES scenarios(id) ON DELETE CASCADE,
                                   CONSTRAINT fk_sv_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE
);

-- Join table for Scenario <-> Delivery
CREATE TABLE scenario_deliveries (
                                     scenario_id UUID NOT NULL,
                                     delivery_id UUID NOT NULL,
                                     PRIMARY KEY (scenario_id, delivery_id),
                                     CONSTRAINT fk_sd_scenario FOREIGN KEY (scenario_id) REFERENCES scenarios(id) ON DELETE CASCADE,
                                     CONSTRAINT fk_sd_delivery FOREIGN KEY (delivery_id) REFERENCES deliveries(id) ON DELETE CASCADE
);

-- --------------------------------------------------------
-- 5. Default System Data
-- --------------------------------------------------------
-- Insert default Admin User
-- Email: admin@example.com
-- Password: password (hashed with BCrypt)
INSERT INTO users (name, email, password, role, phone)
VALUES (
           'System Admin',
           'admin@example.com',
           '$2a$10$slYQmyNdGzTn7ZLBXBChFOC9f6kFjAqPhccnP6DxlWXx2lPk1C3G6',
           'ADMIN',
           '0000000000'
       );

WITH new_depot AS (
    INSERT INTO depots (name, latitude, longitude)
        VALUES ('Main HQ Depot', 47.1585, 27.6014)
        RETURNING id
),

     new_user AS (
         INSERT INTO users (name, email, password, role, phone)
             VALUES ('Test Driver', 'driver@example.com', '$2a$10$slYQmyNdGzTn7ZLBXBChFOC9f6kFjAqPhccnP6DxlWXx2lPk1C3G6', 'DRIVER', '0700000000')
             RETURNING id
     ),

     new_driver AS (
         INSERT INTO drivers (user_id)
             SELECT id FROM new_user
             RETURNING id
     )

INSERT INTO vehicles (name, capacity, available, depot_id, driver_id)
SELECT 'Ford Transit Van', 1500.5, true, d.id, dr.id
FROM new_depot d, new_driver dr;