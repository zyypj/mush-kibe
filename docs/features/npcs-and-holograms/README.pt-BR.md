[English](README.md) | **Português**

# NPCs e hologramas

NPCs e hologramas de texto que a equipe coloca por comando, em qualquer servidor. Eles ficam no Muxe-Core (`core:common` pacote `br.com.muxe.core.common.placement`, `core:bukkit` pacotes `placement`, `npc/placed` e `hologram/placed`), são salvos no PostgreSQL por grupo de servidores e aparecem em todos os servidores desse grupo.

## Histórias de usuário

- Como membro da equipe, quero colocar um NPC que leva os jogadores a um jogo, abre a loja ou só fica parado, em qualquer lobby ou servidor de jogo.
- Como membro da equipe, quero escrever hologramas de texto no mundo e editá-los linha por linha, sem reiniciar nada.
- Como membro da equipe, quero que o que eu coloco num servidor apareça em todos os servidores do mesmo grupo, para que o `lobby-1` e o `lobby-7` fiquem sempre iguais.
- Como jogador, quero clicar num NPC e ir para o jogo que ele mostra, com o número de jogadores acima da cabeça dele.

## Como funciona

### Compartilhados pelo grupo de servidores

- Todo NPC, holograma, [caixa registradora](../shop/README.pt-BR.md#caixas-registradoras) da loja, [cabeça de redes sociais](../social-heads/README.pt-BR.md) e ponto do [parkour](../parkour/README.pt-BR.md) pertence a um grupo de servidores (`server.group` na config do Muxe-Core). Todos os servidores desse grupo mostram os mesmos; os outros grupos têm os seus. Os ids são únicos dentro de um grupo.
- Os ids usam letras minúsculas, números, `-` e `_`, com até 32 caracteres.
- Um comando salva a mudança no PostgreSQL (`SavePlacementCommand` ou `RemovePlacementCommand`). Depois, o servidor onde ele rodou recarrega o que foi colocado no grupo e publica `placement.changed` para o grupo; todos os outros servidores do grupo recarregam do PostgreSQL (`FindPlacementsQuery`). Um servidor ignora os próprios pacotes, então nunca recarrega duas vezes.
- Ao ligar, cada servidor carrega o que foi colocado no seu grupo, então um servidor que liga depois mostra o que já tinha sido colocado.
- Depois de recarregar, só o que mudou é mostrado de novo: um NPC que não mudou não é recriado.
- Cada coisa só aparece se o mundo dela estiver carregado naquele servidor.

### NPCs

- O `/npc criar <id> <ação> <skin> <nome>` coloca um NPC onde você está, olhando para onde você olha (na altura da cabeça). O nome pode ter espaços e cores com `&`.
- A ação é uma palavra:

| Ação | Palavra | Linhas acima do NPC | Clique |
|---|---|---|---|
| Jogo | O grupo, como `skywars`, opcionalmente seguido de `:` e um [menu de jogar](../play-menus/README.pt-BR.md) desse jogo (`duels:the_bridge`, `bedwars:mode:solo`) | `npcs.lines.game`: `&b&l{name}`, `&e{players} jogando` | Manda o jogador para o lobby do jogo, ou para o servidor com menos jogadores do grupo quando não há lobby, como o [seletor de jogo](../hotbar/README.pt-BR.md#seletor-de-jogo), ou responde `&cNenhuma sala de &f{name} &cdisponível no momento.` Com um menu, abre esse menu no servidor onde o jogador está, e o manda para o jogo quando o jogo não tem esse menu. |
| Loja | `loja` | `npcs.lines.shop`: `&b&l{name}`, `&eClique para abrir a loja` | Abre a [loja](../shop/README.pt-BR.md) na aba Ranks. |
| Nenhuma | `nenhuma` | `npcs.lines.none`: `&b&l{name}` | Nada. |

- `{name}` é o nome do NPC e `{players}` os jogadores online nos servidores vivos do grupo do jogo, 0 quando o grupo não tem servidor vivo. As linhas são atualizadas a cada meio segundo, então a contagem acompanha os servidores.
- Um NPC pode ter linhas próprias no lugar das linhas da sua ação, com os mesmos `{name}` e `{players}`: por exemplo `&d&lNOVIDADE!` acima do nome, ou `&eClique aqui!` no lugar da contagem. Um NPC sem linhas próprias mostra as linhas da sua ação.
- As linhas de cada ação aparecem no [idioma](../language/README.pt-BR.md) de cada jogador que vê o NPC: as em inglês ficam em `npcs.lines` no `lang/en.yml` (`&e{players} playing`, `&eClick to open the shop`). As linhas próprias de um NPC, o seu nome e as linhas dos hologramas aparecem como foram escritos.
- Um NPC pode segurar um item da 1.8 na mão (um material e o seu data, como `WOOL` com data `14` para lã vermelha). Um material desconhecido é pulado com um aviso e o NPC fica sem item.
- As linhas próprias e o item na mão são definidos pelo `import.yml` (veja abaixo).
- As linhas crescem para cima a partir da última: a última linha fica `npcs.labels.bottom` (2.25625) blocos acima dos pés do NPC, a linha acima dela fica `npcs.labels.gaps` 1 (0.28125) mais alto, a próxima o espaço 2 (0.46875) mais alto, e cada linha a mais `npcs.labels.spacing` (0.28) mais alto. Assim o nome e a contagem de um NPC de jogo ficam no mesmo lugar, e uma linha extra em cima, como `&d&lNOVIDADE!`, ganha um pouco mais de espaço.
- A skin é a de um nome original, buscada na Mojang quando o NPC é criado ou a skin muda, e guardada com o NPC. Quando o nome não tem skin, o NPC fica com a skin padrão e a equipe vê `&eSkin de &f{skin} &enão encontrada. O NPC fica com a skin padrão.`
- Os NPCs existem só em pacotes, aparecem para jogadores a até 48 blocos e não ficam no tab. Os cliques esquerdo e direito contam. Veja a [ADR 0008](../../decisions/0008-packet-npcs-and-click-interception.pt-BR.md).
- Os cliques nos NPCs de jogo e de loja usam o anti-spam do Muxe-Core (`spam.*`): três cliques dentro de 1 segundo bloqueiam por 3 segundos com `&cAguarde 2,9s para usar novamente.`

### Hologramas

- O `/holograma criar <id> <texto>` cria um holograma de texto onde você está. A primeira linha fica `holograms.top` (2.0) blocos acima desse ponto e cada linha seguinte fica `holograms.line-spacing` (0.28) blocos mais baixo, então adicionar linhas faz o holograma crescer para baixo e a primeira linha nunca se move.
- As linhas usam cores com `&`. `{vazio}` como texto inteiro cria uma linha em branco que mantém o espaço.
- Os números de linha começam em 1. O `/holograma ver <id>` lista as linhas. Um holograma sempre tem pelo menos uma linha: remover a última é recusado; use `/holograma remover`.
- Os hologramas são suportes de armadura invisíveis que existem só em pacotes, como os [suportes de exibição](../../development/core-api/README.pt-BR.md#suportes-de-exibição).

### Importando o que já existia

Ao ligar, ou na hora com `/npc importar`, se o `plugins/Muxe-Core/import.yml` existir, o Muxe-Core o importa para o grupo do servidor e o renomeia para `import.yml.done` (substituindo um `.done` antigo). O `/npc importar` responde `&a{count} itens de &fimport.yml &aimportados no grupo &f{group}&a.`, ou `&cO arquivo &fplugins/Muxe-Core/import.yml &cnão existe.` quando não há arquivo. Ele lê NPCs no formato antigo do `npcs.yml` do lobby em `npcs:` (cole o arquivo antigo ali, um nível para dentro, já que o arquivo antigo os guardava na raiz; o `group` vira a ação, então um grupo de jogo dá um NPC de jogo), as caixas registradoras em `registers:` e o início, os checkpoints (identificados pelo número) e o fim do [parkour](../parkour/README.pt-BR.md#montando-um-percurso) em `parkour:` (cada ponto com `world`, `x`, `y`, `z`, `yaw` e `pitch`):

```yaml
npcs:
  skywars:
    group: skywars
    name: "&bSkyWars"
    skin-name: SomePlayer
    skin:
      value: "..."
      signature: "..."
    lines:
      - "&d&lNOVIDADE!"
      - "&b&l{name}"
      - "&e{players} jogando"
    hand:
      material: EYE_OF_ENDER
      data: 0
    location:
      world: lobby
      x: 10.5
      y: 33.0
      z: -4.5
      yaw: 90.0
      pitch: 0.0
registers:
  main:
    location:
      world: lobby
      x: 7.5
      y: 33.0
      z: -9.5
      yaw: 180.0
      pitch: 0.0
    seller:
      world: lobby
      x: 7.5
      y: 33.0
      z: -9.5
      yaw: 180.0
      pitch: 0.0
```

`menu` é opcional e junta um menu de jogar ao `group` de um NPC de jogo (`group: duels` e `menu: the_bridge`). `lines` e `hand` são opcionais: sem `lines` o NPC mostra as linhas da sua ação, e sem `hand` ele fica sem item. Um NPC com `skin-name` e sem `skin` recebe a skin desse nome original da Mojang durante a importação; quando o nome não tem skin ou a Mojang não responde, ele fica com a skin padrão e um aviso no log. Um `skin-name` vazio mantém a skin padrão. Entradas quebradas são puladas com um aviso. Entradas com um id que já existe o substituem. Se salvar falhar, o arquivo fica e a importação roda de novo no próximo início. Coloque o arquivo em um só servidor do grupo.

## Comandos

| Comando | Descrição | Permissão |
|---|---|---|
| `/npc criar <id> <ação> <skin> <nome>` | Cria um NPC onde você está. | `muxe.npc` |
| `/npc acao <id> <ação>` | Troca o que o NPC faz ao ser clicado. | `muxe.npc` |
| `/npc mover <id>` | Move um NPC para onde você está. | `muxe.npc` |
| `/npc skin <id> <skin>` | Troca a skin pela de um nome original. | `muxe.npc` |
| `/npc nome <id> <nome>` | Troca o nome mostrado acima do NPC. | `muxe.npc` |
| `/npc remover <id>` | Remove um NPC. | `muxe.npc` |
| `/npc listar` | Lista os NPCs que um minigame põe no lobby pela própria config (`npc-list-config-line`, com o plugin dono; eles mudam na config desse plugin) e depois os NPCs deste grupo de servidores; a contagem do cabeçalho soma os dois. | `muxe.npc` |
| `/npc importar` | Importa o `plugins/Muxe-Core/import.yml` para este grupo de servidores agora, sem reiniciar. | `muxe.npc` |
| `/holograma criar <id> <texto>` (`/hologram`, `/holo`) | Cria um holograma onde você está. | `muxe.hologram` |
| `/holograma adicionar <id> <texto>` | Adiciona uma linha no fim. | `muxe.hologram` |
| `/holograma linha <id> <número> <texto>` | Troca uma linha. | `muxe.hologram` |
| `/holograma removerlinha <id> <número>` | Remove uma linha. | `muxe.hologram` |
| `/holograma ver <id>` | Mostra as linhas numeradas. | `muxe.hologram` |
| `/holograma mover <id>` | Move um holograma para onde você está. | `muxe.hologram` |
| `/holograma remover <id>` | Remove um holograma. | `muxe.hologram` |
| `/holograma listar` | Lista os hologramas deste grupo de servidores. | `muxe.hologram` |

Sem argumentos, ou com palavras faltando ou sobrando, cada comando mostra o seu uso. Um id desconhecido responde `npc-unknown` ou `hologram-unknown`, e um número de linha que não é número responde `command-invalid-number`. Os subcomandos, os ids existentes e as ações `loja` e `nenhuma` completam com tab.

## Permissões

| Permissão | Libera | Padrão |
|---|---|---|
| `muxe.npc` | Usar `/npc`. Substitui a `muxe.lobby.npc`. | op |
| `muxe.hologram` | Usar `/holograma`. | op |

## Configuração

`plugins/Muxe-Core/config.yml`:

| Chave | Padrão | Descrição |
|---|---|---|
| `server.group` | `lobby` | O grupo cujas coisas colocadas este servidor mostra e edita. |
| `npcs.lines.game` | `&b&l{name}`, `&e{players} jogando` | Linhas acima dos NPCs de jogo. |
| `npcs.lines.shop` | `&b&l{name}`, `&eClique para abrir a loja` | Linhas acima dos NPCs da loja. |
| `npcs.lines.none` | `&b&l{name}` | Linhas acima dos NPCs sem ação. |
| `npcs.labels.bottom` | `2.25625` | Altura da última linha do NPC acima dos pés dele. |
| `npcs.labels.gaps` | `0.28125`, `0.46875` | Espaço acima da última linha, depois acima da linha anterior, subindo. |
| `npcs.labels.spacing` | `0.28` | Espaço entre as linhas acima dos espaços de `gaps`. Precisa ser positivo, como cada espaço. |
| `holograms.top` | `2.0` | Altura da primeira linha do holograma acima de onde ele foi criado. |
| `holograms.line-spacing` | `0.28` | Espaço entre as linhas do holograma. |
| `spam.max-clicks`, `spam.window`, `spam.cooldown` | `3`, `1s`, `3s` | Anti-spam dos cliques nos NPCs, nas caixas registradoras, na hotbar, nas cabeças de redes sociais e nos itens do parkour. |
| `messages.npc-*`, `messages.hologram-*`, `messages.placement-failed`, `messages.spam-cooldown` | Textos em português | Respostas dos comandos, listas de uso e mensagens de clique. |
| `messages.game-unavailable` | `&cNenhuma sala de &f{name} &cdisponível no momento.` | Mostrada ao clicar num NPC de jogo quando o grupo não tem servidor vivo, compartilhada com o [seletor de jogo](../hotbar/README.pt-BR.md#seletor-de-jogo). Substitui `npc-unavailable`; entrar num jogo vivo não mostra mensagem. |

O `/npc` não grava mais o `plugins/Muxe-Lobby/npcs.yml`; use o `import.yml` para trazer os NPCs antigos.

## Pacotes

| Id | Destino | Política | Propósito |
|---|---|---|---|
| `placement.changed` | o grupo de servidores | padrão | Algo do grupo foi criado, mudado ou removido; todo servidor do grupo recarrega do PostgreSQL. Leva o grupo. |
| `player.connect` | proxy | padrão | Enviado pelos NPCs de jogo para mover o jogador. |

## Dados

| Tabela | Conteúdo |
|---|---|
| `core.npc_placements` | `server_group`, `id`, posição (`world`, `x`, `y`, `z`, `yaw`, `pitch`), `name`, `action` (`NONE`, `GAME`, `SHOP`), `action_target` (o grupo do jogo, com `:<menu>` quando o NPC abre um menu de jogar, vazio nos outros casos), `skin_name`, `skin_value`, `skin_signature`, `lines` (array de texto, vazio para as linhas da ação), `hand_material` e `hand_data` (o item na mão, sem material para nenhum). |
| `core.hologram_placements` | `server_group`, `id`, posição, `lines` (array de texto, string vazia para uma linha em branco). |
| `core.register_placements` | Caixas registradoras, veja [Loja](../shop/README.pt-BR.md#dados). |
| `core.social_head_placements` | Cabeças de redes sociais, veja [Cabeças de redes sociais](../social-heads/README.pt-BR.md#dados). |
| `core.parkour_placements` | Pontos do parkour, veja [Parkour](../parkour/README.pt-BR.md#dados). |

A chave primária de cada tabela é `(server_group, id)`. Criadas pela migração do core `V4__create_placements_and_promotion.sql`, menos a `core.social_head_placements`, criada pela `V6__create_social_head_placements.sql`, e a `core.parkour_placements`, criada pela `V7__create_parkour.sql`. A `V13__add_npc_lines_and_held_item.sql` adiciona `lines`, `hand_material` e `hand_data` à `core.npc_placements`.

Comandos e consultas: `SavePlacementCommand`, `RemovePlacementCommand` (falha com `placement.not_found` quando o id não existe), `FindPlacementsQuery(group)`, registrados pelo `PlacementModule`.

## Métricas

`muxe_db_transaction_seconds{operation="placement.save"|"placement.remove"|"placement.find"}`, `muxe_cqrs_handle_seconds` para os comandos e a consulta acima, e as métricas de pacote de `placement.changed`.

## Integrações

- A [API do core](../../development/core-api/README.pt-BR.md) fornece o `NpcService`, o `MojangSkins`, o `DisplayService`, o `LabelStack`, o `GameConnector` (compartilhado com o [seletor de jogo](../hotbar/README.pt-BR.md#seletor-de-jogo)) e o `ShopAccess`.
- A [Loja](../shop/README.pt-BR.md) usa o mesmo armazenamento e a mesma sincronização para as caixas registradoras, e os NPCs da loja a abrem.
- As [cabeças de redes sociais](../social-heads/README.pt-BR.md) são outro tipo de posicionamento (`SOCIAL_HEAD`) com o mesmo armazenamento e a mesma sincronização.
- O início, os checkpoints e o fim do [parkour](../parkour/README.pt-BR.md) são outro tipo de posicionamento (`PARKOUR`) com o mesmo armazenamento, a mesma sincronização e o mesmo `import.yml`.
- O [Roteamento da rede](../network-routing/README.pt-BR.md) move os jogadores que clicam num NPC de jogo.

## Critérios de aceitação

- [x] As ações dos NPCs são lidas de uma palavra: `loja`, `nenhuma` ou um grupo de jogo, opcionalmente com `:<menu>`; só as ações de jogo guardam um alvo (`PlacementTest`).
- [x] Um NPC de jogo com menu abre esse menu de jogar, e manda o jogador para o jogo sem ele ou quando o jogo não tem esse menu (`PlacedNpcsTest`).
- [x] Os ids são palavras curtas em minúsculas; as linhas do holograma são numeradas a partir de 1 e um holograma mantém pelo menos uma linha.
- [x] NPCs, hologramas e caixas sobrevivem a ir e voltar do PostgreSQL; salvar de novo substitui, e os grupos ficam separados.
- [x] Uma mudança num servidor aparece em todos os servidores do grupo, remoções também, e um servidor carrega o que foi colocado antes de ele ligar.
- [x] Só o que mudou é mostrado de novo, e o que sumiu é removido.
- [x] As linhas dos NPCs são preenchidas por ação com `{name}` e `{players}`.
- [x] As linhas dos NPCs sobem a partir da última linha com os espaços configurados, e linhas em branco mantêm o espaço.
- [x] Um NPC com linhas próprias as mostra no lugar das linhas da sua ação, e as linhas próprias e o item na mão sobrevivem a ir e voltar do PostgreSQL e à importação.
- [x] As linhas do holograma descem a partir da primeira linha, que nunca se move.
- [x] O formato antigo do `npcs.yml`, as caixas e os pontos do parkour são lidos do `import.yml` para o grupo do servidor.
- [x] O `/npc importar` importa o arquivo na hora e diz quantas entradas entraram, que o arquivo não existe, ou que salvar falhou.
- [x] O `/npc listar` também lista os NPCs das configs dos minigames, os de cada plugin até ele parar (`NpcImportCommandTest`, `NpcDirectoryTest`).
- [x] NPCs importados com `skin-name` e sem textura recebem a skin desse nome, e ficam com a skin padrão quando ela não é encontrada ou a Mojang falha.
- [ ] Colocar, editar e clicar em NPCs e hologramas funciona no jogo, e a mudança aparece num segundo servidor do grupo (conferido no jogo).

## Falhas e recuperação

- PostgreSQL indisponível quando um comando roda: a equipe vê `&cNão foi possível salvar agora. Tente novamente em instantes.` e nada muda.
- PostgreSQL indisponível ao ligar: nada aparece, com um aviso no log. A próxima mudança no grupo, ou um reinício, carrega tudo de novo.
- Redis indisponível: a mudança é salva e aparece no servidor onde foi feita; os outros servidores a mostram no próximo recarregamento.
- Mojang indisponível ou nome desconhecido: o NPC fica com a skin padrão; o `/npc skin` pode ser usado de novo depois. Numa importação, o NPC é importado com a skin padrão e um aviso.
- Falha ao salvar a importação: o `/npc importar` responde `placement-failed`, o arquivo fica e pode ser importado de novo.
- Proxy indisponível ou nenhum servidor vivo no grupo do jogo: o jogador vê uma mensagem de falha e continua onde está.
- Mundo não carregado num servidor: aquele NPC ou holograma é pulado naquele servidor com um aviso.
- Internos do servidor ausentes (outra versão de servidor): NPCs e hologramas são pulados com um aviso cada.

## Limitações conhecidas

- Os NPCs olham sempre para a mesma direção, a que você olhava ao colocá-los ou movê-los; eles não se viram para os jogadores.
- As linhas próprias e o item na mão de um NPC só são definidos pelo `import.yml`; o `/npc` ainda não tem subcomando para eles, e os outros subcomandos do `/npc` os mantêm.
- O que é colocado pertence ao grupo inteiro: um servidor sozinho do grupo não pode ter os seus.
- Duas pessoas da equipe editando a mesma coisa ao mesmo tempo: o último a salvar vence.
- O arquivo de importação precisa ser colocado à mão; ele é lido ao ligar e com o `/npc importar`.
