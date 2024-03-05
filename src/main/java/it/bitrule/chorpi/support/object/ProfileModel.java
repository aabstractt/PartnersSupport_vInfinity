package it.bitrule.chorpi.support.object;

import it.bitrule.miwiklark.common.repository.model.IModel;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import javax.annotation.Nullable;

@RequiredArgsConstructor @Data
public final class ProfileModel implements IModel {

    private final @NonNull String identifier;

    private @Nullable String supportedName;
    private @Nullable String supportedAt;
}