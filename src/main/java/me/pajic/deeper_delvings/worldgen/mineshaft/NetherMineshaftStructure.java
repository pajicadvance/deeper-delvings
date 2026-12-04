package me.pajic.deeper_delvings.worldgen.mineshaft;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.pajic.deeper_delvings.worldgen.ModStructures;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.structures.MineshaftStructure;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class NetherMineshaftStructure extends MineshaftStructure {

    public static final MapCodec<NetherMineshaftStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            settingsCodec(instance),
            Variant.CODEC.fieldOf("variant").forGetter(structure -> structure.variant)
    ).apply(instance, NetherMineshaftStructure::new));

    public static final int MAX_DEPTH = 10;
    public static final int RADIUS = 96;

    private final Variant variant;

    public NetherMineshaftStructure(StructureSettings settings, Variant variant) {
        super(settings, variant.mineshaftType());
        this.variant = variant;
    }

    @Override @NotNull
    public Optional<GenerationStub> findGenerationPoint(@NotNull GenerationContext context) {
        return keepPiecesBelow(super.findGenerationPoint(context), context.chunkGenerator().getSeaLevel());
    }

    @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
    private static Optional<GenerationStub> keepPiecesBelow(Optional<GenerationStub> generationStub, int y) {
        return generationStub.map(stub -> {
            StructurePiecesBuilder kept = new StructurePiecesBuilder();
            stub.getPiecesBuilder().build().pieces().stream()
                    .filter(piece -> piece.getBoundingBox().maxY() < y)
                    .forEach(kept::addPiece);
            return new GenerationStub(stub.position(), Either.right(kept));
        }).filter(stub -> !stub.getPiecesBuilder().isEmpty());
    }

    @Override @NotNull
    public StructureType<?> type() {
        return ModStructures.NETHER_MINESHAFT;
    }

    public enum Variant implements StringRepresentable {
        CRIMSON("crimson"),
        WARPED("warped");

        public static final Codec<Variant> CODEC = StringRepresentable.fromEnum(Variant::values);

        private final String name;

        Variant(String name) {
            this.name = name;
        }

        public MineshaftStructure.Type mineshaftType() {
            return this == CRIMSON ? MineshaftTypes.CRIMSON : MineshaftTypes.WARPED;
        }

        @Override @NotNull
        public String getSerializedName() {
            return name;
        }
    }
}
