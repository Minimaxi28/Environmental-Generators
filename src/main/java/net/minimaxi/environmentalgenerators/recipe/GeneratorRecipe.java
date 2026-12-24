package net.minimaxi.environmentalgenerators.recipe;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.stream.Stream;

public record GeneratorRecipe(Either<List<Block>, TagKey<Block>> blocksOrTag, int energy, float decayChance, List<Conversion> becomes) implements Recipe<RecipeInput> {

    public GeneratorRecipe {
        becomes = List.copyOf(becomes);
    }

    public record Conversion(Block block, float chance) {
        public static final Codec<Conversion> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                EXISTING_BLOCK_CODEC.fieldOf("block").forGetter(Conversion::block),
                Codec.floatRange(0.0F, 100.0F).fieldOf("chance").forGetter(Conversion::chance)
        ).apply(inst, Conversion::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, Conversion> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.registry(Registries.BLOCK), Conversion::block,
                ByteBufCodecs.FLOAT, Conversion::chance,
                Conversion::new
        );
    }

    @Override
    public boolean matches(RecipeInput input, Level level) {
        return false;
    }

    @Override
    public ItemStack assemble(RecipeInput input, HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.GENERATOR_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.GENERATOR_TYPE.get();
    }

    public static final Codec<Block> EXISTING_BLOCK_CODEC = ResourceLocation.CODEC.flatXmap(
            id -> BuiltInRegistries.BLOCK.containsKey(id)
                    ? DataResult.success(BuiltInRegistries.BLOCK.get(id))
                    : DataResult.error(() -> "Unknown block: " + id),
            block -> DataResult.success(BuiltInRegistries.BLOCK.getKey(block))
    );

    private static final Codec<List<Block>> BLOCK_LIST_CODEC = EXISTING_BLOCK_CODEC.listOf().validate(list ->
            list.isEmpty()
                    ? DataResult.error(() -> "Generator recipe \"blocks\" must not be empty")
                    : DataResult.success(list)
    );

    public static class Serializer implements RecipeSerializer<GeneratorRecipe> {

        private static final MapCodec<Either<List<Block>, TagKey<Block>>> BLOCKS_OR_TAG_CODEC = new MapCodec<>() {
            private final MapCodec<Either<List<Block>, TagKey<Block>>> inner = Codec.mapEither(
                    BLOCK_LIST_CODEC.fieldOf("blocks"),
                    TagKey.codec(Registries.BLOCK).fieldOf("tag")
            );

            @Override
            public <T> Stream<T> keys(DynamicOps<T> ops) {
                return inner.keys(ops);
            }

            @Override
            public <T> DataResult<Either<List<Block>, TagKey<Block>>> decode(DynamicOps<T> ops, MapLike<T> input) {
                T blocks = input.get("blocks");
                T tag = input.get("tag");

                if (blocks != null && tag != null) {
                    return DataResult.error(() -> "Generator recipe has both \"blocks\" " + blocks
                            + " and \"tag\" " + tag + ". Keep only one: remove .blocks(...) or .tag(...)");
                }
                if (blocks == null && tag == null) {
                    return DataResult.error(() -> "Generator recipe has no input. Add .blocks(['...']) or .tag('...')");
                }
                return inner.decode(ops, input);
            }

            @Override
            public <T> RecordBuilder<T> encode(Either<List<Block>, TagKey<Block>> input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
                return inner.encode(input, ops, prefix);
            }
        };

        private static final Codec<List<Conversion>> BECOMES_CODEC = Conversion.CODEC.listOf().validate(list -> {
            float total = 0.0F;
            for (Conversion c : list) total += c.chance();
            if (total > 100.0F + 0.0001F) {
                float finalTotal = total;
                return DataResult.error(() -> "Generator recipe \"becomes\" chances add up to " + finalTotal + ", which is over 100");
            }
            return DataResult.success(list);
        });

        private static final Codec<Integer> ENERGY_CODEC = Codec.LONG
                .validate(v -> v >= 0 && v <= Integer.MAX_VALUE
                        ? DataResult.success(v)
                        : DataResult.error(() -> "energy must be between 0 and "
                        + Integer.MAX_VALUE + ", got " + v))
                .xmap(Long::intValue, Integer::longValue);

        private static final MapCodec<GeneratorRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                BLOCKS_OR_TAG_CODEC.forGetter(GeneratorRecipe::blocksOrTag),
                ENERGY_CODEC.fieldOf("energy").forGetter(GeneratorRecipe::energy),
                Codec.floatRange(0.0F, 100.0F).optionalFieldOf("decayChance", 0.0F).forGetter(GeneratorRecipe::decayChance),
                BECOMES_CODEC.optionalFieldOf("becomes", List.of()).forGetter(GeneratorRecipe::becomes)
        ).apply(inst, GeneratorRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, List<Block>> BLOCKS_STREAM_CODEC =
                ByteBufCodecs.registry(Registries.BLOCK).apply(ByteBufCodecs.list());

        private static final StreamCodec<RegistryFriendlyByteBuf, Either<List<Block>, TagKey<Block>>> BLOCKS_OR_TAG_STREAM_CODEC = StreamCodec.of(
                (buf, blocksOrTag) -> {
                    buf.writeBoolean(blocksOrTag.right().isPresent());
                    blocksOrTag.ifLeft(blocks -> BLOCKS_STREAM_CODEC.encode(buf, blocks));
                    blocksOrTag.ifRight(tag -> buf.writeResourceLocation(tag.location()));
                },
                buf -> {
                    if (buf.readBoolean()) {
                        ResourceLocation id = buf.readResourceLocation();
                        return Either.right(TagKey.create(Registries.BLOCK, id));
                    }
                    return Either.left(BLOCKS_STREAM_CODEC.decode(buf));
                }
        );

        private static final StreamCodec<RegistryFriendlyByteBuf, GeneratorRecipe> STREAM_CODEC = StreamCodec.composite(
                BLOCKS_OR_TAG_STREAM_CODEC, GeneratorRecipe::blocksOrTag,
                ByteBufCodecs.VAR_INT, GeneratorRecipe::energy,
                ByteBufCodecs.FLOAT, GeneratorRecipe::decayChance,
                Conversion.STREAM_CODEC.apply(ByteBufCodecs.list()), GeneratorRecipe::becomes,
                GeneratorRecipe::new
        );

        @Override
        public MapCodec<GeneratorRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, GeneratorRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}