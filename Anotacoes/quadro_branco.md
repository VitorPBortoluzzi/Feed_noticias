## Premeira Aproximação:

Usuários:
	ID - > Primary key auto incremente NN
	Nome	NN
	E-Mail -> Primary Key	 NN
	Senha -> Passar por hash code  NN
	Perfil <Administrador, Editor, Leitor> Default Leitor

Categoria:
	ID Primary Key auto_increment NN
	Tipo < Exposição, Eventos, Acervo, Comunidade, Oficina>

Noticias:
	Titulo
	Resumo
	Texto <Arquivo?>
	Imagem <Caminho>
	Categoria foreingkey categoria<id> as Categoria<Tipo>
	Autor
	dataPublic
	Situação < Rascunho(0), Publicada(1), Arquivada(2)>
	

Feed_noticias:
	Listagem de links? para as noticias??
<s>
não sei como tratar as imagens e textos dentro do banco, pois poderam ser textos extensos </s>  **Reesolvido** entao penso em tratar como arquivos com formatação cada, do tipo:


texto texto texto [imagem y] [video x]


final do arquivo
[imagem y] -> caminho p/imagem
[video x] -> link p/video


# Script no banco:
```sql
CREATE TABLE usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    senha_hash VARCHAR(100) NOT NULL,
    perfil ENUM('ADMINISTRADOR','EDITOR','LEITOR') NOT NULL DEFAULT 'LEITOR',
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    data_cadastro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
)

CREATE TABLE categoria (
    id    INT AUTO_INCREMENT PRIMARY KEY,
    nome  VARCHAR(60) NOT NULL UNIQUE,
    ativa BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE noticia (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    titulo         VARCHAR(200) NOT NULL,
    resumo         VARCHAR(500) NOT NULL,
    texto          MEDIUMTEXT   NOT NULL,
    imagem_capa    VARCHAR(255),
    id_categoria   INT NOT NULL,
    id_autor       INT NOT NULL,
    situacao       ENUM('RASCUNHO','PUBLICADA','ARQUIVADA') NOT NULL DEFAULT 'RASCUNHO',
    destaque       BOOLEAN NOT NULL DEFAULT FALSE,
    data_criacao   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_publicacao DATETIME NULL,
    FOREIGN KEY (id_categoria) REFERENCES categoria(id),
    FOREIGN KEY (id_autor)     REFERENCES usuario(id),
    FULLTEXT (titulo, resumo, texto)
);


Feed de noticias:
SELECT * FROM noticia
WHERE situacao = 'PUBLICADA'
ORDER BY destaque DESC, data_publicacao DESC;

-- Com filtro por categoria: AND id_categoria = ?. Com busca: AND (titulo LIKE ? OR resumo LIKE ? OR texto LIKE ?). Tudo com PreparedStatement. Na tela, o feed é uma lista de "cards" (capa, título, resumo, categoria, data); ao clicar, abre a notícia completa.



-- Tratar as Imagens e links da notícia:
CREATE TABLE noticia_midia (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    id_noticia  INT NOT NULL,
    tipo        ENUM('IMAGEM','VIDEO') NOT NULL,
    caminho     VARCHAR(255) NOT NULL,   -- caminho do arquivo ou URL do vídeo
    legenda     VARCHAR(200),
    ordem       INT NOT NULL,
    FOREIGN KEY (id_noticia) REFERENCES noticia(id) ON DELETE CASCADE
);
```


cd src\main\resources\config
copy db.properties.example db.properties