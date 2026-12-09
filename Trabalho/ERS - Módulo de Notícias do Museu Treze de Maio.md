# Especificação de Requisitos de Software (ERS)

**Módulo de Notícias do Museu Treze de Maio**

Laboratório de Desenvolvimento de Software

Grupo: Vítor P. Bortoluzzi · Professor: \[nome\] · Data: 09/12/2026 · Versão 1.0

## 1. Introdução

### 1.1 Objetivo do documento

Este documento descreve os requisitos do Módulo de Notícias do Museu Treze de Maio: o que o sistema deve fazer, quem o utiliza, as regras que o governam e as restrições técnicas. Serve de referência para o desenvolvimento, os testes e a avaliação do trabalho.

### 1.2 Escopo

O Museu Treze de Maio preserva e valoriza a cultura afro-brasileira em Santa Maria (RS). Além de gerir seu acervo, o museu precisa divulgar exposições, eventos, oficinas, novas aquisições e atividades com a comunidade. Hoje essa divulgação depende de redes sociais e canais informais.

O módulo de notícias permite que a equipe do museu cadastre, edite e publique notícias, e que os usuários cadastrados as acompanhem por meio de um feed. O módulo possui banco de dados próprio, cadastro de usuários e controle de acesso por perfil.

**Fora do escopo:** comentários, curtidas, notícias salvas, agenda de eventos e notificações (funcionalidades extras não implementadas nesta versão).

### 1.3 Definições e siglas

| Termo | Significado |
| --- | --- |
| ERS | Especificação de Requisitos de Software |
| RF | Requisito funcional |
| RNF | Requisito não funcional |
| RN | Regra de negócio |
| UC | Caso de uso |
| Feed | Lista de notícias publicadas, exibida aos usuários |
| Hash | Resultado de uma função de embaralhamento irreversível, usado para guardar senhas (BCrypt) |
| DAO | Data Access Object: classe responsável pelo acesso ao banco |
| JDBC | API Java de acesso a bancos de dados relacionais |
| Marcador | Trecho do texto da notícia, no formato `{{tipo:valor}}`, que representa imagem, vídeo ou link |

## 2. Descrição geral

### 2.1 Perspectiva do produto

O módulo é uma aplicação desktop em Java/JavaFX, que acessa um banco MySQL próprio (`museu_noticias`) e é independente do sistema de gerenciamento do acervo. Sua organização é em camadas:

| Camada | Responsabilidade |
| --- | --- |
| model | Classes de domínio e enums (`Usuario`, `Categoria`, `Noticia`, `Perfil`, `Situacao`) |
| dao | Acesso ao banco via JDBC, com interfaces e implementações |
| service | Regras de negócio, validações e controle de permissão |
| controller | Controle das telas JavaFX |
| view | Telas em FXML |
| util | Conexão, senha (BCrypt), sessão, arquivos e fotos |

### 2.2 Usuários e perfis

| Perfil | Quem é | Permissões |
| --- | --- | --- |
| Visitante | Pessoa sem cadastro | Cadastrar-se como leitor |
| Leitor | Comunidade negra santa-mariense e pesquisadores | Consultar o feed, filtrar, buscar, ler notícias e editar seus próprios dados |
| Editor | Equipe do museu | Tudo do leitor, mais criar, editar, publicar, arquivar e destacar as próprias notícias |
| Administrador | Gestão do museu | Tudo do editor, sobre qualquer notícia, mais gerenciar usuários e categorias |

### 2.3 Restrições

- Desenvolvimento exclusivamente em Java (versão 21).
- Interface gráfica em JavaFX, com telas em FXML.
- Maven como gerenciador de dependências.
- Banco de dados MySQL, acesso via JDBC com `PreparedStatement`.
- Credenciais do banco em arquivo de configuração externo ao código.
- Código-fonte em repositório público no GitHub.

### 2.4 Premissas

- O MySQL está instalado e em execução na máquina que roda o sistema.
- O programa é executado a partir da raiz do projeto, pois os caminhos das imagens são relativos a ela.
- As imagens enviadas ficam na pasta `uploads/`, e as fotos de perfil ficam no próprio banco.

