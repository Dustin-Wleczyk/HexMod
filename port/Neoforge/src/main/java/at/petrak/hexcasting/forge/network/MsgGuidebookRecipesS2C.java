package at.petrak.hexcasting.forge.network;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.client.guidebook.GuidebookRecipeCache;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Recipe;

import java.util.HashMap;
import java.util.Map;

/** Synchronizes the recipes referenced by the built-in guidebook to the client viewer. */
public record MsgGuidebookRecipesS2C(Map<Identifier, Recipe<?>> recipes) implements CustomPacketPayload {
    public static final Type<MsgGuidebookRecipesS2C> TYPE = new Type<>(HexAPI.modLoc("guidebook_recipes"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MsgGuidebookRecipesS2C> STREAM_CODEC =
        ByteBufCodecs.map(HashMap::new, Identifier.STREAM_CODEC, Recipe.STREAM_CODEC)
            .map(MsgGuidebookRecipesS2C::new, message -> new HashMap<>(message.recipes()))
            .mapStream(buffer -> buffer);

    public MsgGuidebookRecipesS2C {
        recipes = Map.copyOf(recipes);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle() {
        Minecraft.getInstance().execute(() -> GuidebookRecipeCache.replace(recipes));
    }
}
