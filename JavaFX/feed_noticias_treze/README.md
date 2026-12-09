Museu Treze de Maio – Módulo de Notícias

Módulo desktop para a equipe do museu publicar notícias e para os usuários cadastrados acompanharem o feed.

Tecnologias

Java 21, JavaFX 21, Maven, MySQL (JDBC com PreparedStatement) e BCrypt.

Preparação do banco

Com o MySQL em execução, rode os scripts de src/main/resources/sql/ nesta ordem, com um usuário administrador do MySQL:

00_usuario_app.sql – cria o usuário usado pela aplicação
01_schema.sql – cria as tabelas
02_carga.sql – carga inicial de dados
Configuração

Em src/main/resources/config/, copie db.properties.example para db.properties e preencha com os seus dados de acesso. O arquivo db.properties não deve ser enviado ao GitHub.

Execução
bash
mvn clean javafx:run

No IntelliJ: painel Maven → Lifecycle → clean, depois Plugins → javafx → javafx:run.

Acesso inicial

Se não houver administrador no banco, o sistema cria este ao iniciar:

E-mail: admin@museu.com
Senha: Museu@123 (altere em Meus dados)
Perfis
Perfil	Pode
Leitor	Ver o feed, filtrar, buscar, ler notícias e editar os próprios dados
Editor	Também criar e gerenciar as próprias notícias
Administrador	Também gerenciar usuários, categorias e todas as notícias
Organização do código

Em src/main/java/br/museu/noticias/:

model – classes de domínio
dao – acesso aos dados
service – regras de negócio e permissões
controller – controle das telas
util – conexão, senha, sessão e navegação

As telas FXML ficam em src/main/resources/view/.