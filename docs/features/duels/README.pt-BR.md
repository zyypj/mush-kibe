[English](README.md) | **Português**

# Duels

O Duels da rede Muxe. Fica em `minigames:duels` (`Muxe-Duels`). O mesmo plugin roda o lobby do Duels (servidores do grupo `duels-lobby`, `lobby-group`) e as partidas (servidores do grupo `duels`). As partidas são feitas sobre a [Minigame API](../../architecture/minigame-api/README.pt-BR.md).

## Histórias de usuário

- Como jogador, quero escolher um modo do Duels por um NPC ou um menu e ser enviado a uma partida desse modo.
- Como jogador, quero que cada modo tenha o seu jeito de jogar, com o seu kit e o seu knockback.
- Como jogador, quero ver o meu nível, vitórias e winstreak nas duas famílias em que sou mais forte.
- Como jogador, quero ver os melhores jogadores de cada modo nos tops do lobby.
- Como jogador VIP, quero escolher o mapa da minha partida.
- Como membro da equipe, quero colocar o parkour e o caixa do lobby sem editar o mapa.

## Como funciona

### Famílias e modos

Uma família agrupa as variantes de um jogo. Estatísticas, níveis e tops são guardados por família; as estatísticas diárias e totais também são guardadas por modo.

| Família | Estilo | Modos |
|---|---|---|
| The Bridge | `bridge`: marcar 5 gols, jaulas por 5 s | 1v1, 2v2, 3v3, 4v4, 1v1v1v1 |
| Sumô | `sumo`: sem dano, perde quem cai | 1v1 |
| Boxing | `boxing`: sem dano, 100 hits vencem, Velocidade II (`SPEED:1`) | 1v1 |
| Sky Wars | `sky-wars`: ilhas com baús (`sky-wars-loot`), o mapa pode ser quebrado | 1v1, 2v2 |
| UHC | construção, sem regeneração natural, cabeças douradas | 1v1, 2v2, 4v4, Build |
| Classic | padrão | 1v1, 2v2 |
| Bed Fight | `beds`: quebrar a cama inimiga, renascer em 3 s | 1v1, 2v2 |
| Fireball Fight | `beds` com bolas de fogo | 1v1, 2v2 |
| Bed Rush | `beds` | 1v1 |
| Block Sumô | `lives`: 5 vidas mostradas como corações, sem dano, lã infinita, bloco de ouro, itens bônus e especiais | Solo (2 a 8 jogadores, cada um por si) |
| Pearl Fight | `lives`: 3 vidas mostradas como corações, sem dano, pérolas, lã que volta | 1v1 |
| Block Fight | `points`: 50 pontos de vida, um por golpe e dez por queda, construção | 1v1, 2v2 |
| No Debuff | padrão | 1v1, 2v2 |
| Gladiator | construção, sopas | 1v1, 2v2, HG, HG 2v2 |
| Combo | atraso de hit de 3 ticks | 1v1 |
| Gapple | padrão | 1v1 |
| Lava | sopas | 1v1 |

