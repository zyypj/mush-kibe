[English](README.md) | **Português**

# Menus de jogar

Os menus que começam um jogo: os menus de modos de um jogo, o menu de mapas e o menu de todos os modos. Eles ficam no Muxe-Core, então abrem do mesmo jeito em qualquer servidor: o lobby principal, o lobby de um jogo ou um servidor de partida.

## Histórias de usuário

- Como jogador, clico no botão de The Bridge do seletor de jogos em qualquer lobby e escolho o modo ali mesmo, sem antes ir ao lobby de Duels.
- Como jogador, vejo quantas pessoas jogam cada modo e o top diário de winstreak antes de entrar.
- Como VIP, escolho o mapa, guardo os meus mapas favoritos e procuro um mapa pelo nome, em qualquer servidor.
- Como jogador, clico em `Editar inventário` num menu de Duels fora do lobby de Duels e chego lá com o editor de kit aberto.

## Como funciona

- **Menus por jogo** (`play.games.<jogo>.menus.<id>`): cada menu tem título, linhas, um slot de voltar opcional e os seus botões. Um menu aberto a partir de outro menu tem `Voltar` (`play.games.<jogo>.back`, `{back}` é o título do menu para onde volta); um menu aberto direto não tem.
- **Botões** (`buttons.<id>`): `slot`, `item` e uma `action`:
  - `play`: entra no modo (`mode`) pelo matchmaking, numa sala de qualquer servidor do jogo; num servidor de partida, entra primeiro numa sala daquele servidor.
  - `maps`: abre o menu de mapas do modo, para jogadores com a `map-permission` do jogo (`map-vip-only` para os outros, `map-none` quando o modo não tem arena).
  - `menu`: abre outro menu do mesmo jogo (`menu`), opcionalmente para um modo (`mode`), como o menu de duelos do BedWars abre o menu do modo.
  - `game`: manda o jogador para os servidores de outro jogo (`group`).
  - `soon`: responde `coming-soon`.
  - `custom`: executa uma ação que o jogo registra (`id`, `value`). Quando o servidor não a tem, o jogador é mandado para o jogo, e a ação roda lá assim que ele chega. O Duels registra `edit-kit`, que abre o editor do kit da família em `value`.
- **Menus de modo**: quando um menu é aberto para um modo (o menu `mode` do BedWars), `{mode}` no título e os botões sem `mode` próprio usam esse modo.
- **Textos**: `{mode}` é o nome do modo, `{variant}` o nome do modo sem a família (`2v2` em `The Bridge 2v2`), `{players}` os jogadores nas salas do modo (nos botões `menu`, de todos os modos que o menu joga; nos botões `game`, dos servidores daquele jogo), e uma linha de lore `{top}` vira o top diário de winstreak. `amount-players: true` mostra os jogadores como quantidade do item (1 a 64).
- **Modelos** (`templates.<id>`): um botão com `template` usa o nome e a lore do modelo quando o seu item não tem, e o item inteiro quando não tem `item`.
- **Top diário de winstreak** (`top`): o core lê das tabelas de cada jogo (`bedwars.player_stats`, `duels.player_stats`), com o dia de `America/Sao_Paulo`, por `FindPlayTopQuery`. A chave de um botão `play` é `top-key` com o seu modo (`{mode}` no BedWars, `modo:{mode}` no Duels); os outros botões definem `top` (uma família de Duels). Os tops ficam guardados por `play.tops.refresh-seconds` (60) e são lidos de novo quando um menu abre depois disso. `nobody` preenche as posições vazias; com `empty`, só aparecem os jogadores do top, ou a linha `empty` quando não há nenhum. Os nomes têm a cor da maior tag do jogador.
- **Menu de mapas** (`maps`): as arenas do modo que os servidores do jogo publicam, em páginas nos `slots`, cada uma com as salas disponíveis e o total. Com `favourite` definido (BedWars), os favoritos vêm primeiro e ficam salvos por jogo em `core.favourite_maps`: botão direito adiciona ou remove um, `random` entra num favorito aleatório (`map-no-favourites` sem nenhum) e `search` filtra pelo nome digitado no chat (sem diferenciar acentos; `map-search`, `map-search-none`). O Duels não tem nenhum dos dois. O menu de mapas tem `Voltar` quando aberto a partir de um menu de modo.
- **Desafios**: `/duel` abre o menu de todos os modos do Duels; um modo ou mapa escolhido ali desafia o jogador em vez de entrar, e os botões `game` respondem `challenge-mode-unavailable`.
- **Jogar novamente**: num servidor de partida, `Jogar novamente` abre o menu do modo do BedWars, e o menu de mapas do Duels quando o jogador escolhe o mapa de novo.
- **Seletor de jogos e NPCs**: um botão do seletor de jogos com `game` e `menu` (`menu: the_bridge`, ou `menu: mode:solo` para um menu de modo) abre esse menu em qualquer servidor; sem `menu`, ou com um menu que o jogo não tem, manda o jogador para o jogo. Os NPCs dos lobbies de BedWars e Duels abrem os mesmos menus, assim como um NPC do lobby principal cuja ação indica um menu (`duels:the_bridge`, veja [NPCs](../npcs-and-holograms/README.pt-BR.md)).

