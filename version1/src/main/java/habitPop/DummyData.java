package habitPop;

import habitPop.model.DataBaseInterface.DatabaseConnection;
import habitPop.model.DataBaseInterface.DatabaseManager;
import habitPop.model.Habit;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class DummyData {

    public static void main(String[] args) {

        DatabaseManager databaseManager =
                new DatabaseManager();


        // ==================================================
        // HABIT 1 - WORKOUT
        // ==================================================

        Map<DayOfWeek, List<LocalTime>> workoutSchedule =
                emptySchedule();

        workoutSchedule.get(DayOfWeek.MONDAY)
                .add(LocalTime.of(8, 0));

        workoutSchedule.get(DayOfWeek.WEDNESDAY)
                .add(LocalTime.of(8, 0));

        workoutSchedule.get(DayOfWeek.FRIDAY)
                .add(LocalTime.of(16, 30));


        Habit workout = new Habit(
                "Workout",
                "Stay active and exercise regularly",
                3,
                workoutSchedule
        );

        databaseManager.addHabitAndLocation(
                workout,
                "Gym"
        );


        // ==================================================
        // HABIT 2 - STUDY
        // ==================================================

        Map<DayOfWeek, List<LocalTime>> studySchedule =
                emptySchedule();

        studySchedule.get(DayOfWeek.MONDAY)
                .add(LocalTime.of(10, 0));

        studySchedule.get(DayOfWeek.MONDAY)
                .add(LocalTime.of(18, 0));

        studySchedule.get(DayOfWeek.TUESDAY)
                .add(LocalTime.of(14, 0));

        studySchedule.get(DayOfWeek.THURSDAY)
                .add(LocalTime.of(15, 30));


        Habit study = new Habit(
                "Study",
                "Study CS and math coursework",
                3,
                studySchedule
        );

        databaseManager.addHabitAndLocation(
                study,
                "School"
        );


        // ==================================================
        // HABIT 3 - DRINK WATER
        // ==================================================

        Map<DayOfWeek, List<LocalTime>> waterSchedule =
                emptySchedule();

        for (DayOfWeek day : DayOfWeek.values()) {

            waterSchedule.get(day)
                    .add(LocalTime.of(9, 0));

            waterSchedule.get(day)
                    .add(LocalTime.of(13, 0));

            waterSchedule.get(day)
                    .add(LocalTime.of(18, 0));
        }


        Habit water = new Habit(
                "Drink Water",
                "Stay hydrated during the day",
                2,
                waterSchedule
        );

        databaseManager.addHabitAndLocation(
                water,
                "Home"
        );


        // ==================================================
        // HABIT 4 - READ
        // ==================================================

        Map<DayOfWeek, List<LocalTime>> readingSchedule =
                emptySchedule();

        readingSchedule.get(DayOfWeek.TUESDAY)
                .add(LocalTime.of(20, 0));

        readingSchedule.get(DayOfWeek.THURSDAY)
                .add(LocalTime.of(20, 0));

        readingSchedule.get(DayOfWeek.SATURDAY)
                .add(LocalTime.of(21, 0));


        Habit reading = new Habit(
                "Read",
                "Read instead of scrolling",
                1,
                readingSchedule
        );

        databaseManager.addHabitAndLocation(
                reading,
                "Home"
        );


        // ==================================================
        // ONE YEAR OF HISTORY
        // ==================================================

        LocalDate today =
                LocalDate.now();


        // ---------------- WORKOUT ----------------

        for (int i = 1; i <= 365; i++) {

            LocalDate date =
                    today.minusDays(i);

            switch (date.getDayOfWeek()) {

                case MONDAY, WEDNESDAY -> {

                    addHistory(
                            workout,
                            date,
                            LocalTime.of(8, 0),
                            i % 3 != 0
                    );
                }

                case FRIDAY -> {

                    addHistory(
                            workout,
                            date,
                            LocalTime.of(16, 30),
                            i % 4 != 0
                    );
                }
            }
        }


        // ---------------- STUDY ----------------

        for (int i = 1; i <= 365; i++) {

            LocalDate date =
                    today.minusDays(i);

            switch (date.getDayOfWeek()) {

                case MONDAY -> {

                    addHistory(
                            study,
                            date,
                            LocalTime.of(10, 0),
                            i % 2 == 0
                    );

                    addHistory(
                            study,
                            date,
                            LocalTime.of(18, 0),
                            i % 3 != 0
                    );
                }

                case TUESDAY -> {

                    addHistory(
                            study,
                            date,
                            LocalTime.of(14, 0),
                            i % 4 != 0
                    );
                }

                case THURSDAY -> {

                    addHistory(
                            study,
                            date,
                            LocalTime.of(15, 30),
                            i % 5 != 0
                    );
                }
            }
        }


        // ---------------- DRINK WATER ----------------

        for (int i = 1; i <= 365; i++) {

            LocalDate date =
                    today.minusDays(i);

            addHistory(
                    water,
                    date,
                    LocalTime.of(9, 0),
                    i % 2 == 0
            );

            addHistory(
                    water,
                    date,
                    LocalTime.of(13, 0),
                    i % 3 != 0
            );

            addHistory(
                    water,
                    date,
                    LocalTime.of(18, 0),
                    i % 4 != 0
            );
        }


        // ---------------- READING ----------------

        for (int i = 1; i <= 365; i++) {

            LocalDate date =
                    today.minusDays(i);

            switch (date.getDayOfWeek()) {

                case TUESDAY, THURSDAY -> {

                    addHistory(
                            reading,
                            date,
                            LocalTime.of(20, 0),
                            i % 3 != 0
                    );
                }

                case SATURDAY -> {

                    addHistory(
                            reading,
                            date,
                            LocalTime.of(21, 0),
                            i % 2 == 0
                    );
                }
            }
        }


        System.out.println(
                "Dummy database data created."
        );
    }


    // ==================================================
    // CREATE EMPTY WEEK
    // ==================================================

    private static Map<DayOfWeek, List<LocalTime>>
    emptySchedule() {

        Map<DayOfWeek, List<LocalTime>> schedule =
                new EnumMap<>(
                        DayOfWeek.class
                );

        for (DayOfWeek day :
                DayOfWeek.values()) {

            schedule.put(
                    day,
                    new ArrayList<>()
            );
        }

        return schedule;
    }


    // ==================================================
    // INSERT HISTORY INTO SQLITE
    // ==================================================

    private static void addHistory(
            Habit habit,
            LocalDate date,
            LocalTime time,
            boolean completed) {

        String sql =
                """
                INSERT INTO history
                (
                    habit_id,
                    date,
                    time,
                    completed
                )
                VALUES (?, ?, ?, ?)
                """;

        try (
                Connection connection =
                        DatabaseConnection.connectToDB();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    habit.getId()
            );

            statement.setString(
                    2,
                    date.toString()
            );

            statement.setString(
                    3,
                    time.toString()
            );

            statement.setInt(
                    4,
                    completed ? 1 : 0
            );

            statement.executeUpdate();


            System.out.println(
                    habit.getName()
                            + " | "
                            + date
                            + " | "
                            + time
                            + " | "
                            + completed
            );

        }
        catch (SQLException e) {

            e.printStackTrace();
        }
    }
}