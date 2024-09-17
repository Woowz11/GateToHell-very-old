package org.woowz.gth.mixin;

import com.mojang.authlib.minecraft.BanDetails;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.gui.screens.RealmsNotificationsScreen;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.SafetyScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.renderer.PanoramaRenderer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.gui.ModListScreen;
import net.minecraftforge.client.gui.TitleScreenModUpdateIndicator;
import net.minecraftforge.internal.BrandingControl;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.woowz.gth.data.GTHTemporalData;

import java.util.Iterator;
import java.util.Objects;

import static org.woowz.gth.helper.Helper.Print;

@Mixin(TitleScreen.class)
public class MIXINMainMenu extends Screen {

    protected MIXINMainMenu(Component p_96550_) {
        super(p_96550_);
    }

    private static final ResourceLocation PANORAMA_OVERLAY = new ResourceLocation("textures/gui/title/background/panorama_overlay.png");
    private static final Component COPYRIGHT_TEXT = Component.literal("Copyright Mojang AB. Do not distribute!");

    @Shadow private PanoramaRenderer panorama;
    @Shadow private boolean fading;
    @Shadow private long fadeInStart;
    @Shadow private LogoRenderer logoRenderer;
    @Shadow private RealmsNotificationsScreen realmsNotificationsScreen;
    @Shadow private TitleScreenModUpdateIndicator modUpdateNotification;

    @Shadow private String splash;

