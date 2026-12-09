USE museu_noticias;

-- ---------- CATEGORIAS ----------
INSERT INTO categoria (nome) VALUES
                                 ('Exposições'),
                                 ('Eventos'),
                                 ('Acervo'),
                                 ('Comunidade'),
                                 ('Oficinas');

-- ---------- USUARIOS DE TESTE ----------
-- Senha de TODOS os usuarios abaixo: Museu@123
-- O hash BCrypt abaixo deve ser GERADO pelo codigo (veja nota abaixo).
INSERT INTO usuario (nome, email, senha_hash, perfil) VALUES
                                                          ('Administrador do Museu', 'admin@museu.com',  '$2a$10$ehVt4jIgVoPn9BAJpUMEi.m0kFB838zzxkYON04Mcw2uwf7UMlu2W', 'ADMINISTRADOR'),
                                                          ('Editora Teste',          'editor@museu.com', '$2a$10$ehVt4jIgVoPn9BAJpUMEi.m0kFB838zzxkYON04Mcw2uwf7UMlu2W', 'EDITOR'),
                                                          ('Leitor Teste',           'leitor@museu.com', '$2a$10$ehVt4jIgVoPn9BAJpUMEi.m0kFB838zzxkYON04Mcw2uwf7UMlu2W', 'LEITOR');
