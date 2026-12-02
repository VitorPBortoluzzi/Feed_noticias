CREATE USER IF NOT EXISTS 'museu_app'@'localhost' IDENTIFIED BY 'troque_esta_senha';
GRANT SELECT, INSERT, UPDATE, DELETE ON museu_noticias.* TO 'museu_app'@'localhost';
FLUSH PRIVILEGES;