## 3. Requisitos funcionais

### 3.1 Usuários e acesso

| Código | Requisito | Prioridade |
| --- | --- | --- |
| RF01 | O sistema deve permitir o cadastro público de leitores, informando nome, e-mail e senha. O perfil atribuído é sempre Leitor. | Essencial |
| RF02 | O sistema deve permitir login com e-mail e senha e logout. | Essencial |
| RF03 | O administrador deve poder criar usuários com qualquer perfil (administrador, editor ou leitor). | Essencial |
| RF04 | O administrador deve poder editar nome, e-mail e perfil dos usuários. | Essencial |
| RF05 | O administrador deve poder ativar e desativar usuários. Usuário desativado não consegue entrar no sistema. | Essencial |
| RF06 | Todo usuário logado deve poder editar seu próprio nome, e-mail e senha. | Essencial |
| RF07 | Todo usuário logado deve poder definir sua foto de perfil e sua biografia (até 500 caracteres), gravadas no banco. | Desejável |
| RF08 | O sistema deve criar um administrador inicial, por código, caso não exista nenhum. | Essencial |

### 3.2 Categorias

| Código | Requisito | Prioridade |
| --- | --- | --- |
| RF09 | O administrador deve poder cadastrar, renomear e ativar/desativar categorias (por exemplo: Exposições, Eventos, Acervo, Comunidade e Oficinas). | Essencial |
| RF10 | Somente categorias ativas devem estar disponíveis no cadastro de notícias e no filtro do feed. | Essencial |

### 3.3 Notícias

| Código | Requisito | Prioridade |
| --- | --- | --- |
| RF11 | Editor e administrador devem poder cadastrar notícias com título, resumo, texto, imagem de capa e categoria. O autor é o usuário logado. | Essencial |
| RF12 | O texto da notícia deve aceitar imagens, vídeos e links externos por meio de marcadores inseridos pelo formulário. | Desejável |
| RF13 | A notícia deve ter situação: rascunho, publicada ou arquivada. | Essencial |
| RF14 | Ao publicar, o sistema deve registrar a data de publicação, preservando a data original em republicações. | Essencial |
| RF15 | Editor e administrador devem poder editar, publicar, arquivar e devolver a rascunho notícias. | Essencial |
| RF16 | Editor e administrador devem poder marcar notícias publicadas como destaque. | Essencial |
| RF17 | O editor deve listar e gerenciar as próprias notícias; o administrador, todas. | Essencial |

### 3.4 Feed

| Código | Requisito | Prioridade |
| --- | --- | --- |
| RF18 | O feed deve listar somente notícias publicadas, da mais recente para a mais antiga. | Essencial |
| RF19 | As notícias em destaque devem ser exibidas no topo do feed, em carrossel que alterna automaticamente. | Essencial |
| RF20 | O feed deve permitir filtrar por categoria. | Essencial |
| RF21 | O feed deve permitir busca por palavra-chave no título, no resumo e no texto. | Essencial |
| RF22 | Qualquer usuário logado deve poder abrir a visualização completa de uma notícia publicada, com capa, imagens, vídeos e links. | Essencial |

## 4. Requisitos não funcionais