- Cada família tem o seu tempo limite (`families.<id>.time-limit-seconds`). Quando ele acaba (`time-over`), vence o time na frente no The Bridge (gols), no Boxing (hits) e nas famílias `lives` (vidas restantes); um empate, ou qualquer outra família, termina empatado.
- Cada modo indica um perfil de knockback do core em `knockback.modes.<modo>` (todos os modos de uma família usam o mesmo), com `knockback.default` quando não houver.
- Os kits ficam em `kits`. Um modo usa o kit da sua família, a não ser que indique outro (`modes.<id>.kit`: os modos Gladiator HG usam `gladiator_hg`). Sumô e Sky Wars não têm kit (os itens do Sky Wars vêm dos baús); Boxing é uma espada de diamante; Lava é só sopa.
- Regras das outras famílias: no Sumô, tocar na água mata; o Boxing anuncia `hits-target` no início; nas famílias `lives`, a última morte elimina, e cada uma antes dela diz `lives-left` (ou `last-life`), menos onde as vidas são os corações (`lives-as-health`: Pearl Fight e Block Sumô); nas famílias `beds`, quebrar a cama inimiga anuncia `bed-destroyed` e aquele time para de renascer, enquanto a própria cama diz `own-bed`. Uma sopa (Gladiator, Lava) cura 3,5 corações e deixa uma tigela; uma cabeça dourada (UHC, uma cabeça de jogador) dá Regeneração II por 5 s e Absorção por 2 minutos; uma carga de fogo (`fireballs`: Fireball Fight e Block Sumô) lança uma bola de fogo, e a TNT acende ao ser colocada onde `tnt` está ligado (Block Sumô). Ovos atirados nunca chocam. Onde se constrói, só os blocos colocados na partida podem ser quebrados (`cannot-break`), menos no Sky Wars (`break-map`); explosões poupam camas e jaulas.
- As arenas são configuradas com `/arena` num lobby do Duels: spawn e área da espera, ponto do espectador, altura do void, uma altura máxima de construção opcional (`limite`: um bloco acima dela diz `build-limit`) e um spawn por time, mais uma `jaula` por time nos modos do The Bridge e uma `cama` por time nos modos de cama. Uma pasta de mundo com um `arena.yml` dentro é publicada quando o lobby sobe, sem entrar no jogo (veja [Motor de jogo](../../architecture/game-engine/README.pt-BR.md)).
- Sopa e HG Simulator são jogados em outros servidores e, por enquanto, aparecem como em breve.
- Todo duelo começa 5 segundos depois que a sala lota (`countdown.seconds`), e o Block Sumô, que pode começar com dois dos seus oito jogadores, espera 30 segundos pelos outros (`countdown.modes.block_sumo`): `5...` a `1...` em verde no chat e no subtítulo, um pling que sobe de tom a cada segundo e então `VAI!` com o som de level up.
- As mortes dizem `<vítima> morreu para <assassino>.` (ou `<vítima> morreu.`), o fim diz `<vencedor> venceu.` no chat e toca o som de level up, e `VITÓRIA`/`DERROTA` passam com `<vencedor> venceu!` embaixo. Os jogadores voltam ao lobby 5 segundos depois do fim.
- O Sumô tem um placar próprio (`scoreboard.variants.sumo`): o código da sala (com `(C)` nas salas custom), `Tempo` (tempo de jogo), cada jogador ainda de pé na cor do time com o seu ping (`scoreboard.objectives.fighter`), `Winstreak` (o de quem lê, no Sumô) e o site. O The Bridge, o Pearl Fight, o Block Fight e o Block Sumô também têm o seu (abaixo); as outras famílias mantêm o placar padrão do Duels.
- **Pearl Fight** (`families.pearl_fight`, gravado na referência): jogue o outro jogador no void três vezes.
  - Os corações são as vidas (`lives-as-health: true`): três vidas são três corações, e cada queda deixa um vazio. Nada mais mexe neles: golpes, quedas (`fall-damage: false`) e a chegada da própria pérola não machucam ninguém, e não há regeneração. Os 10 corações normais voltam quando o jogador é eliminado, sai ou a partida acaba. A vida abaixo do nome fica escondida.
  - O kit é armadura de couro na cor do time, um graveto com Repulsão I, 8 pérolas do fim, 16 lãs na cor do time e tesoura; a armadura e a tesoura são inquebráveis.
  - Um bloco colocado racha aos poucos e some depois de 10 segundos (`block-return-ticks: 200`), voltando para o inventário de quem o colocou com o som de coletar item (`sounds.block-back`). Um bloco quebrado antes disso não dropa nada e ainda volta quando os 10 segundos dele acabam. Depois de renascer o kit é novo, então os blocos colocados antes somem sem voltar.
  - Uma queda traz o jogador de volta depois de 3 segundos (`respawn-seconds`) com um kit novo e 3 segundos de proteção (`respawn-protection-seconds`). As pérolas dele que ainda estão no ar são removidas.
  - O chat diz `<vítima> foi jogado no void por <quem matou>.`, ou `<vítima> caiu no void.` sem ninguém para creditar, e a última vida acrescenta `KILL FINAL!` (`kill-pearl_fight`, `death-pearl_fight`, `final-kill-pearl_fight`, `final-death-pearl_fight`). O `TIME ELIMINADO` não é dito (`announce-eliminations: false`).
  - O placar (`scoreboard.variants.pearl_fight`, `PEARL FIGHT`): o código da sala, cada jogador na cor do time com um coração por vida, vermelho enquanto ele a tem e cinza depois de perdida (`scoreboard.objectives.life-hearts`, time vermelho primeiro), `Winstreak` e o site.
- **Block Fight** (`families.block_fight`, gravado na referência): leve o outro jogador a zero pontos, com golpes e quedas no void.
  - Cada jogador tem 50 pontos (`points: 50`). Um golpe tira 1, seja qual for a arma (`points-per-hit`), e uma queda no void tira 10 (`points-per-fall`). Quedas no chão não machucam ninguém (`fall-damage: false`) e nada devolve pontos. A barra de vida mostra a fração de pontos que resta, e o número abaixo do nome são os pontos.
  - A action bar diz `Sua vida: 50❤` a cada segundo e a cada mudança (`points-left`); uma queda acrescenta o que tirou, `Sua vida: 18❤ (-10)` (`points-lost`).
  - Enquanto restam pontos, uma queda traz o jogador de volta depois de 3 segundos, só com o número no título (`died-title-block_fight`), com o kit novo e 3 segundos de proteção, que acaba antes se ele atacar. Com zero o jogador está fora, por queda ou por golpe; no 2v2 o companheiro continua.
  - Os blocos colocados ficam até alguém quebrá-los, e dropam. Os blocos do mapa não podem ser quebrados.
  - O kit é capacete e peitoral de couro na cor do time e calça e bota de ferro, tudo com Proteção IV; uma espada de madeira com Afiação I, dois packs de lã do time, 16 escadas, 12 pedras do End, uma picareta e um machado de madeira com Eficiência I e uma tesoura. A armadura e as ferramentas são inquebráveis.
  - O chat usa as mensagens de void do Pearl Fight em chaves próprias (`kill-block_fight`, `death-block_fight`, `final-kill-block_fight`, `final-death-block_fight`), e `struck-out-block_fight` quando um golpe tira o último ponto. O `TIME ELIMINADO` não é dito.
  - O placar (`scoreboard.variants.block_fight`, `BLOCK FIGHT`): o código da sala, `Modo`, `Tempo` (tempo de jogo), `Vida` com os pontos de cada jogador (`scoreboard.objectives.points-left`, time vermelho primeiro), `Winstreak` e o site. Se os 10 minutos acabarem, vence o time com mais pontos.
