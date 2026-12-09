public class Command {
    private String verb;
    private String noun;

    public Command(String input) {
        String[] words = input.trim().toLowerCase().split("\\s+", 2);
        verb = words[0];
        noun = words.length > 1 ? words[1] : "";
    }

    public String getVerb() {
        return verb;
    }

    public String getNoun() {
        return noun;
    }

    public boolean hasNoun() {
        return !noun.isEmpty();
    }
}