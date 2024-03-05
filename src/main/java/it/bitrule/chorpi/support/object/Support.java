package it.bitrule.chorpi.support.object;

import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor @Data
public final class Support {

    private final @NonNull String name;
    private final @NonNull String colouredName;
    private final @NonNull List<String> rewardCommands;

    private int slot = -1;
    private int clickCount = 0;
}