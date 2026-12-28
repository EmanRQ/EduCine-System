/**
 * Manages the snack waiting list queue using the custom Queue ADT.
 * Every snack order is queued as a WaitListQueue entry and served in FIFO order:
 * only the front waiting order's SnackWaitTimer runs at a time, and the next
 * order's timer starts when the previous one becomes ready.
 * Completed orders are collected using dequeue() through collectReadyOrder().
 *
 * @author (Nabil, Ahmad Adam, Rafiq, Eman)
 * @version (28/12/2026)
 */
public class WaitListManager {
    private Queue<WaitListQueue> waitlistQueue;
    private ArrayList<WaitListQueue> orderList;
    private ArrayList<SnackWaitTimer> timerList;
    private int totalWaitlisted;
    private int orderCounter;

    // normal constructor
    public WaitListManager() {
        this.waitlistQueue = new Queue<>();
        this.orderList = new ArrayList<>();
        this.timerList = new ArrayList<>();
        this.totalWaitlisted = 0;
        this.orderCounter = 0;
    }

    // add a new snack order to the back of the waiting list
    public WaitListQueue addToWaitlist(String customerName, String movieTitle, int snackQty, double extraFee) {
        WaitListQueue entry = new WaitListQueue(customerName, movieTitle, snackQty, extraFee);
        this.waitlistQueue.enqueue(entry);
        this.orderList.add(entry);
        this.totalWaitlisted++;
        this.orderCounter++;

        SnackWaitTimer timer = new SnackWaitTimer(entry, this);
        this.timerList.add(timer);

        int waitSeconds = entry.calculateWaitSeconds();
        System.out.println("\n--- SNACK ORDER PLACED ---");
        System.out.println("Order No: " + this.orderCounter);
        System.out.println("Customer: " + customerName);
        System.out.println("Movie: " + movieTitle);
        System.out.println("Snack Quantity: " + snackQty);
        System.out.println("Snack Total: RM " + extraFee);
        System.out.println("Estimated wait time: " + waitSeconds + "s");
        if (this.orderList.size() > 1) {
            System.out.println("Your order is waiting in the queue behind " + (this.orderList.size() - 1) + " earlier order(s).");
        } else {
            System.out.println("Your order is now being prepared...");
        }
        System.out.println("Check the Snack Waiting List for live countdown status.");

        // start timer only if no other order is currently being prepared
        this.startNextOrderTimer();

        return entry;
    }

    // start the next not-yet-started timer in FIFO order if none is running
    public void startNextOrderTimer() {
        for (int i = 0; i < this.timerList.size(); i++) {
            if (this.timerList.get(i).isRunning()) {
                return;
            }
        }
        for (int i = 0; i < this.timerList.size(); i++) {
            SnackWaitTimer timer = this.timerList.get(i);
            if (!timer.isStarted() && !timer.isDone()) {
                timer.start();
                return;
            }
        }
    }

    // called by SnackWaitTimer when an order finishes its countdown
    public void onOrderFinished(SnackWaitTimer finishedTimer) {
        for (int i = 0; i < this.timerList.size(); i++) {
            SnackWaitTimer timer = this.timerList.get(i);
            if (timer != finishedTimer && !timer.isStarted() && !timer.isDone()) {
                timer.start();
                return;
            }
        }
    }

    // collect (dequeue) the front order only when it is ready
    // returns null if waiting list is empty or front order is still preparing
    public WaitListQueue collectReadyOrder() {
        if (this.waitlistQueue.isEmpty() || this.timerList.size() == 0) {
            return null;
        }

        SnackWaitTimer frontTimer = this.timerList.get(0);
        if (!frontTimer.isDone()) {
            return null;
        }

        WaitListQueue entry = this.waitlistQueue.dequeue();
        this.timerList.remove(0);
        this.orderList.remove(0);
        this.totalWaitlisted--;
        return entry;
    }

    // remove and return the first order in the waiting list queue immediately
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

        this.startNextOrderTimer();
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
                } else if (timer.isRunning()) {
                    status = "PREPARING (" + timer.getSecondsLeft() + "s left)";
                } else {
                    status = "WAITING (in queue)";
                }

                String position = "";
                if (i == 0) {
                    position = " [FRONT]";
                }

                System.out.println("Order No: " + (i + 1) + position);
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

    // clear the waiting list and stop all timers (used for reset demo data)
    public void clearAll() {
        this.stopAllTimers();
        this.waitlistQueue = new Queue<>();
        this.orderList = new ArrayList<>();
        this.timerList = new ArrayList<>();
        this.totalWaitlisted = 0;
        this.orderCounter = 0;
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
