package br.com.muxe.core.bukkit.title;

import java.util.List;
import java.util.UUID;

public interface TitlePackets {

    int create();

    void spawn(UUID viewer, int id, TitleTag.Spot spot, String line);

    void move(UUID viewer, int id, TitleTag.Spot spot);

    void rename(UUID viewer, int id, String line);

    void destroy(UUID viewer, List<Integer> ids);
}