- **Block Sumô** (`families.block_sumo`, gravado na referência): até oito jogadores, cada um sozinho numa ilha, jogam uns aos outros no void cinco vezes ou seguram o bloco de ouro no meio.
  - Os corações são as vidas (`lives-as-health: true`), sem corações vazios para as perdidas (`hide-lost-lives: true`), e o número abaixo do nome são as vidas (`lives-below-name: true`). Nada tira vida: golpes, quedas, explosões e projéteis só empurram. Uma queda traz o jogador de volta depois de 3 segundos com um kit novo e 3 segundos de proteção, só com o número no título; os itens ganhos são perdidos.
  - O kit é uma tesoura inquebrável, um pack de lã que nunca acaba e peitoral, calça e bota de couro na cor do time, inquebráveis. Nada pode ser dropado (`cannot-drop`).
  - Meio segundo depois de colocada, a lã assume uma cor aleatória (`block-arena.recolor-ticks`). Acima do nível do bloco de ouro ela racha e some depois de 5 segundos (`fade-ticks: 100`); nesse nível ou abaixo, como numa ponte, ela fica. A cada segundo a lã embaixo de cada jogador muda de cor.
  - O bloco de ouro é achado no mapa: o mais perto do meio dos spawns. Nada pode ser colocado acima dele. Quem fica sozinho em cima vê `OURO: 29,9s` diminuindo (`gold-held`), com um anel de pó na cor do time; no zero, vence a partida (`gold-seconds: 30`). Sair recomeça a contagem, e com mais alguém no ouro o tempo para. Uma arena sem bloco de ouro não tem vitória pelo ouro nem itens especiais, e o servidor avisa no log.
  - Item bônus: o `Item bônus` do placar conta a partir de 30 (`bonus-item-seconds`) e então cada jogador vivo recebe um aleatório de `arena-items.bonus` (bola de fogo, TNT, uma espada com Repulsão I que dura dois golpes, 4 ovos ou 8 bolas de neve).
  - Item especial: a cada 60 segundos (`special-item-seconds`), anunciado aos 15, 10 e de 5 a 1 segundos, um de `arena-items.special` aparece acima do ouro para quem pegar primeiro. O **Jackhammer** quebra os blocos colocados numa área de 5x5x5 em volta do que ele acerta, três vezes. O **Bloqueio** fecha a área de 5x5x5 em volta do jogador por 10 segundos (`zone-ticks: 200`): os blocos colocados ali somem em até 1 segundo, e os novos em 2.
  - Bolas de fogo e TNT quebram só blocos colocados e empurram todos por perto, inclusive o dono.
  - O chat usa as mensagens de void do Pearl Fight em chaves próprias (`kill-block_sumo`, `death-block_sumo`, `final-kill-block_sumo`, `final-death-block_sumo`) e o início avisa que aliança é proibida (`match-started-block_sumo`). O `TIME ELIMINADO` não é dito.
  - O placar (`scoreboard.variants.block_sumo`, `BLOCK SUMÔ`): o código da sala, `Tempo restante` (de 15 minutos), `Item bônus`, as vidas de cada jogador ainda na partida (`scoreboard.objectives.lives-left`) e o site. Se o tempo acabar, vence quem tiver mais vidas.
- **The Bridge** (`families.the_bridge`, gravado na referência): começa com uma contagem própria (`countdown.variants.the_bridge`): `O jogo inicia em <n> segundo(s)!` no chat com o número em vermelho como título e um clique a cada segundo, depois um pling, sem `VAI!`.
  - Toda rodada começa com as cabines fechadas: `<jogador> marcou` como título (em branco na primeira rodada) sobre `Cabines abrem em <n>s...` por 5 segundos, com um clique (e fogos depois de um gol); as cabines abrem com o som de orb.
  - Um gol manda a todos uma caixa centralizada: `<jogador> (<vida>❤) marcou! (<n>º Ponto)` e o placar (`families.the_bridge.score-order`: vermelho, azul, verde, amarelo, em negrito). Todos voltam às cabines com o kit novo. O quinto gol acrescenta `<TIME> GANHOU!` à caixa e como título, e a partida acaba.
  - O placar (`scoreboard.variants.the_bridge`, `THE BRIDGE`): o código da sala, `Tempo restante` (de 15 minutos), uma linha de bolinhas por time (`scoreboard.objectives.goal-dots`: `[V] ⬤⬤⬤⬤⬤`, preenchidas na cor do time a cada gol), `Kills`, `Pontos` (os gols de quem lê), `Modo` (`1v1` a `4v4`, `1v1v1v1`) e o site.
  - O kit tem capacete de vidro na cor do time (`armor-slot: helmet`), ferramentas inquebráveis (a picareta com Eficiência II) e armadura de couro, mostrando os encantamentos e o `Unbreakable` (`hide-flags: false`) como na gravação. Uma flecha atirada volta depois de 70 ticks (`arrow-regen-ticks`): a barra de XP esvazia e o nível conta os segundos que faltam, depois toca o som da galinha.
  - Sem dano de queda (`fall-damage: false`) e sem regeneração natural (`natural-regen: false`). A maçã dourada cura a vida toda na hora e não dá Regeneração (`instant-golden-apple: true`).
  - Os gols são achados no mapa: cada grupo de blocos de portal do End é o gol do time com o spawn mais perto, do portal até 3 blocos abaixo dele. O ponto conta quando os pés do jogador entram no gol do outro time; cair no próprio gol não faz nada, e o jogador cai no void como sempre. Cada gol ganha um holograma 3,3 blocos acima do centro, escrito para quem lê: `Seu Objetivo` / `Defenda!` sobre o próprio gol, `Objetivo <time>` / `Pule para marcar!` sobre os outros (`goal-hologram-own`, `goal-hologram-enemy`, `goal-hologram-watch` para espectadores).
  - Ninguém coloca bloco a até 5 blocos de um gol (`goal-protection-radius`) ou 3 blocos de um spawn (`spawn-protection-radius`), contados em todos os eixos em volta do gol ou do bloco do spawn; esse bloco diz `cannot-place`. Os outros modos não têm esse raio (0).
  - Setup da arena: cada time tem uma região opcional `jaula`, marcada com `[Pos 1]` e `[Pos 2]` como a área da espera (vai para o time com o spawn mais perto). Os blocos dentro da `jaula` são guardados do mapa, ficam escondidos enquanto a sala espera, voltam quando a rodada começa e somem quando as cabines abrem, e ninguém constrói ali. Um time sem `jaula` ganha uma pequena jaula de vidro na sua cor em volta do spawn.

