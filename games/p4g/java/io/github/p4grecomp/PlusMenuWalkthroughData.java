package io.github.p4grecomp;

import java.util.ArrayList;
import java.util.List;

/**
 * Offline story-calendar walkthrough for Persona 4 Golden.
 *
 * Dates and progression checkpoints are cross-checked against the P4G calendar,
 * dungeon and ending references. Entries intentionally describe verified
 * milestones rather than inventing a fixed free-time/100% schedule.
 */
final class PlusMenuWalkthroughData {
    static final class Entry {
        final String date, category, title, detail, note;

        Entry(String date, String category, String title, String detail, String note) {
            this.date = date;
            this.category = category;
            this.title = title;
            this.detail = detail;
            this.note = note;
        }
    }

    private PlusMenuWalkthroughData() {}

    static List<Entry> route() {
        List<Entry> out = new ArrayList<>();

        add(out, "4/11–4/14", "STORY", "Arrive in Inaba",
                "Follow the introductory scenes, settle in with the Dojima family, attend the first days at Yasogami High, and follow the investigation toward the Midnight Channel. The first classroom question is on 4/14; use the CLASSROOM tab for its answer. On 4/14, enter the TV World and meet Teddie.",
                "The calendar has two main free-time slots on a normal school day: after school and evening. Story events can replace either slot.");

        add(out, "4/15", "STORY", "Twisted Shopping District and Yosuke's awakening",
                "Return to the TV World with Yosuke and explore the Twisted Shopping District. The tutorial culminates in the Shadow Yosuke fight and his Persona awakening. Chie joins the active team during the 4/17 Yukiko's Castle sequence.",
                "Shadow Yosuke is weak to Electricity. This is a short story tutorial, not one of the later rescue dungeons.");

        add(out, "4/17–4/29", "DUNGEON", "Yukiko's Castle · rescue Yukiko",
                "The first full rescue dungeon opens on 4/17. Explore the castle, defeat its floor guardians, reach the top, and rescue Yukiko before the prolonged-fog deadline.",
                "Community calendars commonly list 4/29 as the final day, but published guides do not agree on that date. Clear the castle early; do not plan around the last possible day.");

        add(out, "4/30–5/18", "STORY", "After the first rescue",
                "Continue the mandatory school and Golden Week events. Yukiko returns to the team later in the story. Use the open calendar for Social Links, social stats, books and quests; buy newly stocked books before they disappear.",
                "Once available, the optional Contrarian King rematch in Yukiko's Castle rewards a strong weapon for Yukiko.");

        add(out, "5/9–5/19", "CALENDAR", "May exams and next rescue",
                "Midterms run from 5/9 through 5/12. The Steamy Bathhouse opens on 5/19 after the story advances. The CLASSROOM tab contains the exam answers.",
                "Correct class and exam answers raise Knowledge. Keep an eye on the weather forecast while a rescue is active.");

        add(out, "5/19–6/4", "DUNGEON", "Steamy Bathhouse · rescue Kanji",
                "Climb the 11 bath floors and defeat Shadow Kanji on the top floor. The Daring Gigas encounter on bath 7 gives the Bathhouse Key needed to continue.",
                "The listed deadline is 6/4. A boss-ready level range is roughly 25–28.");

        add(out, "6/6–6/25", "STORY", "Kanji joins · Rise investigation",
                "Kanji joins after his rescue. Continue the investigation and mandatory events until Rise disappears on 6/24; Marukyu Striptease opens on 6/25.",
                "Kanji's Emperor Social Link can start on 6/9. Rise's Lovers link starts later, after her rescue.");

        add(out, "6/25–7/9", "DUNGEON", "Marukyu Striptease · rescue Rise",
                "Clear the 11-floor dungeon. The Amorous Snake is a mid-boss on floor 7. The final floor has two consecutive story fights: Shadow Rise followed by Shadow Teddie.",
                "7/9 is the commonly listed deadline, though the exact date is not consistently confirmed by editorial guides. Finish with a buffer; prepare for both fights.");

        add(out, "7/10–7/28", "CALENDAR", "Summer term and final exams",
                "Rise and Teddie join after the rescue. Final exams run from 7/19 through 7/23, with results on 7/25. The next major dungeon opens on 7/29.",
                "Use the CLASSROOM tab for each exam answer. Summer vacation changes which daytime activities are available.");

        add(out, "7/29–8/12", "DUNGEON", "Void Quest · pursue Mitsuo",
                "Enter the retro-game-themed Void Quest and work through its ten chapters to confront Shadow Mitsuo. Clear the dungeon before the fog deadline.",
                "The deadline is 8/12. Aim for around level 45 before the boss.");

        add(out, "8/13–9/15", "CALENDAR", "Summer vacation and school returns",
                "After the rescue, continue summer events, optional activities and Social Links. The summer festival is on 8/20. School resumes in September, and the next investigation points toward Naoto.",
                "Use the remaining free days for social stats, books, jobs, garden crops and quests. These activities are not mandatory story steps.");

        add(out, "9/16–10/5", "DUNGEON", "Secret Laboratory · rescue Naoto",
                "The Secret Laboratory becomes available on 9/16. Investigate the facility, descend to B9F, defeat Shadow Naoto and finish the rescue before the deadline.",
                "The deadline is 10/5. The boss-ready level range is roughly 50–55.");

        add(out, "10/6–10/31", "CALENDAR", "Naoto joins · October exams",
                "Naoto joins after the rescue. October midterms begin on 10/14, with results on 10/24. The calendar lists 10/31 as the last day to finish Nanako's Justice Social Link.",
                "The Fortune Social Link with Naoto becomes available on 10/21 if the required Knowledge and Courage ranks are met.");

        add(out, "11/1", "MISSABLE", "Adachi's Jester link checkpoint",
                "Adachi's Jester Social Link must reach rank 6 by this checkpoint to preserve its later progression.",
                "Do not leave this until after the Heaven rescue.");

        add(out, "11/6–11/20", "DUNGEON", "Heaven · rescue Nanako",
                "Heaven opens on 11/6. Reach the tenth floor and defeat the boss to rescue Nanako before the deadline. The Investigation Team's Social Links and several family links are unavailable while the rescue is unresolved.",
                "The deadline is 11/20. Clear it early to restore access to those characters.");

        add(out, "11/17", "MISSABLE", "Quest deadline cluster",
                "Complete quests 30, 35, 36, 43 and 52 before this date. These requests are among the important November missables.",
                "Check the quest list before advancing the story. Quest 53 may share this cutoff, so finish it too if it is active.");

        add(out, "11/28–12/8", "CALENDAR", "Final exams and December investigation",
                "Final exams begin on 11/28 and results arrive on 12/8. The story then moves into the decisive investigation sequence.",
                "The following entries contain major ending spoilers.");

        add(out, "12/3", "ENDING", "Hospital decision · stay on the true route",
                "When the group debates Namatame's fate, do not choose revenge or violence. In the seven-response discussion, pause the group, point out that key information is missing, focus on the person's real feelings, raise the unresolved concern, and calm everyone down. The first response can be any option.",
                "Choosing the wrong sequence can end the run early. This is a critical true-ending checkpoint.");

        add(out, "12/5", "ENDING", "Identify the culprit",
                "When asked who is most likely responsible, name Adachi. When asked whether to share the suspicion, tell your friends. Do not conceal the accusation.",
                "This keeps the main story on the route toward the true ending.");

        add(out, "12/8–12/22", "DUNGEON", "Magatsu Inaba and Magatsu Mandala",
                "Pursue the culprit into the TV World. Clear Magatsu Inaba and the connected Magatsu Mandala sections, break the barriers that block progression, and prepare for the consecutive final boss encounters.",
                "Aim to finish by 12/22. A level around 65 to enter and about 70 for the final fights is a useful target.");

        add(out, "By 12/22", "GOLDEN", "Max Marie's Aeon Social Link",
                "Reach rank 10 with Marie before completing Magatsu Inaba. This unlocks the Golden-only Hollow Forest sequence later in February.",
                "Guides disagree on the absolute last day. Rank 10 by 12/22 is the conservative date that satisfies the published recommendations.");

        add(out, "1/10–2/5", "OPTIONAL", "Third-tier Persona awakenings",
                "During the winter window, visit party members whose Social Links are maxed to trigger their third-tier Persona events when available.",
                "This is optional character content, not required to finish the main story.");

        add(out, "1/23", "OPTIONAL", "Final side quest becomes available",
                "Quest 69, A Student Should Study, becomes available. Pick it up and complete it while the remaining school calendar allows.",
                "Do not leave late-year quests until the last minute.");

        add(out, "2/10–2/12", "GOLDEN", "Ski trip and Marie's disappearance",
                "The ski trip begins on 2/10. Marie goes missing during the trip on 2/12, setting up the Golden-only rescue.",
                "The Hollow Forest only opens on the following day.");

        add(out, "2/13", "GOLDEN", "Hollow Forest · one-day rescue",
                "If Marie's Aeon link is maxed, enter the Hollow Forest and clear all ten floors on this date. The route includes mid-bosses on floors 4 and 7, then two consecutive boss fights on floor 10.",
                "Armor and items are removed on entry, and every character who acts in battle loses half their SP afterward. Carry the run with efficient physical damage, elemental coverage and careful SP use.");

        add(out, "2/14–3/19", "STORY", "Valentine's Day and final time skip",
                "After Valentine's Day, the calendar skips forward to 3/19. Complete the remaining mandatory events and prepare for the final day.",
                "The Golden route requires the Hollow Forest rescue as well as the true-ending choices.");

        add(out, "3/20", "ENDING", "True ending · unlock the final dungeon",
                "Before leaving Inaba, speak to the people whose Social Links you maxed. When prompted to go home, choose to stay. Return to Junes, inspect the elevator, keep refusing to leave, and follow the 'not finished' prompts. Speak with Dojima and Nanako at the riverbank, visit the Velvet Room, then question the gas-station attendant in the Shopping District until the final lead is revealed.",
                "Enter the Midnight Channel only after preparing your party and equipment. Clear Yomotsu Hirasaka and defeat the final boss for the true ending. Completing Hollow Forest also adds the Golden epilogue.");

        return out;
    }

    private static void add(List<Entry> out, String date, String category, String title,
                            String detail, String note) {
        out.add(new Entry(date, category, title, detail, note));
    }
}
