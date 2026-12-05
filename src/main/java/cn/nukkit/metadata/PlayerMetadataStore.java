package cn.nukkit.metadata;

import cn.nukkit.IPlayer;

import java.util.Locale;

/**
 * @author MagicDroidX
 * Nukkit Project
 */
public class PlayerMetadataStore extends MetadataStore {

    @Override
    protected String disambiguate(Metadatable player, String metadataKey) {
        if (!(player instanceof IPlayer)) {
            throw new IllegalArgumentException("Argument must be an IPlayer instance");
        }
        String name = ((IPlayer) player).getName();
        if (cn.nukkit.utils.ExactNameIdentity.enabled()) return name + ':' + metadataKey.toLowerCase(Locale.ROOT);
        return (name + ':' + metadataKey).toLowerCase(Locale.ROOT);
    }
}
