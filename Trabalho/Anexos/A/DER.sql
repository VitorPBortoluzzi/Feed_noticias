-- MySQL Workbench Forward Engineering

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- -----------------------------------------------------
-- Schema museu_noticias
-- -----------------------------------------------------

-- -----------------------------------------------------
-- Schema museu_noticias
-- -----------------------------------------------------
CREATE SCHEMA IF NOT EXISTS `museu_noticias` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci ;
USE `museu_noticias` ;

-- -----------------------------------------------------
-- Table `museu_noticias`.`categoria`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `museu_noticias`.`categoria` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `nome` VARCHAR(60) NOT NULL,
  `ativa` TINYINT(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE INDEX `nome` (`nome` ASC) VISIBLE)
ENGINE = InnoDB
AUTO_INCREMENT = 6
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


-- -----------------------------------------------------
-- Table `museu_noticias`.`usuario`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `museu_noticias`.`usuario` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `nome` VARCHAR(100) NOT NULL,
  `email` VARCHAR(150) NOT NULL,
  `senha_hash` VARCHAR(100) NOT NULL,
  `perfil` ENUM('ADMINISTRADOR', 'EDITOR', 'LEITOR') NOT NULL DEFAULT 'LEITOR',
  `ativo` TINYINT(1) NOT NULL DEFAULT '1',
  `foto` MEDIUMBLOB NULL DEFAULT NULL,
  `biografia` VARCHAR(500) NULL DEFAULT NULL,
  `data_cadastro` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE INDEX `email` (`email` ASC) VISIBLE)
ENGINE = InnoDB
AUTO_INCREMENT = 4
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


-- -----------------------------------------------------
-- Table `museu_noticias`.`noticia`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `museu_noticias`.`noticia` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `titulo` VARCHAR(200) NOT NULL,
  `resumo` VARCHAR(500) NOT NULL,
  `texto` MEDIUMTEXT NOT NULL,
  `imagem_capa` VARCHAR(255) NULL DEFAULT NULL,
  `id_categoria` INT NOT NULL,
  `id_autor` INT NOT NULL,
  `situacao` ENUM('RASCUNHO', 'PUBLICADA', 'ARQUIVADA') NOT NULL DEFAULT 'RASCUNHO',
  `destaque` TINYINT(1) NOT NULL DEFAULT '0',
  `data_criacao` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `data_publicacao` DATETIME NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  INDEX `fk_noticia_categoria` (`id_categoria` ASC) VISIBLE,
  INDEX `fk_noticia_autor` (`id_autor` ASC) VISIBLE,
  INDEX `idx_feed` (`situacao` ASC, `destaque` ASC, `data_publicacao` ASC) VISIBLE,
  CONSTRAINT `fk_noticia_autor`
    FOREIGN KEY (`id_autor`)
    REFERENCES `museu_noticias`.`usuario` (`id`),
  CONSTRAINT `fk_noticia_categoria`
    FOREIGN KEY (`id_categoria`)
    REFERENCES `museu_noticias`.`categoria` (`id`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
