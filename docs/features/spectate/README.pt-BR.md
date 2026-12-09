[English](README.md) | **Português**

# Assistir

`/assistir <jogador>` (alias `/spec`) deixa qualquer jogador assistir à partida de outro jogador, de qualquer servidor da rede.

## Histórias de usuário

- Como jogador, quero assistir à partida de um amigo a partir do lobby, para acompanhar sem entrar em uma fila.
- Como jogador, quero desligar os espectadores, para que ninguém assista às minhas partidas.
- Como membro da equipe, quero assistir a qualquer partida, para verificar denúncias.

## Como funciona

- O comando pergunta ao proxy onde o jogador está (`player.locate_request`). Se ele estiver offline, responde `spectate-offline`.
- Se o jogador estiver em outro servidor, o comando pergunta a esse servidor (`spectate.request`). O servidor responde com um de três resultados:
  - `ACCEPTED`: o jogador está jogando uma partida lá.
  - `NOT_PLAYING`: o jogador não está em uma partida, ou só está assistindo a uma.
  - `DISABLED`: o jogo não permite espectadores para esse jogador.
- Com `ACCEPTED`, o servidor marca o espectador para aquela partida por 30 segundos e ele é enviado para lá (`spectate-sending`). Ao chegar, ele assiste à partida com a hotbar de espectador.
- Se o jogador estiver no mesmo servidor, o espectador sai da partida em que estava e começa a assistir na hora.
- Assistir a si mesmo responde `spectate-self`. Um pedido ou uma conexão que falha responde `spectate-failed`.
- Cada jogo decide quem pode ser assistido (`NetworkSpectators.allowWhen`). No Duels, quem desligou a preferência `Espectadores` não pode ser assistido. A equipe com `muxe.spectate.bypass` ignora essa regra.
- Em um servidor sem jogo, todo jogador conta como `NOT_PLAYING`.

## Comandos

| Comando | Descrição | Permissão |
|---|---|---|
| `/assistir <jogador>`, `/spec <jogador>` | Assiste à partida de um jogador em qualquer lugar da rede. | Nenhuma |

## Permissões

| Permissão | Concede |
|---|---|
| `muxe.spectate.bypass` | Assiste a jogadores que desligaram os espectadores (padrão op). |

## Configuração

| Chave | Padrão | Descrição |
|---|---|---|
| `messages.spectate-self`, `spectate-offline`, `spectate-not-playing`, `spectate-disabled`, `spectate-sending`, `spectate-failed` | Textos em português no `config.yml` do core | Respostas do comando; `{player}` é o jogador assistido. |

## Pacotes

| Id | Destino | Política | Para quê |
|---|---|---|---|
| `spectate.request` | o servidor do jogador assistido | standard, 5 s | Id do espectador, nome do jogador assistido e se o espectador ignora a preferência. |
| `spectate.reply` | o servidor que pediu | standard, 5 s | `ACCEPTED`, `NOT_PLAYING` ou `DISABLED`. |

## Dados

Nenhum. O espectador fica marcado na memória do servidor da partida por 30 segundos.

## Métricas

Nenhuma.

## Integrações

- Core: `SpectateService` (`MuxeCore.spectating()`), `SpectateCommand` e a porta `Spectatable`.
- [API de minigames](../../architecture/minigame-api/README.pt-BR.md): o `MatchServer` entrega ao core o seu `NetworkSpectators`, e o `MatchService.expectWatcher` guarda o espectador para a partida.
- [Duels](../duels/README.pt-BR.md): a preferência `Espectadores`.

## Critérios de aceite

- [x] Um espectador vindo de outro servidor chega assistindo à partida do jogador (`MatchServiceTest`).
- [x] Um jogador fora de partida, ou que desligou os espectadores, não pode ser assistido, exceto pela equipe (`MatchServiceTest`).
- [x] O comando decide entre este servidor, outro servidor ou a resposta de offline (`SpectateRouteTest`).
- [x] Os pacotes sobrevivem à rede e todo servidor os conhece (`SpectatePacketsTest`).

## Falhas e recuperação

Se o proxy ou o servidor não responderem a tempo, o espectador recebe `spectate-failed` e nada muda. Se o espectador não chegar em 30 segundos, a marca expira e ele entra no servidor normalmente.

## Limitações conhecidas

- O nome do jogador assistido precisa ser exato; a busca é feita pelo proxy.
