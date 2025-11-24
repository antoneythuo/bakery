CREATE TABLE IF NOT EXISTS recipe_packet_history (
  id INT AUTO_INCREMENT PRIMARY KEY,
  recipe_id INT NOT NULL,
  change_amount INT NOT NULL,
  resulting_total INT NOT NULL,
  action ENUM('ADD','REMOVE','SET') NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  user_id INT NULL,
  comment VARCHAR(255) NULL,
  FOREIGN KEY (recipe_id) REFERENCES recipes(id) ON DELETE CASCADE
);
