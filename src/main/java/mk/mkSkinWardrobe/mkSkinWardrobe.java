package mk.mkSkinWardrobe;

import mk.mkSkinWardrobe.networking.HandshakePayload;
import mk.mkSkinWardrobe.networking.SkinRefreshPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.codec.PacketCodec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class mkSkinWardrobe implements ModInitializer {

    public static final String MOD_ID = "mkSkinWardrobe";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(SkinRefreshPayload.PACKET_ID, SkinRefreshPayload.PACKET_CODEC);
        PayloadTypeRegistry.playS2C().register(HandshakePayload.PACKET_ID, PacketCodec.unit(HandshakePayload.INSTANCE));
        LOGGER.info("mkSkinWardrobe initializing...");
    }
}