| Código | Categoria | Requisito |
| --- | --- | --- |
| RNF01 | Tecnologia | O sistema é desenvolvido em Java 21, com interface em JavaFX e telas em FXML. |
| RNF02 | Tecnologia | O projeto usa Maven para gerenciar dependências e construir o aplicativo. |
| RNF03 | Tecnologia | O banco de dados é MySQL, acessado por JDBC. |
| RNF04 | Segurança | Todo comando SQL com valores informados pelo usuário usa `PreparedStatement`, sem concatenação. |
| RNF05 | Segurança | As senhas são armazenadas com hash BCrypt, nunca em texto puro. |
| RNF06 | Segurança | As credenciais do banco ficam em arquivo de configuração fora do código-fonte e do controle de versão; o repositório contém apenas um arquivo de exemplo. |
| RNF07 | Segurança | As permissões são verificadas na camada de serviço, e não apenas ocultando botões na interface. |
| RNF08 | Segurança | A mensagem de falha no login é genérica e não revela se o e-mail existe. |
| RNF09 | Segurança | O banco é acessado por um usuário MySQL de aplicação, com privilégios restritos a SELECT, INSERT, UPDATE e DELETE. |
| RNF10 | Manutenibilidade | O código é organizado em camadas (model, dao, service, controller, view, util) e usa interfaces para os DAOs. |
| RNF11 | Manutenibilidade | O sistema aplica conceitos de POO: encapsulamento, herança (classe abstrata `Entidade`), polimorfismo (permissões por constante do enum `Perfil`) e interfaces (`GenericDAO`). |
| RNF12 | Usabilidade | Erros de validação e de regra de negócio são exibidos ao usuário em mensagens claras, sem detalhes técnicos. |
| RNF13 | Restrição de arquivos | Imagens de notícias aceitam JPG, PNG e GIF até 5 MB; fotos de perfil aceitam JPG e PNG até 2 MB e são validadas como imagem. |
| RNF14 | Desempenho | As listagens não carregam o texto completo das notícias nem as fotos de perfil; esses dados são lidos sob demanda. |
| RNF15 | Portabilidade | Os scripts SQL permitem recriar o banco completo e a carga inicial em qualquer máquina. |

## 5. Regras de negócio

| Código | Regra |
| --- | --- |
| RN01 | O e-mail é único no sistema e é armazenado em minúsculas. |
| RN02 | A senha deve ter no mínimo 6 caracteres. |
| RN03 | O cadastro público sempre cria usuário com perfil Leitor; somente o administrador altera perfis. |
| RN04 | Somente notícias publicadas aparecem no feed. Rascunhos e arquivadas não são visíveis aos leitores. |
| RN05 | Rascunhos e arquivadas só podem ser abertas pelo autor ou pelo administrador. |
| RN06 | Somente notícias publicadas podem ser destaque; ao arquivar, o destaque é removido. |
| RN07 | O editor só altera as próprias notícias; o administrador altera todas. |
| RN08 | O administrador não pode desativar a própria conta nem remover o próprio perfil de administrador. |
| RN09 | Usuários e categorias não são excluídos, apenas desativados, para preservar o histórico. |
| RN10 | Título, resumo, texto e categoria são obrigatórios; título tem até 200 caracteres e resumo até 500. |
| RN11 | A biografia tem no máximo 500 caracteres. |
| RN12 | Um usuário desativado não consegue fazer login. |

## 6. Casos de uso

### 6.1 Visão geral

| Código | Caso de uso | Atores |
| --- | --- | --- |
| UC01 | Cadastrar-se | Visitante |
| UC02 | Entrar e sair do sistema | Leitor, Editor, Administrador |
| UC03 | Consultar o feed (filtrar e buscar) | Leitor, Editor, Administrador |
| UC04 | Ler notícia completa | Leitor, Editor, Administrador |
| UC05 | Editar meus dados | Leitor, Editor, Administrador |
| UC06 | Gerenciar notícias | Editor, Administrador |
| UC07 | Gerenciar categorias | Administrador |
| UC08 | Gerenciar usuários | Administrador |

Relações: UC03 e UC04 exigem UC02 (login). Editor herda as funções do Leitor; Administrador herda as do Editor.

### UC01: Cadastrar-se

**Ator:** Visitante · **Requisitos:** RF01, RN01, RN02, RN03

**Pré-condição:** estar na tela de login.

**Fluxo principal:**

1. O visitante escolhe a opção de cadastro.
2. Informa nome, e-mail e senha.
3. O sistema valida os dados e confere se o e-mail já existe.
4. O sistema grava o usuário com perfil Leitor e senha em hash.
5. O sistema informa o sucesso e retorna ao login.

**Fluxos alternativos:**

