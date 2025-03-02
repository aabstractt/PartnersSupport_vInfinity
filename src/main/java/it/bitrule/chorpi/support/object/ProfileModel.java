package it.bitrule.chorpi.support.object;

import com.google.gson.annotations.SerializedName;
import it.bitrule.miwiklark.common.repository.model.IModel;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.Nullable;

@RequiredArgsConstructor @Data
public final class ProfileModel implements IModel {

    @SerializedName("_id")
    private final @NonNull String identifier;

    private @Nullable String supportedName;
    private @Nullable String supportedAt;
}