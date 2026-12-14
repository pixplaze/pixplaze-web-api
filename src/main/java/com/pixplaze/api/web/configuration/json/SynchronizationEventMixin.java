package com.pixplaze.api.web.configuration.json;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.pixplaze.api.ext.data.sync.event.*;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type",
        defaultImpl = SynchronizationEventMixin.UnknownSyncEvent.class
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = PlayerJoinSyncEvent.class, name = "PLAYER_JOIN"),
        @JsonSubTypes.Type(value = PlayerQuitSyncEvent.class, name = "PLAYER_QUIT"),
        @JsonSubTypes.Type(value = PlayerCommandSyncEvent.class, name = "PLAYER_COMMAND"),
        @JsonSubTypes.Type(value = ServerStartupSyncEvent.class, name = "SERVER_STARTUP"),
        @JsonSubTypes.Type(value = ServerShutdownSyncEvent.class, name = "SERVER_SHUTDOWN"),
        @JsonSubTypes.Type(value = ServerBroadcastSyncEvent.class, name = "SERVER_BROADCAST")
})
public interface SynchronizationEventMixin {
    @Slf4j
    record UnknownSyncEvent(
            long serverId,
            long timestamp,
            Object identity,
            Type type
    ) implements SynchronizationEvent {
        @JsonCreator
        public static UnknownSyncEvent create(Map<String, Object> props) {
            Object type = props.get("type");

            log.warn("Received an unknown sync event type: {}! Full payload: {}", type, props);

            return null;
        }
    }
}
