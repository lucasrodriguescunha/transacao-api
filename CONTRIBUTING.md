# Guia de contribuição — fluxo de branches (Git-flow)

Este repositório segue o **Git-flow**. Todo mundo da equipe deve criar, nomear e mesclar branches conforme este documento.

## Visão geral

```
master   ──●───────────────────────●──────────●────   produção (tags vX.Y.Z)
            \                     / \        /
hotfix/*     \                   /   ●──────●         correção urgente
              \                 /            \
release/*      \           ●───●              \       estabilização da versão
                \         /     \              \
develop   ───────●───●───●───────●──────────────●──   integração
                  \     /
feature/*          ●───●                              trabalho do dia a dia
```

## Branches permanentes

| Branch    | Papel                                                         | Recebe merge de                                  |
| --------- | ------------------------------------------------------------- | ------------------------------------------------ |
| `master`  | Código em produção. Cada commit aqui é uma versão publicada.  | `release/*`, `hotfix/*`                          |
| `develop` | Integração do que entra na próxima versão. Base do dia a dia. | `feature/*`, `bugfix/*`, `release/*`, `hotfix/*` |

Regras para as duas:

- **Nunca** commitar direto: toda mudança entra por Pull Request.
- **Nunca** reescrever o histórico (`push --force`, `rebase` de commits já publicados).
- Nunca são apagadas.

Por enquanto, as três regras são convenção da equipe: nada as impõe automaticamente. Quando o repositório estiver no GitHub, configure a proteção de `master` e `develop` (Settings → Rules) para recusar push direto, force push e exclusão. No `master`, o único merge aceito deve ser o merge commit.

## Branches temporárias

| Tipo        | Sai de    | Volta para               | Para quê                                             |
| ----------- | --------- | ------------------------ | ---------------------------------------------------- |
| `feature/*` | `develop` | `develop`                | Funcionalidade nova ou melhoria                      |
| `bugfix/*`  | `develop` | `develop`                | Correção de bug que ainda não chegou em produção     |
| `release/*` | `develop` | `master` **e** `develop` | Preparar uma versão (ajustes finais, bump de versão) |
| `hotfix/*`  | `master`  | `master` **e** `develop` | Correção urgente de bug em produção                  |

Depois do merge, a branch temporária é apagada (local e remota).

## Nomenclatura

Formato: `<tipo>/<descrição-curta>`

