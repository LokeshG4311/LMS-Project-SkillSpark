USE skillspark_db;

SHOW DATABASES;
SHOW TABLES;

-- Login-Signup & Membership Table

CREATE TABLE users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(100) NOT NULL,
  email VARCHAR(100) NOT NULL UNIQUE,
  phone VARCHAR(15),
  password VARCHAR(255) NOT NULL
);

SELECT * FROM users;
DELETE FROM users WHERE email = 'john@2example.com';
ALTER TABLE users ADD COLUMN membership VARCHAR(20) DEFAULT 'free';


-- Payment Table

CREATE TABLE payments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,                      -- Must match users.id type!
    membership_plan VARCHAR(50) NOT NULL,
    payment_method VARCHAR(20) NOT NULL,
    payment_details TEXT,
    amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

SELECT * FROM payments;



