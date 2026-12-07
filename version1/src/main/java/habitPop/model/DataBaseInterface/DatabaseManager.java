package habitPop.model.DataBaseInterface;

import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import habitPop.model.DayStatus;
import habitPop.model.Habit;
import habitPop.model.Tab;

public class DatabaseManager {


    private final HabitDatabase habitDatabase;
    private final ScheduleDatabase scheduleDatabase;
    private final TabDatabase tabDatabase;
    private final HistoryDatabase historyDatabase;

    public DatabaseManager() {

        DatabaseInitializer.initialize();

        habitDatabase = new HabitDatabase();
        scheduleDatabase = new ScheduleDatabase();
        tabDatabase = new TabDatabase();
        historyDatabase = new HistoryDatabase();
    }

    public Map<String, List<Habit>> getHabitsGroupedByLocation() {
    return tabDatabase.getHabitsGroupedByLocation();
    }

// ------------- Habit ----------------------

    public boolean addHabit(Habit habit) {

        // 1. Insert basic habit
        int habitId = habitDatabase.insertHabit(habit);

        if (habitId == -1) {
            return false;
        }

        // Store generated database ID in the object
        habit.setId(habitId);

        // 2. Insert schedule
        boolean scheduleSuccess = scheduleDatabase.insertSchedule(habit.getTimesOfWeek(),habitId);

        if (!scheduleSuccess) { return false; }

        return true;
    }

    public boolean addHabitAndLocation(Habit habit, String location) {
        if (habit == null) {
            return false;
        }

        // Add habit + its schedule
        boolean habitSuccess = addHabit(habit);

        if (!habitSuccess) {
            return false;
        }

        if (location == null || location.isBlank()) {
            return true;
        }

        return addTabName(location, habit);
    }

    public Habit getHabit(int id) {

        // Basic habit information
        Habit habit = habitDatabase.getHabit(id);

        if (habit == null) {
            return null;
        }


        // Load its schedule
        Map<DayOfWeek, List<LocalTime>> schedule = scheduleDatabase.getSchedule(id);


        /*
         * Depending on your Habit class,
         * you need some way to put this schedule
         * into the Habit object.
         *
         * Example idea:
         *
         * habit.setTimesOfWeek(schedule);
         *
         * OR loop through it and call whatever
         * schedule methods your Habit class has.
         */


        return habit;
    }


    // ---------------------------------------------------------
    // GET ALL HABITS
    // ---------------------------------------------------------

    public List<Habit> getHabits() {

        return habitDatabase.getHabits();
    }




    // ---------------------------------------------------------
    // UPDATE HABIT
    // ---------------------------------------------------------

    public boolean updateHabit(Habit habit) {

        if (habit.getId() == -1) {
            return false;
        }


        // Update basic information
        boolean habitSuccess = habitDatabase.updateHabit(habit.getId(), habit);

        if (!habitSuccess) {
            return false;
        }

        // Update schedule
        boolean scheduleSuccess = scheduleDatabase.updateSchedule(habit.getId(), habit.getTimesOfWeek());

        if (!scheduleSuccess) {
            return false;
        }


        return true;
    }

    public boolean updateHabit(Habit habit, String tabName) {

        if (!updateHabit(habit)) {
            return false;
        }
        boolean tabUpdate = tabDatabase.updateHabitTab(habit.getId(), tabName);

        if (!tabUpdate){
            return false;
        }

        return true;
    }





    // ---------------------------------------------------------
    // DELETE HABIT
    // ---------------------------------------------------------

    public boolean deleteHabit(Habit habit) {

        if (habit == null) {
            return false;
        }

        if (habit.getId() == -1) {
            return false;
        }

        int habitId =
                habit.getId();


        /*
         * Delete related data first.
         *
         * Eventually SQLite ON DELETE CASCADE
         * could do some of this automatically.
         */


        // Delete history
        historyDatabase.deleteHabitHistory(
                habitId
        );


        // Delete schedule
        scheduleDatabase.deleteSchedule(
                habitId
        );

        tabDatabase.removeHabitFromAllTabs(habitId);



        // Finally delete the actual habit
        return habitDatabase.deleteHabit(
                habitId
        );
    }


    // =========================================================
    // SCHEDULE
    // =========================================================

    public Map<DayOfWeek, List<LocalTime>>
    getHabitSchedule(int habitId) {

        return scheduleDatabase.getSchedule(
                habitId
        );
    }


    public boolean updateHabitSchedule(
            Habit habit) {

        if (habit == null ||
                habit.getId() == -1) {

            return false;
        }

        return scheduleDatabase.updateSchedule(
                habit.getId(),
                habit.getTimesOfWeek()
        );
    }


    // =========================================================
    // TAB
    // =========================================================