- Tudo em minúsculas, sem acentos, palavras separadas por hífen (kebab-case).
- Descrição curta e objetiva (2 a 5 palavras), dizendo **o que** a branch entrega.
- Se houver issue, prefixe a descrição com o número: `feature/42-mapa-de-casos`.
- `release/*` e `hotfix/*` usam o número da versão ([SemVer](https://semver.org/lang/pt-BR/)), sem o `v`: `release/1.2.0`, `hotfix/1.2.1`.

| ✅ Certo                    | ❌ Errado                 | Por quê                   |
| --------------------------- | ------------------------- | ------------------------- |
| `feature/filtro-por-bairro` | `Feature/FiltroPorBairro` | Maiúsculas / sem hífen    |
| `feature/42-mapa-de-casos`  | `feature/ajustes`         | Descrição vaga            |
| `bugfix/grafico-sem-dados`  | `lucas/correcao`          | Nome de pessoa não é tipo |
| `release/1.2.0`             | `release/versao-nova`     | Release precisa do número |
| `hotfix/1.2.1`              | `fix-login`               | Sem prefixo de tipo       |

## Passo a passo

Os comandos abaixo usam `./mvnw` (Git Bash, Linux ou macOS). No PowerShell, use `.\mvnw.cmd` e ponha cada opção `-D` entre aspas: `.\mvnw.cmd versions:set "-DnewVersion=1.2.0" "-DgenerateBackupPoms=false"`.

### Feature (ou bugfix)

```bash
git switch develop
git pull
git switch -c feature/filtro-por-bairro

# ... commits ...

git push -u origin feature/filtro-por-bairro
```

Abra o Pull Request **para `develop`**. Para manter a branch atualizada enquanto trabalha:

```bash
git fetch origin
git merge origin/develop
```

### Release

```bash
git switch develop
git pull
git switch -c release/1.2.0

./mvnw versions:set -DnewVersion=1.2.0 -DgenerateBackupPoms=false   # atualiza o pom.xml
git commit -am "chore: versão 1.2.0"
git push -u origin release/1.2.0
```

A partir daqui a branch só recebe **correções** — nada de funcionalidade nova. Quando estiver estável:

1. Abra um PR de `release/1.2.0` para `master` e faça o merge.
2. Crie a tag no `master`:
   ```bash
   git switch master
   git pull
   git tag -a v1.2.0 -m "Versão 1.2.0"
   git push origin v1.2.0
   ```
3. Abra um PR de `release/1.2.0` para `develop`, para levar de volta as correções feitas durante a release.
4. Apague a branch `release/1.2.0`.

### Hotfix

```bash
git switch master
git pull
git switch -c hotfix/1.2.1

# ... correção ...

./mvnw versions:set -DnewVersion=1.2.1 -DgenerateBackupPoms=false
git commit -am "chore: versão 1.2.1"
git push -u origin hotfix/1.2.1
```

Depois, o mesmo roteiro da release: PR para `master`, tag `v1.2.1`, PR para `develop` e apagar a branch. Se houver uma `release/*` aberta, o hotfix também deve ser mesclado nela.

## Pull Requests

- Destino correto: `feature/*` e `bugfix/*` → `develop`; `release/*` e `hotfix/*` → `master` (e depois `develop`). Uma `release/*` aberta recebe `bugfix/*` com as correções dela e os `hotfix/*` do `master`.
- Não há CI conferindo o destino e o nome da branch: confira os dois antes de abrir. Um PR do `develop` direto para o `master` ou de uma branch como `alfa` ou `fix_login`, por exemplo, não deve ser aceito.
- Antes de abrir, rode localmente e garanta que passa (compila, testa e empacota):
  ```bash
  ./mvnw verify
  ```
- Peça a revisão de outra pessoa da equipe sempre que puder. Ela é recomendada, mas não obrigatória: o GitHub não exige aprovação para o merge, porque o autor não pode aprovar o próprio PR e a equipe nem sempre está disponível.
- PRs pequenos e com um único assunto; descreva o que mudou e como testar.
- Estratégia de merge:
  - `feature/*` e `bugfix/*` → `develop`: **squash merge** (um commit por funcionalidade).
  - `release/*` e `hotfix/*` → `master` / `develop`: **merge commit** (`--no-ff`), para preservar o histórico da versão.

## Versionamento

As versões seguem SemVer (`MAJOR.MINOR.PATCH`) e são marcadas com tag anotada `vX.Y.Z` no `master`:

- **MAJOR** — mudança incompatível com a versão anterior.
- **MINOR** — funcionalidade nova, compatível (vem de uma `release/*`).
- **PATCH** — correção (normalmente vem de um `hotfix/*`).

A versão do projeto fica na tag `<version>` do `pom.xml`, e o `versions:set` da release ou do hotfix já a atualiza. Confira que a tag criada no `master` é a mesma versão do `pom.xml`.

## Resumo rápido

| Quero...                         | Crio a partir de | Nome              | PR para                    |
| -------------------------------- | ---------------- | ----------------- | -------------------------- |
| Desenvolver uma funcionalidade   | `develop`        | `feature/<desc>`  | `develop`                  |
| Corrigir bug ainda não publicado | `develop`        | `bugfix/<desc>`   | `develop`                  |
| Fechar uma versão                | `develop`        | `release/<X.Y.Z>` | `master`, depois `develop` |
| Corrigir bug em produção         | `master`         | `hotfix/<X.Y.Z>`  | `master`, depois `develop` |
