package io.github.p4grecomp;

import java.util.ArrayList;
import java.util.List;

/** Offline reference data for Persona 4 Golden. Dates use the in-game calendar. */
final class PlusMenuData {
    static final class Entry {
        final String date, kind, cue, answer, choice;
        Entry(String date, String kind, String cue, String answer, String choice) {
            this.date = date; this.kind = kind; this.cue = cue; this.answer = answer; this.choice = choice;
        }
    }

    private PlusMenuData() {}

    static List<Entry> schoolAnswers() {
        List<Entry> out = new ArrayList<>();
        add(out, "4/14", "CLASS", "Year before 1 AD", "1 BC", "2nd");
        add(out, "4/18", "CLASS", "Second half of “alphabet”", "Beta", "3rd");
        add(out, "4/20", "CLASS", "Wind-Up Bird Chronicle parts", "Three", "2nd");
        add(out, "4/23", "CLASS", "First economic bubble", "Tulip mania", "4th");
        add(out, "4/25", "CLASS", "Muscle growth after exercise", "Overcompensation", "2nd");
        add(out, "4/26", "CLASS", "Nonexistent number property", "Marriage numbers", "3rd");
        add(out, "4/30", "CLASS", "Largest canyon in the solar system", "Valles Marineris", "2nd");
        add(out, "5/7", "CLASS", "Natsume’s translation of “I love you”", "The moon is beautiful, isn’t it?", "4th");
        add(out, "5/9", "EXAM", "Q1 · Muscle growth after exercise", "Overcompensation", "2nd");
        add(out, "5/9", "EXAM", "Q2 · Year before 1 AD", "1 BC", "3rd");
        add(out, "5/10", "EXAM", "Q1 · Nonexistent number type", "Marriage numbers", "3rd");
        add(out, "5/10", "EXAM", "Q2 · Natsume’s translation", "Soseki Natsume", "1st");
        add(out, "5/11", "EXAM", "Q1 · Quote about laws and freedom", "Pythagoras", "4th");
        add(out, "5/11", "EXAM", "Q2 · Highest mountain in the solar system", "Olympus Mons", "4th");
        add(out, "5/26", "CLASS", "Evidence about pyramid laborers", "Attendance logs", "3rd");
        add(out, "6/8", "CLASS", "Sport called heikin-dai", "Balance beam", "1st");
        add(out, "6/13", "CLASS", "Exercise category for sprinting", "Anaerobics", "1st");
        add(out, "6/15", "CLASS", "Meaning of morale", "Cheerfulness of a group", "3rd");
        add(out, "6/20", "CLASS", "Japan’s first bonus-pay period", "Meiji", "2nd");
        add(out, "6/27", "CLASS", "Meaning of identity", "Individuality", "3rd");
        add(out, "6/30", "CLASS", "Name of a real river", "Pis Pis River", "2nd");
        add(out, "7/4", "CLASS", "Thinking reed quote", "Pascal", "1st");
        add(out, "7/7", "CLASS", "Reference behind Gakumon no Susume", "The U.S. Declaration of Independence", "3rd");
        add(out, "7/13", "CLASS", "Medical term for brain freeze", "Sphenopalatine ganglioneuralgia", "3rd");
        add(out, "7/14", "CLASS", "Heian-era monk and kanji", "Kuukai", "1st");
        add(out, "7/15", "CLASS", "Line a typhoon cannot cross", "The equator", "1st");
        add(out, "7/16", "CLASS", "King in a deck without a mustache", "King of Hearts", "1st");
        add(out, "7/19", "EXAM", "Q1 · Meaning of morale", "Cheerfulness in a group", "3rd");
        add(out, "7/19", "EXAM", "Q2 · Sport called heikin-dai", "Balance beam", "1st");
        add(out, "7/20", "EXAM", "Q1 · Kobo’s kanji mistake", "Top option", "1st");
        add(out, "7/20", "EXAM", "Q2 · First bonus-pay period in Japan", "Meiji", "2nd");
        add(out, "7/21", "EXAM", "Q1 · King without a mustache", "King of Hearts", "3rd");
        add(out, "7/21", "EXAM", "Q2 · Thinking reed quote", "Pascal", "1st");
        add(out, "7/22", "EXAM", "Q1 · Name of a real river", "Pis Pis River", "3rd");
        add(out, "7/22", "EXAM", "Q2 · Gakumon no Susume reference", "The U.S. Declaration of Independence", "3rd");
        add(out, "9/1", "CLASS", "Animal behind venison", "All of the above", "4th");
        add(out, "9/5", "CLASS", "Autumn kigo", "Brisk", "1st");
        add(out, "9/17", "CLASS", "Shortest war in history", "40 minutes", "1st");
        add(out, "9/20", "CLASS", "Person aged 90–99", "A nonagenarian", "3rd");
        add(out, "9/28", "CLASS", "Body part containing Adam’s apple", "Throat", "3rd");
        add(out, "10/4", "CLASS", "Sport using an anchor", "Tug of war", "1st");
        add(out, "10/5", "CLASS", "Japan’s location on foreign maps", "The right edge", "2nd");
        add(out, "10/8", "CLASS", "Bird whose name means coward", "Chicken", "3rd");
        add(out, "10/11", "CLASS", "What Napoleon had invented", "Glass jars", "2nd");
        add(out, "10/12", "CLASS", "First Jack-o’-lantern vegetable", "Turnips", "1st");
        add(out, "10/13", "CLASS", "Fish nickname in the lesson", "Ojisan", "1st");
        add(out, "10/14", "EXAM", "Q1 · Body part containing Adam’s apple", "Throat", "3rd");
        add(out, "10/14", "EXAM", "Q2 · Japan’s location on foreign maps", "The right edge", "2nd");
        add(out, "10/15", "EXAM", "Q1 · Shortest war in history", "40 minutes", "1st");
        add(out, "10/15", "EXAM", "Q2 · Animal behind venison", "All of the above", "4th");
        add(out, "10/17", "EXAM", "Q1 · Japanese name for panda", "Black and white bears", "1st");
        add(out, "10/17", "EXAM", "Q2 · Bird falsely said to bury its head in sand", "Ostrich", "3rd");
        add(out, "10/18", "EXAM", "Q1 · Edo-period Wasan textbook", "Math Girl", "3rd");
        add(out, "10/18", "EXAM", "Q2 · What Napoleon had invented", "Glass jars", "2nd");
        add(out, "10/19", "EXAM", "Q1 · Season associated with “brisk”", "Fall", "3rd");
        add(out, "10/19", "EXAM", "Q2 · Dragon’s Blood", "Plant resin", "1st");
        add(out, "11/1", "CLASS", "“Figure” in figure skating", "Geometric shapes", "1st");
        add(out, "11/4", "CLASS", "Classmate’s bird question", "A cuckoo", "1st");
        add(out, "11/7", "CLASS", "Country owning the South Pole", "No country", "4th");
        add(out, "11/11", "CLASS", "Welwitschia’s desert", "Namib", "3rd");
        add(out, "11/17", "CLASS", "Root words of “bridal”", "Bride ale", "3rd");
        add(out, "11/22", "CLASS", "Meaning of atlas", "A book of maps", "3rd");
        add(out, "11/24", "CLASS", "Sequence 0, 1, 1, 2, 3, 5…", "Fibonacci sequence", "1st");
        add(out, "11/25", "CLASS", "Pharaoh in the largest pyramid", "Khufu", "2nd");
        add(out, "11/26", "CLASS", "Rice cake", "Mochi", "4th");
        add(out, "11/28", "EXAM", "Q1 · French food origin", "Italian food", "2nd");
        add(out, "11/28", "EXAM", "Q2 · “Figure” in figure skating", "Geometric shapes", "1st");
        add(out, "11/29", "EXAM", "Q1 · Pharaoh in the largest pyramid", "Khufu", "2nd");
        add(out, "11/29", "EXAM", "Q2 · Book of maps", "Atlas", "2nd");
        add(out, "11/30", "EXAM", "Q1 · Word derived from “bride ale”", "Bridal", "1st");
        add(out, "11/30", "EXAM", "Q2 · Kanko-dori", "A cuckoo", "1st");
        add(out, "12/1", "EXAM", "Q1 · Country owning the South Pole", "No country", "4th");
        add(out, "12/1", "EXAM", "Q2 · Sequence 0, 1, 1, 2, 3, 5…", "Fibonacci sequence", "1st");
        add(out, "12/2", "EXAM", "Q1 · Welwitschia’s desert", "Namib", "3rd");
        add(out, "12/2", "EXAM", "Q2 · Rice cake", "Mochi", "4th");
        add(out, "12/9", "CLASS", "Actual color of polar bear fur", "Transparent", "1st");
        add(out, "12/10", "CLASS", "What determines hair shape", "The cross-section", "2nd");
        add(out, "12/17", "CLASS", "Meaning of compassion phrase", "Compassion makes you look better", "3rd");
        add(out, "12/21", "CLASS", "Cleopatra’s number", "VII", "3rd");
        add(out, "1/10", "CLASS", "Kagami mochi topping", "An orange", "1st");
        add(out, "1/14", "CLASS", "Meaning of toso", "Bury the demons", "2nd");
        add(out, "1/19", "CLASS", "Thai/Vietnamese zodiac animal replacing rabbit", "Cat", "3rd");
        add(out, "1/25", "CLASS", "Color of European spring snow", "Red", "1st");
        add(out, "1/30", "CLASS", "Unit after terabyte", "Petabyte", "3rd");
        add(out, "2/1", "CLASS", "Original pyramid color", "White", "2nd");
        add(out, "2/6", "EXAM", "Q1 · Second half of “alphabet”", "Beta", "2nd");
        add(out, "2/6", "EXAM", "Q2 · Evidence about pyramid laborers", "Attendance logs", "1st");
        add(out, "2/7", "EXAM", "Q1 · Meaning of toso", "Toso", "4th");
        add(out, "2/7", "EXAM", "Q2 · Medical term for brain freeze", "Sphenopalatine ganglioneuralgia", "3rd");
        add(out, "2/8", "EXAM", "Q1 · Zodiac animal replacing cat", "Rabbit", "2nd");
        add(out, "2/8", "EXAM", "Q2 · First Jack-o’-lantern vegetable", "Turnips", "1st");
        add(out, "2/9", "EXAM", "Q1 · Original pyramid color", "White", "2nd");
        add(out, "2/9", "EXAM", "Q2 · Material turning European snow red", "The Sahara Desert sand", "2nd");
        return out;
    }

    private static void add(List<Entry> out, String date, String kind, String cue, String answer, String choice) {
        out.add(new Entry(date, kind, cue, answer, choice));
    }
}