    public String getTabName(Habit habit) {

        if (habit == null || habit.getId() == -1) {
            return "No Location";
        }
        return tabDatabase.getTabName(habit.getId());
    }

    public boolean addTabName(String name, Habit habit) {

        if (name == null || name.isBlank() || habit == null) {
            return false;
        }

        List<Habit> habits = List.of(habit);
        Tab temp = new Tab(name, habits);

        int tabId = addTab(temp);
        return tabId != -1;
    }

    public int addTab(Tab tab) {

        if (tab == null) {
            return -1;
        }

        int tabId = tabDatabase.insertTab(tab);

        if (tabId == -1) {
            return -1;
        }

        boolean success = tabDatabase.insertHabitTabs(tab);

        if (!success) {
            return -1;
        }

        return tabId;
    }


    public boolean updateTab(Tab tab) {

        if (tab == null) {
            return false;
        }

        /*
         * This assumes Tab now stores its DB ID.
         *
         * If your Tab class doesn't yet,
         * you should add that just like Habit.
         */

return false;
       // return tabDatabase.updateTab(
         //       tab
        //);
    }


    public boolean deleteTab(Tab tab) {

        if (tab == null) {
            return false;
        }

        return tabDatabase.deleteTab(
                tab
        );
    }


    // =========================================================
    // HISTORY
    // =========================================================

    public boolean addHistory(
            Habit habit,
            List<DayStatus> history) {

        if (habit == null ||
                habit.getId() == -1) {

            return false;
        }

        return historyDatabase.insertHistory(
                history,
                habit.getId()
        );
    }


    // ---------------------------------------------------------
    // ADD ONE DAY OF HISTORY
    // ---------------------------------------------------------

    public boolean addHistoryDay(
            Habit habit,
            DayStatus day) {

        if (habit == null ||
                day == null ||
                habit.getId() == -1) {

            return false;
        }

        return historyDatabase.addDayHabitHistory(
                habit.getId(),
                day
        );
    }


    // ---------------------------------------------------------
    // GET HISTORY
    // ---------------------------------------------------------

    public List<DayStatus> getHabitHistory(Habit habit) {
        if (habit == null || habit.getId() == -1) {
            return new ArrayList<>();
        }

        try {
            return historyDatabase.getHabitHistory(habit.getId());
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public List<Habit> getAllHabitsWithHistory() {
        List<Habit> habits = habitDatabase.getHabits();
        for (Habit habit : habits) {
            Map<DayOfWeek, List<LocalTime>> schedule =
            scheduleDatabase.getSchedule(habit.getId());
            habit.getTimesOfWeek().putAll(schedule);
            List<DayStatus> history = getHabitHistory(habit);
            habit.addPreviousHistory(history);
        }
    return habits;
    }

    // ---------------------------------------------------------
    // GET ONE HISTORY DAY
    // ---------------------------------------------------------

    public DayStatus getHabitHistoryDay(
            Habit habit,
            LocalDate date) {

        if (habit == null ||
                date == null ||
                habit.getId() == -1) {

            return null;
        }

        return null;
     //   return historyDatabase.getHabitHistoryDay(
       //         habit.getId(),
         //       date
        //);
    }



    public boolean updateHabitHistoryDay(Habit habit, DayStatus day) {

        if (habit == null || day == null || habit.getId() == -1) {
            return false;
        }
        return false;
        //return historyDatabase.updateHabitHistoryDay(habit.getId(), day);
    }

    public boolean deleteHistoryDay(Habit habit, LocalDate date) {

        if (habit == null || date == null || habit.getId() == -1) {
            return false;
        }
        return true;
}
    public static void main(String[] args) {
        // this will use to test db

        DatabaseInitializer.initialize();


    }


    public void CompleteHistoryTime() {


    }

    public boolean saveHabitCompletion(
            Habit habit,
            LocalDate date,
            LocalTime time,
            boolean completed) {

        if (habit == null || date == null || habit.getId() == -1) {
            return false;
        }

        List<LocalTime> scheduledTimes =
                habit.getTimesOfWeek().get(date.getDayOfWeek());

        if (scheduledTimes == null ||
                !scheduledTimes.contains(time)) {
            return false;
        }

        // Save completion to SQLite
        boolean saved = historyDatabase.saveCompletion(
                habit.getId(),
                date,
                time,
                completed
        );

        if (!saved) {
            return false;
        }

        // Update completion in memory
        DayStatus dayStatus = habit.getDay(date);

        if (dayStatus == null) {

            dayStatus = new DayStatus(date, scheduledTimes);

            habit.getHistory().add(dayStatus);
        }

        dayStatus.updateOrAdd(time, completed);

        return true;
    }


    public String getLocationForHabit(Habit habit) {
        return ""; // need to implement
    }
}