### Níveis

- Cada família tem o seu nível. Ir do nível `n` para o `n + 1` custa `500 * ((n + 1) / 10 + 1)` XP (divisão inteira): 500 XP por nível até o nível 9, 1000 até o 19, e assim por diante.
- O XP vem de `xp-rewards`: 5 por partida jogada, 30 por vitória, 3 por kill, 10 por gol e 10 por cama.
- No fim da partida, nesta ordem, como gravado no The Bridge: o XP ganho (`xp-win`, `+<xp> XP (Vitória)`, para os vencedores; `xp` para os outros), a barra de nível da família (`level-progress`: a insígnia, 50 `|` preenchidos de verde pelo progresso, a próxima insígnia e `(<atual>/<preciso>)`) e `level-up` quando o nível subiu, o resultado (`<vencedores> venceu.`), a caixa do último gol no The Bridge e o resumo das [missões](../missions/README.pt-BR.md) (`missions.summary`, com uma linha em branco sob a borda de cima, cabeçalhos em negrito e cada missão no hover).
- A insígnia segue `levels.badges` e, a partir do nível 1000, a insígnia arco-íris (`levels.rainbow`).

### Lobby

- **Scoreboard** (`lobby.scoreboard`): `DUELS`, a dica de desafio `/duel <nome>`, depois, para as duas famílias (`shown-families`) com mais XP (empate: mais vitórias, depois `default-families` primeiro, depois a ordem de `families`), o nome da família com a insígnia do nível, `Vitórias` e `Winstreak`, a quantidade de jogadores e `muxe.com.br`. Um jogador com menos de duas famílias jogadas recebe The Bridge e Bed Fight (`default-families`). As estatísticas recarregam a cada 30 s.
- **Chat**: as mensagens no lobby começam com a insígnia de nível da família escolhida nas configurações do jogador ou, sem escolha, da família com mais XP. Um jogador novo mostra o nível 0.
- **NPCs** (`lobby.npcs`): The Bridge, Sumô, Boxing, Sky Wars, UHC, Classic, Bed Fight, Fireball Fight, Bed Rush, Block Sumô, Pearl Fight, Block Fight e Gladiator (No Debuff, Combo, Gapple e Lava não têm), mais `TODOS OS MODOS`, `MISSÕES`, e Sopa e HG Simulator, que não fazem nada no clique (`action: nenhuma`). Eles têm as skins capturadas e os jogadores dos modos em `players`; Classic, Block Sumô e Block Fight também mostram um `NOVO!` piscando (`{blink}`, cores `lobby.blink-colors`). Um clique abre o menu da família; `TODOS OS MODOS` abre o menu de todos os modos.
- **NPC de estatísticas** (`lobby.stats-npc`): ao lado de `MISSÕES`, em 46.5 62 30.5. Cada jogador o vê como ele mesmo (com a própria skin), com `SUAS ESTATÍSTICAS` / `Clique para ver!` em cima. Um clique abre a página do core `Suas estatísticas (Duels)` sem `Voltar`, porque ela é aberta direto.
- **Menu da família** (`play.games.duels.menus.<família>` do core, veja [Menus de jogar](../play-menus/README.pt-BR.md)): um botão por modo, com a quantidade de jogadores na lore, o top 3 de winstreak diária daquele modo e `Clique para entrar.`. Um clique entra no modo. Abaixo de cada modo, o botão de mapa deixa um jogador com `muxe.duels.map-select` escolher a arena (menu de mapas com páginas); os outros recebem `map-vip-only`. A bigorna abre o editor de kit (ação `custom` `edit-kit`); fora do lobby do Duels, manda o jogador para lá e abre o editor quando ele chega. O menu só tem `Voltar` quando é aberto pelo menu de todos os modos. Ele abre em qualquer servidor.
- **Todos os modos** (`play.games.duels.menus.all` do core): um item por família, com a quantidade de jogadores como quantidade do item (de 1 a 64). A maioria abre o menu da família (o Sky Wars também, marcado como `Modo separado.`); Bed Wars envia o jogador ao grupo `bedwars`; Sopa e HG Simulator dizem em breve.
- **Seletor de jogos**: um botão do seletor de jogos do core com `game: duels` e uma família em `menu` (o The Bridge tem `menu: the_bridge`) abre o menu dessa família, sem `Voltar`, em qualquer servidor.
- **Menu do Duels**: a esmeralda `Menu do Duels` no slot 3 da hotbar (`lobby.menu-item`) abre `lobby.duels-menu` com Missões, Cosméticos, Níveis (com as três famílias mais fortes do jogador), Editar inventários e Preferências.
- **Cosméticos**: Cosméticos no Menu do Duels abre `Cosméticos do Duels` (`cosmetics.menus`, volta ao Menu do Duels) com Efeito de Kill, Efeito de Vitória e Rastros de Projétil. Eles vêm do catálogo compartilhado da Minigame API, nas categorias `duels-kill-final`, `duels-vitoria` e `duels-rastro`, então são comprados e selecionados à parte do BedWars. O efeito de kill toca na vítima de uma kill que a elimina, o efeito de vitória no vencedor quando a partida acaba, e o rastro segue cada projétil que o jogador joga ou atira. O botão direito visualiza no lobby, nos mundos de `victory-preview`, `final-kill-preview` e `projectile-trail-preview`; enquanto esses mundos não existem, a visualização fica desligada e um aviso vai para o log. O efeito de vitória recomeça do início, em volta do vencedor onde ele estiver e virado para onde ele olha, até os jogadores saírem da partida.
- **Cosméticos só do Duels**: os efeitos abaixo estão no catálogo compartilhado, mas a config do BedWars os esconde (`hidden: true` em `cosmetics.<tipo>.cosmetics`), então só o Duels os lista. O Duels adiciona a `Explosão` em `cosmetics.final-kill` e define o preço de duas vitórias em `cosmetics.victory-effect`.
  - Efeitos de kill: `Explosão` (`explosao`, grátis para todos, um fogo de artifício vermelho e três TNTs acesas lançadas da vítima), `Bigorna` (uma bigorna cai num esqueleto no lugar da vítima), `Celestial` (uma espada de ouro cai e crava no chão num anel de chamas), `Caveira` (uma caveira gargalhando sobe virada para quem matou, cercada por cabeças de wither, avança e se despedaça em ossos) e `Chuvoso` (uma nuvem de chuva cai sobre a vítima com um trovão).
  - Efeitos de vitória: `Bigorna` (bigornas chovem pelo mapa todo e abrem crateras, nunca a menos de 3 blocos do vencedor), `Celestial` (espadas de ouro caem em volta do vencedor), `Caveira` (anoitece e esqueletos saem do chão em volta do vencedor, alguns explodindo) e `Chuvoso` (chuva e raios em volta do vencedor). `Caveira` e `Chuvoso` custam 350 créditos no Duels.
  - Rastro de projétil: `Passarinhos` (evento, `Carnaval 2024`).
