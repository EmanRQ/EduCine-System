import java.text.DecimalFormat;

public class WaitListQueue {
    private String customerName;
    private String movieTitle;
    private int snackQty;
    private double extraFee;

    // normal constructor
    public WaitListQueue(String customerName, String movieTitle, int snackQty, double extraFee) {
        this.customerName = customerName;
        this.movieTitle = movieTitle;
        this.snackQty = snackQty;
        this.extraFee = extraFee;
    }

    // accessors
    public String getCustomerName() { 
        return this.customerName; 
    }
    
    public String getMovieTitle() { 
        return this.movieTitle; 
    }
    
    public int getSnackQty() { 
        return this.snackQty; 
    }
    
    public double getExtraFee() { 
        return this.extraFee; 
    }

    // mutators
    public void setCustomerName(String customerName) { 
        this.customerName = customerName; 
    }
    
    public void setMovieTitle(String movieTitle) { 
        this.movieTitle = movieTitle; 
    }
    
    public void setSnackQty(int snackQty) { 
        this.snackQty = snackQty; 
    }
    
    public void setExtraFee(double extraFee) { 
        this.extraFee = extraFee; 
    }

    // processor method: estimated wait time (in seconds) based on snack count
    public int calculateWaitSeconds() {
        if (this.snackQty <= 0) {
            return 0;
        } else if (this.snackQty == 1) {
            return 4;
        } else {
            return 10;
        }
    }

    // toString printer
    public String toString() {
        DecimalFormat df = new DecimalFormat("#,##0.00");
        return "\n\tCustomer    : " + this.customerName +
               "\n\tMovie       : " + this.movieTitle +
               "\n\tSnack Qty   : " + this.snackQty +
               "\n\tEst. Wait   : " + calculateWaitSeconds() + "s" +
               "\n\tExtra Fee   : RM " + df.format(this.extraFee);
    }
}