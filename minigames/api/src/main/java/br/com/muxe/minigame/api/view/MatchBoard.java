package br.com.muxe.minigame.api.view;

import br.com.muxe.core.common.language.domain.Language;
import br.com.muxe.minigame.api.match.Match;
import br.com.muxe.minigame.api.match.Participant;
import br.com.muxe.minigame.api.match.TeamStatus;
import br.com.muxe.minigame.api.settings.BoardSettings;
import br.com.muxe.minigame.api.settings.BoardVariant;
import br.com.muxe.minigame.api.timeline.Timeline.Upcoming;
import br.com.muxe.minigame.engine.team.TeamColor;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class MatchBoard {

    public static final int EIGHT_TEAMS = 8;

    private final BoardSettings settings;

    public MatchBoard(BoardSettings settings) {
        this.settings = settings;
    }

    public String title() {
        return settings.title();
    }

    public String title(Optional<String> variant) {
        return variant.map(settings.variants()::get).map(BoardVariant::title).orElse(settings.title());
    }

    public List<String> lines(Match match, UUID viewer, Optional<Upcoming> upcoming, Map<String, String> extra) {
        return lines(match, viewer, Language.DEFAULT, match.mode().displayName(), upcoming, extra);
    }

    public List<String> lines(Match match, UUID viewer, Language language, String modeName, Optional<Upcoming> upcoming, Map<String, String> extra) {
        return lines(match, viewer, language, modeName, upcoming, extra, Optional.empty());
    }

    public List<String> lines(Match match, UUID viewer, Language language, String modeName, Optional<Upcoming> upcoming, Map<String, String> extra,
                              Optional<String> variant) {
        Optional<BoardVariant> chosen = variant.map(settings.variants()::get);
        List<String> template = switch (match.phase()) {
            case WAITING -> settings.waiting();
            case STARTING -> settings.starting();
            case PLAYING, ENDING -> chosen.map(BoardVariant::playing)
                .orElseGet(() -> match.teams().size() >= EIGHT_TEAMS ? settings.playingEightTeams() : settings.playing());
        };
        return fill(template, match, viewer, language, modeName, upcoming, extra);
    }

    public String teamLine(Match match, TeamColor color, Optional<TeamColor> viewerTeam) {
        return teamLine(match, color, viewerTeam, Language.DEFAULT);
    }

    public String teamLine(Match match, TeamColor color, Optional<TeamColor> viewerTeam, Language language) {
        TeamStatus status = match.status(color);
        String mark = switch (status.kind()) {
            case RESPAWNS -> settings.online();
            case RESPAWNS_OFFLINE -> settings.offline();
            case LAST_LIFE -> settings.players().replace("{count}", String.valueOf(status.alive()));
            case ELIMINATED -> settings.eliminated();
        };
        return settings.team()
            .replace("{color}", color.color())
            .replace("{letter}", String.valueOf(match.teamLetter(color)))
            .replace("{name}", match.teamText(color).in(language))
            .replace("{status}", mark)
            .replace("{you}", viewerTeam.filter(color::equals).isPresent() ? settings.you() : "");
    }

    private List<String> fill(List<String> template, Match match, UUID viewer, Language language, String modeName, Optional<Upcoming> upcoming,
                              Map<String, String> extra) {
        Optional<Participant> player = match.player(viewer);
        Optional<TeamColor> team = player.map(Participant::team);
        List<String> lines = new ArrayList<>();
        for (String line : template) {
            if (line.equals("{teams}")) {
                match.teams().keySet().forEach(color -> lines.add(teamLine(match, color, team, language)));
                continue;
            }
            if (line.equals("{event}")) {
                lines.add(upcoming
                    .map(next -> settings.event().replace("{event}", next.label().in(language)).replace("{time}", next.clock()))
                    .orElse(settings.noEvent()));
                continue;
            }
            String filled = line;
            for (Map.Entry<String, String> placeholder : extra.entrySet()) {
                filled = filled.replace("{" + placeholder.getKey() + "}", placeholder.getValue());
            }
            filled = filled
                .replace("{code}", match.label())
                .replace("{map}", match.arena().displayName())
                .replace("{players}", String.valueOf(match.players().size()))
                .replace("{max}", String.valueOf(match.mode().maxPlayers()))
                .replace("{seconds}", String.valueOf(match.countdown().remaining().orElse(0)))
                .replace("{mode}", modeName)
                .replace("{winstreak}", "0")
                .replace("{kills}", String.valueOf(player.map(Participant::kills).orElse(0)))
                .replace("{final-kills}", String.valueOf(player.map(Participant::finalKills).orElse(0)));
            if (line.contains("{") && filled.contains("\n")) {
                lines.addAll(List.of(filled.split("\n")));
            } else {
                lines.add(filled);
            }
        }
        return lines;
    }
}