- **Níveis** (`lobby.levels-menu`): todas as famílias, a mais forte primeiro, com a insígnia e uma barra de progresso de 12 partes (`[▮▮▮▮▮▮▮▮▮▮▮▮] (1132/1500)`). Um clique faz daquela família a que aparece no chat (`chat-family-selected`); a família em uso brilha e diz `Selecionado como padrão.`. `Resgatar XP` mostra o XP guardado das missões e abre `lobby.redeem-menu`, onde um clique numa família move todo ele para ela (`xp-redeemed`, ou `xp-redeem-empty` sem XP guardado). `Lista de Níveis` mostra todas as insígnias.
- **Preferências** (`lobby.preferences-menu`): Espectadores, Jogar novamente rápido e Rastros de Projétil ligam e desligam; Intervalo de ping passa por Desligado, ±50, ±100, ±150 e ±200 ms. Cada opção tem o seu item e um corante verde ou cinza embaixo, e um clique em qualquer um muda a opção com um som de clique (`change-sound`). O corante do ping fica com a cor do intervalo escolhido (verde-limão ±50, verde ±100, amarelo ±150, vermelho ±200, cinza desligado), definida em `ping.dyes`. O Intervalo de ping só entra em salas cujos jogadores têm ping médio dentro do intervalo em volta do ping do jogador (senão, uma sala nova é aberta). Com Jogar novamente rápido desligado, `Jogar novamente` abre o menu de mapas do modo para quem tem `muxe.duels.map-select` quando ele tem mais de um mapa; senão, entra na próxima partida na hora.
- **Editor de inventários** (`lobby.kit-editor`): `Editar inventários` lista os kits que têm itens; um clique abre `Editar: <kit>`, um baú de 6 linhas com o inventário do kit acima da linha de vidro e a hotbar abaixo dela. Os itens só se movem dentro desses slots: cliques no inventário do próprio jogador, shift, teclas numéricas e drops são bloqueados, e um item deixado no cursor some quando o menu fecha. `Salvar inventário` salva a arrumação e volta (`kit-saved`; `kit-invalid` quando falta um item ou há um no cursor), `Redefinir inventário` volta ao padrão e salva (`kit-reset`), e `Voltar` volta ao menu que o abriu. A bigorna do menu de uma família abre o kit dessa família, ou do seu primeiro modo com kit. Itens iguais (várias pilhas de cacau) são intercambiáveis. As partidas já entregam cada kit na arrumação salva. A lista também tem o `HG Simulator` (slot 21, `kits.hg_simulator`): o modo roda em outro servidor, mas o kit dele é editado aqui e salvo junto com os outros kits do Duels. O Sopa não tem kit para editar.
- **Missões** (`missions`): as [missões](../missions/README.pt-BR.md) do core, abertas por `Missões` no menu do Duels (com `Voltar`) ou pelo NPC de missões (sem ele). O catálogo é escrito como modelos: cada modelo em `missions.templates.daily` ou `.weekly` tem um objetivo, uma meta (e `targets.<família>` para trocá-la), XP, créditos e as famílias a que se aplica, e vira uma missão por família (`the_bridge-bingo`), com `{mode}` e `{target}` preenchidos no nome e na descrição. As diárias dão 200 XP e as semanais 800 XP e 15 créditos na família; as missões gerais (`Imparável!`, 5 vitórias seguidas num modo, e `Fanático`, 25 minutos no Duels) dão 500 XP de qualquer modo e 15 créditos, e esse XP fica guardado para o `Resgatar XP`. O caminho dos créditos é `Complecionista` (todas as semanais, 15 créditos). Toda família tem pelo menos 3 diárias e 3 semanais próprias para sortear, 5 semanais com as gerais.
- Objetivos por família: `WINS`, `KILLS` (10 por dia, 30 nos modos com renascimento), `DAMAGE` (dano causado, limitado à vida da vítima), `GOALS`, `BEDS`, `BLOCKS` (blocos colocados), `ARROWS` (flechas atiradas), `HITS` (Boxing) e `MINUTES`; objetivos gerais `ANY:MINUTES` e `ANY:WIN_STREAK`, que usa a sequência de vitórias da família. As partidas informam os totais a cada 5 segundos e no fim; empates e jogadores que não contam para o ranking não somam nada.
- **Filtro de modos**: `Filtrar modos` (`missions.filter`, slot 36) mostra os modos escolhidos, ou `Todos`, e abre `Missões: Filtrar modos`, onde um clique adiciona ou remove uma família (as escolhidas brilham). As missões diárias e semanais são sorteadas só das famílias escolhidas, mais as missões gerais; sem nenhuma escolhida, todas contam. A escolha é salva com as preferências (`mission_modes`).
- O Sky Wars fica fora dos menus de níveis, resgate e missões, como na referência.
- **Tops** (`lobby.tops`): `VITÓRIAS`, `NÍVEL` (top 100, 10 páginas) e `WINSTREAK` (top 10, uma página) da família selecionada, com Semanal, Mensal e Total (Total primeiro no top de nível). Funcionam como os [tops do BedWars](../bedwars/README.pt-BR.md): um clique nos nomes troca a página, um clique na parte de baixo troca o período. O suporte `SELECIONAR MODO` passa por `lobby.tops.mode-order`, começando no The Bridge.
- **Desafios** (`/duel <nome>`, alias `/duelo`): quem desafia escolhe o modo no menu de todos os modos (e o mapa, com `muxe.duels.map-select`). Bed Wars responde `challenge-mode-unavailable`, e Sopa e HG Simulator `coming-soon`. O alvo precisa estar online (`duel-offline`), ser outro jogador (`duel-self`) e estar em um lobby do Duels (`duel-not-in-lobby`). O alvo recebe `duel-received` e uma linha clicável `/duel aceitar <nome>`, e quem desafiou recebe `duel-sent`. O desafio dura 60 segundos e some quando o alvo sai. Aceitar cria uma sala privada para os dois no servidor do Duels menos cheio que tem o modo: é uma [sala custom](../custom-room/README.pt-BR.md), sem rank, que começa quando os dois chegam. Os dois jogadores são então enviados para lá; sem servidor para o modo, ou quando a sala é recusada, o alvo recebe `duel-unavailable`.
- **Salas custom** (`custom-room`): o schema de sala do Duels, usado pelas salas custom das parties Ultra+ e pelo `/duel`. A página `Opções` tem `Tamanho do time` (de 1 até os jogadores do modo, começando no tamanho de time do modo) e `Knockback`, que abre `Alterar knockback` (textos em `custom-room.knockback`) com os catorze valores começando no perfil de knockback do modo.
- **Parkour e caixa**: recursos do Muxe-Core. `minigames/duels/placements/import.yml` tem o parkour capturado (início, 15 checkpoints e fim) e o caixa `duels`; copie para `plugins/Muxe-Core/import.yml` em um lobby do Duels e use `/npc importar`.

