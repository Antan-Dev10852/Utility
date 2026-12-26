package antan.competitivetoolkit.modification;

import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.content.ToolkitItemId;
import com.cobblemon.mod.common.pokeball.PokeBall;
import com.cobblemon.mod.common.pokemon.Pokemon;

public record BallChange(String ball) implements PokemonModification {
    @Override
    public boolean accepts(ToolkitItemId item) {
        return item.isBuilder();
    }

    @Override
    public ModificationResult validate(Pokemon pokemon, ToolkitItemId item, ServerConfig config) {
        if (pokemon.getCaughtBall().getName().toString().equals(ball)) {
            return ModificationResult.NO_EFFECT;
        }
        return CosmeticOptions.balls(config).containsKey(ball)
                ? ModificationResult.SUCCESS
                : ModificationResult.INVALID_CHOICE;
    }

    @Override
    public void apply(Pokemon pokemon, ServerConfig config) {
        PokeBall chosen = CosmeticOptions.balls(config).get(ball);
        if (chosen != null) {
            pokemon.setCaughtBall(chosen);
        }
    }

    @Override
    public ChangeType type() {
        return ChangeType.BALL;
    }
}
