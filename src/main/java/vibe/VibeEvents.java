package vibe;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.client.event.*;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

public class VibeEvents {
    public static final KeyMapping ZOOM = new KeyMapping("Плавный зум", GLFW.GLFW_KEY_C, "Vibe Visuals");
    private float shake;
    private double zoom = 1, lastSwing;
    private long lastFrame, opened;

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        shake *= 0.85f;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.isPaused()) return;
        RandomSource r = mc.level.random;
        BlockPos center = mc.player.blockPosition();

        // Листья под кронами
        for (int i = 0; i < 80; i++) {
            BlockPos p = center.offset(r.nextInt(33) - 16, r.nextInt(14) - 2, r.nextInt(33) - 16);
            BlockState state = mc.level.getBlockState(p);
            if (state.is(BlockTags.LEAVES) && mc.level.isEmptyBlock(p.below())) {
                mc.level.addParticle(new BlockParticleOption(ParticleTypes.FALLING_DUST, state),
                        p.getX() + r.nextDouble(), p.getY() - 0.05, p.getZ() + r.nextDouble(), 0, 0, 0);
            }
        }
        // Светлячки ночью
        long time = mc.level.getDayTime() % 24000;
        if (time > 13000 && time < 23000 && r.nextInt(3) == 0) {
            BlockPos p = center.offset(r.nextInt(25) - 12, r.nextInt(4), r.nextInt(25) - 12);
            if (mc.level.isEmptyBlock(p) && mc.level.canSeeSky(p)) {
                mc.level.addParticle(new DustParticleOptions(new Vector3f(0.8f, 1f, 0.3f), 0.5f),
                        p.getX() + r.nextDouble(), p.getY() + r.nextDouble(), p.getZ() + r.nextDouble(), 0, 0, 0);
            }
        }
    }

    @SubscribeEvent
    public void fog(ViewportEvent.ComputeFogColor e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.level.dimension() != Level.OVERWORLD) return;
        if (e.getCamera().getFluidInCamera() != FogType.NONE) return;
        e.setRed(Math.min(1f, e.getRed() * 1.2f));
        e.setGreen(e.getGreen() * 0.9f);
    }

    @SubscribeEvent
    public void fov(ViewportEvent.ComputeFov e) {
        if (!e.usedConfiguredFov()) return;
        long now = Util.getMillis();
        double step = 1 - Math.exp(-(now - lastFrame) / 60.0);
        lastFrame = now;
        zoom += ((ZOOM.isDown() ? 0.3 : 1) - zoom) * step;
        e.setFOV(e.getFOV() * zoom);
    }

    @SubscribeEvent
    public void sound(PlaySoundEvent e) {
        Minecraft mc = Minecraft.getInstance();
        var s = e.getOriginalSound();
        if (mc.player == null || !s.getLocation().equals(SoundEvents.GENERIC_EXPLODE.getLocation())) return;
        double d = Math.sqrt(mc.player.distanceToSqr(s.getX(), s.getY(), s.getZ()));
        shake = Math.max(shake, (float) (4 * (1 - d / 24)));
    }

    @SubscribeEvent
    public void camera(ViewportEvent.ComputeCameraAngles e) {
        if (shake < 0.05f) return;
        double t = Util.getMillis() / 25.0;
        e.setYaw(e.getYaw() + (float) Math.sin(t * 1.3) * shake);
        e.setPitch(e.getPitch() + (float) Math.cos(t * 1.7) * shake);
    }

    @SubscribeEvent
    public void hand(RenderHandEvent e) {
        PoseStack pose = e.getPoseStack();
        double swing = -Math.sin(e.getSwingProgress() * Math.PI) * 0.15;
        if (e.getHand() == InteractionHand.MAIN_HAND) {
            pose.translate(0, Math.sin(Util.getMillis() / 600.0) * 0.012, swing);
            lastSwing = swing;
        } else {
            pose.translate(0, 0, swing - lastSwing);
        }
    }

    @SubscribeEvent
    public void crosshair(RenderGuiOverlayEvent.Pre e) {
        if (e.getOverlay() != VanillaGuiOverlay.CROSSHAIR.type()) return;
        if (!Minecraft.getInstance().options.getCameraType().isFirstPerson()) return;
        GuiGraphics g = e.getGuiGraphics();
        int x = g.guiWidth() / 2, y = g.guiHeight() / 2, c = 0xFF7DF9FF;
        g.fill(x, y, x + 1, y + 1, c);
        g.fill(x - 5, y, x - 2, y + 1, c);
        g.fill(x + 3, y, x + 6, y + 1, c);
        g.fill(x, y - 5, x + 1, y - 2, c);
        g.fill(x, y + 3, x + 1, y + 6, c);
        e.setCanceled(true);
    }

    @SubscribeEvent
    public void healthBar(RenderLivingEvent.Post<?, ?> e) {
        Minecraft mc = Minecraft.getInstance();
        LivingEntity mob = e.getEntity();
        if (mob == mc.player || mob instanceof ArmorStand || mob.isInvisible()) return;
        if (mob.getHealth() >= mob.getMaxHealth() || mc.getEntityRenderDispatcher().distanceToSqr(mob) > 256) return;
        int full = Math.min(10, Math.max(1, Math.round(10 * mob.getHealth() / mob.getMaxHealth())));
        String bar = "§a" + "|".repeat(full) + "§8" + "|".repeat(10 - full);
        PoseStack pose = e.getPoseStack();
        pose.pushPose();
        pose.translate(0, mob.getBbHeight() + 0.8, 0);
        pose.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
        pose.scale(-0.025f, -0.025f, 0.025f);
        mc.font.drawInBatch(bar, -mc.font.width(bar) / 2f, 0, -1, false, pose.last().pose(),
                e.getMultiBufferSource(), Font.DisplayMode.NORMAL, 0x60000000, e.getPackedLight());
        pose.popPose();
    }

    @SubscribeEvent
    public void opening(ScreenEvent.Opening e) {
        if (e.getNewScreen() instanceof TitleScreen) e.setNewScreen(new MenuScreen());
        opened = Util.getMillis();
    }

    // Инвентарь выезжает снизу
    @SubscribeEvent
    public void before(ScreenEvent.Render.Pre e) {
        if (!(e.getScreen() instanceof AbstractContainerScreen<?>)) return;
        float left = 1 - Math.min(1f, (Util.getMillis() - opened) / 250f);
        e.getGuiGraphics().pose().pushPose();
        e.getGuiGraphics().pose().translate(0, 40 * left * left * left, 0);
    }

    @SubscribeEvent
    public void after(ScreenEvent.Render.Post e) {
        if (e.getScreen() instanceof AbstractContainerScreen<?>) e.getGuiGraphics().pose().popPose();
    }
}
