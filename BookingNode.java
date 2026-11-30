public class BookingNode {
    String bookingID;
    String customerName;
    String movieTitle;
    int tickets;
    String ticketSeat;
    double donationAmount;
    double totalPaid;

    public BookingNode(String bookingID, String customerName, String movieTitle, int tickets,String ticketSeat, double donationAmount, double totalPaid) {
        this.bookingID = bookingID;
        this.customerName = customerName;
        this.movieTitle = movieTitle;
        this.tickets = tickets;
        this.ticketSeat = ticketSeat;
        this.donationAmount = donationAmount;
        this.totalPaid = totalPaid;
    }

    public String toString() {
        return "ID: " + bookingID + "\n| Name: " + customerName + "\n| Movie: " + movieTitle + "\n| Tickets: " + tickets + "\n| Tickets Seats: " + ticketSeat + "\n| Total: RM " + totalPaid;
    }
}