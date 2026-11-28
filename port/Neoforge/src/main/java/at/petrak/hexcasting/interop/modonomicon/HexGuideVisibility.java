package at.petrak.hexcasting.interop.modonomicon;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.forge.network.MsgGuideVisibilityS2C;
import com.klikli_dev.modonomicon.book.conditions.BookCondition;
import com.klikli_dev.modonomicon.book.conditions.context.BookConditionContext;
import com.klikli_dev.modonomicon.data.BookConditionType;
import com.klikli_dev.modonomicon.registry.BookConditionTypeRegistry;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModList;

import java.util.function.Predicate;

final class HexGuideVisibility extends BookCondition {
    private static BookConditionType<HexGuideVisibility> type;
    final String advancement;
    final String flag;

    HexGuideVisibility(String advancement, String flag) {
        super(null);
        this.advancement = advancement;
        this.flag = flag;
    }

    static void register() {
        var codec = RecordCodecBuilder.<HexGuideVisibility>mapCodec(instance -> instance.group(
            Codec.STRING.optionalFieldOf("advancement", "").forGetter(rule -> rule.advancement),
            Codec.STRING.optionalFieldOf("flag", "").forGetter(rule -> rule.flag)
        ).apply(instance, HexGuideVisibility::new));
        type = BookConditionTypeRegistry.register(HexAPI.modLoc("guide_visibility"), codec,
            ByteBufCodecs.fromCodecWithRegistries(codec.codec()));
    }

    @Override
    public BookConditionType<?> type() {
        return type;
    }

    @Override
    public boolean test(BookConditionContext context, Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            return flagEnabled() && (advancement.isEmpty() || completed(serverPlayer, Identifier.parse(advancement)));
        }
        return MsgGuideVisibilityS2C.permits(advancement, flag);
    }

    boolean flagEnabled() {
        return flagEnabled(flag, ModList.get()::isLoaded);
    }

    static boolean flagEnabled(String flag, Predicate<String> installed) {
        if (flag.startsWith("mod:")) return installed.test(flag.substring(4));
        return switch (flag) {
            case "" -> true;
            case "hexcasting:any_interop" -> installed.test("pehkui")
                || (installed.test("hexxyplanes") && installed.test("oneironaut"))
                || (installed.test("yaha") && installed.test("spectrum"))
                || (installed.test("mediaworks") && (installed.test("moreiotas") || installed.test("supplementaries")));
            case "mediaworks:any_container_interop" ->
                installed.test("mediaworks") && installed.test("supplementaries");
            default -> false;
        };
    }

    static boolean completed(ServerPlayer player, Identifier id) {
        var advancement = player.level().getServer().getAdvancements().get(id);
        return advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone();
    }
}
