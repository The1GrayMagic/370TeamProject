package habitPop.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class UpcomingOccurrence {

    private final Habit habit;
    private final LocalDate date;
    private final LocalTime time;


    public UpcomingOccurrence(Habit habit, LocalDate date, LocalTime time) {
        this.habit = habit;
        this.date = date;
        this.time = time;
    }

    public Habit getHabit() {
        return habit;
    }
    public LocalDate getDate() {
        return date;
    }
    public LocalTime getTime() { return time; }

    public boolean isAllDay() {
        return time == null;
    }

    public String getDisplayDateTime() {

        String day = date.format(
                DateTimeFormatter.ofPattern("EEE")
        );

        if (time == null) {
            return day + " All Day";
        }

        return day + " " +
                time.format(
                        DateTimeFormatter.ofPattern("h:mm a")
                );
    }


}