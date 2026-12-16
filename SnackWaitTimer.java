import java.util.Timer;
import java.util.TimerTask;

/**
 * Countdown timer for one snack order in the waiting list.
 * Waits according to WaitListQueue.calculateWaitSeconds() and marks the order
 * as ready when the countdown reaches zero (like a fast-food order number).
 * Uses java.util.Timer like CountdownExample.
 *
 * @author (Nabil, Ahmad Adam, Rafiq, Eman)
 * @version (16/12/2026)
 */
public class SnackWaitTimer {
    private WaitListQueue order;
    private int secondsLeft;
    private boolean done;
    private Timer timer;

    // normal constructor
    public SnackWaitTimer(WaitListQueue order) {
        this.order = order;
        this.secondsLeft = order.calculateWaitSeconds();
        this.done = false;
    }

    // start the countdown in the background
    public void start() {
        if (this.secondsLeft <= 0) {
            this.done = true;
            System.out.println("\n[SNACK READY] " + this.order.getCustomerName() + "'s snack order is ready for collection!");
            return;
        }

        // daemon timer so the program can still exit even if an order is still waiting
        this.timer = new Timer(true);
        TimerTask task = new TimerTask() {
            public void run() {
                if (secondsLeft > 0) {
                    secondsLeft--;
                    if (secondsLeft == 0) {
                        done = true;
                        timer.cancel();
                        System.out.println("\n[SNACK READY] " + order.getCustomerName() + "'s snack order is ready for collection! (" + order.getSnackQty() + " snack(s), RM " + order.getExtraFee() + ")");
                    }
                }
            }
        };

        // first tick after 1 second, then every 1 second
        this.timer.scheduleAtFixedRate(task, 1000, 1000);
    }

    // stop the timer early
    public void stop() {
        if (this.timer != null) {
            this.timer.cancel();
        }
    }

    // accessor
    public int getSecondsLeft() {
        return this.secondsLeft;
    }

    // accessor
    public boolean isDone() {
        return this.done;
    }

    // accessor
    public WaitListQueue getOrder() {
        return this.order;
    }
}
