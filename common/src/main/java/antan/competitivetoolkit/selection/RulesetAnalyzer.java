package antan.competitivetoolkit.selection;

import antan.competitivetoolkit.config.Ruleset;
import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.modification.Stats6;
import com.cobblemon.mod.common.api.moves.Move;
import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class RulesetAnalyzer {

    private RulesetAnalyzer() {
    }

    public static List<RulesetReport> analyze(Pokemon pokemon, List<Pokemon> party, ServerConfig config) {
        List<RulesetReport> reports = new ArrayList<>();
        for (Map.Entry<String, Ruleset> entry : config.rulesets().entrySet()) {
            reports.add(new RulesetReport(entry.getKey(), issues(pokemon, entry.getValue()),
                    teamIssues(party, entry.getValue())));
        }
        return reports;
    }

    public static List<Component> full(List<Pokemon> party, Ruleset rules) {
        List<Component> result = new ArrayList<>();
        for (Pokemon pokemon : party) {
            for (Component issue : issues(pokemon, rules)) {
                result.add(Component.translatable("screen.competitivetoolkit.rule_member",
                        pokemon.getSpecies().getTranslatedName(), issue));
            }
        }
        result.addAll(teamIssues(party, rules));
        return result;
    }

    private static List<Component> teamIssues(List<Pokemon> party, Ruleset rules) {
        List<Component> issues = new ArrayList<>();
        Set<String> species = new HashSet<>();
        Set<Item> items = new HashSet<>();
        for (Pokemon pokemon : party) {
            if (rules.speciesClause() && !species.add(pokemon.getSpecies().getName())) {
                issues.add(Component.translatable("screen.competitivetoolkit.rule_species_clause",
                        pokemon.getSpecies().getTranslatedName()));
            }
            ItemStack held = pokemon.heldItem();
            if (rules.itemClause() && !held.isEmpty() && !items.add(held.getItem())) {
                issues.add(Component.translatable("screen.competitivetoolkit.rule_item_clause",
                        held.getHoverName()));
            }
        }
        long illegal = party.stream().filter(pokemon -> !issues(pokemon, rules).isEmpty()).count();
        if (illegal > 0) {
            issues.add(Component.translatable("screen.competitivetoolkit.rule_members", illegal));
        }
        return issues;
    }

    private static List<Component> issues(Pokemon pokemon, Ruleset rules) {
        List<Component> issues = new ArrayList<>();
        if (pokemon.getLevel() > rules.maxLevel()) {
            issues.add(Component.translatable("screen.competitivetoolkit.rule_level", pokemon.getLevel(),
                    rules.maxLevel()));
        }
        int evTotal = Stats6.ALL.stream().mapToInt(stat -> pokemon.getEvs().getOrDefault(stat)).sum();
        if (evTotal > rules.maxEvTotal()) {
            issues.add(Component.translatable("screen.competitivetoolkit.rule_ev", evTotal, rules.maxEvTotal()));
        }
        if (rules.bannedSpecies().contains(pokemon.getSpecies().getName().toLowerCase(Locale.ROOT))) {
            issues.add(Component.translatable("screen.competitivetoolkit.rule_species",
                    pokemon.getSpecies().getTranslatedName()));
        }
        for (Move move : pokemon.getMoveSet().getMoves()) {
            if (rules.bannedMoves().contains(move.getName().toLowerCase(Locale.ROOT))) {
                issues.add(Component.translatable("screen.competitivetoolkit.rule_move", move.getDisplayName()));
            }
        }
        String ability = pokemon.getAbility().getName().toLowerCase(Locale.ROOT);
        if (rules.bannedAbilities().contains(ability)) {
            issues.add(Component.translatable("screen.competitivetoolkit.rule_ability",
                    Component.translatable("cobblemon.ability." + ability)));
        }
        if (!pokemon.heldItem().isEmpty()) {
            String item = BuiltInRegistries.ITEM.getKey(pokemon.heldItem().getItem()).toString();
            if (rules.bannedItems().contains(item)) {
                issues.add(Component.translatable("screen.competitivetoolkit.rule_item",
                        pokemon.heldItem().getHoverName()));
            }
        }
        return issues;
    }
}