## Comandos

Nenhum.

## Permissões

| Permissão | Concede |
|---|---|
| `muxe.bedwars.map-select` | Escolher o mapa nos menus do BedWars (`play.games.bedwars.map-permission`). |
| `muxe.duels.map-select` | Escolher o mapa nos menus do Duels (`play.games.duels.map-permission`). |

## Configuração

`config.yml` do core, com os textos em inglês nos mesmos caminhos de `lang/en.yml`.

| Chave | Padrão | Descrição |
|---|---|---|
| `play.tops.refresh-seconds` | `60` | Por quanto tempo um top diário fica guardado antes de ser lido de novo. |
| `play.games.<jogo>.map-permission` | `muxe.<jogo>.map-select` | Permissão para escolher o mapa. |
| `play.games.<jogo>.top-key` | `{mode}` | Chave do top de um botão `play`. |
| `play.games.<jogo>.top` | | `lines` (`{name}`, `{value}`), `nobody` ou `empty`. |
| `play.games.<jogo>.modes.<modo>` | | `name` e `variant` de cada modo, usados também pelas mensagens de sala. |
| `play.games.<jogo>.back` | flecha | O item `Voltar`; `{back}` é o menu para onde volta. |
| `play.games.<jogo>.templates.<id>` | | Nome, lore ou item compartilhados por botões. |
| `play.games.<jogo>.menus.<id>` | BedWars `mode` e `duels`; Duels `all` e um por família | `title`, `rows`, `back-slot` e `buttons.<id>` (`slot`, `action`, `mode`, `menu`, `group`, `id`, `value`, `top`, `amount-players`, `template`, `item`). |
| `play.games.<jogo>.maps` | | `title` (`{mode}`, `{page}`, `{pages}`), `rows`, `slots`, `back-slot`, `map` e `favourite` (`{map}`, `{available}`, `{total}`), `random`, `search`, `previous`, `next`. |
| `messages.map-*`, `messages.coming-soon`, `messages.challenge-mode-unavailable` | textos em português | Respostas dos menus. |

## Pacotes

Nenhum próprio. As contagens de jogadores e as arenas vêm de `play.rooms`, que todo servidor de partida envia para todos os servidores, e a entrada usa `play.join_request` (veja [API de minigames](../../architecture/minigame-api/README.pt-BR.md)).

## Dados

- `core.favourite_maps` (migração do core V25): `player_id`, `game`, `arena`, `created_at`. `ToggleFavouriteMapCommand` e `FindFavouriteMapsQuery`.
- Chave do Redis `play.arrival:<id do jogador>` (60 s): a ação `custom` esperando o jogador no jogo para onde ele foi mandado (`Arrival`, `PlayArrivals`).
- Os tops são lidos das tabelas dos jogos, nunca escritos.

## Métricas

Nenhuma.

## Integrações

- [Hotbar](../hotbar/README.pt-BR.md): botões do seletor de jogos com `menu`.
- [NPCs e hologramas](../npcs-and-holograms/README.pt-BR.md): NPCs de jogo cuja ação indica um menu.
- [Duels](../duels/README.pt-BR.md) e [BedWars](../bedwars/README.pt-BR.md): NPCs, `/duel`, o editor de kit e `Jogar novamente` abrem estes menus.
- [API de minigames](../../architecture/minigame-api/README.pt-BR.md): matchmaking (`MatchConnector`, `RoomDirectory`).

## Critérios de aceitação

- [x] Os menus mantêm o layout dos antigos menus do BedWars e do Duels, em português e inglês (`PlaySettingsTest`, `CorePlayMenusTest` do Duels).
- [x] Todo modo de Duels está no menu do core da sua família, e os botões do editor de kit abrem o kit da sua família (`CorePlayMenusTest`).
- [x] Os botões mostram o nome do modo, a variante, os jogadores e o top diário; os botões `menu` contam todos os modos do menu e os botões `game` os seus servidores (`PlayRendererTest`, `TopLinesTest`).
- [x] Os tops são lidos uma vez por intervalo e por jogo (`PlayTopsTest`); a consulta usa o dia de São Paulo e a tabela de cada jogo (`PlayHandlersTest`, `PostgresPlayRepositoriesIntegrationTest`).
- [x] Os mapas favoritos são salvos por jogo, e os favoritos antigos do BedWars são mantidos (`PlayHandlersTest`, `PostgresPlayRepositoriesIntegrationTest`); os favoritos vêm primeiro e a busca ignora acentos (`MapOrderTest`).
- [x] Um botão do seletor de jogos abre o menu que indica, e manda o jogador para o jogo sem ele (`ButtonActionsTest`, `MenuTargetTest`).
- [x] Uma ação `custom` sobrevive à ida até o jogo (`ArrivalTest`).

## Falhas e recuperação

- Um top que falha ao carregar é registrado como aviso, e o menu o mostra vazio.
- Uma falha ao carregar os favoritos mostra o menu de mapas sem favoritos.
- Quando o jogador não pode ser mandado para o jogo de uma ação `custom`, ele recebe `connect-failed`; a ação guardada expira em 60 s.