## Comandos

| Comando | Descrição | Permissão |
|---|---|---|
| `/duels entrar <modo>` | Num servidor de partidas: move o jogador para uma sala desse modo, durante a espera (`unknown-mode` lista os modos). | |
| `/duels iniciar` | Num servidor de partidas: inicia a sala de espera em que você está sem esperar o mínimo. | `muxe.duels.admin` |
| `/duel <jogador>`, `/duelo <jogador>` | Num lobby do Duels: desafia um jogador de um lobby do Duels para um duelo privado. | |
| `/duel aceitar <jogador>` | Num lobby do Duels: aceita o desafio desse jogador. | |
| `/duels finalizar` | Num servidor de partidas: encerra a partida em que você está; vence o time que restar. | `muxe.duels.admin` |
| `/arena ...` | Num lobby do Duels: cria e configura arenas (Minigame API). | `muxe.minigame.setup` |

## Permissões

| Permissão | Padrão | Descrição |
|---|---|---|
| `muxe.duels.admin` | op | `/duels iniciar` e `/duels finalizar`. |
| `muxe.minigame.setup` | op | `/arena`. |
| `muxe.duels.map-select` | op | Escolher o mapa de uma partida do Duels no menu da família. |
| `muxe.cosmetic.*` | veja o `plugin.yml` | Cosméticos do Duels. |

## Configuração

