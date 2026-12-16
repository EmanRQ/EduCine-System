/**
 * Manages the snack waiting list queue using the custom Queue ADT.
 * Every snack order is queued as a WaitListQueue entry and starts a
 * SnackWaitTimer countdown (like a fast-food order waiting list).
 * Keeps all waitlist logic in one class so other mains only need
 * small hookups for adding and viewing waitlisted orders.
 *
 * @author (Nabil, Ahmad Adam, Rafiq, Eman)
 * @version (16/12/2026)
 */
public class WaitListManager {
    private Queue<WaitListQueue> waitlistQueue;
    private java.util.ArrayList<WaitListQueue> orderList;
    private java.util.ArrayList<SnackWaitTimer> timerList;
    private int totalWaitlisted;
    private int orderCounter;

    // normal constructor
    public WaitListManager() {
        this.waitlistQueue = new Queue<>();
        this.orderList = new java.util.ArrayList<>();
        this.timerList = new java.util.ArrayList<>();
        this.totalWaitlisted = 0;
        this.orderCounter = 0;
    }

    // add a new snack order to the back of the waiting list and start its timer
    public WaitListQueue addToWaitlist(String customerName, String movieTitle, int snackQty, double extraFee) {
        WaitListQueue entry = new WaitListQueue(customerName, movieTitle, snackQty, extraFee);
        this.waitlistQueue.enqueue(entry);
        this.orderList.add(entry);
        this.totalWaitlisted++;
        this.orderCounter++;

        int waitSeconds = entry.calculateWaitSeconds();
        System.out.println("\n--- SNACK ORDER PLACED ---");
        System.out.println("Order No: " + this.orderCounter);
        System.out.println("Customer: " + customerName);
        System.out.println("Movie: " + movieTitle);
        System.out.println("Snack Quantity: " + snackQty);
        System.out.println("Snack Total: RM " + extraFee);
        System.out.println("Estimated wait time: " + waitSeconds + "s");
        System.out.println("Your order is in the waiting list. Please wait...");

        SnackWaitTimer timer = new SnackWaitTimer(entry);
        this.timerList.add(timer);
        timer.start();

        return entry;
    }

    // remove and return the first order in the waiting list queue (null if empty)
    public WaitListQueue promoteNext() {
        if (this.waitlistQueue.isEmpty()) {
            return null;
        }
        this.totalWaitlisted--;
        WaitListQueue entry = this.waitlistQueue.dequeue();

        for (int i = 0; i < this.orderList.size(); i++) {
            if (this.orderList.get(i) == entry) {
                SnackWaitTimer timer = this.timerList.get(i);
                timer.stop();
                this.orderList.remove(i);
                this.timerList.remove(i);
                break;
            }
        }

        return entry;
    }

    // display all snack orders with their live countdown status
    public void displayWaitlist() {
        System.out.println("\n--- CURRENT SNACK WAITING LIST ---");
        if (this.orderList.isEmpty()) {
            System.out.println("Snack waiting list is currently empty.");
        } else {
            System.out.println("Total orders in waiting list: " + this.orderList.size());
            for (int i = 0; i < this.orderList.size(); i++) {
                WaitListQueue entry = this.orderList.get(i);
                SnackWaitTimer timer = this.timerList.get(i);

                String status;
                if (timer.isDone()) {
                    status = "READY (collect your snack)";
                } else {
                    status = "PREPARING (" + timer.getSecondsLeft() + "s left)";
                }

                System.out.println("Order No: " + (i + 1));
                System.out.println("  Customer   : " + entry.getCustomerName());
                System.out.println("  Movie      : " + entry.getMovieTitle());
                System.out.println("  Snack Qty  : " + entry.getSnackQty());
                System.out.println("  Total      : RM " + entry.getExtraFee());
                System.out.println("  Status     : " + status);
            }
        }
    }

    // stop all running countdown timers (used when exiting the program)
    public void stopAllTimers() {
        for (int i = 0; i < this.timerList.size(); i++) {
            this.timerList.get(i).stop();
        }
    }

    // accessor
    public boolean isEmpty() {
        return this.waitlistQueue.isEmpty();
    }

    // accessor
    public int getTotalWaitlisted() {
        return this.totalWaitlisted;
    }
}
