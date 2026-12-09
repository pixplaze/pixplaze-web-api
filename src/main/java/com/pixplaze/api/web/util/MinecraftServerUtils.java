package com.pixplaze.api.web.util;

import com.pixplaze.api.ext.data.server.MinecraftServerHostInfo;

import java.util.List;
import java.util.Optional;

public class MinecraftServerUtils {
    public static Optional<MinecraftServerHostInfo> gameHost(List<MinecraftServerHostInfo> hosts) {
        return get(hosts, MinecraftServerHostInfo.Type.HOST);
    }

    public static Optional<MinecraftServerHostInfo> get(List<MinecraftServerHostInfo> hosts, MinecraftServerHostInfo.Type type) {
        return hosts.stream()
                .filter(s -> s.type().equals(type))
                .findFirst();
    }
}