| Chave | Padrão | Descrição |
|---|---|---|
| `lobby-group` | `duels-lobby` | Grupo cujos servidores rodam o lobby em vez de partidas. |
| `default-mode` | `the_bridge` | Modo da sala que um jogador recebe ao chegar num servidor de partidas sem sala escolhida. |
| `modes.<id>` | os modos acima | `display-name`, `family`, `min-players`, `max-players`, `team-size`, `fixed-teams`, `kit` (padrão: a família). |
| `families.<id>` | as famílias acima | `name`, `style` e as regras: `damage`, `build`, `break-map`, `natural-regen`, `fall-damage`, `instant-golden-apple`, `soups`, `golden-heads`, `fireballs`, `tnt`, `hit-delay-ticks`, `arrow-regen-ticks`, `goals`, `hits`, `lives`, `lives-as-health`, `hide-lost-lives`, `lives-below-name`, `points`, `points-per-hit`, `points-per-fall`, `block-return-ticks` (0: os blocos colocados ficam), `announce-eliminations`, `respawn-protection-seconds` (padrão: `timings`), `respawn-seconds`, `time-limit-seconds`, `cage-seconds`, `goal-protection-radius`, `spawn-protection-radius`, `score-order`, `effects` (`TIPO:amplificador`), e `block-arena` (`fade-ticks`, `recolor-ticks`, `zone-ticks`, `gold-seconds`, `bonus-item-seconds`, `special-item-seconds`: a lã, o ouro e os itens do Block Sumô; 0 segundos desliga o ouro ou os itens). |
| `arena-items.bonus`, `arena-items.special` | os itens acima | Itens das famílias com `block-arena`: material, quantidade, nome, lore e encantamentos. Os especiais agem pelo material: um machado de pedra é o Jackhammer e uma barreira é o Bloqueio. |
| `countdown.modes.<modo>.seconds`, `.full-seconds` | `block_sumo`: 30, 5 | Duração da contagem de início de um modo que não usa a padrão. |
| `knockback.default`, `knockback.modes.<modo>` | `duels-classic`, um perfil por modo | Perfil de knockback de cada modo. |
| `kits.<id>` | | `armor` e `items` (por slot) de cada kit, ou `fill` (Lava). |
| `timings.*`, `countdown.*`, `sounds.*`, `hotbar.*`, `scoreboard.*`, `end-titles.*` | a referência | Configurações de partida da Minigame API; `countdown.variants.<família>` e `scoreboard.variants.<família>` as trocam para uma família, e `scoreboard.objectives.*` tem as linhas de cada estilo. |
| `sky-wars-loot.*` | de 4 a 7 sorteios | Itens sorteados em cada baú do Sky Wars quando a partida começa. |
| `levels.badges`, `levels.rainbow` | | Insígnias de nível. |
| `xp-rewards.*` | veja acima | XP por ação. |
| `lobby.scoreboard.*` | a captura | `title`, `lines` (`{families}`, `{players}`), `family-lines` (`{family}`, `{level}`, `{wins}`, `{winstreak}`), `default-families`, `shown-families`. |
| `lobby.npcs.<id>` | a captura | `location`, `skin`, `players` (grupos contados), `lines`, `action`. |
| `lobby.stats-npc` | 46.5 62 30.5, yaw -146.25 | `location` e `lines` do NPC de estatísticas; as linhas usam `lobby.npc-labels`. |
| `lobby.npc-labels` | 2.35, depois 0.28125 e 0.46875 | Altura das linhas dos NPCs. |
| `messages.kill-<família>`, `messages.death-<família>`, `messages.final-kill-<família>`, `messages.final-death-<família>` | só `pearl_fight` | Mensagens de morte de uma família (`{victim}`, `{killer}`); sem elas a família usa `messages.kill` e `messages.death`. |
| `messages.duel-*` | textos em português | Respostas do `/duel`; `duel-received` é uma lista. |
| `custom-room` | a página `options` | Schema de sala custom do Duels (`pages.options`) e os textos da sua página de knockback (`knockback`). |
| `lobby.menu-item` | slot 3, esmeralda | O item do menu do Duels na hotbar do lobby. |
| `lobby.family-order`, `lobby.family-slots`, `lobby.family-icons.<família>` | a referência | Ordem, slots e ícones das famílias nos menus de níveis, resgate e missões. |
| `lobby.duels-menu.*`, `lobby.levels-menu.*`, `lobby.redeem-menu.*`, `lobby.preferences-menu.*` | a referência | Menus do Duels, de níveis, de resgatar XP e de preferências. `{top}`, `{level}`, `{bar}`, `{into}`, `{needed}`, `{xp}`, `{value}`, `{click}`, `{ranges}`, `{next}`. |
| `missions.daily-count`, `missions.weekly-count` | 3, 5 | Missões sorteadas por dia e por semana. |
| `missions.templates.daily.<id>`, `missions.templates.weekly.<id>` | veja acima | `goal`, `target`, `targets.<família>`, `xp`, `credits`, `families`, `name`, `description` (`{mode}`, `{target}`, `{progress}`). |
| `missions.general.weekly.<id>`, `missions.credit-path.<id>`, `missions.any-mode` | veja acima | Missões de qualquer modo e o texto mostrado como o modo delas (`Qualquer modo`). |
| `missions.menu.*`, `missions.announce.*`, `missions.summary.*` | a referência | Como nas missões do core, com `{mode}` na recompensa de XP. |
| `missions.filter.*` | a referência | Botão do filtro (`{selected}`), `selected`, `separator`, `every-mode`, título do menu, linhas, `name`, lore de `add` e `remove` e botão de voltar. |
| `lobby.kit-editor.*` | a referência | Lista de kits (`kits.<kit>` com `slot`, `name` e `icon`), botão de voltar e o título do editor, separador de vidro e os botões de redefinir, voltar (`{menu}`) e salvar. |
| `lobby.tops.boards.<id>` | os três tops | `category` (`WINS`, `LEVEL`, `WINSTREAK`), `title`, `location`, `periods`, `pages` (padrão 10), `header` (padrão `lobby.tops.header`). |
| `lobby.tops.mode-order` | todas as famílias | Ordem do seletor de modo; a primeira é a padrão. |
| `lobby.tops.*` | como no BedWars | Textos, espaçamentos, recarga e o seletor. |
| `cosmetics.menus.*`, `cosmetics.final-kill`, `cosmetics.victory-effect` | a referência | Menus de cosméticos, a `Explosão` grátis e os preços do Duels. |
| `victory-preview`, `final-kill-preview`, `projectile-trail-preview` | `previa_efeito_de_vitoria`, `previa_kill_final`, `previa_aura` | Mundos e posições das visualizações no lobby. |

