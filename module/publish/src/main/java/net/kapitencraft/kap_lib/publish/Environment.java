package net.kapitencraft.kap_lib.publish;

import java.util.Collection;
import java.util.List;

public enum Environment {
    CLIENT_AND_SERVER("Client", "Server"),
    CLIENT_ONLY("Client"),
    CLIENT_ONLY_SERVER_OPTIONAL("Client", "Server"), SINGLEPLAYER_ONLY("Client"),
    SERVER_ONLY("Client", "Server"), SERVER_ONLY_CLIENT_OPTIONAL("Client", "Server"), DEDICATED_SERVER_ONLY("Server"),
    CLIENT_OR_SERVER("Client", "Server"),
    CLIENT_OR_SERVER_PREFERS_BOTH("Client", "Server");

    private final List<String> sides;

    Environment(String... sides) {
        this.sides = List.of(sides);
    }

    public List<String> getSides() {
        return this.sides;
    }
}