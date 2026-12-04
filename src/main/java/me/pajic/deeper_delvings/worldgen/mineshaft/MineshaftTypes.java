package me.pajic.deeper_delvings.worldgen.mineshaft;

import me.pajic.deeper_delvings.mixin.worldgen.mineshaft.MineShaftPieceAccessor;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.structures.MineshaftStructure;

public class MineshaftTypes {

    public static final MineshaftStructure.Type DEEPSLATE = MineshaftStructure.Type.valueOf("DEEPER_DELVINGS_DEEPSLATE");
    public static final MineshaftStructure.Type CRIMSON = MineshaftStructure.Type.valueOf("DEEPER_DELVINGS_CRIMSON");
    public static final MineshaftStructure.Type WARPED = MineshaftStructure.Type.valueOf("DEEPER_DELVINGS_WARPED");

    public static boolean isDeepslate(StructurePiece piece) {
        return is(piece, DEEPSLATE);
    }

    public static boolean isNether(StructurePiece piece) {
        return isCrimson(piece) || isWarped(piece);
    }

    public static boolean isCrimson(StructurePiece piece) {
        return is(piece, CRIMSON);
    }

    public static boolean isWarped(StructurePiece piece) {
        return is(piece, WARPED);
    }

    private static boolean is(StructurePiece piece, MineshaftStructure.Type type) {
        return piece instanceof MineShaftPieceAccessor accessor && accessor.dd$callGetType() == type;
    }
}