- 3a. E-mail inválido ou senha com menos de 6 caracteres: o sistema avisa e não grava.
- 3b. E-mail já cadastrado: o sistema avisa e não grava.

**Pós-condição:** novo leitor ativo no banco.

### UC02: Entrar e sair do sistema

**Ator:** Leitor, Editor, Administrador · **Requisitos:** RF02, RNF05, RNF08, RN12

**Pré-condição:** possuir cadastro.

**Fluxo principal:**

1. O usuário informa e-mail e senha.
2. O sistema busca o usuário e confere a senha contra o hash.
3. O sistema verifica se o usuário está ativo.
4. O sistema abre a sessão e exibe o feed, com as opções de acordo com o perfil.
5. Para sair, o usuário aciona Sair; o sistema encerra a sessão e volta ao login.

**Fluxos alternativos:**

- 1a. Campos vazios: o sistema pede e-mail e senha.
- 2a. E-mail inexistente ou senha incorreta: o sistema exibe "E-mail ou senha inválidos".
- 3a. Usuário desativado: o sistema informa que a conta está desativada.

**Pós-condição:** sessão aberta (ou encerrada, no logout).

### UC03: Consultar o feed

**Ator:** Leitor, Editor, Administrador · **Requisitos:** RF18 a RF21, RN04

**Pré-condição:** usuário logado.

**Fluxo principal:**

1. O sistema exibe as notícias em destaque no topo, em carrossel.
2. Abaixo, lista as demais notícias publicadas, da mais recente para a mais antiga.
3. O usuário seleciona uma categoria e/ou digita uma palavra-chave.
4. O sistema atualiza a lista com o resultado do filtro.
5. O usuário pode limpar os filtros para voltar à lista completa.

**Fluxos alternativos:**

- 4a. Nenhuma notícia corresponde: o sistema exibe a mensagem de lista vazia.

**Pós-condição:** feed exibido conforme os filtros.

### UC04: Ler notícia completa

**Ator:** Leitor, Editor, Administrador · **Requisitos:** RF22, RN05

**Pré-condição:** usuário logado e notícia exibida no feed.

**Fluxo principal:**

1. O usuário aciona uma notícia do feed.
2. O sistema carrega a notícia completa.
3. O sistema exibe título, categoria, autor, data, capa e o texto, convertendo os marcadores em imagens e links.
4. Se houver link ou vídeo, o usuário o aciona e o sistema o abre no navegador.

**Fluxos alternativos:**

- 2a. Notícia não encontrada ou indisponível: o sistema avisa que não foi possível abrir.
- 3a. Imagem ausente no disco: o sistema exibe "\[imagem não encontrada\]" no lugar.

**Pós-condição:** notícia exibida.

### UC05: Editar meus dados

**Ator:** Leitor, Editor, Administrador · **Requisitos:** RF06, RF07, RNF13, RN01, RN02, RN11

**Pré-condição:** usuário logado.

**Fluxo principal:**

1. O usuário abre "Meus dados".
2. O sistema exibe nome, e-mail, foto e biografia atuais.
3. O usuário altera nome e e-mail e salva; ou altera a senha informando a atual e a nova; ou escolhe uma nova foto; ou edita a biografia.
4. O sistema valida e grava a alteração solicitada.
5. O sistema confirma o sucesso.

**Fluxos alternativos:**

- 4a. E-mail já usado por outro usuário: o sistema recusa.
- 4b. Senha atual incorreta ou nova senha com menos de 6 caracteres: o sistema recusa.
- 4c. Foto maior que 2 MB ou arquivo que não é imagem: o sistema recusa.
- 4d. Biografia acima de 500 caracteres: o sistema recusa.

**Pós-condição:** dados do usuário atualizados. O perfil nunca é alterado por esta tela.

### UC06: Gerenciar notícias

**Ator:** Editor, Administrador · **Requisitos:** RF11 a RF17, RN04, RN06, RN07, RN10

**Pré-condição:** logado como Editor ou Administrador.

**Fluxo principal (criar e publicar):**

