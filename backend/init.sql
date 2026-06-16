CREATE TABLE IF NOT EXISTS etudiants (
  id SERIAL PRIMARY KEY,
  numero VARCHAR(50) NOT NULL UNIQUE,
  nom VARCHAR(255) NOT NULL,
  moyenne NUMERIC(4,2) NOT NULL CHECK (moyenne BETWEEN 0 AND 20),
  created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO etudiants (numero, nom, moyenne) VALUES
  ('2024001', 'Amine Bouzid', 14.25),
  ('2024002', 'Sara Belkacem', 12.80),
  ('2024003', 'Meriem Kacem', 8.50);
