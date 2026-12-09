package br.com.muxe.minigame.api.cosmetic.trail;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class TrailViewersTest {

    private static final UUID OWNER = UUID.randomUUID();
    private static final UUID SEES = UUID.randomUUID();
    private static final UUID HIDES = UUID.randomUUID();

    @Test
    void keepsTheOwnerAndThoseWhoSeeOtherTrails() {
        List<UUID> visible = TrailViewers.visible(List.of(OWNER, SEES, HIDES), id -> id, OWNER, Set.of(SEES)::contains);

        assertThat(visible).containsExactly(OWNER, SEES);
    }

    @Test
    void theOwnerAlwaysSeesTheirOwnTrail() {
        List<UUID> visible = TrailViewers.visible(List.of(OWNER, HIDES), id -> id, OWNER, viewer -> false);

        assertThat(visible).containsExactly(OWNER);
    }
}
