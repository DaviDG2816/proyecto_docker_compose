CREATE TABLE IF NOT EXISTS prueba (
    pru_id INT AUTO_INCREMENT PRIMARY KEY,
    pru_desc VARCHAR(100) NOT NULL
);

INSERT INTO prueba (pru_desc) VALUES ('test1'), ('test2');
