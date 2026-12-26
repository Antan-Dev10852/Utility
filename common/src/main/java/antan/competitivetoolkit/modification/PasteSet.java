package antan.competitivetoolkit.modification;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record PasteSet(String species, String ability, String nature, String tera, List<Integer> evs,
                       List<Integer> ivs, List<String> moves, int level) {
    private static final int MAX_SETS = 6;
    private static final int MAX_MOVES = 4;
    private static final Pattern LEVEL = Pattern.compile("Level:\\s*(\\d{1,3})");
    private static final List<String> STATS = List.of("hp", "atk", "def", "spa", "spd", "spe");
    private static final Pattern STAT = Pattern.compile("(\\d{1,3})\\s*(HP|Atk|Def|SpA|SpD|Spe)",
            Pattern.CASE_INSENSITIVE);

    public static List<PasteSet> parse(String text) {
        List<PasteSet> sets = new ArrayList<>();
        for (String block : text.replace("\r", "").strip().split("\n\\s*\n")) {
            if (sets.size() >= MAX_SETS) {
                break;
            }
            parseBlock(block.strip()).ifPresent(sets::add);
        }
        return sets;
    }

    public static String id(String name) {
        return name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }

    private static java.util.Optional<PasteSet> parseBlock(String block) {
        String[] lines = block.split("\n");
        String header = lines[0].split("@", 2)[0].strip();
        header = header.replaceAll("\\s*\\((M|F)\\)$", "").strip();
        int open = header.lastIndexOf('(');
        if (header.endsWith(")") && open >= 0) {
            header = header.substring(open + 1, header.length() - 1).strip();
        }
        if (header.isEmpty() || header.startsWith("===")) {
            return java.util.Optional.empty();
        }
        String ability = "";
        String nature = "";
        String tera = "";
        boolean hasEvs = false;
        int level = 0;
        List<Integer> evs = new ArrayList<>(Arrays.asList(0, 0, 0, 0, 0, 0));
        List<Integer> ivs = new ArrayList<>(Arrays.asList(31, 31, 31, 31, 31, 31));
        List<String> moves = new ArrayList<>();
        for (int index = 1; index < lines.length; index++) {
            String line = lines[index].strip();
            Matcher levelMatcher = LEVEL.matcher(line);
            if (levelMatcher.matches()) {
                level = Math.clamp(Integer.parseInt(levelMatcher.group(1)), 1, 100);
            } else if (line.startsWith("Ability:")) {
                ability = id(line.substring(8));
            } else if (line.startsWith("EVs:")) {
                hasEvs = true;
                readStats(line, evs, 252);
            } else if (line.startsWith("IVs:")) {
                readStats(line, ivs, 31);
            } else if (line.startsWith("Tera Type:")) {
                tera = id(line.substring(10));
            } else if (line.endsWith(" Nature")) {
                nature = id(line.substring(0, line.length() - 7));
            } else if (line.startsWith("-") && moves.size() < MAX_MOVES) {
                String move = id(line.substring(1).split("/", 2)[0].replaceAll("\\[.*?]", ""));
                if (!move.isEmpty() && !moves.contains(move)) {
                    moves.add(move);
                }
            }
        }
        return java.util.Optional.of(new PasteSet(header, ability, nature, tera,
                hasEvs ? List.copyOf(evs) : List.of(), List.copyOf(ivs), List.copyOf(moves), level));
    }

    private static void readStats(String line, List<Integer> values, int maximum) {
        Matcher matcher = STAT.matcher(line);
        while (matcher.find()) {
            values.set(STATS.indexOf(matcher.group(2).toLowerCase(Locale.ROOT)),
                    Math.min(maximum, Integer.parseInt(matcher.group(1))));
        }
    }
}
