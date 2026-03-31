CREATE TABLE IF NOT EXISTS utilisateur (
    id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    pseudo VARCHAR(255) NOT NULL,
    date_inscription TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    mdp_hache BOOLEAN DEFAULT FALSE,
    INDEX (pseudo)
);

INSERT INTO utilisateur (email, password, pseudo, mdp_hache) VALUES
    ('user1@example.com', 'assia', 'assia', FALSE),
    ('user2@example.com', 'boum', 'boum', FALSE),
    ('user3@example.com', 'benoit', 'benoit', FALSE);

CREATE TABLE IF NOT EXISTS partie (
    id INT AUTO_INCREMENT PRIMARY KEY,
    score INT NOT NULL,
    date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    pseudo VARCHAR(255) NOT NULL,
    FOREIGN KEY (pseudo) REFERENCES utilisateur(pseudo)
);

INSERT INTO partie (score, pseudo) VALUES
    (100, 'assia'),
    (150, 'boum'),
    (200, 'benoit');