    @Inject(at = @At("HEAD"), method="Lnet/minecraft/client/gui/screens/TitleScreen;init()V", cancellable = true)
    protected void init(CallbackInfo info) {
        info.cancel();

        GTHTemporalData.MIXIN_MAINMENU_GENERATE();
        Print(GTHTemporalData.MIXIN_MAINMENU_EVENT);
        Print("SEX");

        TitleScreen ts = (TitleScreen)((Object)this);

        if (this.splash == null) {
            this.splash = this.minecraft.getSplashManager().getSplash();
        }

        int i = this.font.width(COPYRIGHT_TEXT);
        int j = this.width - i - 2;
        int k = 1;
        int l = this.height / 4 + 48;
        Button modButton = null;

        this.addRenderableWidget(Button.builder(Component.translatable("menu.singleplayer"), (p_96776_) -> {
            this.minecraft.setScreen(new SelectWorldScreen(this));
        }).bounds(this.width / 2 - 100, l, 200, 20).build());
        Component component = this.getMultiplayerDisabledReason();
        boolean flag = component == null;
        Tooltip tooltip = component != null ? Tooltip.create(component) : null;
        ((Button)this.addRenderableWidget(Button.builder(Component.translatable("menu.multiplayer"), (p_210872_) -> {
            Screen screen = this.minecraft.options.skipMultiplayerWarning ? new JoinMultiplayerScreen(this) : new SafetyScreen(this);
            this.minecraft.setScreen((Screen)screen);
        }).bounds(this.width / 2 - 100, l + 24 * 1, 200, 20).tooltip(tooltip).build())).active = flag;
        ((Button)this.addRenderableWidget(Button.builder(Component.translatable("menu.online"), (p_210872_) -> {
            this.realmsButtonClicked();
        }).bounds(this.width / 2 + 2, l + 24 * 2, 98, 20).tooltip(tooltip).build())).active = flag;

        modButton = (Button)this.addRenderableWidget(Button.builder(Component.translatable("fml.menu.mods"), (p_96791_) -> {
            this.minecraft.setScreen(new ModListScreen(this));
        }).pos(this.width / 2 - 100, l + 48).size(98, 20).build());

        this.modUpdateNotification = TitleScreenModUpdateIndicator.init(ts, modButton);
        this.addRenderableWidget(new ImageButton(this.width / 2 - 124, l + 72 + 12, 20, 20, 0, 106, 20, Button.WIDGETS_LOCATION, 256, 256, (p_96788_) -> {
            this.minecraft.setScreen(new LanguageSelectScreen(this, this.minecraft.options, this.minecraft.getLanguageManager()));
        }, Component.translatable("narrator.button.language")));
        this.addRenderableWidget(Button.builder(Component.translatable("menu.options"), (p_96786_) -> {
            this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options));
        }).bounds(this.width / 2 - 100, l + 72 + 12, 98, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("menu.quit"), (p_96784_) -> {
            this.minecraft.stop();
        }).bounds(this.width / 2 + 2, l + 72 + 12, 98, 20).build());
        this.addRenderableWidget(new ImageButton(this.width / 2 + 104, l + 72 + 12, 20, 20, 0, 0, 20, Button.ACCESSIBILITY_TEXTURE, 32, 64, (p_276245_) -> {
            this.minecraft.setScreen(new AccessibilityOptionsScreen(this, this.minecraft.options));
        }, Component.translatable("narrator.button.accessibility")));
        this.addRenderableWidget(new PlainTextButton(j, this.height - 10, i, 10, COPYRIGHT_TEXT, (p_276245_) -> {
            this.minecraft.setScreen(new CreditsAndAttributionScreen(this));
        }, this.font));
        this.minecraft.setConnectedToRealms(false);
        if (this.realmsNotificationsScreen == null) {
            this.realmsNotificationsScreen = new RealmsNotificationsScreen();
        }

        if (this.realmsNotificationsScreen != null) {
            this.realmsNotificationsScreen.init(this.minecraft, this.width, this.height);
        }

    }

    @Inject(at = @At("HEAD"), method="Lnet/minecraft/client/gui/screens/TitleScreen;render(Lcom/mojang/blaze3d/vertex/PoseStack;IIF)V", cancellable = true)
    protected void render(PoseStack p_96739_, int p_96740_, int p_96741_, float p_96742_, CallbackInfo info) {
        info.cancel();

        TitleScreen ts = (TitleScreen)((Object)this);

        if (this.fadeInStart == 0L && this.fading) {
            this.fadeInStart = Util.getMillis();
        }

        float f = this.fading ? (float)(Util.getMillis() - this.fadeInStart) / 1000.0F : 1.0F;
        this.panorama.render(p_96742_, Mth.clamp(f, 0.0F, 1.0F));
        RenderSystem.setShaderTexture(0, PANORAMA_OVERLAY);
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, this.fading ? (float)Mth.ceil(Mth.clamp(f, 0.0F, 1.0F)) : 1.0F);
        this.blit(p_96739_, 0, 0, ts.width, ts.height, 0.0F, 0.0F, 16, 128, 16, 128);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        float f1 = this.fading ? Mth.clamp(f - 1.0F, 0.0F, 1.0F) : 1.0F;
        this.logoRenderer.renderLogo(p_96739_, ts.width, f1);
        int i = Mth.ceil(f1 * 255.0F) << 24;
        if ((i & -67108864) != 0) {
            ForgeHooksClient.renderMainMenu(ts, p_96739_, this.font, ts.width, ts.height, i);
            if (this.splash != null) {
                p_96739_.pushPose();
                p_96739_.translate((float)(ts.width / 2 + 90), 70.0F, 0.0F);
                p_96739_.mulPose(Axis.ZP.rotationDegrees(-20.0F));
                float f2 = 1.8F - Mth.abs(Mth.sin((float)(Util.getMillis() % 1000L) / 1000.0F * 6.2831855F) * 0.1F);
                f2 = f2 * 100.0F / (float)(this.font.width(this.splash) + 32);
                p_96739_.scale(f2, f2, f2);
                this.drawCenteredString(p_96739_, this.font, this.splash, 0, -8, 16776960 | i);
                p_96739_.popPose();
            }

            String s = "Minecraft " + SharedConstants.getCurrentVersion().getName();
            if (this.minecraft.isDemo()) {
                s = s + " Demo";
            } else {
                s = s + ("release".equalsIgnoreCase(this.minecraft.getVersionType()) ? "" : "/" + this.minecraft.getVersionType());
            }

            if (Minecraft.checkModStatus().shouldReportAsModified()) {
                s = s + I18n.get("menu.modded", new Object[0]);
            }

            BrandingControl.forEachLine(true, true, (brdline, brd) -> {
                Font var10001 = this.font;
                int var10004 = ts.height;
                int var10006 = brdline;
                Objects.requireNonNull(this.font);
                this.drawString(p_96739_, var10001, brd, 2, var10004 - (10 + var10006 * (9 + 1)), 16777215 | i);
            });
            BrandingControl.forEachAboveCopyrightLine((brdline, brd) -> {
                Font var10001 = this.font;
                int var10003 = ts.width - this.font.width(brd);
                int var10004 = ts.height;
                int var10006 = brdline + 1;
                Objects.requireNonNull(this.font);
                this.drawString(p_96739_, var10001, brd, var10003, var10004 - (10 + var10006 * (9 + 1)), 16777215 | i);
            });
            Iterator var9 = ts.children().iterator();

            while(var9.hasNext()) {
                GuiEventListener guieventlistener = (GuiEventListener)var9.next();
                if (guieventlistener instanceof AbstractWidget) {
                    ((AbstractWidget)guieventlistener).setAlpha(f1);
                }
            }

            super.render(p_96739_, p_96740_, p_96741_, p_96742_);
            if ((this.realmsNotificationsScreen != null) && f1 >= 1.0F) {
                RenderSystem.enableDepthTest();
                this.realmsNotificationsScreen.render(p_96739_, p_96740_, p_96741_, p_96742_);
            }

            if (f1 >= 1.0F) {
                this.modUpdateNotification.render(p_96739_, p_96740_, p_96741_, p_96742_);
            }
        }
    }

    private Component getMultiplayerDisabledReason() {
        if (this.minecraft.allowsMultiplayer()) {
            return null;
        } else {
            BanDetails bandetails = this.minecraft.multiplayerBan();
            if (bandetails != null) {
                return bandetails.expires() != null ? Component.translatable("title.multiplayer.disabled.banned.temporary") : Component.translatable("title.multiplayer.disabled.banned.permanent");
            } else {
                return Component.translatable("title.multiplayer.disabled");
            }
        }
    }

    private void realmsButtonClicked() {
        this.minecraft.setScreen(new RealmsMainScreen(this));
    }

}
