package at.petrak.hexcasting.common.recipe.ingredient.brainsweep;

import at.petrak.hexcasting.common.lib.HexBrainsweepeeIngredients;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Special case for villagers so we can have biome/profession/level reqs
 */
public class VillagerIngredient extends BrainsweepeeIngredient {
    public final @Nullable net.minecraft.core.Holder<VillagerProfession> profession;
    public final @Nullable net.minecraft.core.Holder<VillagerType> biome;
    public final int minLevel;

    public VillagerIngredient(
        @Nullable net.minecraft.core.Holder<VillagerProfession> profession,
        @Nullable net.minecraft.core.Holder<VillagerType> biome,
        int minLevel
    ) {
        this.profession = profession;
        this.biome = biome;
        this.minLevel = minLevel;
    }

    @Override
    public BrainsweepeeIngredientType<?> getType() {
        return HexBrainsweepeeIngredients.VILLAGER.get();
    }

    public @Nullable net.minecraft.core.Holder<VillagerProfession> getProfession() {
        return profession;
    }

    public @Nullable net.minecraft.core.Holder<VillagerType> getBiome() {
        return biome;
    }

    public int getMinLevel() {
        return minLevel;
    }

    @Override
    public boolean test(Entity entity, ServerLevel level) {
        if (!(entity instanceof Villager villager)) return false;

        var data = villager.getVillagerData();

        return (this.profession == null || this.profession.equals(data.profession()))
            && (this.biome == null || this.biome.equals(data.type()))
            && this.minLevel <= data.level();
    }

    @Override
    public List<Entity> exampleEntities(Level level) {
        var biome = Objects.requireNonNullElseGet(this.biome, () -> level.registryAccess().getOrThrow(VillagerType.PLAINS));
        var profession = Objects.requireNonNullElseGet(this.profession, () -> level.registryAccess().getOrThrow(VillagerProfession.TOOLSMITH));
        var tradeLevel = Math.min(this.minLevel, 1);

        var out = new Villager(net.minecraft.world.entity.EntityTypes.VILLAGER, level);

        var data = out.getVillagerData();
        data = data.withProfession(profession).withType(biome).withLevel(tradeLevel);
        out.setVillagerData(data);

        // just random bullshit go to try and get it to update for god's sake
        // Native immutable VillagerData is installed above; no dummy NBT save is needed to update it.

        return List.of(out);
    }

    @Override
    public List<Component> getTooltip(boolean advanced) {
        List<Component> tooltip = new ArrayList<>();
        tooltip.add(this.getName());

        if (advanced) {
            if (minLevel >= 5) {
                tooltip.add(Component.translatable("hexcasting.tooltip.brainsweep.level", 5)
                    .withStyle(ChatFormatting.DARK_GRAY));
            } else if (minLevel > 1) {
                tooltip.add(Component.translatable("hexcasting.tooltip.brainsweep.min_level", minLevel)
                    .withStyle(ChatFormatting.DARK_GRAY));
            }

            if (this.biome != null) {
                tooltip.add(Component.literal(this.biome.toString()).withStyle(ChatFormatting.DARK_GRAY));
            }

            if (this.profession != null) {
                tooltip.add(Component.literal(this.profession.toString()).withStyle(ChatFormatting.DARK_GRAY));
            }
        }

        tooltip.add(BrainsweepeeIngredient.getModNameComponent(
            this.profession == null
                ? "minecraft"
                : this.profession.unwrapKey().orElseThrow().identifier().getNamespace()));

        return tooltip;
    }

    @Override
    public String getSomeKindOfReasonableIDForEmi() {
        var bob = new StringBuilder();
        if (this.profession != null) {
            var profLoc = this.profession.unwrapKey().orElseThrow().identifier();
            bob.append(profLoc.getNamespace())
                    .append("//")
                    .append(profLoc.getPath());
        } else {
            bob.append("null");
        }
        bob.append("_");
        if (this.biome != null) {
            var biomeLoc = this.biome.unwrapKey().orElseThrow().identifier();
            bob.append(biomeLoc.getNamespace())
                    .append("//")
                    .append(biomeLoc.getPath());
        } else {
            bob.append("null");
        }

        bob.append(this.minLevel);
        return bob.toString();
    }

    @Override
    public Component getName() {
        MutableComponent component = Component.literal("");

        boolean addedAny = false;

        if (minLevel >= 5) {
            component.append(Component.translatable("merchant.level.5"));
            addedAny = true;
        } else if (minLevel > 1) {
            component.append(Component.translatable("merchant.level." + minLevel));
            addedAny = true;
        } else if (profession != null) {
            component.append(Component.translatable("merchant.level.1"));
            addedAny = true;
        }

        if (biome != null) {
            if (addedAny) {
                component.append(" ");
            }
            var biomeLoc = this.biome.unwrapKey().orElseThrow().identifier();
            component.append(Component.translatable("biome." + biomeLoc.getNamespace() + "." + biomeLoc.getPath()));
            addedAny = true;
        }

        if (profession != null) {
            // We've for sure added something
            component.append(" ");
            var professionLoc = this.profession.unwrapKey().orElseThrow().identifier();
            // TODO: what's the convention used for modded villager types?
            // Villager::getTypeName implies that it there's no namespace information.
            // i hope there is some convention
            component.append(Component.translatable("entity.minecraft.villager." + professionLoc.getPath()));
        } else {
            if (addedAny) {
                component.append(" ");
            }
            component.append(net.minecraft.world.entity.EntityTypes.VILLAGER.getDescription());
        }

        return component;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        VillagerIngredient that = (VillagerIngredient) o;
        return minLevel == that.minLevel && Objects.equals(profession, that.profession) && Objects.equals(biome,
            that.biome);
    }

    @Override
    public int hashCode() {
        return Objects.hash(profession, biome, minLevel);
    }


    public static class Type implements BrainsweepeeIngredientType<VillagerIngredient> {
        public static final MapCodec<VillagerIngredient> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                net.minecraft.core.registries.codec.RegistryCodecs.holder(Registries.VILLAGER_PROFESSION).optionalFieldOf("profession").forGetter(ing -> Optional.ofNullable(ing.getProfession())),
                net.minecraft.core.registries.codec.RegistryCodecs.holder(Registries.VILLAGER_TYPE).optionalFieldOf("biome").forGetter(ing -> Optional.ofNullable(ing.getBiome())),
                Codec.INT.fieldOf("minLevel").forGetter(VillagerIngredient::getMinLevel)
        ).apply(instance, (a, b, c) -> new VillagerIngredient(a.orElse(null), b.orElse(null), c)));
        public static final StreamCodec<RegistryFriendlyByteBuf, VillagerIngredient> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.optional(ByteBufCodecs.holderRegistry(Registries.VILLAGER_PROFESSION)), ing -> Optional.ofNullable(ing.getProfession()),
                ByteBufCodecs.optional(ByteBufCodecs.holderRegistry(Registries.VILLAGER_TYPE)), ing -> Optional.ofNullable(ing.getBiome()),
                ByteBufCodecs.VAR_INT, VillagerIngredient::getMinLevel,
                (a, b, c) -> new VillagerIngredient(a.orElse(null), b.orElse(null), c)
        );

        @Override
        public MapCodec<VillagerIngredient> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, VillagerIngredient> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
