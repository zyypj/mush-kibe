[English](README.md) | **Português**

# Documentação

Tudo sobre a Muxe está documentado aqui, em inglês e português. As regras de documentação estão no [CONTRIBUTING.pt-BR.md](../CONTRIBUTING.pt-BR.md#documentação).

## Comece por aqui

- [Desenvolvimento](development/README.pt-BR.md): requisitos, módulos, regras de dependência, comandos de build e como rodar uma rede local.
- [Convenções](development/conventions/README.pt-BR.md): estilo de Java, organização de pacotes, nomes, configuração e mensagens.
- [API do core](development/core-api/README.pt-BR.md): o que o Muxe-Core oferece aos plugins, incluindo títulos, action bars e texto em partículas.
- [Comandos](development/commands/README.pt-BR.md): o framework de comandos com anotações, argumentos, tab e registro.
- [Processo](process/README.pt-BR.md): como o trabalho é planejado e entregue, e o que significam "pronto para começar" e "concluído".
- [Política legal e de sala limpa](legal/README.pt-BR.md): o que pode e o que não pode entrar neste repositório.

## Arquitetura

- [Visão geral](architecture/overview/README.pt-BR.md): princípios, camadas, CQRS e como uma requisição percorre o código.
- [Rede](architecture/network/README.pt-BR.md): quais servidores existem e como os jogadores se movem entre eles.
- [Mensageria](architecture/messaging/README.pt-BR.md): o sistema de pacotes pelo Redis, envelopes, assinaturas, idempotência e requisição/resposta.
- [Persistência](architecture/persistence/README.pt-BR.md): PostgreSQL, transações, migrações e o cache no Redis.
- [Observabilidade](architecture/observability/README.pt-BR.md): todas as métricas que a rede exporta.
- [Segurança](architecture/security/README.pt-BR.md): o que fica exposto e como servidores, serviços e segredos são protegidos.
- [Motor de jogo](architecture/game-engine/README.pt-BR.md): mundos, mapas, células, setup de arenas e modos.
- [API de minigames](architecture/minigame-api/README.pt-BR.md): o runtime de partidas sobre o qual todo jogo é feito, e como criar um jogo novo.

## Decisões

- [Registros de decisões de arquitetura](decisions/README.pt-BR.md): por que as principais escolhas técnicas foram feitas.

## Features

- [Contas](features/accounts/README.pt-BR.md): uma conta por jogador, criada no primeiro login.
- [Autenticação](features/authentication/README.pt-BR.md): login automático de premium, desafio anti-bot, `/registrar`, `/logar` e sessões de 24 horas.
- [Roteamento da rede](features/network-routing/README.pt-BR.md): como o proxy escolhe servidores, o `/lobby` e a barreira de acesso.
- [Administração da rede](features/network-admin/README.pt-BR.md): comandos `/muxe` para a equipe.
- [Lobby](features/lobby/README.pt-BR.md): spawn, voo, proteção, scoreboard, boss bar e `/jogar`.
- [Servidor AFK](features/afk/README.pt-BR.md): jogadores não VIP parados por 5 minutos em um lobby esperam no servidor AFK, sem chat, e voltam ao seu servidor quando se movem.
- [Hotbar](features/hotbar/README.pt-BR.md): a hotbar dos lobbys, do Muxe-Core, com o seletor de jogo, o perfil, o seletor de lobby e a visibilidade dos jogadores.
- [NPCs e hologramas](features/npcs-and-holograms/README.pt-BR.md): NPCs e hologramas de texto colocados por comando e compartilhados pelo grupo de servidores.
- [Cabeças de redes sociais](features/social-heads/README.pt-BR.md): uma cabeça de jogador que passa pelas redes sociais da rede e envia o link no clique, compartilhada pelo grupo de servidores.
- [Créditos e cosméticos](features/credits/README.pt-BR.md): o saldo de créditos, o `/creditos` e os cosméticos possuídos e selecionados que os jogos usam nos seus catálogos.
- [Menus de jogar](features/play-menus/README.pt-BR.md): os menus de modos, de mapas e de todos os modos de todo jogo, no core, abertos do mesmo jeito em qualquer servidor.
- [Missões](features/missions/README.pt-BR.md): missões diárias e semanais compartilhadas por todos os jogos, completadas na hora, com caminho dos créditos.
- [Preferências](features/preferences/README.pt-BR.md): o menu `Preferências` do `Meu perfil`: chat, confirmação do `/lobby`, convites e privacidade.
- [Estatísticas](features/statistics/README.pt-BR.md): as estatísticas de um jogador em todos os jogos, pelo `Meu perfil` ou pelo `/stats`, em qualquer servidor.
- [Assistir](features/spectate/README.pt-BR.md): `/assistir` e `/spec` assistem à partida de um jogador em qualquer lugar da rede.
- [Títulos e cosméticos do lobby](features/titles/README.pt-BR.md): o menu `Cosméticos` do baú da hotbar e os títulos acima da cabeça nos lobbies, com o Nyan Cat animado.
- [Ultra+](features/ultra-plus/README.pt-BR.md): emblemas, o `Menu do Ultra+` com a recompensa mensal e os níveis de tag, a cor do `+`, o voo na sala de espera e o intervalo do chat.
- [Parkour](features/parkour/README.pt-BR.md): um parkour cronometrado no lobby, com checkpoints, itens para reiniciar ou voltar, e um recorde pessoal por mapa, compartilhado pelo grupo de servidores.
- [Loja](features/shop/README.pt-BR.md): `/loja`, os menus de compra, as caixas registradoras e a promoção da rede.
- [SkyWars](features/skywars/README.pt-BR.md): esqueleto do plugin e modos; a jogabilidade ainda não foi implementada.
- [BedWars](features/bedwars/README.pt-BR.md): camas, forjas, loja, melhorias de time e armadilhas em todos os modos, Mega e Pilares incluídos, com cosméticos, missões, estatísticas e o lobby do BedWars.
- [Duels](features/duels/README.pt-BR.md): duelos 1v1, em times e todos contra todos em 17 famílias, cada uma com as suas regras, kit e knockback, e o lobby do Duels.
- [Editor de permissões](features/permission-editor/README.pt-BR.md): um site servido pelo proxy para editar cargos, herança, permissões, tags, trilhas e jogadores, aberto com `/editor`.
- [Localização da conta (GeoIP)](features/geoip/README.pt-BR.md): país, região, cidade e rede de cada login pela MaxMind GeoLite2, sem guardar o endereço.
- [Cargos e tags](features/ranks-and-tags/README.pt-BR.md): cargos, permissões e tags aplicados em todo servidor, prefixos no chat e no tab, `/tag`, `/cargo`, `/permissao` e `/editor`.
- [Conta](features/account/README.pt-BR.md): `/account`, `/accountmenu` e os cargos na cabeça do perfil.
- [Sala custom](features/custom-room/README.pt-BR.md): salas privadas de líderes de party Ultra+ com todas as regras do jogo abertas, predefinições e knockback por modo.
- [Party](features/party/README.pt-BR.md): parties em toda a rede, `/party`, `/pc`, `/canal`, procura de salas só pelo líder, teleporte e regras de time.
- [Idioma](features/language/README.pt-BR.md): o idioma de cada jogador (português ou inglês), o `/idioma` e como cada texto segue quem lê.

## Documentando uma nova feature

1. Copie [`features/_template/`](features/_template/) para `features/<feature>/`, usando o mesmo nome do escopo de commit.
2. Preencha o `README.md` e o `README.pt-BR.md`.
3. Adicione a feature à lista acima, neste arquivo e no [README.md](README.md).
