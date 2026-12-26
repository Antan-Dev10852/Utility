package antan.competitivetoolkit.network;

import antan.competitivetoolkit.config.ConfigFiles;
import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.selection.BuildLibraryService;
import antan.competitivetoolkit.selection.BuilderService;
import antan.competitivetoolkit.selection.MoveListService;
import antan.competitivetoolkit.selection.PasteExportService;
import antan.competitivetoolkit.selection.PasteImportService;
import antan.competitivetoolkit.selection.SelectionService;
import antan.competitivetoolkit.selection.ToolkitSessions;
import dev.architectury.networking.NetworkManager;
import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.BiConsumer;

public final class ToolkitNetwork {
    private ToolkitNetwork() {
    }

    public static void register() {
        serverbound(ChangeRequestPayload.TYPE, ChangeRequestPayload.CODEC, SelectionService::handle);
        serverbound(MoveListRequestPayload.TYPE, MoveListRequestPayload.CODEC, MoveListService::handle);
        serverbound(BuilderRequestPayload.TYPE, BuilderRequestPayload.CODEC, BuilderService::handle);
        serverbound(ApplyRequestPayload.TYPE, ApplyRequestPayload.CODEC, BuilderService::apply);
        serverbound(ImportRequestPayload.TYPE, ImportRequestPayload.CODEC, PasteImportService::handle);
        serverbound(ExportRequestPayload.TYPE, ExportRequestPayload.CODEC, PasteExportService::handle);
        serverbound(PcRequestPayload.TYPE, PcRequestPayload.CODEC, SelectionService::browse);
        serverbound(BuildsRequestPayload.TYPE, BuildsRequestPayload.CODEC, BuildLibraryService::handle);
        serverbound(SessionClosePayload.TYPE, SessionClosePayload.CODEC,
                (player, payload) -> ToolkitSessions.end(player));
        if (Platform.getEnvironment() == Env.SERVER) {
            NetworkManager.registerS2CPayloadType(ImportResultPayload.TYPE, ImportResultPayload.CODEC);
            NetworkManager.registerS2CPayloadType(BuilderPayload.TYPE, BuilderPayload.CODEC);
            NetworkManager.registerS2CPayloadType(MoveListPayload.TYPE, MoveListPayload.CODEC);
            NetworkManager.registerS2CPayloadType(OpenSelectionPayload.TYPE, OpenSelectionPayload.CODEC);
            NetworkManager.registerS2CPayloadType(ChangeResultPayload.TYPE, ChangeResultPayload.CODEC);
            NetworkManager.registerS2CPayloadType(ServerConfigPayload.TYPE, ServerConfigPayload.CODEC);
            NetworkManager.registerS2CPayloadType(PcPayload.TYPE, PcPayload.CODEC);
            NetworkManager.registerS2CPayloadType(ExportPayload.TYPE, ExportPayload.CODEC);
            NetworkManager.registerS2CPayloadType(BuildsPayload.TYPE, BuildsPayload.CODEC);
        }
    }

    public static void syncConfig(ServerPlayer player, ServerConfig config) {
        if (NetworkManager.canPlayerReceive(player, ServerConfigPayload.TYPE)) {
            NetworkManager.sendToPlayer(player, new ServerConfigPayload(ConfigFiles.toJson(config)));
        }
    }

    private static <T extends CustomPacketPayload> void serverbound(
            CustomPacketPayload.Type<T> type, StreamCodec<RegistryFriendlyByteBuf, T> codec,
            BiConsumer<ServerPlayer, T> handler) {
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, type, codec,
                (payload, context) -> context.queue(() -> {
                    if (context.getPlayer() instanceof ServerPlayer player) {
                        handler.accept(player, payload);
                    }
                }));
    }
}