Todo texto legível tem a sua versão em inglês no mesmo caminho em `lang/en.yml`.

## Pacotes

O Duels usa os pacotes de sala da Minigame API para listar as partidas e enviar jogadores a elas, e o `custom_room.create_request` para abrir as salas privadas de duelo. Tem dois pacotes próprios:

| Id | Destino | Política | Para quê |
|---|---|---|---|
| `duels.challenge` | o lobby do Duels do alvo | standard, 5 s | Id e nome de quem desafia, nome do alvo, modo e mapa (vazio para qualquer um). |
| `duels.challenge_reply` | o lobby de quem desafia | standard, 5 s | `DELIVERED` ou `NOT_FOUND`. |

## Dados

Migrações em `db/migration/duels/`: `V1__create_stats_settings_and_kit_layouts.sql`, `V2__add_projectile_trails_and_stored_xp.sql` e `V3__add_mission_modes.sql`.

- `player_stats`: contadores e XP por jogador, escopo (família ou modo), alvo e período (`DAILY`, `WEEKLY`, `MONTHLY`, `TOTAL`). Uma partida atualiza todos os períodos da sua família e as linhas diária e total do seu modo.
- `recorded_matches`: partidas já contadas, para que uma nova tentativa nunca conte duas vezes.
- `player_stats.goals` guarda o objetivo da família: pontos no The Bridge, camas quebradas nos modos de cama e kills finais nos modos com vidas. O [menu de estatísticas](../statistics/README.pt-BR.md) do core lê as linhas da vida toda.
- `player_settings`: preferências: a família do chat, espectadores, jogar novamente rápido, intervalo de ping e rastros de projétil (V2), e os modos das missões (`mission_modes`, separados por vírgula, V3).
- `stored_xp`: XP guardado das missões até ser resgatado (V2). `StoreXpCommand` soma nele; `RedeemStoredXpCommand` move todo ele para uma família numa transação, ou falha com `duels.stored-xp.empty`.
- `kit_layouts`: a arrumação salva de cada kit.

## Métricas

Nenhuma própria; as métricas da Minigame API cobrem as partidas.

## Integrações

- [Minigame API](../../architecture/minigame-api/README.pt-BR.md): partidas, salas e os NPCs e tops de lobby compartilhados.
- [Parkour](../parkour/README.pt-BR.md) e [Loja](../shop/README.pt-BR.md): parkour e caixa do lobby.
- [Idioma](../language/README.pt-BR.md): todo texto no idioma de quem lê.
- [Missões](../missions/README.pt-BR.md): catálogo registrado como `duels` com filtro por modo; a recompensa soma o XP na família ou o guarda.
- [Sala custom](../custom-room/README.pt-BR.md): o schema de sala do Duels, com tamanho do time e knockback por modo.

## Critérios de aceitação

- [x] Todo modo pertence a uma família com as suas regras, kit e knockback.
- [x] A scoreboard do lobby mostra as duas famílias mais fortes do jogador.
- [x] Os NPCs do lobby abrem os menus das famílias, com os jogadores de cada modo.
- [x] Os menus das famílias mostram o top 3 de winstreak diária de cada modo e entram nele com um clique.
- [x] A escolha de mapa é limitada a `muxe.duels.map-select`.
- [x] Os tops do lobby mostram vitórias, nível e winstreak por família, com o seletor de modo.
- [x] O chat do lobby mostra a insígnia de nível escolhida ou a mais forte.
- [x] Um desafio é aceito uma vez, pelo nome, em até 60 segundos (`ChallengesTest`), em uma sala do servidor menos cheio que tem o modo (`ChallengeRoomsTest`).
- [x] O Block Sumô é jogado por até oito jogadores com cinco vidas; os itens bônus e especiais vêm nos tempos gravados, e 30 segundos sozinho no ouro vencem (`DuelModesTest`, `BlockSumoLogicTest`, `GoldFinderTest`, `ArenaItemsTest`, `BlockSumoKitTest`).
- [x] O Pearl Fight mostra três vidas como três corações e devolve a lã colocada depois de 10 segundos (`PearlFightLogicTest`).
- [x] O Block Fight tira um dos 50 pontos por golpe e dez por queda, e os mostra como a vida (`HealthPointsTest`, `BlockFightKitTest`).

## Falhas e recuperação

- Uma falha ao carregar as estatísticas vira um aviso no log, e a scoreboard mantém as últimas estatísticas que tinha (ou zero). Uma falha ao carregar um top vira um aviso no log, e o top mostra `Ninguém`.

## Limitações conhecidas

- O `/duel` só funciona entre jogadores em lobbies do Duels. Com Rastros de Projétil desligado, o jogador não vê os rastros dos projéteis dos outros jogadores (o dele continua aparecendo). A preferência de espectadores decide quem o [`/assistir`](../spectate/README.pt-BR.md) pode assistir.
- A arena de teste substitui os mapas reais.