1. O usuário aciona "Nova notícia".
2. Preenche título, resumo, texto e categoria, e opcionalmente escolhe a capa e insere imagens, vídeos ou links no texto.
3. Escolhe a situação (rascunho, publicada ou arquivada) e, se publicada, pode marcar destaque.
4. Aciona Salvar.
5. O sistema valida, define o autor como o usuário logado, registra a data de publicação (se publicada) e grava.
6. Se publicada, a notícia passa a aparecer no feed.

**Fluxo principal (gerenciar existentes):**

1. O usuário abre a gestão de notícias, que lista as suas notícias (o administrador vê todas).
2. Seleciona uma notícia e escolhe editar, publicar, arquivar, voltar a rascunho ou alterar destaque.
3. O sistema aplica a alteração e atualiza a lista.

**Fluxos alternativos:**

- 5a. Campo obrigatório vazio ou acima do limite: o sistema avisa e não grava.
- 3a. Destaque marcado em notícia não publicada: o sistema recusa.
- 2a. Editor tenta alterar notícia de outro autor: o sistema recusa (RN07).

**Pós-condição:** notícia gravada com a situação escolhida.

### UC07: Gerenciar categorias

**Ator:** Administrador · **Requisitos:** RF09, RF10, RN09

**Pré-condição:** logado como Administrador.

**Fluxo principal:**

1. O administrador abre "Categorias".
2. O sistema lista as categorias.
3. O administrador cria uma nova, renomeia uma existente ou ativa/desativa uma categoria.
4. O sistema valida e grava.
5. O sistema atualiza a lista.

**Fluxos alternativos:**

- 4a. Nome vazio, com mais de 60 caracteres ou já existente: o sistema recusa.

**Pós-condição:** categorias atualizadas; as desativadas deixam de aparecer no formulário e no filtro.

### UC08: Gerenciar usuários

**Ator:** Administrador · **Requisitos:** RF03, RF04, RF05, RN01, RN02, RN08, RN09

**Pré-condição:** logado como Administrador.

**Fluxo principal:**

1. O administrador abre "Usuários".
2. O sistema lista os usuários com foto, nome, e-mail, perfil e situação.
3. O administrador cria um usuário (nome, e-mail, senha e perfil), edita nome, e-mail e perfil de um existente, ou ativa/desativa um usuário.
4. O sistema valida e grava.
5. O sistema atualiza a lista.

**Fluxos alternativos:**

- 4a. E-mail já cadastrado ou senha curta: o sistema recusa.
- 4b. O administrador tenta desativar a si mesmo ou rebaixar o próprio perfil: o sistema recusa (RN08).

**Pós-condição:** usuários atualizados; usuário desativado não consegue entrar.

## 7. Rastreabilidade

| Requisito do enunciado | Requisitos deste documento |  |
| --- | --- | --- |
| Cadastro de usuários | RF01, RF03, RF04, RF06, RF07 |  |
| Login e logout com hash de senha | RF02, RNF05 |  |
| Perfis de acesso | RF03, RF04, RNF07, RN03, RN07 |  |
| Ativação e desativação de usuários | RF05, RN12 |  |
| Administrador criado por código | RF08 |  |
| Cadastro de notícias | RF11, RF12, RF15 |  |
| Situação da notícia | RF13, RF14, RN04 |  |
| Cadastro de categorias | RF09, RF10 |  |
| Feed (ordem, filtro, busca, leitura, destaque) | RF16 a RF22 |  |
| Tecnologia, camadas e POO | RNF01 a RNF04, RNF06, RNF10, RNF11 |  |

## 8. Anexos

- **Anexo A: Modelo do banco de dados** (diagrama entidade-relacionamento e modelo lógico, com as tabelas `usuario`, `categoria` e `noticia`).
- **Anexo B: Protótipo das telas** (login, cadastro, feed, notícia, formulário de notícia, gestão de notícias, categorias, usuários e meus dados).
- **Repositório:** [\[link do GitHub\]](https://github.com/VitorPBortoluzzi/Feed_noticias)
