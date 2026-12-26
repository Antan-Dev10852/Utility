package antan.competitivetoolkit.client;

import antan.competitivetoolkit.client.screen.BuilderScreen;
import antan.competitivetoolkit.client.screen.BuildsScreen;
import antan.competitivetoolkit.network.BuildsPayload;
import antan.competitivetoolkit.client.screen.ImportScreen;
import antan.competitivetoolkit.network.ImportResultPayload;
import antan.competitivetoolkit.client.screen.MoveScreen;
import antan.competitivetoolkit.network.BuilderPayload;
import antan.competitivetoolkit.client.screen.PokemonSelectionScreen;
import antan.competitivetoolkit.network.MoveListPayload;
import antan.competitivetoolkit.client.screen.PcScreen;
import antan.competitivetoolkit.client.screen.ToolkitScreen;
import antan.competitivetoolkit.network.ChangeResultPayload;
import antan.competitivetoolkit.network.ExportPayload;
import antan.competitivetoolkit.network.PcPayload;
import antan.competitivetoolkit.network.SessionClosePayload;
import antan.competitivetoolkit.network.OpenSelectionPayload;
import antan.competitivetoolkit.network.ServerConfigPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import dev.architectury.event.events.client.ClientPlayerEvent;
import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.networking.NetworkManager;

public final class ClientNetwork {
    private static boolean sessionOpen;

    private ClientNetwork() {
    }

    public static void register() {
        NetworkManager.registerReceiver(NetworkManager.Side.S2C, ServerConfigPayload.TYPE, ServerConfigPayload.CODEC,
                (payload, context) -> context.queue(() -> ClientConfigState.acceptServerRules(payload.json())));
        NetworkManager.registerReceiver(NetworkManager.Side.S2C, OpenSelectionPayload.TYPE, OpenSelectionPayload.CODEC,
                (payload, context) -> context.queue(
                        () -> Minecraft.getInstance().setScreen(new PokemonSelectionScreen(payload))));
        NetworkManager.registerReceiver(NetworkManager.Side.S2C, ChangeResultPayload.TYPE, ChangeResultPayload.CODEC,
                (payload, context) -> context.queue(() -> showResult(payload)));
        NetworkManager.registerReceiver(NetworkManager.Side.S2C, MoveListPayload.TYPE, MoveListPayload.CODEC,
                (payload, context) -> context.queue(() -> {
                    if (Minecraft.getInstance().screen instanceof MoveScreen screen) {
                        screen.accept(payload);
                    }
                }));
        NetworkManager.registerReceiver(NetworkManager.Side.S2C, BuilderPayload.TYPE, BuilderPayload.CODEC,
                (payload, context) -> context.queue(() -> {
                    if (Minecraft.getInstance().screen instanceof BuilderScreen screen) {
                        screen.accept(payload);
                    }
                }));
        NetworkManager.registerReceiver(NetworkManager.Side.S2C, ImportResultPayload.TYPE, ImportResultPayload.CODEC,
                (payload, context) -> context.queue(() -> {
                    if (Minecraft.getInstance().screen instanceof ImportScreen screen) {
                        screen.accept(payload);
                    }
                }));
        NetworkManager.registerReceiver(NetworkManager.Side.S2C, PcPayload.TYPE, PcPayload.CODEC,
                (payload, context) -> context.queue(() -> {
                    if (Minecraft.getInstance().screen instanceof PcScreen screen) {
                        screen.accept(payload);
                    }
                }));
        NetworkManager.registerReceiver(NetworkManager.Side.S2C, BuildsPayload.TYPE, BuildsPayload.CODEC,
                (payload, context) -> context.queue(() -> {
                    if (Minecraft.getInstance().screen instanceof BuildsScreen screen) {
                        screen.accept(payload);
                    }
                }));
        NetworkManager.registerReceiver(NetworkManager.Side.S2C, ExportPayload.TYPE, ExportPayload.CODEC,
                (payload, context) -> context.queue(() -> copy(payload.text())));
        ClientTickEvent.CLIENT_POST.register(ClientNetwork::trackSession);
        ClientPlayerEvent.CLIENT_PLAYER_QUIT.register(player -> ClientConfigState.resetServerRules());
    }

    private static void copy(String text) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.keyboardHandler.setClipboard(text);
        if (minecraft.player != null) {
            minecraft.player.displayClientMessage(
                    Component.translatable("message.competitivetoolkit.exported"), true);
        }
    }

    private static void trackSession(Minecraft minecraft) {
        boolean open = minecraft.screen instanceof ToolkitScreen;
        if (sessionOpen && !open && minecraft.player != null) {
            NetworkManager.sendToServer(new SessionClosePayload(true));
        }
        sessionOpen = open;
    }

    private static void showResult(ChangeResultPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        minecraft.player.displayClientMessage(payload.result().message(), true);
        if (minecraft.screen instanceof BuilderScreen screen) {
            screen.showResult(payload.result());
        }
        if (ClientConfigState.client().guiSounds()) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(
                    payload.result().isSuccess() ? SoundEvents.PLAYER_LEVELUP : SoundEvents.VILLAGER_NO, 1.0F));
        }
    }
}
