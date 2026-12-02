# Trabalho Final: Módulo de Notícias do Museu Treze de Maio

**Laboratório de Desenvolvimento de Software**

O Museu Treze de Maio, instituição dedicada à preservação e valorização da cultura afro-brasileira em Santa Maria, já conta com um sistema para o gerenciamento do seu acervo.

Além de guardar e organizar a sua história, o museu também precisa comunicar o que acontece no dia a dia: exposições, eventos, atividades com a comunidade, novas aquisições do acervo, oficinas e datas comemorativas.

Hoje essa divulgação depende de redes sociais e de canais informais. A proposta deste semestre é desenvolver um novo módulo do sistema do museu: um módulo de notícias, com banco de dados próprio, cadastro de usuários e um feed de notícias alimentado pela equipe do museu.

---

## Objetivo Geral

Projetar, desenvolver e implantar um módulo de notícias para o Museu Treze de Maio, que permita à equipe do museu cadastrar e publicar notícias e aos usuários cadastrados acompanharem essas publicações por meio de um feed.

---

## Tarefa

Vocês (alunos) foram designados como a equipe de desenvolvimento responsável por criar o módulo de notícias do Museu Treze de Maio.

A solução deverá atender às necessidades de múltiplos usuários:

- Equipe do Museu (para cadastro, edição e publicação das notícias)
- Pesquisadores
- Comunidade negra santa-mariense

O projeto será dividido em três fases principais.

---

## Escopo do Módulo

O módulo deve contemplar, no mínimo, as funcionalidades abaixo:

### Cadastro de usuários

- Cadastro com nome, e-mail, senha e perfil de acesso.
- Login e logout, com senhas armazenadas de forma segura (*hash*, nunca em texto puro).
- Perfis de acesso com permissões diferentes, por exemplo:
  - **Administrador:** gerencia usuários e categorias;
  - **Editor:** equipe do museu, cadastra e publica notícias;
  - **Leitor:** comunidade, acompanha o feed.
- Edição dos dados do próprio usuário e ativação/desativação de usuários pelo administrador.
- Vocês podem criar um administrador via código e, a partir deste usuário, cadastrar outros.
- Caso desejem, podem usar o Spring Security por conta e risco.

### Cadastro de notícias

- Título, resumo, texto, imagem de capa, categoria, autor e data de publicação.
- Situação da notícia: **rascunho**, **publicada** ou **arquivada**. Somente notícias publicadas aparecem no feed.
- Cadastro de categorias (ex.: exposições, eventos, acervo, comunidade, oficinas).

### Feed de notícias

- Listagem das notícias publicadas, da mais recente para a mais antiga.
- Filtro por categoria e busca por palavra-chave.
- Visualização completa da notícia.
- Possibilidade de marcar notícias como destaque, exibidas no topo do feed.

---

## Funcionalidades Extras

Funcionalidades extras podem ser propostas pela equipe a partir do levantamento de requisitos (ex.: comentários, curtidas, notícias salvas, agenda de eventos, notificações de novas publicações).

> **Atenção:** funcionalidades extras não substituem as obrigatórias.
