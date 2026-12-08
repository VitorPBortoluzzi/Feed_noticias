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

-- ---------- NOTICIAS DE EXEMPLO ----------
INSERT INTO noticia
(titulo, resumo, texto, id_categoria, id_autor, situacao, destaque, data_publicacao)
VALUES
    ('Nova exposição sobre a história do Treze de Maio',
     'Mostra reúne fotografias e objetos que contam a trajetória da comunidade negra em Santa Maria.',
     'O Museu Treze de Maio inaugura nova exposição com peças inéditas do acervo.\n\n{{imagem:1}}\n\nA visitação é gratuita e aberta a toda a comunidade.',
     1, 2, 'PUBLICADA', TRUE, NOW()),

    ('Oficina de tranças e turbantes',
     'Atividade aberta à comunidade valoriza saberes e tradições afro-brasileiras.',
     'A oficina acontece no próximo sábado, com vagas limitadas. Inscrições na recepção do museu.',
     5, 2, 'PUBLICADA', FALSE, NOW() - INTERVAL 2 DAY),

    ('Novas peças incorporadas ao acervo',
     'Doações de famílias da região ampliam a coleção permanente.',
     'Nesta semana, o museu recebeu objetos pessoais, documentos e registros fotográficos.',
     3, 2, 'PUBLICADA', FALSE, NOW() - INTERVAL 5 DAY),

    ('Programação do Mês da Consciência Negra',
     'Rascunho com a agenda de novembro.',
     'Texto ainda em elaboração.',
     2, 2, 'RASCUNHO', FALSE, NULL);

-- ---------- MIDIAS DE EXEMPLO ----------
INSERT INTO noticia_midia (id_noticia, tipo, caminho, legenda, ordem) VALUES
    (1, 'IMAGEM', 'noticias/exemplo-exposicao.jpg', 'Sala principal da exposição', 1);