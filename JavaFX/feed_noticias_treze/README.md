Museu Treze de Maio – Módulo de Notícias

Módulo desktop desenvolvido para a equipe do Museu Treze de Maio publicar e gerenciar notícias, enquanto usuários cadastrados podem acompanhar o feed, realizar buscas e acessar conteúdos conforme seu perfil de permissão.

Tecnologias utilizadas
Java 21
JavaFX 21
Maven
MySQL 8
JDBC com PreparedStatement
BCrypt para criptografia de senhas
Requisitos

Antes de executar o projeto, certifique-se de ter instalado:

JDK 21
Maven 3.8 ou superior (ou Maven integrado ao IntelliJ IDEA)
MySQL 8 em execução
Preparação do banco de dados

Com o MySQL em execução, acesse a pasta src/main/resources/sql/ e execute os scripts abaixo, nesta ordem, utilizando um usuário administrador do MySQL:

00_usuario_app.sql – Cria o usuário museu_app, utilizado pela aplicação.
01_schema.sql – Cria o banco de dados e as tabelas necessárias.
02_carga.sql – Realiza a carga inicial de dados, incluindo categorias, usuários de teste e notícias de exemplo.
Configuração da conexão
Acesse src/main/resources/config/.
Copie o arquivo db.properties.example.
Renomeie a cópia para db.properties.
Configure os dados de acesso ao banco, preenchendo principalmente db.usuario e db.senha, conforme as credenciais definidas no script 00_usuario_app.sql.

Importante: o arquivo db.properties contém informações de acesso ao banco de dados e não deve ser enviado ao GitHub.

Execução do projeto

Na pasta raiz do projeto, onde está localizado o arquivo pom.xml, execute:

bash
mvn clean javafx:run

Execução pelo IntelliJ IDEA

Existem duas opções:

Opção 1 – Painel Maven

Abra o painel Maven.
Acesse Lifecycle e execute clean.
Acesse Plugins → javafx.
Execute javafx:run.

Opção 2 – Configuração de execução

Acesse Run → Edit Configurations.
Clique em + e selecione Maven.
No campo de comandos, informe:
bash
clean javafx:run

Salve e execute a configuração.

Observação: execute sempre a aplicação a partir da pasta raiz do projeto, pois alguns recursos, como imagens, utilizam caminhos relativos.

Acesso ao sistema
Administrador inicial

Caso não exista nenhum administrador cadastrado no banco de dados, o sistema cria automaticamente um usuário administrador na inicialização.

Campo	Informação
E-mail	admin@museu.com
Senha	Museu@123

Recomenda-se alterar a senha inicial na seção Meus dados após o primeiro acesso.

Usuários de teste

O banco de dados também disponibiliza usuários para testar os diferentes níveis de permissão.

Senha padrão: Museu@123

Perfil	E-mail
Administrador	admin@museu.com
Editor	editor@museu.com
Leitor	leitor@museu.com
Perfis e permissões

O sistema possui três perfis de acesso, cada um com permissões específicas.

Perfil	Permissões
Leitor	Visualizar o feed, filtrar, buscar e ler notícias, além de editar os próprios dados.
Editor	Possui todas as permissões de leitor e também pode criar e gerenciar suas próprias notícias.
Administrador	Possui todas as permissões de editor e também pode gerenciar usuários, categorias e todas as notícias.
Organização do código

O código-fonte está organizado em pacotes dentro de:

src/main/java/br/museu/noticias/

Pacote	Responsabilidade
model	Classes que representam as entidades e os dados do sistema.
dao	Interfaces de acesso aos dados.
dao/jdbc	Implementações de acesso ao banco de dados utilizando JDBC.
service	Regras de negócio e controle de permissões.
controller	Controle das telas e interação com a interface gráfica.
util	Utilitários de conexão, autenticação, senhas, sessão e navegação.
Interface gráfica

Os arquivos FXML responsáveis pela construção das telas ficam em:

src/main/resources/view/

Scripts SQL

Os scripts de criação e carga do banco de dados ficam em:

src/main/resources/sql/

Arquivos de configuração

Os arquivos relacionados à conexão com o banco de dados ficam em:

src/main/resources/config/

Grupo

Vítor P. Bortoluzzi