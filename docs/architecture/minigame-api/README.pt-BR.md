[English](README.md) | **Português**

# API de minigames

A camada sobre a qual todo jogo é feito. O [motor de jogo](../game-engine/README.pt-BR.md) dá as peças de baixo nível (mundos, mapas, células, setup de arena, modos, a contagem). A API de minigames roda as partidas com elas: o ciclo de vida, entrada e saída, times, mortes, renascimento, espectadores, o placar, títulos, chat, matchmaking, a fiação do servidor e os [cosméticos](#cosméticos) compartilhados por todos os jogos. Um jogo declara a arena, as regras e os ganchos do que só ele faz.

Código: `minigames/api/src/main/java/br/com/muxe/minigame/api`. Módulo `minigames:api`, embutido no jar de cada jogo junto com o motor.

## Criando um jogo

Um jogo é feito destas peças:

| Peça | O que o jogo escreve |
|---|---|
| Schema da arena | Os passos do `/arena`, com `ArenaSchema.builder(modes)`. |
| Arena | A arena tipada (um `MatchArena`) lida do rascunho salvo com `ArenaView`, ou `StandardArena` quando os passos padrão bastam. |
| `Minigame<A, S>` | O id, as `MatchRules`, como ler uma arena e como abrir o estado de uma partida nova. |
| `MatchState` | O que acontece numa partida que só esse jogo faz, por ganchos. Todo gancho tem um padrão. |
| `GameHandlers<S>` | Opcional. Os eventos de uma partida em jogo: blocos, interações, explosões, dano, coleta de itens. |

```java
public final class SkyWarsGame implements Minigame<StandardArena, SkyWarsMatch> {

    public String id() {
        return "skywars";
    }

    public MatchRules rules() {
        return MatchRules.defaults("mxsw").breakingAnything();
    }

    public StandardArena arena(LoadedArena loaded) {
        return StandardArena.from(loaded);
    }

    public SkyWarsMatch open(MatchRuntime<SkyWarsMatch> runtime, StandardArena arena) {
        return new SkyWarsMatch(runtime, arena);
    }
}
```

```java
ArenaSchema schema = ArenaSchema.builder(modes)
    .waiting()
    .spectator()
    .voidHeight()
    .teamSpawn()
    .step(CHESTS)
    .fixedTeams(modesSection)
    .build();
```

O bootstrap liga o resto:

```java
MinigameBootstrap minigame = new MinigameBootstrap(plugin, core, "skywars", modes, messages, commands, config);
if (minigame.isLobby()) {
    minigame.setup(schema);
    return;
}
MatchServer<StandardArena, SkyWarsMatch> server = minigame.matches(new SkyWarsGame(), MatchSettings.from(config), MatchEvents.NONE);
server.listen(new SkyWarsHandlers());
```

## Schema da arena

`ArenaSchema` é o `SetupSchema` do motor, montado de forma declarativa:

| Builder | Adiciona |
|---|---|
| `waiting()` | `espera` (spawn da área de espera) e `area-espera` (a região apagada quando a partida começa). |
| `spectator()` | `espectador`, onde mortos e espectadores aparecem. |
| `voidHeight()` | `void`, a altura abaixo da qual o jogador morre. |
| `teamSpawn()` | `spawn` de cada time, também a âncora que posiciona os outros passos de time. |
| `step(...)` | Os passos do próprio jogo, na ordem da checklist. |
| `stepsFor(modos, ...)` | Passos que só alguns modos têm. |
| `anchor(passo)` | O passo de time que posiciona os outros passos de time (`teamSpawn()` define `spawn`). |
| `linked(...)` | Blocos achados sozinhos em volta da âncora, como uma cama. |
| `deriving(...)` | Dados calculados do mapa no `/arena salvar` e guardados no rascunho (`SetupSchema.derive`). |
| `fixedTeams(...)` | Os times fixos de um modo, à mão ou de `modes.<id>.fixed-teams`. A quantidade precisa bater com o modo. |

`ArenaView` lê o rascunho salvo com tipos: `point(passo)`, `point(passo, time)` (falha quando falta), `points(...)`, `height(passo)`, `optionalHeight(passo)` e `perTeam(leitor)`. `StandardArena` lê os passos padrão para um jogo que não precisa de mais nada.

## Ciclo de vida da partida

`WAITING → STARTING → PLAYING → ENDING`, depois a partida fecha e libera a célula. A API roda cada passo; o jogo só preenche os ganchos.

| Quando | O que a API faz | Ganchos |
|---|---|---|
| Um jogador entra | Volta ele ao sobrevivência, avisa `room-joined` na sala, teleporta para o spawn da espera, dá a hotbar da espera, deixa voar quem tem `muxe.pregame.fly` (`Stage.waitingFlight`, desfeito pela limpeza quando a partida começa), o placar e o perfil de knockback do modo (tirado quando sai da sala). | `arrived` |
| O mínimo é atingido | Roda a [contagem de início](../game-engine/README.pt-BR.md#contagem-para-iniciar), com os títulos de `countdown.titles` e os subtítulos de `countdown.subtitles` (título em branco quando um segundo só tem subtítulo; sem fade de entrada, 20 ticks na tela, 20 ticks de fade de saída), o som `countdown` (no tom de `countdown.pitches` daquele segundo, quando houver) e, nos mesmos segundos, `countdown` no chat (`countdown-one` no último segundo). | |
| A contagem acaba | Sorteia os times (cores favoritas de `Minigame.teamPreferences`), protege todos, coloca cada jogador no spawn do time, apaga a área de espera, avisa `match-started`, mostra o título e o subtítulo do segundo `0`, se houver, e toca `match-start`. Times sem ninguém param de renascer e estão fora. | `starting`, `spawned`, `started` |
| A cada segundo | Conta o tempo, atualiza a contagem para renascer (`died-title` sobre `respawn-subtitle`, `respawn-subtitle-one` no último segundo, sem fade, então só o número muda, e a mesma linha no chat), renasce quem já pode (`respawned` no chat e como subtítulo), elimina quem não voltou a tempo, atualiza o placar. | `everySecond`, `playing` |
| A cada 5 ticks | Mostra a vida abaixo do nome, ou os pontos de `healthPoints` quando o jogo os dá, a menos que `showsHealthBelowName` diga que não. | `fastTick` |
| Um jogador morre | Acha quem matou (último inimigo que bateu em até 15 segundos; numa morte final, quem tirou o renascimento do time), credita kills e assistências, manda a mensagem de morte, deixa o jogador espectador onde morreu e agenda o renascimento (com o som `died`) ou elimina. O jogador não é teleportado: é jogado para cima a 1,5 bloco por tick e fica flutuando ali (`Stage.knockUp`); quem caiu no void volta para a altura do spawn do time, no mesmo x e z (`Stage.raiseTo`). `respawnSeconds` dá o tempo de renascimento de cada morte (`timings.respawn-seconds` por padrão); com 0 o jogador nunca fica espectador: volta na hora para o spawn do time, com proteção de spawn. | `died`, `deathMessage`, `respawnSeconds` |
| Um time sai | Avisa `team-eliminated`, a menos que `announcesEliminations` diga que não. Quando sobra um time (ou nenhum, numa partida forçada com um time só) a partida acaba. | `standingsChanged` |
| A partida acaba | Toca os sons de fim, dá a hotbar dos vencedores e dos espectadores, mostra o título de vitória ou derrota, sorteia quem faz o cosmético de vitória, manda o resultado centralizado com os rankings. | `ending`, `ended`, `score`, `area` |
| `timings.restart-seconds` depois | Manda todos para o `lobby-group` e fecha a partida 3 segundos depois. Uma [sala customizada](#salas-custom) reinicia em vez disso (`RoomControl.restartsAtEnd`). | `closed` |

### Renascimento e kills finais

Um time renasce ou não (`MatchTeam.respawns`). `MatchRules.respawning()` faz os times começarem renascendo; o jogo desliga isso para um time com `stopRespawning(quem)`, e quem tirou o renascimento ganha as kills finais que ninguém mais ganhou. Uma morte enquanto o time renasce é uma morte; senão é morte final e elimina o jogador. No BedWars, quebrar a cama para o renascimento do time. `MatchRuntime.respawnAt(id)` devolve um jogador vivo ao spawn do time (Duels: todos depois de um gol no The Bridge).

### Sair e voltar

- Sair antes do início deixa a sala (`room-left`) e pode cancelar a contagem.
- Sair enquanto o time renasce guarda a vaga por `timings.rejoin-seconds` e grava `match:return:<jogador>` para o `/retornar` funcionar. Ao chegar de novo, o jogador volta como espectador e renasce depois de `timings.respawn-seconds` (`reconnected`).
- Sair quando o time não renasce é morte final, creditada a quem bateu por último.
- Não voltar a tempo elimina o jogador.
- Depois que a partida fecha, ninguém que sai dela conta como saída: o fechamento teleporta os jogadores para fora do mundo da partida, e isso não é morte, eliminação nem fim de partida.

### Jogadores presos

Num servidor de partidas, o mundo padrão (`level-name`, normalmente um `world` plano) é só onde o jogador fica por um instante: ao chegar, antes de a partida pegá-lo, e quando uma partida fechada o teleporta para fora a caminho do lobby. O `StrandedRescue` resgata quem fica lá porque algo deu errado:

- Quem sai do mundo da partida enquanto a partida ainda está aberta é resgatado na hora. Isso só acontece por erro, como o teleporte de outro plugin.
- Quem fica 5 segundos fora do mundo da partida (`StrandedPlayers.GRACE`) é resgatado. Por exemplo: nenhuma arena para o modo, uma arena que falhou ao carregar ou uma partida que quebrou e foi fechada. Se o jogador continua lá, o resgate é tentado de novo a cada 15 segundos (`StrandedPlayers.RETRY`).
- O resgate tira o jogador da partida sem nenhuma estatística (`MatchService.rescue`):
  - Durante o jogo, o jogador deixa de ser ranqueado (`Match.unrank`), então o fim da partida não grava nada dele: nem partida, derrota, sequência zerada, mortes ou XP.
  - Ninguém recebe crédito pela saída dele.
  - Com a cama de pé, a vaga fica guardada como numa saída comum, e o `/retornar` continua funcionando.
- O jogador recebe `rescued-to-lobby` (mensagens do core) e é mandado para o `lobby-group`.
- Quem morre de verdade numa partida (por exemplo com `/kill`) renasce onde morreu, nunca no spawn do mundo padrão.

### Parties

Veja [Party](../../features/party/README.pt-BR.md) para o lado do jogador.

- **Procura de salas.** O core é dono do lado cliente do matchmaking (`br.com.muxe.core.bukkit.play`), então todo servidor consegue mandar um jogador para qualquer jogo: `MuxeCore.play().connector(jogo)` dá o `MatchConnector` de um jogo, e `MinigameBootstrap.connector()` devolve esse mesmo. `MatchConnector.join` consulta o `PartyCheck`: um membro que não é o líder recebe `party-leader-only`; um líder cuja party online não cabe na maior arena do modo (`maxPlayers`, publicado com cada arena) recebe `party-too-big`. Caso contrário, `Matchmaker.plan(..., vagas)` só escolhe salas com uma vaga livre para o líder e para cada acompanhante online (`RoomInfo.hasRoom(vagas)`), e cria uma sala quando nenhuma serve. O pedido leva os acompanhantes; o servidor do jogo reserva uma vaga para cada um na mesma sala, e o lobby manda todos para lá. O "jogar novamente" num servidor de partidas usa o mesmo conector: `MatchServer.playAgainConnector()` manda ele reservar a vaga localmente (`joinHereWith`) quando a sala escolhida está neste servidor. As mensagens de sala (`room-requesting`, `room-sending`, `room-created`, `room-unavailable`) são mensagens do Muxe-Core.
- **Times.** `MatchEnvironment.parties` (`PartyGroups`, vindo do `MuxeCore.parties()`) dá as parties presentes quando a partida começa, e `Match.start` as passa ao `TeamAssigner`, que mantém cada party em um time enquanto couber. `Match.splitParties` acha as parties que ainda ficaram em mais de um time: seus jogadores recebem `Match.unrank` (`Match.ranked(id)` fica `false`) e a partida recebe `party-split`. O jogo deixa os jogadores sem ranking fora das estatísticas.
- **Teleporte.** Num servidor de partidas, o `MatchServer` responde o `MuxeCore.parties().onGather`: `MatchService.gather` reserva vagas na sala do líder enquanto ela não começou e tem lugar, ou guarda uma vaga de espectador por 30 segundos depois que começou. Membros que já estão no servidor são movidos na hora; os outros chegam pelo proxy. Uma reserva ou vaga de espectador vale mais que voltar a uma partida antiga.
- **Espectadores.** `MatchRuntime.watch` adiciona um jogador que não participa: ele fica como espectador, recebe a hotbar de espectador e o placar, recebe as mensagens da partida e fala com todos nela, nunca recebe título de fim e é esquecido ao sair.

### Regras

`MatchRules` guarda o que muda de jogo para jogo, com padrões:

| Regra | Padrão | Significado |
|---|---|---|
| `respawn` | desligado | Os times começam renascendo. |
| `breakOnlyPlaced` | ligado | Só blocos colocados na partida podem ser quebrados ou explodidos. Tentar quebrar outro avisa `cannot-break`. Água e lava nunca levam um bloco do mapa (`LiquidFlow`), um balde não pode ser enchido com o líquido do mapa, e um balde despejado conta como bloco colocado; o jogo decide onde um balde pode ser despejado (`GameHandlers.emptyBucket`). |
| `hunger` | desligado | A fome muda. |
| `crafting` | desligado | Pode craftar. |
| `enterBeds` | desligado | Camas podem ser usadas no mundo das partidas. |
| `moveArmor` | desligado | Os slots de armadura podem ser clicados. |
| `undroppable` | nada | Itens que não podem ser dropados. |
| `nameTagPrefix` | | Prefixo dos times de placar das name tags (BedWars: `mxbw`). |

Sempre ligado: fogo amigo desligado, quem não está vivo não bate, o void mata, a proteção de spawn acaba quando o jogador bate em alguém, espectadores não mexem no inventário.

## Peças

| Pacote | Classes | Servidor? |
|---|---|---|
| `match` | `Match`, `Participant`, `MatchTeam`, `MatchPhase`, `TeamStatus`, `ChatView`, `Ranking`, `MatchArena` | Não |
| `combat` | `KillCredit` | Não |
| `timeline` | `Timeline<E>`: eventos em segundos fixos e o próximo para o placar | Não |
| `arena` | `ArenaSchema`, `ArenaView`, `StandardArena` | Não |
| `runtime` | `Minigame`, `MatchState`, `MatchRules`, `MatchRuntime`, `MatchService`, `Matches`, `Playing`, `MatchEnvironment`, `RoomControl`, `Stage`, `Cells`, `Death`, `MatchEvents`, `TeamPreferences`, `KnockbackLookup` | Sem chamadas estáticas ao servidor |
| `settings` | `MatchSettings` e suas partes (`StartLength`, `CountdownStyle`, `CountdownPitches`, `BoardVariant`...), lidas do `config.yml` do jogo | Só configuração |
| `view` | `MatchBoard` (placar), `NameTagStyle`, `EndTitles`, `TitleSweep`, `TitleRuns` | |
| `spectator` | `Ghosts`, `Spectating`, `TeleporterMenu`, `SpectatorTargets`, `NetworkSpectators` | |
| `listener` | `MatchListener`, `GameHandlers` | Sim |
| `network`, `matchmaking` | `RoomPublisher`, `RoomSource`, `Reservations`, `ScheduledJoins` (os pacotes, `MatchConnector`, `Matchmaker`, `RoomChoice`, `RoomDirectory`, `PingWindow`, `PartyCheck` e `JoinNotices` estão no core, `br.com.muxe.core.bukkit.play`) | Sim |
| `rescue` | `StrandedPlayers` (sem servidor), `StrandedRescue` | Em parte |
| `customroom` | `CustomRoom`, `CustomRooms`, `CustomRoomControl`, `KnockbackPage`, `RoomPort`; `customroom.bukkit`: `CustomRoomServer`, `RoomMenu`, `TeamMenu`, `RoomMenuCommand` | `customroom.bukkit`; `KnockbackPage` só para configuração |
| `bukkit` | `BukkitStage`, `MatchWorldCells`, `MatchTicker` | Sim |
| `bootstrap` | `MinigameBootstrap`, `MatchServer` | Sim |
| `command` | `GlobalChatCommand` (`/g`) | Sim |
| `cosmetic` | `GameCosmetics`, `CosmeticKind`, `CosmeticDefaults`, `CosmeticCatalog`, perfis, menus, prévias, auras, rastros, mensagens de kill e as animações de cena | Sim |
| `lobby`, `lobby.npc`, `lobby.top` | `Spot`, `LobbyMenuItem`, `LobbyNpcs`, `LobbyNpc`, `PersonalNpc`, `NpcLines`, `TopBoards`, `TopData`, `TopSource`, `TopEntry`, `TopView`, `TopTexts`, `TopBoardSettings`, `TopSelectorSettings` | Sim |

- **`MatchRuntime`** roda uma partida. Nunca chama o servidor direto: tudo o que faz com os jogadores passa pela porta `Stage` (`BukkitStage` no servidor, uma falsa nos testes), então o ciclo inteiro é testado sem servidor.
- **`MatchService`** guarda as partidas do servidor: cria numa arena pronta sorteada, escolhe a sala aberta mais cheia, segura reservas por 30 segundos, devolve quem chega à partida para a qual pode voltar, mantém as visões de chat e as name tags, fecha partidas vazias depois de `timings.empty-room-seconds` e fecha uma partida cuja lógica lança exceção. `openRoomsOnlyWhen` limita quando um modo abre salas novas: o `MatchServer` passa a agenda dos jogos agendados do core, então um modo agendado (o [Mega](../../features/bedwars/README.pt-BR.md#mega) do BedWars) só abre salas novas enquanto a agenda está aberta, e salas privadas abrem a qualquer hora. O `ScheduledJoins` coloca quem pediu um jogo agendado numa sala do modo dele. Os jogos leem ele por `Matches<S>` (`of(jogador)`, `at(local)`, `all()`, `playing(jogador)`).
- **`MatchListener`** trata os eventos que todo jogo compartilha e chama `GameHandlers` só para um jogador vivo numa partida em jogo, então o jogo nunca repete as checagens de fase e de vivo. Também cuida da hotbar da espera (`menu`, `leave`), da hotbar de espectador (teleportador, jogador aleatório, jogador em combate, jogar novamente, sair), do aviso dos comandos de lobby (`left-match`), do void, fome, drops, crafting, camas, slots de armadura e do chat da partida com `/g`.
- **`MatchEvents`** avisa os cosméticos sobre vitórias e kills finais.
- **`NetworkSpectators`** responde ao [`/assistir`](../../features/spectate/README.pt-BR.md) do core: o `MatchServer` o entrega ao `MuxeCore.spectating()`, o `MatchService.expectWatcher` guarda o espectador para a partida por 30 segundos, e um jogo limita quem pode ser assistido com `MatchServer.spectators().allowWhen(...)`.
- **Peças de lobby** são compartilhadas pelos lobbies dos jogos. `LobbyNpcs` mostra os NPCs de modo com a quantidade de jogadores (do `RoomDirectory`), a cor `{blink}` e um `PersonalNpc` opcional, cujas linhas mudam para cada jogador; um clique executa a ação do NPC que o jogo informa. Os NPCs do lobby de cada jogo aparecem no `/npc listar` do core (`MuxeCore.npcDirectory()`), com a ação e o lugar. `TopBoards` mostra os hologramas de top que trocam com clique, com períodos e um seletor de modo; o jogo dá uma `TopSource` que carrega um top por categoria, modo, período e limite, e a insígnia de nível de um total de XP. Um quadro pode definir `pages` (1 a 10, padrão 10) e o seu próprio `header`, então um quadro `TOP 10` nunca troca de página. Categorias e períodos são nomes simples (`WINS`, `WEEKLY`...), então cada jogo mantém os seus próprios enums. `LobbyMenuItem` dá o item do menu do jogo na hotbar do lobby (slot e item da config do jogo), devolve o item depois do modo construção e abre o menu do jogo com um clique direito.

## Salas custom

Pacote `customroom`. Veja [Sala custom](../../features/custom-room/README.pt-BR.md) para o lado do jogador.

- **`CustomRoom`** (sem servidor) guarda uma sala: código, líder, modo base, mapas, opções, escolhas de time, espectadores e os membros da party já conhecidos. A partir das opções ela dá o modo efetivo (`team-size` e os times ativos), os times ativos, os times renomeados e as escolhas de time (`JOINED`, `SPECTATOR`, `FULL`, `UNAVAILABLE`).
- **`CustomRooms`** roda as salas em cima do `MatchService`: `create` abre uma partida privada (`MatchService.openPrivate`: código próprio, mapas escolhidos, o modo e os times da sala, fora do matchmaking) e reserva o líder e os companheiros; `start`, `pause`, `skipEvent`, `choose`, `changeOptions` (reformata uma partida em espera com `Match.reshape`, renomeia times, aplica o knockback das opções `knockback.*`), `changeMaps`, `changeMode`, `restart` (fecha a partida e abre outra com o mesmo código, devolvendo todos) e `close`. A cada segundo fecha a sala quando o líder saiu ou perdeu a party, puxa novos membros da party (`RoomPort.pull`) e manda os antigos para o lobby.
- **`RoomControl`** é como uma partida sabe que é custom: `CustomRoomControl` dá os itens da espera, nenhum agrupamento de party, os times escolhidos como preferência, os espectadores, `ranked() == false` (todo jogador fica sem ranque) e `restartsAtEnd()`. `MatchRuntime.control()` expõe o controle, e `control().options()` dá ao jogo as `RoomOptions`.
- **`Match`** ganhou `manual` (contagem de 30 segundos a partir de `MANUAL_PLAYERS` jogadores, nunca encurtada), `pause()` (segura a contagem manual até um início forçado), `reshape(modo, times)`, `label()` (o código mostrado no placar) e nomes de time (`teamName`, `teamLetter`), usados pelo placar e pelo resultado.
- **`MatchState`** ganhou `skipEvent()` e `optionsChanged()`.
- **`KnockbackPage`** escreve a página `Alterar knockback` do esquema a partir de um perfil, igual para todo jogo.
- **Ligação.** `MatchServer.customRooms(esquemaYaml)` inicia o `CustomRoomServer`: publica `custom_room.catalog`, responde `custom_room.create_request`, roda as salas a cada segundo, dá `Selecionar time` e `Menu da sala (/menu)` e registra `/menu`. Os menus vêm do `MuxeCore.customRooms()`.

## Cosméticos

Efeitos de vitória, efeitos de kill final, auras, rastros de projétil e mensagens de kill são compartilhados por todos os jogos (`CosmeticKind`), junto com o catálogo, os perfis de posse, os menus de cosméticos e as prévias do lobby. Um jogo acrescenta os próprios por cima (BedWars: destruição de cama e tipos de madeira). O Duels usa o efeito de kill, o efeito de vitória e os rastros de projétil.

O efeito de vitória de uma partida recomeça do início toda vez que acaba (`SceneCosmetics.playUntilLeft`, `AnimationPlayer.playUntilLeft`), então dura até os jogadores serem enviados para fora da partida: ele fecha quando ninguém da sua plateia está mais no mundo. Cada nova rodada é montada onde o vencedor está e para onde ele olha naquele momento, então o efeito acompanha o vencedor pela arena. Kills finais e prévias do lobby tocam uma vez.

| Tipo | Chave | Categoria de posse | Seção da prévia no lobby |
|---|---|---|---|
| `VICTORY_EFFECT` | `victory-effect` | `<jogo>-vitoria` | `victory-preview` |
| `FINAL_KILL` | `final-kill` | `<jogo>-kill-final` | `final-kill-preview` |
| `AURA` | `aura` | `<jogo>-aura` | `aura-preview` |
| `PROJECTILE_TRAIL` | `projectile-trail` | `<jogo>-rastro` | `projectile-trail-preview` |
| `KILL_MESSAGE` | `kill-message` | `<jogo>-mensagem-kill` | nenhuma |

- **Um catálogo só.** O `cosmetics.yml`, dentro do jar do api, declara cada cosmético compartilhado uma vez: nome, ícone, estrelas, tag, disponibilidade, descrição, os preços por estrelas e os conjuntos de mensagens de kill (`kill-messages`). Um cosmético com `price` próprio custa esse valor em vez do preço das suas estrelas; um jogo define isso no seu `cosmetics.<tipo>.cosmetics.<id>.price` (Duels: as vitórias de 2 estrelas Caveira e Chuvoso custam 350).
- **Posse por jogo.** Um cosmético comprado num jogo não vale em outro: cada jogo guarda os cosméticos em `<jogo>-<tipo>`, gerado a partir do id do jogo. O BedWars mantém `bedwars-vitoria` e as outras que já tinha; um jogo novo ganha as próprias categorias sem nenhuma configuração.
- **Sobrescrever.** Um jogo pode sobrescrever o catálogo no próprio `config.yml`, em `cosmetics.<chave>`: `prices`, qualquer campo de um cosmético, `hidden: true` para tirar um, ou um cosmético que só esse jogo tem. `kill-messages` sobrescreve os conjuntos de mensagens. O `CosmeticDefaults` junta os dois.
- **Uma chamada.** `GameCosmetics.start(setup)` recebe o id do jogo e os tipos que ele usa, e monta os catálogos, os perfis, os efeitos tocados na partida, as auras, os rastros, as mensagens de kill e, no lobby do jogo, as prévias (lidas das seções de prévia acima). Ele entrega ao jogo a categoria de menu de cada tipo (`category(tipo, menus)`) e é o `MatchEvents` do jogo.
- **Menus.** `CosmeticMenuSettings.from(menus, listaBase, chaves)` lê o menu de categorias do jogo (`categories.soon`, itens que só dizem em breve, é opcional), e o `CosmeticMenus` mostra ele e as listas: compra, seleção, prévias e um caminho de volta para o menu do próprio jogo.
- **Rastros.** `TrailTask.start(plugin, rooms, rastros, vêOutros)` toca os rastros na partida; `vêOutros` decide quem vê os rastros dos projéteis dos outros jogadores (quem atirou sempre vê o seu).
- **Mensagens.** `cosmetic-selected`, `cosmetic-bought`, `cosmetic-not-enough`, `cosmetic-already-owned`, `cosmetic-unavailable`, `cosmetic-no-preview`, `cosmetic-failed`, `preview-only-lobby`, `preview-busy`.
- **Cosméticos do próprio jogo.** As animações deles podem usar os auxiliares do api (`Kit`, `Body`, `Flight`, `HeadLantern`...). Os auxiliares de teste de palco (`RecordingStage`, `TracedStage`, `FakeTrail`) são test fixtures do api: `testImplementation(testFixtures(projects.minigames.api))`.

## Configuração

Lida por `MatchSettings.from(config)` do `config.yml` do jogo (`end-titles` pelo `EndTitles`):

| Chave | Padrão | Descrição |
|---|---|---|
| `lobby-group` | `lobby` | Para onde os jogadores vão depois da partida e com os itens de sair. |
| `default-mode` | `solo` | Modo de quem chega sem reserva. |
| `timings.respawn-seconds` | `5` | Tempo para renascer. |
| `timings.rejoin-seconds` | `180` | Quanto tempo quem saiu pode voltar. |
| `timings.restart-seconds` | `30` | Segundos entre o fim e mandar todos para o lobby. |
| `timings.respawn-protection-seconds` | `3` | Proteção de spawn no início e depois de renascer. O `MatchState.respawnProtectionSeconds(standard)` pode mudar a de depois de renascer. |
| `timings.empty-room-seconds` | `60` | Uma partida vazia na espera fecha depois disso. |
| `countdown.titles` | | Título de cada segundo da contagem. |
| `countdown.subtitles` | | Subtítulo de cada segundo da contagem; o `0` aparece quando a partida começa. |
| `countdown.pitches` | | Tom do som `countdown` em cada segundo. |
| `countdown.variants.<id>.titles`, `.subtitles`, `.pitches`, `.sound`, `.start-sound` | os sons padrão `countdown` e `match-start` | Uma contagem própria, usada enquanto `MatchState.countdownVariant()` a nomeia: seus títulos, subtítulos e tons substituem os padrão, e o chat usa `countdown-<id>`, `countdown-one-<id>` e `match-started-<id>` quando essas mensagens existem. Uma id desconhecida mantém a contagem padrão. |
| `countdown.seconds`, `countdown.full-seconds` | `30`, `10` (no máximo `seconds`) | Duração da contagem no mínimo e com a sala lotada. |
| `countdown.modes.<modo>.seconds`, `.full-seconds` | as duas acima | As mesmas durações para um modo (Duels: Block Sumô). |
| `scoreboard.*` | | Título e linhas de cada fase (`waiting`, `starting`, `playing`, `playing-eight-teams`), a linha de time (`team`, `team-you`, `status-online`, `status-offline`, `status-players`, `status-eliminated`) e o próximo evento (`event`, `no-event`). Placeholders: `{code}`, `{map}`, `{players}`, `{max}`, `{seconds}`, `{mode}`, `{winstreak}`, `{kills}`, `{final-kills}`, `{teams}`, `{event}` e os do próprio jogo (`MatchState.placeholders`). Os do jogo são preenchidos antes, então vencem os padrão de mesmo nome, e um valor com quebras de linha vira várias linhas. |
| `scoreboard.variants.<id>.title`, `scoreboard.variants.<id>.playing` | | Um placar próprio para a fase em jogo, usado enquanto `MatchState.boardVariant()` o nomeia; uma id desconhecida mantém o placar padrão. |
| `hotbar.waiting.menu`, `hotbar.waiting.leave` | | Itens da hotbar da espera. O `menu` é opcional (o Duels não tem). |
| `hotbar.spectator.*` | | Itens de espectador: `teleporter`, `random-player`, `player-in-combat`, `play-again`, `leave`. Cada um é opcional: o espectador recebe só os itens que o jogo configura. |
| `hotbar.teleporter.title`, `hotbar.teleporter.entry-lore` | | Menu do teleportador. |
| `sounds.countdown`, `sounds.match-start`, `sounds.died`, `sounds.eliminated`, `sounds.team-eliminated`, `sounds.match-end`, `sounds.match-end-firework` | | Sons da partida. |
| `end-titles.victory`, `end-titles.defeat` | `VITÓRIA`, `DERROTA` | Palavra, cores e som dos títulos de fim. |
| `knockback.default` | nenhum | Nome do [perfil de knockback](../../development/core-api/README.pt-BR.md#knockback) de todos os modos. Sem ele, fica o knockback do próprio servidor. |
| `knockback.modes.<modo>` | | Perfil de um modo, sobre o `knockback.default`. BedWars e SkyWars usam `bedwars` e `skywars`. |

Mensagens, em `messages`: `room-joined`, `room-left`, `countdown`, `countdown-one`, `died-title`, `respawn-subtitle`, `respawn-subtitle-one`, `respawned`, `spectator-subtitle`, `cannot-break`, `reconnected`, `team-eliminated`, `match-started`, `result` (com linhas `{top-<ranking>}` e `{winners}`, os jogadores vencedores na cor do time), `end-subtitle` (opcional: o subtítulo sob `VITÓRIA`/`DERROTA`, com `{winners}`, `{team-color}` e `{team}`), `result-draw`, `result-nobody`, `result-rank-1` a `result-rank-3`, `kill` e `death` (quando o jogo não tem mensagens de morte próprias), `no-arena`, `left-match`, `spectator-no-target`, `spectator-no-combat`, `global-prefix`, `global-usage`, `health-below-name`. O Muxe-Core dá `party-leader-only`, `party-too-big`, `party-split`, `room-requesting`, `room-sending`, `room-created` e `room-unavailable` a todos os jogos.

## Idiomas

Tudo o que o runtime mostra sai no idioma do jogador que vai ler. Veja [Idioma](../../features/language/README.pt-BR.md).

- **De onde vem o idioma:**
  - `Stage.language(UUID)` dá o idioma de quem lê. O `BukkitStage` lê o `MuxeCore.languages()`, e o `FakeStage` tem um mapa `languages` que começa em português.
  - O `MatchServer` chama o `MatchRuntime.refreshLanguage(id)` quando um jogador troca de idioma: a hotbar é dada de novo e os placares são redesenhados.
- **Configurações:**
  - O `MatchEnvironment` guarda um `Localized<MatchSettings>`, montado com `texts.map(MatchSettings::from)` a partir do `LocalizedConfig` do jogo.
  - O `settings(Language)` e o `runtime.settings(UUID)` dão as configurações de quem lê.
  - O `modeName(GameMode)` e o `runtime.modeName()` dão o nome do modo como `Text`.
- **Anúncios:**
  - O `runtime.broadcast(Text)`, o `announce(key, placeholders...)`, o `announceLines(key, ...)` e o `announceCentered(key, ...)` (linhas com `<center>` saem centralizadas no chat) montam o texto uma vez para cada leitor. O `announceLines` não manda nada quando todas as linhas da mensagem estão em branco.
  - O `runtime.message(UUID, key, ...)` manda uma mensagem no idioma de quem lê.
  - O `broadcast(String)` serve só para texto que já está pronto.
  - Os nomes dos times vêm de `match.teamText(color)`: o nome da sala custom ou o `TeamColor.label()`. Os nomes dos eventos são o rótulo `Text` do `Timeline.Entry`.
- **Ganchos que o jogo sobrescreve:**
  - O `deathText(death, victim, killer)` e o `skipEventText()` devolvem um `Text`.
  - O `placeholders(viewer, language)` dá os valores do placar no idioma de quem lê.
  - O `boardVariant()` nomeia a entrada de `scoreboard.variants` mostrada durante o jogo (Duels: a id da família).
  - O `countdownVariant()` nomeia a entrada de `countdown.variants` da contagem de início (Duels: a id da família).
  - O `respawnProtectionSeconds(standard)` muda a proteção depois de renascer, o `announcesEliminations()` silencia o `team-eliminated` e o `showsHealthBelowName()` esconde a vida abaixo dos nomes (o Duels usa os três no Pearl Fight).
  - O `healthPoints(player)` troca o número abaixo do nome (Duels: os pontos do Block Fight e as vidas do Block Sumô).
  - A variante da contagem também escolhe os textos do renascimento quando existem: `died-title-<variante>` (com `{seconds}`), `respawn-subtitle-<variante>`, `respawn-subtitle-one-<variante>` e `respawned-<variante>`. Um texto em branco não vai para o chat.
  - O `Match.lastLife(player)` impede um jogador de renascer enquanto o resto do time ainda renasce.
- **Cosméticos:**
  - O inglês do `cosmetics.yml` fica em `lang/cosmetics-en.yml`. Não fica em `lang/en.yml` porque a api é embutida no jar de cada jogo, e nesse jar esse caminho é do jogo.
  - O `KillAnnouncer` recebe um `Localized<MessageSets>` e devolve `killText`, `deathText` e `bedText` como `Text`. Cada linha é montada no conjunto escolhido por quem matou e no idioma de quem lê.
- **Página de knockback da sala custom:**
  - O `KnockbackPage.write(pages, profile, texts, 30, "options")` lê o título, os itens e os valores de `custom-room.knockback`, no config do jogo.
  - O `KnockbackPage.translate(...)` escreve o inglês na seção `lang.en` do esquema.
  - Sem essa seção, os padrões em português são usados.
- **O que continua em português:** o setup de arenas, que só a staff vê.

## Pacotes

Todos os jogos usam três pacotes do core (`PlayPackets`), cada um com o id do jogo:

| Pacote | Entrega | O que leva |
|---|---|---|
| `play.rooms` | volátil, 10 s | A cada 2 s, de cada servidor do jogo para todos os servidores: o jogo, as salas (código, modo, arena, aberta, jogadores, máximo, ping médio dos jogadores ou desconhecido) e as arenas prontas com o máximo de jogadores do modo. Versão 3 (o jogo e o tamanho da arena foram adicionados). |
| `play.join_request` | 5 s | De qualquer servidor para um servidor do jogo: o jogo e uma vaga num modo, arena ou sala, mais uma para cada acompanhante da party. Versão 3 (o jogo foi adicionado). Um servidor de jogo só responde pedidos do próprio jogo. |
| `play.join_reply` | 5 s | Se a vaga foi reservada, o código da sala e se a sala foi criada. |

**Intervalo de ping.** O `MatchServer` mede o ping de cada jogador (`MatchService.measurePingsWith`), então cada sala leva o ping médio dos seus jogadores. Um jogo pode dar ao `MatchConnector.matchPingsWith` uma `PingWindow` (o ping do jogador e um intervalo) por jogador: o matchmaker então pula as salas cujos jogadores têm ping médio fora do intervalo, e pede uma sala nova quando nenhuma serve. Salas vazias e salas com ping desconhecido sempre servem.

## Como o BedWars usa

| Classe do BedWars | Na API |
|---|---|
| `BedWarsGame` | O `Minigame`: regras com renascimento, as ferramentas que não podem ser dropadas, name tags `mxbw`, cores favoritas. |
| `BedWarsSchema` | O `ArenaSchema` com geradores, camas, lojas, melhorias e as ilhas extras do `4s`. |
| `BedWarsArena` | O `MatchArena`, lido com `ArenaView`. |
| `Room` | Envolve o `Match` com as camas (cama quebrada para o renascimento do time), melhorias de time, tiers de ferramenta e contadores de missão, resultados e a área do mapa. |
| `BedWarsMatch` | O `MatchState`: forjas, NPCs, baús das ilhas, baús do fim, armadilhas e cura, os eventos da timeline, missões, níveis, estatísticas e as mensagens de kill. |
| `BedWarsHandlers` | Os `GameHandlers`: camas, folhagem, TNT, bolas de fogo, estilingue, traças, depósito nos baús e coleta das forjas. |
| `CosmeticFeatures` | O `GameCosmetics` com os cinco tipos compartilhados, mais a destruição de cama (`BedBreakCosmetics`, as animações e a prévia dela), os tipos de madeira e o menu do BedWars (`BedWarsMenu`: missões, compra rápida, hotbar, preferências, cosméticos). |

## Testes

- `MatchTest`, `ChatViewTest`, `TeamStatusTest`, `KillCreditTest`, `TimelineTest`, `RankingTest`: as regras da partida.
- `MatchRuntimeLanguageTest`: entradas, anúncios, contagem, títulos e mensagens de morte, placares e o resultado no idioma de cada leitor, e o redesenho quando um jogador troca de idioma.
- `MatchRuntimeTest`: o ciclo inteiro com uma `Stage` falsa (entrada, contagem, início, os subtítulos, tons e variantes da contagem, mortes no lugar e no void, renascimento (também sem espera e com `respawnAt`), kills finais, quebra de blocos, saída, volta, tempo esgotado, o fim e o fechamento, saída de partida fechada, resgates sem estatística).
- `CustomRoomsTest`, `KnockbackPageTest`, `CustomRoomServerTest`: salas privadas, a contagem de 30 segundos, pausa e início imediato (`MatchRuntime.startNow`), escolha de time e espectadores, reformatar e renomear, o reinício depois do fim, o fechamento quando o líder sai, a sincronia com a party e os grupos para onde o catálogo é publicado.
- `MatchKnockbackTest`: o perfil de knockback do modo dado na entrada, tirado na saída e trocado para a sala toda.
- `MatchServiceTest`: chegada, reservas, volta, chat, comandos da staff, partidas vazias, troca de modo, resgates, o ping médio de cada sala e espectadores vindos de outro servidor.
- `StrandedPlayersTest`: a espera de 5 segundos e a nova tentativa a cada 15 segundos para jogadores presos.
- `CosmeticDefaultsTest`, `CosmeticMenuSettingsTest`, `CosmeticCatalogTest`, `TrailViewersTest`, `LifetimeTallyTest` e os testes de cada animação de cena, aura e rastro: os cosméticos.
- `PartyMatchTest`: vagas da party, times, o aviso de party dividida, o teleporte e os espectadores.
- `ScheduledJoinsTest`: quais salas mantêm um jogo agendado disponível para entrar.
- `LobbyNpcsListingTest`, `NpcLinesTest`, `TopViewTest`: os NPCs do lobby, suas linhas e a listagem, e os quadros de top.
- `MatchBoardTest`, `StartLengthTest`, `WaitingHotbarTest`, `SpectatorHotbarTest`: as variantes do placar, a duração da contagem e os itens opcionais da hotbar.
- `ArenaSchemaTest`, `ReservationsTest`, `TitleSweepTest`, `TitleRunsTest`, `EndTitlesTest`, `NameTagStyleTest`, `LiquidFlowTest`, `SpectatorTargetsTest`, `BukkitStageTest`.
- Os testes do cliente de matchmaking ficam no core, em `br.com.muxe.core.bukkit.play`: `MatchmakerTest`, `PartyCheckTest`, `JoinNoticesTest`, `JoinMessagesTest`, `JoinRoomRequestTest` e `RoomsPacketTest`.
