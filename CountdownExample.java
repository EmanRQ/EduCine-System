import java.util.Timer;
import java.util.TimerTask;

public class CountdownExample {
    private Timer timer;
    private int count = 10;

    public void startCountdown() {
        timer = new Timer();
        
        TimerTask task = new TimerTask() {
            @Override
            public void run() {
                if (count > 0) {
                    System.out.println("Count: " + count);
                    count--;
                } else {
                    System.out.println("Time's up!");
                    timer.cancel(); // Stop the timer
                }
            }
        };

        // Execute immediately (0 delay), repeat every 1000ms (1 second)
        timer.scheduleAtFixedRate(task, 0, 1000);
    }
}
