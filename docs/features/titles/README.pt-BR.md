[English](README.md) | **Português**

# Títulos e cosméticos do lobby

O menu `Cosméticos` do baú da hotbar do lobby e os títulos: uma linha ou uma animação que flutua acima do jogador nos lobbies. Os títulos existem só nos servidores de lobby (tipo `LOBBY`); jogos, o servidor de autenticação e o servidor AFK nunca os mostram.

## Histórias de usuário

- Como jogador, abro o baú da hotbar e vejo os colecionáveis do lobby.
- Como jogador Ultra+, escolho um título (meu ping, meu tempo jogado, o ano em que entrei, minha medalha ou o Nyan Cat) e todos perto de mim no lobby o veem acima da minha cabeça.
- Como jogador, escolho se vejo o meu próprio título.

## Como funciona

- **Menu `Cosméticos`** (5 linhas, aberto pelo baú da hotbar): `Chapéus` (slot 11), `Capas` (13), `Efeitos` (15), `Gadgets` (28), `Títulos` (30), `Mensagem de entrada` (32) e `Efeitos de entrada` (34). Só `Títulos` funciona: a lore mostra os títulos que o jogador tem (`1/6 (16%)`), `Um título que aparece em cima de você.`, `Selecionado: <título>` (ou `Nenhuma`) e o item brilha enquanto há um título escolhido. Os outros botões dizem `Em breve.`.
- **Menu `Títulos`** (5 linhas): um botão por categoria com `tem/total (porcentagem%)`, `Voltar` no slot 39 (`Para Cosméticos`) e `Ver próprio título` no slot 44 (corante verde-limão ligado, cinza desligado; salvo como a preferência `show-own-title`).
- **Página da categoria** `Títulos: <categoria> (<página>/<páginas>)`: até 21 títulos nos slots 10 a 16, 19 a 25 e 28 a 34, com `Página anterior` (18) e `Próxima página` (26) quando há mais, `Voltar` (39, `Para Títulos`) e `Ver próprio título` (44). Cada título mostra `Prévia:` com os valores do próprio jogador, quem o inclui (`Incluso no ULTRA+`) e `Botão esquerdo: Selecionar`, `Selecionado.` (brilhando) ou `Bloqueado.`. Clicar no título escolhido o tira; clicar num bloqueado responde `messages.title-locked`.
- **Títulos de `Geral`**, todos `Incluso no ULTRA+`:

| Título | Acima do jogador |
|---|---|
| Ping | `&ePing: &a<cor><ms>ms`, verde abaixo de 80 ms, amarelo abaixo de 150, dourado abaixo de 300, vermelho acima |
| Clan | `&eMembro de &7...` (clans ainda não existem) |
| Tempo jogado | `&eTempo jogado: &b<horas> horas` (`hora` para uma hora) |
| Desde | `&eDesde &b<ano do primeiro login>` |
| Sua medalha | A medalha escolhida em negrito (`&6&l℧`); nada enquanto o jogador não tiver uma |
| Nyan Cat | O Nyan Cat animado: 21 linhas de 34 pixels, 4 quadros, um a cada 4 ticks |

- **Acima da cabeça:** cada linha é um suporte de armadura marcador invisível enviado só por pacote. Um título de uma linha tem o texto 2,59 blocos acima dos pés; o Nyan Cat começa 2,84 blocos acima dos pés com 0,23 entre as linhas. Os suportes acompanham o jogador a cada tick (teleporte só quando o jogador se mexeu, troca de nome só quando uma linha mudou) e vão para os jogadores no mesmo mundo a até 48 blocos que conseguem ver o jogador (o seletor de visibilidade da hotbar os esconde também), cada um no idioma de quem vê. O jogador vê o próprio título só com `Ver próprio título` ligado.
- **Por que o Nyan Cat nunca quebra:** no 1.8, os nomes sempre giram para ficar de frente para quem olha, em volta do próprio ponto. O Nyan Cat gravado usava duas colunas com meias linhas, que só se encaixam do ângulo em que foram colocadas; de qualquer outro lugar as metades se sobrepõem ou se afastam. Aqui cada linha tem a largura inteira da imagem num nome só, num único eixo vertical, então ela fica sempre inteira de frente para cada jogador. Os nomes são enviados por pacote, então o limite de 64 caracteres da API do Bukkit não vale, e trechos da mesma cor dividem um código de cor (as linhas têm no máximo 72 caracteres).
- **Posse:** o `access` de um título (`everyone`, `vip`, `ultra`, `ultra-plus`) é dado por `muxe.cosmetic.vip`, `muxe.cosmetic.ultra`, `muxe.cosmetic.ultraplus` ou `muxe.cosmetic.all`; um título dado como cosmético (categoria `lobby-title`) também conta. A migração V24 dá `muxe.cosmetic.ultraplus` ao grupo `ultra+`. A escolha fica salva como o cosmético selecionado de `lobby-title` (`nenhum` para nenhum).
- **Tempo jogado:** todo servidor soma o tempo que o jogador passou nele em `core.player_playtime`, a cada 5 minutos e quando ele sai (`PlaytimeTracker`, `AddPlaytimeCommand`, `FindPlaytimeQuery`). O título mostra o total salvo mais a sessão atual.

