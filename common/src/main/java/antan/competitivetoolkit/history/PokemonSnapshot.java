package antan.competitivetoolkit.history;

import antan.competitivetoolkit.compat.MegaShowdownCompat;
import antan.competitivetoolkit.modification.ChangeType;
import antan.competitivetoolkit.modification.CosmeticOptions;
import antan.competitivetoolkit.modification.MoveReplacement;
import antan.competitivetoolkit.modification.Stats6;
import com.cobblemon.mod.common.api.abilities.PotentialAbility;
import com.cobblemon.mod.common.api.moves.BenchedMove;
import com.cobblemon.mod.common.api.moves.Move;
import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.api.moves.Moves;
import com.cobblemon.mod.common.api.pokemon.Natures;
import com.cobblemon.mod.common.api.pokemon.stats.Stats;
import com.cobblemon.mod.common.api.types.tera.TeraType;
import com.cobblemon.mod.common.api.types.tera.TeraTypes;
import com.cobblemon.mod.common.item.PokeBallItem;
import com.cobblemon.mod.common.pokemon.Gender;
import com.cobblemon.mod.common.pokemon.Nature;
import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public record PokemonSnapshot(String form, int level, List<Iv> ivs, List<Integer> evs, List<KnownMove> moves,
                              List<KnownMove> benched, String nature, String ability, String tera,
                              boolean tradeable, int dynamaxLevel, boolean gigantamax, int friendship,
                              String gender, String ball) {
    public record Iv(int base, int effective, boolean trained) {
    }

    public record KnownMove(String name, int stages, int pp) {
    }

    public static PokemonSnapshot of(Pokemon pokemon) {
        List<Iv> ivs = new ArrayList<>();
        List<Integer> evs = new ArrayList<>();
        for (Stats stat : Stats6.ALL) {
            ivs.add(new Iv(pokemon.getIvs().getOrDefault(stat), pokemon.getIvs().getEffectiveBattleIV(stat),
                    pokemon.getIvs().isHyperTrained(stat)));
            evs.add(pokemon.getEvs().getOrDefault(stat));
        }
        List<KnownMove> moves = new ArrayList<>();
        for (Move move : pokemon.getMoveSet().getMoves()) {
            moves.add(new KnownMove(move.getName(), move.getRaisedPpStages(), move.getCurrentPp()));
        }
        List<KnownMove> benched = new ArrayList<>();
        for (BenchedMove move : pokemon.getBenchedMoves()) {
            benched.add(new KnownMove(move.getMoveTemplate().getName(), move.getPpRaisedStages(), 0));
        }
        Nature minted = pokemon.getMintedNature();
        return new PokemonSnapshot(formKey(pokemon), pokemon.getLevel(), List.copyOf(ivs), List.copyOf(evs),
                List.copyOf(moves), List.copyOf(benched), minted == null ? "" : minted.getName().toString(),
                pokemon.getAbility().getName(), pokemon.getTeraType().getId().toString(), pokemon.getTradeable(),
                pokemon.getDmaxLevel(), pokemon.getGmaxFactor(), pokemon.getFriendship(),
                CosmeticOptions.id(pokemon.getGender()), pokemon.getCaughtBall().getName().toString());
    }

    public static String formKey(Pokemon pokemon) {
        return pokemon.getSpecies().getResourceIdentifier() + "/" + pokemon.getForm().getName();
    }

    public List<ChangeType> differences(PokemonSnapshot other) {
        List<ChangeType> types = new ArrayList<>();
        if (!ivs.equals(other.ivs)) {
            types.add(ChangeType.IVS);
        }
        if (!evs.equals(other.evs)) {
            types.add(ChangeType.EVS);
        }
        if (!names(moves).equals(names(other.moves)) || !names(benched).equals(names(other.benched))) {
            types.add(ChangeType.MOVES);
        }
        if (!nature.equals(other.nature)) {
            types.add(ChangeType.NATURE);
        }
        if (!ability.equals(other.ability)) {
            types.add(ChangeType.ABILITY);
        }
        if (!tera.equals(other.tera)) {
            types.add(ChangeType.TERA);
        }
        if (level != other.level) {
            types.add(ChangeType.LEVEL);
        }
        if (dynamaxLevel != other.dynamaxLevel || gigantamax != other.gigantamax) {
            types.add(ChangeType.DYNAMAX);
        }
        if (friendship != other.friendship) {
            types.add(ChangeType.FRIENDSHIP);
        }
        if (!gender.equals(other.gender)) {
            types.add(ChangeType.GENDER);
        }
        if (!ball.equals(other.ball)) {
            types.add(ChangeType.BALL);
        }
        return types;
    }

    public boolean stillMatches(PokemonSnapshot current, ChangeType type) {
        return switch (type) {
            case IVS -> ivs.equals(current.ivs);
            case EVS -> evs.equals(current.evs);
            case MOVES -> names(moves).equals(names(current.moves));
            case NATURE -> nature.equals(current.nature);
            case ABILITY -> ability.equals(current.ability);
            case TERA -> tera.equals(current.tera);
            case LEVEL -> level == current.level;
            case DYNAMAX -> dynamaxLevel == current.dynamaxLevel && gigantamax == current.gigantamax;
            case FRIENDSHIP -> friendship == current.friendship;
            case GENDER -> gender.equals(current.gender);
            case BALL -> ball.equals(current.ball);
        };
    }

    public void restore(Pokemon pokemon, ChangeType type, PokemonSnapshot after) {
        switch (type) {
            case IVS -> restoreIvs(pokemon);
            case EVS -> restoreEvs(pokemon);
            case MOVES -> restoreMoves(pokemon, after);
            case NATURE -> restoreNature(pokemon);
            case ABILITY -> restoreAbility(pokemon);
            case TERA -> restoreTera(pokemon);
            case LEVEL -> pokemon.setLevel(level);
            case DYNAMAX -> restoreDynamax(pokemon);
            case FRIENDSHIP -> pokemon.incrementFriendship(friendship - pokemon.getFriendship(), true);
            case GENDER -> pokemon.setGender(Gender.valueOf(gender.toUpperCase(Locale.ROOT)));
            case BALL -> restoreBall(pokemon);
        }
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("form", form);
        tag.putInt("level", level);
        tag.putIntArray("ivBase", ivs.stream().mapToInt(Iv::base).toArray());
        tag.putIntArray("ivEffective", ivs.stream().mapToInt(Iv::effective).toArray());
        tag.putIntArray("ivTrained", ivs.stream().mapToInt(iv -> iv.trained() ? 1 : 0).toArray());
        tag.putIntArray("evs", evs.stream().mapToInt(Integer::intValue).toArray());
        tag.put("moves", saveMoves(moves));
        tag.put("benched", saveMoves(benched));
        tag.putString("nature", nature);
        tag.putString("ability", ability);
        tag.putString("tera", tera);
        tag.putBoolean("tradeable", tradeable);
        tag.putInt("dynamaxLevel", dynamaxLevel);
        tag.putBoolean("gigantamax", gigantamax);
        tag.putInt("friendship", friendship);
        tag.putString("gender", gender);
        tag.putString("ball", ball);
        return tag;
    }

    public static PokemonSnapshot load(CompoundTag tag) {
        int[] base = tag.getIntArray("ivBase");
        int[] effective = tag.getIntArray("ivEffective");
        int[] trained = tag.getIntArray("ivTrained");
        List<Iv> ivs = new ArrayList<>();
        for (int index = 0; index < Math.min(base.length, Math.min(effective.length, trained.length)); index++) {
            ivs.add(new Iv(base[index], effective[index], trained[index] == 1));
        }
        List<Integer> evs = new ArrayList<>();
        for (int value : tag.getIntArray("evs")) {
            evs.add(value);
        }
        return new PokemonSnapshot(tag.getString("form"), tag.getInt("level"), List.copyOf(ivs), List.copyOf(evs),
                loadMoves(tag.getList("moves", Tag.TAG_COMPOUND)),
                loadMoves(tag.getList("benched", Tag.TAG_COMPOUND)), tag.getString("nature"),
                tag.getString("ability"), tag.getString("tera"), tag.getBoolean("tradeable"),
                tag.getInt("dynamaxLevel"), tag.getBoolean("gigantamax"), tag.getInt("friendship"),
                tag.getString("gender"), tag.getString("ball"));
    }

    private void restoreDynamax(Pokemon pokemon) {
        pokemon.setDmaxLevel(dynamaxLevel);
        pokemon.setGmaxFactor(gigantamax);
        if (MegaShowdownCompat.dynamaxEnabled()) {
            MegaShowdownCompat.refresh(pokemon);
        }
    }

    private void restoreBall(Pokemon pokemon) {
        BuiltInRegistries.ITEM.forEach(item -> {
            if (item instanceof PokeBallItem found && found.getPokeBall().getName().toString().equals(ball)) {
                pokemon.setCaughtBall(found.getPokeBall());
            }
        });
    }

    private void restoreIvs(Pokemon pokemon) {
        for (int index = 0; index < Math.min(Stats6.COUNT, ivs.size()); index++) {
            Stats stat = Stats6.ALL.get(index);
            Iv iv = ivs.get(index);
            if (pokemon.getIvs().getOrDefault(stat) != iv.base()) {
                pokemon.getIvs().set(stat, iv.base());
            }
            if (iv.trained() || pokemon.getIvs().getEffectiveBattleIV(stat) != iv.effective()) {
                pokemon.getIvs().setHyperTrainedIV(stat, iv.effective());
            }
        }
    }

    private void restoreEvs(Pokemon pokemon) {
        int count = Math.min(Stats6.COUNT, evs.size());
        for (int index = 0; index < count; index++) {
            Stats stat = Stats6.ALL.get(index);
            pokemon.getEvs().set(stat, Math.min(pokemon.getEvs().getOrDefault(stat), evs.get(index)));
        }
        for (int index = 0; index < count; index++) {
            pokemon.getEvs().set(Stats6.ALL.get(index), evs.get(index));
        }
    }

    private void restoreMoves(Pokemon pokemon, PokemonSnapshot after) {
        for (int slot = 0; slot < MoveReplacement.MOVE_SLOTS; slot++) {
            Move move = null;
            if (slot < moves.size()) {
                KnownMove known = moves.get(slot);
                MoveTemplate template = Moves.getByNameOrDummy(known.name());
                move = template.create(known.pp(), known.stages());
            }
            pokemon.getMoveSet().setMove(slot, move);
        }
        List<String> active = names(moves);
        List<String> before = names(benched);
        List<String> added = new ArrayList<>(names(after.benched));
        added.addAll(names(after.moves));
        added.removeAll(before);
        List<MoveTemplate> obsolete = new ArrayList<>();
        List<String> present = new ArrayList<>();
        for (BenchedMove move : pokemon.getBenchedMoves()) {
            String name = move.getMoveTemplate().getName();
            if (active.contains(name) || added.contains(name)) {
                obsolete.add(move.getMoveTemplate());
            } else {
                present.add(name);
            }
        }
        obsolete.forEach(template -> pokemon.getBenchedMoves().remove(template));
        for (KnownMove known : benched) {
            if (!present.contains(known.name()) && !active.contains(known.name())) {
                pokemon.getBenchedMoves()
                        .add(new BenchedMove(Moves.getByNameOrDummy(known.name()), known.stages()));
            }
        }
    }

    private void restoreNature(Pokemon pokemon) {
        ResourceLocation id = nature.isEmpty() ? null : ResourceLocation.tryParse(nature);
        Nature minted = id == null ? null : Natures.INSTANCE.getNature(id);
        pokemon.setMintedNature(minted);
    }

    private void restoreAbility(Pokemon pokemon) {
        for (PotentialAbility potential : pokemon.getForm().getAbilities()) {
            if (potential.getTemplate().getName().equals(ability)) {
                pokemon.updateAbility(potential.getTemplate().create(new CompoundTag()));
                return;
            }
        }
    }

    private void restoreTera(Pokemon pokemon) {
        ResourceLocation id = ResourceLocation.tryParse(tera);
        TeraType type = id == null ? null : TeraTypes.get(id);
        if (type != null) {
            pokemon.setTeraType(type);
        }
    }

    private static List<String> names(List<KnownMove> values) {
        return values.stream().map(KnownMove::name).collect(Collectors.toList());
    }

    private static ListTag saveMoves(List<KnownMove> values) {
        ListTag list = new ListTag();
        for (KnownMove move : values) {
            CompoundTag tag = new CompoundTag();
            tag.putString("name", move.name());
            tag.putInt("stages", move.stages());
            tag.putInt("pp", move.pp());
            list.add(tag);
        }
        return list;
    }

    private static List<KnownMove> loadMoves(ListTag list) {
        List<KnownMove> values = new ArrayList<>();
        for (int index = 0; index < list.size(); index++) {
            CompoundTag tag = list.getCompound(index);
            values.add(new KnownMove(tag.getString("name"), tag.getInt("stages"), tag.getInt("pp")));
        }
        return List.copyOf(values);
    }
}
