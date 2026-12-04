package me.pajic.deeper_delvings.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import me.pajic.deeper_delvings.DeeperDelvings;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class VesselRenderer implements BlockEntityRenderer<VesselBlockEntity, VesselRenderer.State> {

    private static final Map<VesselType, Lid> LIDS = createLids();
    private static final RenderType RENDER_TYPE = RenderTypes.entityCutoutCull(TextureAtlas.LOCATION_BLOCKS);

    private final SpriteGetter sprites;

    public VesselRenderer(BlockEntityRendererProvider.Context context) {
        sprites = context.sprites();
    }

    @Override @NotNull
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(
            @NotNull VesselBlockEntity blockEntity,
            @NotNull State state,
            float partialTicks,
            @NotNull Vec3 cameraPosition,
            @Nullable ModelFeatureRenderer.CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        BlockState blockState = blockEntity.getBlockState();
        state.type = blockState.getBlock() instanceof VesselBlock vessel ? vessel.type() : null;
        state.facing = blockState.hasProperty(VesselBlock.FACING) ? blockState.getValue(VesselBlock.FACING) : Direction.NORTH;
        state.open = blockEntity.getOpenNess(partialTicks);
    }

    @Override
    public void submit(
            @NotNull State state,
            @NotNull PoseStack poseStack,
            @NotNull SubmitNodeCollector submitNodeCollector,
            @NotNull CameraRenderState camera
    ) {
        Lid lid = state.type != null ? LIDS.get(state.type) : null;
        if (lid == null) return;
        float open = 1.0F - state.open;
        open = 1.0F - open * open * open;
        int light = state.lightCoords;
        poseStack.pushPose();
        poseStack.rotateAround(Axis.YP.rotationDegrees(180.0F - state.facing.toYRot()), 0.5F, 0.0F, 0.5F);
        if (lid.lift > 0) poseStack.translate(0.0F, open * lid.lift / 16.0F, 0.0F);
        else poseStack.rotateAround(Axis.XP.rotation(open * Mth.HALF_PI), 0.0F, lid.hingeY / 16.0F, lid.hingeZ / 16.0F);
        submitNodeCollector.submitCustomGeometry(
                poseStack, RENDER_TYPE, (pose, buffer) -> lid.render(pose, buffer, sprites, light)
        );
        poseStack.popPose();
    }

    private static Map<VesselType, Lid> createLids() {
        Map<VesselType, Lid> lids = new EnumMap<>(VesselType.class);
        Identifier urnSide = DeeperDelvings.id("block/soul_urn_side");
        lids.put(VesselType.SOUL_URN, Lid.lifted(
                new Box(4, 12, 4, 12, 13, 12).sides(urnSide)
                        .face(Direction.UP, DeeperDelvings.id("block/soul_urn_top"))
                        .face(Direction.DOWN, DeeperDelvings.id("block/soul_urn_bottom")),
                new Box(7, 13, 7, 9, 15, 9).sides(urnSide)
                        .face(Direction.UP, DeeperDelvings.id("block/soul_urn_top"))
        ));
        Identifier crucibleSide = DeeperDelvings.id("block/basalt_crucible_side");
        Identifier crucibleLid = DeeperDelvings.id("block/basalt_crucible_lid");
        lids.put(VesselType.BASALT_CRUCIBLE, Lid.lifted(
                new Box(3, 9, 3, 13, 10, 13).sides(crucibleSide)
                        .face(Direction.UP, crucibleLid)
                        .face(Direction.DOWN, DeeperDelvings.id("block/basalt_crucible_bottom")),
                new Box(6, 10, 7, 10, 11, 9).sides(crucibleSide)
                        .face(Direction.UP, crucibleLid)
        ));
        Identifier cofferSide = DeeperDelvings.id("block/nether_brick_coffer_side");
        lids.put(VesselType.NETHER_BRICK_COFFER, Lid.hinged(
                new Box(0, 8, 0, 16, 11, 16)
                        .face(Direction.NORTH, DeeperDelvings.id("block/nether_brick_coffer_front"))
                        .face(Direction.SOUTH, DeeperDelvings.id("block/nether_brick_coffer_back"))
                        .face(Direction.EAST, cofferSide)
                        .face(Direction.WEST, cofferSide)
                        .face(Direction.UP, DeeperDelvings.id("block/nether_brick_coffer_top"))
                        .face(Direction.DOWN, DeeperDelvings.id("block/nether_brick_coffer_bottom"))
        ));
        Identifier reliquarySide = DeeperDelvings.id("block/purpur_reliquary_side");
        Identifier rod = Identifier.withDefaultNamespace("block/end_rod");
        List<Box> reliquary = new ArrayList<>();
        reliquary.add(new Box(1, 10, 1, 15, 12, 15)
                .face(Direction.NORTH, DeeperDelvings.id("block/purpur_reliquary_front"))
                .face(Direction.SOUTH, reliquarySide)
                .face(Direction.EAST, reliquarySide)
                .face(Direction.WEST, reliquarySide)
                .face(Direction.UP, DeeperDelvings.id("block/purpur_reliquary_top"))
                .face(Direction.DOWN, Identifier.withDefaultNamespace("block/purpur_block")));
        for (int x : new int[]{2, 13}) {
            for (int z : new int[]{2, 13}) {
                reliquary.add(new Box(x, 12, z, x + 1, 14, z + 1)
                        .sides(rod, 0, 6, 1, 8)
                        .face(Direction.UP, rod, 0, 0, 1, 1));
            }
        }
        lids.put(VesselType.PURPUR_RELIQUARY, Lid.hinged(reliquary.toArray(Box[]::new)));
        return lids;
    }

    public static class State extends BlockEntityRenderState {

        public @Nullable VesselType type;
        public Direction facing = Direction.NORTH;
        public float open;
    }

    private static final class Lid {

        private final Box[] boxes;
        private final float hingeY;
        private final float hingeZ;
        private final float lift;

        private Lid(float lift, Box... boxes) {
            this.boxes = boxes;
            this.lift = lift;
            float minY = Float.MAX_VALUE;
            float maxZ = -Float.MAX_VALUE;
            for (Box box : boxes) {
                minY = Math.min(minY, box.y0);
                maxZ = Math.max(maxZ, box.z1);
            }
            hingeY = minY;
            hingeZ = maxZ;
        }

        private static Lid hinged(Box... boxes) {
            return new Lid(0, boxes);
        }

        private static Lid lifted(Box... boxes) {
            return new Lid(4, boxes);
        }

        private void render(PoseStack.Pose pose, VertexConsumer buffer, SpriteGetter sprites, int light) {
            for (Box box : boxes) {
                for (Face face : box.faces) {
                    box.render(face, pose, buffer, sprites.get(new SpriteId(TextureAtlas.LOCATION_BLOCKS, face.texture)), light);
                }
            }
        }
    }

    private record Face(Direction direction, Identifier texture, float[] uv) {}

    private static final class Box {

        private final float x0, y0, z0, x1, y1, z1;
        private final List<Face> faces = new ArrayList<>();

        private Box(float x0, float y0, float z0, float x1, float y1, float z1) {
            this.x0 = x0;
            this.y0 = y0;
            this.z0 = z0;
            this.x1 = x1;
            this.y1 = y1;
            this.z1 = z1;
        }

        private Box face(Direction direction, Identifier texture) {
            faces.add(new Face(direction, texture, null));
            return this;
        }

        private Box face(Direction direction, Identifier texture, float u0, float v0, float u1, float v1) {
            faces.add(new Face(direction, texture, new float[]{u0, v0, u1, v1}));
            return this;
        }

        private Box sides(Identifier texture) {
            for (Direction direction : Direction.Plane.HORIZONTAL) face(direction, texture);
            return this;
        }

        private Box sides(Identifier texture, float u0, float v0, float u1, float v1) {
            for (Direction direction : Direction.Plane.HORIZONTAL) face(direction, texture, u0, v0, u1, v1);
            return this;
        }

        private float[] defaultUv(Direction direction) {
            return switch (direction) {
                case DOWN -> new float[]{x0, 16 - z1, x1, 16 - z0};
                case UP -> new float[]{x0, z0, x1, z1};
                case NORTH -> new float[]{16 - x1, 16 - y1, 16 - x0, 16 - y0};
                case SOUTH -> new float[]{x0, 16 - y1, x1, 16 - y0};
                case WEST -> new float[]{z0, 16 - y1, z1, 16 - y0};
                case EAST -> new float[]{16 - z1, 16 - y1, 16 - z0, 16 - y0};
            };
        }

        private float[][] corners(Direction direction) {
            return switch (direction) {
                case DOWN -> new float[][]{{x0, y0, z1}, {x0, y0, z0}, {x1, y0, z0}, {x1, y0, z1}};
                case UP -> new float[][]{{x0, y1, z0}, {x0, y1, z1}, {x1, y1, z1}, {x1, y1, z0}};
                case NORTH -> new float[][]{{x1, y1, z0}, {x1, y0, z0}, {x0, y0, z0}, {x0, y1, z0}};
                case SOUTH -> new float[][]{{x0, y1, z1}, {x0, y0, z1}, {x1, y0, z1}, {x1, y1, z1}};
                case WEST -> new float[][]{{x0, y1, z0}, {x0, y0, z0}, {x0, y0, z1}, {x0, y1, z1}};
                case EAST -> new float[][]{{x1, y1, z1}, {x1, y0, z1}, {x1, y0, z0}, {x1, y1, z0}};
            };
        }

        private void render(Face face, PoseStack.Pose pose, VertexConsumer buffer, TextureAtlasSprite sprite, int light) {
            float[] uv = face.uv != null ? face.uv : defaultUv(face.direction);
            float u0 = sprite.getU(uv[0] / 16.0F);
            float v0 = sprite.getV(uv[1] / 16.0F);
            float u1 = sprite.getU(uv[2] / 16.0F);
            float v1 = sprite.getV(uv[3] / 16.0F);
            float[][] corners = corners(face.direction);
            float[][] uvs = {{u0, v0}, {u0, v1}, {u1, v1}, {u1, v0}};
            Direction direction = face.direction;
            for (int i = 0; i < 4; i++) {
                buffer.addVertex(pose, corners[i][0] / 16.0F, corners[i][1] / 16.0F, corners[i][2] / 16.0F)
                        .setColor(-1)
                        .setUv(uvs[i][0], uvs[i][1])
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(light)
                        .setNormal(pose, direction.getStepX(), direction.getStepY(), direction.getStepZ());
            }
        }
    }
}