## Comandos

Nenhum. Os menus abrem pelo baú da hotbar.

## Permissões

| Permissão | Padrão | Descrição |
|---|---|---|
| `muxe.cosmetic.ultraplus` | grupo `ultra+` | Tem os títulos `Incluso no ULTRA+`. |
| `muxe.cosmetic.all` | false | Tem todos os títulos. |

## Configuração

`config.yml` do core, com o inglês em `lang/en.yml`:

| Chave | Padrão | Descrição |
|---|---|---|
| `titles.ping`, `ping-colors`, `ping-worst` | `{color}{ping}ms`, `80:&a`, `150:&e`, `300:&6`, `&c` | Como `{ping}` é escrito e colorido. |
| `titles.hour`, `hours`, `no-clan`, `no-medal`, `height` | `{hours} hora`, `{hours} horas`, `&7...`, `&7...`, `2.09375` | `{played}`, os marcadores sem valor e a altura dos títulos de uma linha acima dos pés. |
| `titles.categories.<id>` | `geral` | `slot`, `item` e `titles.<id>` com `slot`, `access`, `item` e `text` (`{ping}`, `{clan}`, `{played}`, `{year}`, `{medal}`) ou `animation` (um `titles/<nome>.yml` dentro do jar com `frames`), `preview`, `height`, `spacing` e `frame-ticks`. |
| `menus.collectibles` | veja o arquivo | Título, linhas, as linhas `count`, `selected`, `none` e `click` e `entries.<id>` com `slot`, `item`, `description` e `opens: titles`. |
| `menus.titles` | veja o arquivo | Título, linhas, `category-lore`, `back` e `own-title` (`slot`, `shown`, `hidden`, `lore`, `enable`, `disable`). |
| `menus.title-page` | veja o arquivo | Título, linhas, `slots`, `previous`, `next`, `back` e `texts` (`preview-title`, `preview`, `select`, `selected`, `locked`, `access.<nível>`). |
| `messages.title-locked`, `collectibles-soon` | `&cVocê não possui este título.`, `&cEm breve.` | Respostas dos menus. |

## Pacotes

Nenhum entre servidores. Acima da cabeça, só os pacotes de entidade do 1.8 dos suportes de armadura.

## Dados

- `core.player_playtime` (migração V24): `player_id`, `seconds` e `updated_at`.
- O título escolhido é o cosmético selecionado da categoria `lobby-title` (`core.selected_cosmetics`).

## Métricas

Nenhuma.

## Integrações

- [Hotbar](../hotbar/README.pt-BR.md): o baú do slot 5 abre `Cosméticos`.
- [Preferências](../preferences/README.pt-BR.md): `show-own-title`.
- [Cargos e tags](../ranks-and-tags/README.pt-BR.md): a medalha de `Sua medalha`.

## Critérios de aceitação

- [x] Os menus seguem os exports, em português e inglês (`TitlePagesTest`).
- [x] Cada título monta os seus valores e o Nyan Cat tem 4 quadros de 21 linhas inteiras (`TitleTextTest`).
- [x] A etiqueta é uma coluna por título, só teleporta quando há movimento, só renomeia as linhas que mudaram e acompanha cada jogador que vê (`TitleTagTest`).
- [x] O tempo jogado soma as sessões sem contar duas vezes (`PlaytimeTrackerTest`, `AddPlaytimeHandlerTest`, `PostgresPlaytimeRepositoryIntegrationTest`).
- [ ] Conferido no jogo, com vários jogadores olhando um título de lados diferentes.

## Falhas e recuperação

Se os títulos ou a conta não carregarem, o jogador fica sem título até entrar de novo; uma falha ao salvar vai para o log. O tempo ainda não salvo se perde se o servidor cair, no máximo 5 minutos.

## Limitações conhecidas

- Só existe a categoria `Geral`; as outras categorias precisam dos exports.
- `Clan` mostra `...` até os clans existirem.
- Os outros botões de `Cosméticos` ainda não existem.
