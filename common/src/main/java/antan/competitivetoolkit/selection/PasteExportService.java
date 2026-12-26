package antan.competitivetoolkit.selection;

import antan.competitivetoolkit.item.ToolkitItem;
import antan.competitivetoolkit.modification.Stats6;
import antan.competitivetoolkit.network.ExportPayload;
import antan.competitivetoolkit.network.ExportRequestPayload;
import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.moves.Move;
import com.cobblemon.mod.common.pokemon.Pokemon;
import dev.architectury.networking.NetworkManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public final class PasteExportService {
    private static final List<String> STATS = List.of("HP", "Atk", "Def", "SpA", "SpD", "Spe");

    private PasteExportService() {
    }

    public static void handle(ServerPlayer player, ExportRequestPayload request) {
        if (!(player.getItemInHand(request.hand()).getItem() instanceof ToolkitItem)) {
            return;
        }
        ToolkitSessions.owner(player).ifPresent(owner -> {
            List<String> sets = new ArrayList<>();
            for (Pokemon pokemon : Cobblemon.INSTANCE.getStorage().getParty(owner)) {
                sets.add(set(pokemon));
            }
            NetworkManager.sendToPlayer(player, new ExportPayload(String.join("\n\n", sets)));
        });
    }

    static String build(Pokemon pokemon) {
        return set(pokemon).lines()
                .filter(line -> !line.startsWith("Level:"))
                .map(line -> line.contains(" @ ") ? line.substring(0, line.indexOf(" @ ")) : line)
                .collect(Collectors.joining("\n"));
    }

    private static String set(Pokemon pokemon) {
        StringBuilder text = new StringBuilder(pokemon.getSpecies().getName());
        String form = pokemon.getForm().getName();
        if (!form.equalsIgnoreCase("normal") && !form.equalsIgnoreCase(pokemon.getSpecies().getName())) {
            text.append('-').append(form);
        }
        if (!pokemon.heldItem().isEmpty()) {
            text.append(" @ ").append(words(BuiltInRegistries.ITEM.getKey(pokemon.heldItem().getItem()).getPath()));
        }
        text.append("\nAbility: ").append(pokemon.getAbility().getName());
        text.append("\nLevel: ").append(pokemon.getLevel());
        text.append("\nTera Type: ").append(words(pokemon.getTeraType().getId().getPath()));
        List<String> evs = new ArrayList<>();
        List<String> ivs = new ArrayList<>();
        for (int index = 0; index < Stats6.COUNT; index++) {
            int ev = pokemon.getEvs().getOrDefault(Stats6.ALL.get(index));
            if (ev > 0) {
                evs.add(ev + " " + STATS.get(index));
            }
            int iv = pokemon.getIvs().getEffectiveBattleIV(Stats6.ALL.get(index));
            if (iv < Stats6.PERFECT_IV) {
                ivs.add(iv + " " + STATS.get(index));
            }
        }
        text.append("\nEVs: ").append(evs.isEmpty() ? "0 HP" : String.join(" / ", evs));
        text.append('\n').append(words(pokemon.getEffectiveNature().getName().getPath())).append(" Nature");
        if (!ivs.isEmpty()) {
            text.append("\nIVs: ").append(String.join(" / ", ivs));
        }
        for (Move move : pokemon.getMoveSet().getMoves()) {
            text.append("\n- ").append(move.getName());
        }
        return text.toString();
    }

    private static String words(String path) {
        return Arrays.stream(path.split("_"))
                .filter(word -> !word.isEmpty())
                .map(word -> word.substring(0, 1).toUpperCase(Locale.ROOT) + word.substring(1))
                .collect(Collectors.joining(" "));
    }
}
