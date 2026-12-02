DROP DATABASE IF EXISTS museu_noticias;
CREATE DATABASE museu_noticias
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE museu_noticias;

-- ---------- USUARIO ----------
CREATE TABLE usuario (
                         id             INT AUTO_INCREMENT PRIMARY KEY,
                         nome           VARCHAR(100) NOT NULL,
                         email          VARCHAR(150) NOT NULL UNIQUE,
                         senha_hash     VARCHAR(100) NOT NULL,
                         perfil         ENUM('ADMINISTRADOR','EDITOR','LEITOR') NOT NULL DEFAULT 'LEITOR',
                         ativo          BOOLEAN NOT NULL DEFAULT TRUE,
                         data_cadastro  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ---------- CATEGORIA ----------
CREATE TABLE categoria (
                           id     INT AUTO_INCREMENT PRIMARY KEY,
                           nome   VARCHAR(60) NOT NULL UNIQUE,
                           ativa  BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

-- ---------- NOTICIA ----------
CREATE TABLE noticia (
                         id               INT AUTO_INCREMENT PRIMARY KEY,
                         titulo           VARCHAR(200) NOT NULL,
                         resumo           VARCHAR(500) NOT NULL,
                         texto            MEDIUMTEXT   NOT NULL,
                         imagem_capa      VARCHAR(255),
                         id_categoria     INT NOT NULL,
                         id_autor         INT NOT NULL,
                         situacao         ENUM('RASCUNHO','PUBLICADA','ARQUIVADA') NOT NULL DEFAULT 'RASCUNHO',
                         destaque         BOOLEAN NOT NULL DEFAULT FALSE,
                         data_criacao     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         data_publicacao  DATETIME NULL,
                         CONSTRAINT fk_noticia_categoria FOREIGN KEY (id_categoria) REFERENCES categoria(id),
                         CONSTRAINT fk_noticia_autor     FOREIGN KEY (id_autor)     REFERENCES usuario(id),
                         INDEX idx_feed (situacao, destaque, data_publicacao)
) ENGINE=InnoDB;

-- ---------- NOTICIA_MIDIA ----------
CREATE TABLE noticia_midia (
                               id          INT AUTO_INCREMENT PRIMARY KEY,
                               id_noticia  INT NOT NULL,
                               tipo        ENUM('IMAGEM','VIDEO') NOT NULL,
                               caminho     VARCHAR(255) NOT NULL,   -- caminho relativo da imagem ou URL do video
                               legenda     VARCHAR(200),
                               ordem       INT NOT NULL,
                               CONSTRAINT fk_midia_noticia FOREIGN KEY (id_noticia)
                                   REFERENCES noticia(id) ON DELETE CASCADE,
                               UNIQUE KEY uk_midia_ordem (id_noticia, tipo, ordem)
) ENGINE=InnoDB;