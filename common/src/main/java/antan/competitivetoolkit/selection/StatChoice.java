package antan.competitivetoolkit.selection;

public final class StatChoice {
    private StatChoice() {
    }

    public static int parse(String choice) {
        return choice.length() == 1 ? Character.digit(choice.charAt(0), 10) : -1;
    }
}
