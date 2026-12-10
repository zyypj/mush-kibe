[English](README.md) | **Português**

# SkyWars

SkyWars para a rede Muxe. Fica no `minigames:skywars` (`Muxe-SkyWars`) e roda nos servidores do grupo `skywars`.

## Histórias de usuário

- Como jogador, quero lutar contra outros jogadores em ilhas flutuantes até que só o meu time sobreviva.

## Como funciona

O plugin ainda é só um esqueleto (`SkyWarsPlugin` e `SkyWarsBootstrap`). Ele carrega os seus modos de jogo da configuração e cria o bootstrap da [API de minigames](../../architecture/minigame-api/README.pt-BR.md), que cria o [motor de jogo](../../architecture/game-engine/README.pt-BR.md) para o SkyWars e registra as suas métricas. Para por aí: não tem schema de arena, então o `/arena` não é registrado e nenhuma arena pode ser configurada, e nunca sobe o servidor de partidas, então não abre salas, não publica salas (`play.rooms`) e não joga nenhuma partida. A jogabilidade (ilhas, baús, kits, abates, vitória) ainda não foi implementada.

## Comandos

Nenhum ainda.

## Permissões

Nenhuma ainda.

## Configuração

`plugins/Muxe-SkyWars/config.yml`:

| Chave | Padrão | Descrição |
|---|---|---|
| `knockback.default` | `skywars` | [Perfil de knockback](../../development/core-api/README.pt-BR.md#knockback) das partidas, por enquanto com os mesmos valores do BedWars. |
| `modes.<id>.display-name` | `SkyWars Solo`, `SkyWars Duplas` | Nome mostrado aos jogadores. |
| `modes.<id>.min-players` | `2` (solo), `4` (duplas) | Jogadores necessários para iniciar a contagem regressiva. |
| `modes.<id>.max-players` | `12` (solo), `24` (duplas) | Jogadores por partida. |
| `modes.<id>.team-size` | `1` (solo), `2` (duplas) | Jogadores por time. |

Os nomes dos modos em inglês (`SkyWars Solo`, `SkyWars Doubles`) ficam no `lang/en.yml`.

## Pacotes

Nenhum ainda.

## Dados

Nenhum ainda.

## Métricas

`muxe_matches_active{game="skywars"}` e `muxe_arenas_available{game="skywars"}`. As duas ficam em `0` enquanto nenhum servidor de partidas informa o motor.

## Integrações

- [Lobby](../lobby/README.pt-BR.md): `/jogar skywars`.
- [Hotbar](../hotbar/README.pt-BR.md): o item `SKY WARS` do seletor de jogos manda o jogador para o grupo `skywars`.
- [Sala customizada](../custom-room/README.pt-BR.md): `Sky Wars` aparece em `Selecionar modo` e não faz nada.
- [Motor de jogo](../../architecture/game-engine/README.pt-BR.md).
- [API de minigames](../../architecture/minigame-api/README.pt-BR.md): como a jogabilidade será feita.

## Critérios de aceitação

- [x] Os modos são carregados da configuração (testes do motor).
- [ ] Os critérios de jogabilidade serão escritos junto com as histórias de jogabilidade.

## Falhas e recuperação

O plugin depende do Muxe-Core (`depend`), então o servidor não o habilita sem o Muxe-Core. Se o bootstrap falhar, o plugin registra `Muxe-SkyWars failed to start` no log e se desabilita.

## Limitações conhecidas

A jogabilidade não foi implementada: sem setup de arenas, sem salas e sem partidas, então um jogador mandado para um servidor `skywars` não tem o que jogar. As políticas dos modos (reconexão, sair antes do início, compensação em desligamento e em crash) serão documentadas aqui quando existirem.
