import java.util.*;
import java.util.regex.*;
import java.io.*;
import java.text.DecimalFormat;

/**
 * Educational Charity Movie Ticketing and Donation System (SDG 4 & SDG 1)
 *
 * @author (Nabil, Ahmad Adam, Rafiq, Eman)
 * @version (28/12/2026)
 */
public class EduCineSystem {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);

        // lists Movies and lists Snack
        Movie[] movieList = MovieLoader.loadMovies("movies.txt");
        Snack[] snackList = Snack.loadSnacks("snacks.txt");

        LinkedList<BookingNode> charityBookingList = new LinkedList<>();
        WaitListManager waitlistManager = new WaitListManager();

        loadBookingsFromFile(charityBookingList, "bookings.txt");
        CinemaHallFile.loadSeats(movieList, "CinemaHall.txt");
        restoreBookedSeats(movieList, charityBookingList);
        int bookingCounter = getNextBookingNumber(charityBookingList);

        System.out.println("WELCOME TO EDUCINE MOVIE CHARITY SYSTEM");
        System.out.print("Do you want to start? (Y/N): ");
        String start = in.next();

        if (!start.equalsIgnoreCase("Y")) {
            System.out.println("Thank you for using EduCine System!");
            return;
        }

        int choice = 0;
        do {
            // Main Menu
            System.out.println("\n========================================");
            System.out.println("1. Buy Ticket & Donate");
            System.out.println("2. View Seat Map");
            System.out.println("3. View Promotions & Announcements");
            System.out.println("4. View Snack Waiting List");
            System.out.println("5. Collect Ready Snack Order");
            System.out.println("6. Admin Interface");
            System.out.println("7. Exit");
            System.out.print("Enter Choice: ");
            choice = in.nextInt();

            if (choice == 1) {
                in.nextLine();
                bookingCounter = processTicketPurchase(in, movieList, snackList, charityBookingList, waitlistManager, bookingCounter);
            }

            if (choice == 2) {
                System.out.println("\n--- VIEW SEAT AVAILABILITY ---");
                displayActiveMovies(movieList);
                System.out.print("Select movie number: ");
                int choiceNum = in.nextInt();

                int selectedMovieIndex = getMovieIndex(movieList, choiceNum);
                if (selectedMovieIndex != -1) {
                    movieList[selectedMovieIndex].getHall().displayHall(movieList[selectedMovieIndex].getTitle());
                }
                else {
                    System.out.println("Invalid movie selection");
                }
            }

            if (choice == 3) {
                System.out.println("\n========================================");
                System.out.println("     EDUCINE PROMOTIONS & ANNOUNCEMENTS");
                System.out.println("========================================");
                System.out.println("1. [STUDENT SPECIAL] Get special ticket discounts if you are still called student (automatically applied during checkout)");
                //System.out.println("2. [BUY 1 FREE 1 WEEKEND] Buy any charity screening ticket on Sunday and get a free second ticket for a rural school student!");
                System.out.println("2. [OUR INITIATIVE] Every ticket purchase directly contributes to building digital libraries for underprivileged kids.");
                //System.out.println("4. [SNACK BAR] Add snacks to your order during checkout. Your snack order gets a countdown timer and appears in the snack waiting list (fast-food style)!");
                System.out.println("========================================");
            }

            if (choice == 4) {
                waitlistManager.displayWaitlist();
            }

            if (choice == 5) {
                WaitListQueue collectedOrder = waitlistManager.collectReadyOrder();
                if (collectedOrder != null) {
                    System.out.println("\n--- SNACK ORDER COLLECTED ---");
                    System.out.println("Customer: " + collectedOrder.getCustomerName());
                    System.out.println("Movie: " + collectedOrder.getMovieTitle());
                    System.out.println("Snack Quantity: " + collectedOrder.getSnackQty());
                    System.out.println("Total Paid: RM " + collectedOrder.getExtraFee());
                    System.out.println("Snack order collected, Enjoy your snack.");
                }
                else if (waitlistManager.isEmpty()) {
                    System.out.println("\nSnack waiting list is empty. No order to collect.");
                }
                else {
                    System.out.println("\nThe first order in the queue is not ready yet. Please be patience.");
                }
            }

            if (choice == 6) {
                bookingCounter = runAdminInterface(in, movieList, snackList, charityBookingList, waitlistManager, bookingCounter);
            }
        } while (choice != 7);

        waitlistManager.stopAllTimers();
        System.out.print("\nThank you for using EduCine System, Bye-Bye!!<3");
    }

    //TICKET PURCHASE
    public static int processTicketPurchase(Scanner in, Movie[] movieList, Snack[] snackList,
            LinkedList<BookingNode> charityBookingList, WaitListManager waitlistManager, int bookingCounter) {
        System.out.print("Enter Name: ");
        String name = in.nextLine();

        System.out.print("Enter IC: ");
        String ic = in.next();

        System.out.print("Are you a VIP Donor? (Y/N): ");
        String inputVIP = in.next();
        boolean vipStatus = inputVIP.equalsIgnoreCase("Y");

        Customer cust = makeCustomer(name, ic, vipStatus);
        if (cust == null) {
            System.out.println("Invalid IC number.");
            return bookingCounter;
        }

        System.out.println("\nWelcome, " + cust.getName() + "!");
        System.out.println("Category: " + cust.getCategory());

        System.out.println("\n--- Available Charity Screening Movies ---");
        displayActiveMovies(movieList);

        System.out.print("Select movie number: ");
        int choiceNum = in.nextInt();
        int selectedMovieIndex = getMovieIndex(movieList, choiceNum);

        if (selectedMovieIndex == -1) {
            System.out.println("Invalid movie selection");
            return bookingCounter;
        }

        Movie selectedMovie = movieList[selectedMovieIndex];

        System.out.print("Quantity of tickets: ");
        int qty = in.nextInt();
        if (qty <= 0) {
            System.out.println("Invalid ticket quantity");
            return bookingCounter;
        }

        System.out.print("Enter Additional Donation Amount for Education Fund (RM): ");
        double extraDonation = in.nextDouble();
        if (extraDonation < 0) {
            extraDonation = 0;
        }

        CinemaHall selectedHall = selectedMovie.getHall();

        // Seat booking
        String bookedSeats = "";
        for (int i = 1; i <= qty; i++) {
            selectedHall.displayHall(selectedMovie.getTitle());
            System.out.println("Booking seat " + i + " of " + qty);

            System.out.print("Enter row (A-E): ");
            char rowInput = in.next().toUpperCase().charAt(0);
            int r = rowInput - 'A';

            System.out.print("Enter column (1-8): ");
            int columnInput = in.nextInt();

            if (r >= 0 && r < 5 && columnInput >= 1 && columnInput <= 8) {
                if (!selectedHall.bookSeat(r + 1, columnInput)) {
                    System.out.println("Seat occupied!");
                    i--;
                }
                else {
                    CinemaHallFile.saveSeat(selectedMovie.getTitle(), rowInput, columnInput, "CinemaHall.txt");
                    if (bookedSeats.equals("")) {
                        bookedSeats = "(" + rowInput + "," + columnInput + ")";
                    }
                    else {
                        bookedSeats += ", (" + rowInput + "," + columnInput + ")";
                    }
                }
            }
            else {
                System.out.println("Invalid row or column, Please enter Row A-E and Column 1-8.");
                i--;
            }
        }

        // Snack ordering
        System.out.print("\nWould you like to add snacks? [Y/N]: ");
        char snackChoice = in.next().toUpperCase().charAt(0);
        double totalSnackPrice = 0;
        int totalSnackQty = 0;
        String orderedSnack = "None";

        if (snackChoice == 'Y') {
            orderedSnack = "";
            System.out.println("\n--- SNACK MENU ---");
            while (true) {
                displayActiveSnacks(snackList);
                System.out.print("Select snack number (0 to finish): ");
                int snackMenu = in.nextInt();
                if (snackMenu == 0) {
                    break;
                }

                int snackIndex = getSnackIndex(snackList, snackMenu);
                if (snackIndex != -1) {
                    System.out.print("Quantity: ");
                    int snackQty = in.nextInt();
                    if (snackQty > 0) {
                        double subTotal = snackList[snackIndex].getSnackPrice() * snackQty;
                        totalSnackPrice += subTotal;
                        totalSnackQty += snackQty;
                        String item = snackList[snackIndex].getSnackName() + " x" + snackQty + " (RM " + subTotal + ")";
                        if (orderedSnack.equals("")) {
                            orderedSnack = item;
                        }
                        else {
                            orderedSnack += ", " + item;
                        }
                    }
                    else {
                        System.out.println("Invalid snack quantity");
                    }
                }
                else {
                    System.out.println("Invalid snack choice");
                }
            }
            if (orderedSnack.equals("")) {
                orderedSnack = "None";
            }
        }

        // Calculation part
        double priceBeforeDiscount = selectedMovie.calculateTotal(qty);
        double finalPrice = priceBeforeDiscount - (cust.getDiscount() * qty) - (cust.getDiscountVIP() * qty);
        double discountTotal = priceBeforeDiscount - finalPrice;
        double tax = finalPrice * 0.06;

        // Round up the total, the round-up goes to charity
        double totalBeforeRoundUp = Math.round((finalPrice + tax + extraDonation + totalSnackPrice) * 100.0) / 100.0;
        double grandTotal = Math.ceil(totalBeforeRoundUp);
        double roundUp = Math.round((grandTotal - totalBeforeRoundUp) * 100.0) / 100.0;

        String bookingID = "B" + (bookingCounter++);

        BookingNode newBooking = new BookingNode(bookingID, name, selectedMovie.getTitle(), qty, bookedSeats, extraDonation, grandTotal, roundUp);
        charityBookingList.addLast(newBooking);

        // Receipt
        System.out.println("\n--- CHARITY RECEIPT ---");
        System.out.println("Booking ID: " + bookingID);
        System.out.println("Name: " + name);
        System.out.println("Category: " + cust.getCategory());
        System.out.println("Movie: " + selectedMovie.getTitle());
        System.out.println("Tickets: " + qty + " pcs");
        System.out.println("Tickets Seats: " + bookedSeats);
        System.out.println("Tickets Price: RM " + selectedMovie.getBasePrice());
        System.out.println("Snack: " + orderedSnack);
        System.out.println("Snack Total: RM " + totalSnackPrice);
        System.out.println("Discount: RM " + discountTotal);
        System.out.println("Tax (6%): RM " + tax);
        System.out.println("Extra Education Donation: RM " + extraDonation);
        System.out.printf("Total Before Round-Up: RM %.2f\n", totalBeforeRoundUp);
        System.out.printf("Charity Round-Up (to Charity Tabung): RM %.2f\n", roundUp);
        System.out.printf("Grand Total (Rounded Up): RM %.2f\n", grandTotal);

        saveBookingsToFile(charityBookingList, "bookings.txt");
        saveCustomerToFile(name, ic, vipStatus);
        saveSaleToFile(bookingID, name, selectedMovie.getTitle(), qty, bookedSeats, orderedSnack,
                       totalSnackPrice, discountTotal, tax, extraDonation, totalBeforeRoundUp, roundUp, grandTotal);

        if (totalSnackQty > 0) {
            waitlistManager.addToWaitlist(name, selectedMovie.getTitle(), totalSnackQty, totalSnackPrice);
        }

        return bookingCounter;
    }

    //admin interface
    public static int runAdminInterface(Scanner in, Movie[] movieList, Snack[] snackList,
            LinkedList<BookingNode> charityBookingList, WaitListManager waitlistManager, int bookingCounter) {
        //Username: admin
        //Password: admin
        System.out.print("Username: ");
        String username = in.next();
        System.out.print("Password: ");
        String password = in.next();

        if (!(username.equals("admin") && password.equals("admin"))) {
            System.out.println("Invalid admin credentials");
            return bookingCounter;
        }

        System.out.println("\n~Welcome Admin~");
        int adminChoice = 0;
        do {
            System.out.print("\n========================================");
            System.out.print("\n--- ADMIN MANAGEMENT INTERFACE ---");
            System.out.print("\n1. Read Daily Sales File");
            System.out.print("\n2. Movie Management");
            System.out.print("\n3. Read & Update Snacks Prices");
            System.out.print("\n4. View & Manage Charity Bookings");
            System.out.print("\n5. Charity Funds (Tabung & Collected Fund)");
            System.out.print("\n6. Reset Data");
            System.out.print("\n7. Exit Admin Menu");
            System.out.print("\nEnter Choice: ");
            adminChoice = in.nextInt();

            if (adminChoice == 1) {
                System.out.print("Enter Date (Example: Jun 23): ");
                in.nextLine();
                String date = in.nextLine();

                ReadSalesFile dailyReader = new ReadSalesFile();
                dailyReader.processFile(date);
            }
            else if (adminChoice == 2) {
                runMovieManagement(in, movieList);
            }
            else if (adminChoice == 3) {
                runSnackManagement(in, snackList);
            }
            else if (adminChoice == 4) {
                runBookingManagement(in, movieList, charityBookingList);
            }
            else if (adminChoice == 5) {
                runCharityFunds(in, charityBookingList);
            }
            else if (adminChoice == 6) {
                bookingCounter = resetDemoData(in, movieList, charityBookingList, waitlistManager, bookingCounter);
            }
        } while (adminChoice != 7);

        return bookingCounter;
    }

    public static void runMovieManagement(Scanner in, Movie[] movieList) {
        int adminMovieChoice = 0;
        do {
            System.out.println("\n--- MOVIE MANAGEMENT ---");
            System.out.println("1. Update Movie Price");
            System.out.println("2. Add New Movie");
            System.out.println("3. Remove Movie");
            System.out.println("4. Exit Movie Menu");
            System.out.print("Enter Choice: ");
            adminMovieChoice = in.nextInt();

            if (adminMovieChoice == 1) {
                System.out.println("******************");
                displayActiveMovies(movieList);
                System.out.print("Choose movie number to update: ");
                int movieNum = in.nextInt();
                int selectedMovieIndex = getMovieIndex(movieList, movieNum);

                if (selectedMovieIndex != -1) {
                    System.out.print("New Price: RM ");
                    double newPrice = in.nextDouble();
                    movieList[selectedMovieIndex].setBasePrice(newPrice);
                    MovieLoader.saveMovies(movieList, "movies.txt");
                    System.out.println("Movie Price Successfully Updated");
                }
                else {
                    System.out.println("Error, Invalid movie selection");
                }
            }
            else if (adminMovieChoice == 2) {
                int emptySlot = getFirstEmptyMovieSlot(movieList);
                if (emptySlot != -1) {
                    in.nextLine();
                    System.out.print("New Movie Title: ");
                    String newTitle = in.nextLine();
                    System.out.print("Base Ticket Price: RM ");
                    double newPrice = in.nextDouble();

                    movieList[emptySlot] = new Movie(newTitle, newPrice);
                    MovieLoader.saveMovies(movieList, "movies.txt");
                    System.out.println("New movie successfully added");
                }
                else {
                    System.out.println("Movie list is full!");
                }
            }
            else if (adminMovieChoice == 3) {
                System.out.println("\n--- DELETE MOVIE ---");
                displayActiveMovies(movieList);
                System.out.print("Choose movie number to delete: ");
                int choiceNum = in.nextInt();
                int targetIndex = getMovieIndex(movieList, choiceNum);

                if (targetIndex != -1) {
                    System.out.println("Movie '" + movieList[targetIndex].getTitle() + "' has been removed.");
                    movieList[targetIndex] = null;
                    MovieLoader.saveMovies(movieList, "movies.txt");
                    System.out.println("Movie list updated successfully!");
                }
                else {
                    System.out.println("Invalid selection!");
                }
            }
        } while (adminMovieChoice != 4);
    }

    public static void runSnackManagement(Scanner in, Snack[] snackList) {
        int adminSnackChoice = 0;
        do {
            System.out.println("\n--- SNACK MANAGEMENT ---");
            System.out.println("1. Update Snack Price");
            System.out.println("2. Add New Snack");
            System.out.println("3. Remove Snack");
            System.out.println("4. Exit Snack Menu");
            System.out.print("Enter Choice: ");
            adminSnackChoice = in.nextInt();

            if (adminSnackChoice == 1) {
                displayActiveSnacks(snackList);
                System.out.print("Choose Snack to update: ");
                int sNum = in.nextInt();
                int sIdx = getSnackIndex(snackList, sNum);

                if (sIdx != -1) {
                    System.out.print("New Price: RM ");
                    double newPrice = in.nextDouble();
                    snackList[sIdx] = new Snack(snackList[sIdx].getSnackName(), newPrice);
                    Snack.saveSnacks(snackList, "snacks.txt");
                    System.out.println("Price updated");
                }
                else {
                    System.out.println("Invalid selection");
                }
            }
            else if (adminSnackChoice == 2) {
                int emptySlot = getFirstEmptySnackSlot(snackList);
                if (emptySlot != -1) {
                    in.nextLine();
                    System.out.print("New Snack Name: ");
                    String newName = in.nextLine();
                    System.out.print("New Price: RM ");
                    double newPrice = in.nextDouble();

                    snackList[emptySlot] = new Snack(newName, newPrice);
                    Snack.saveSnacks(snackList, "snacks.txt");
                    System.out.println("Snack added");
                }
                else {
                    System.out.println("Snack list full");
                }
            }
            else if (adminSnackChoice == 3) {
                displayActiveSnacks(snackList);
                System.out.print("Choose Snack to remove: ");
                int sNum = in.nextInt();
                int sIdx = getSnackIndex(snackList, sNum);

                if (sIdx != -1) {
                    snackList[sIdx] = null;
                    Snack.saveSnacks(snackList, "snacks.txt");
                    System.out.println("Snack Removed Successfully");
                }
                else {
                    System.out.println("Invalid selection.");
                }
            }
        } while (adminSnackChoice != 4);
    }

    public static void runBookingManagement(Scanner in, Movie[] movieList, LinkedList<BookingNode> charityBookingList) {
        System.out.println("\n--- CHARITY BOOKING MANAGEMENT ---");
        System.out.println("1. Display All Bookings & Total Funds");
        System.out.println("2. Search Booking by Booking ID");
        System.out.println("3. Cancel First Booking");
        System.out.println("4. Cancel Booking by Booking ID");
        System.out.print("Enter choice: ");
        int manageOpt = in.nextInt();

        if (manageOpt == 1) {
            System.out.println("\n--- ALL CHARITY BOOKINGS ---");
            if (charityBookingList.isEmpty()) {
                System.out.println("No bookings recorded yet.");
            }
            else {
                double totalFunds = 0;
                BookingNode currentBooking = charityBookingList.getFirst();
                while (currentBooking != null) {
                    System.out.println(currentBooking);
                    System.out.println("-------------------------------------------");
                    totalFunds += currentBooking.totalPaid;
                    currentBooking = charityBookingList.getNext();
                }
                System.out.println("Total Educational Funds Raised: RM " + totalFunds);
            }
        }
        else if (manageOpt == 2) {
            System.out.print("Enter Booking ID to search (Example: B102): ");
            String searchId = in.next().trim();
            BookingNode found = findBookingById(charityBookingList, searchId);
            if (found != null) {
                System.out.println("\n--- BOOKING FOUND ---");
                System.out.println(found);
            }
            else {
                System.out.println("Booking ID '" + searchId + "' not found.");
            }
        }
        else if (manageOpt == 3) {
            BookingNode removed = charityBookingList.removeFirst();
            if (removed != null) {
                System.out.println("Successfully removed booking ID: " + removed.bookingID);

                releaseSeats(movieList, removed);
                System.out.println("Seats released: " + removed.ticketSeat + " (" + removed.movieTitle + ")");

                saveBookingsToFile(charityBookingList, "bookings.txt");
            }
            else {
                System.out.println("Booking list is empty.");
            }
        }
        else if (manageOpt == 4) {
            System.out.print("Enter Booking ID to cancel/remove (Example: B102): ");
            String cancelId = in.next().trim();
            BookingNode removed = removeBookingById(charityBookingList, cancelId);
            if (removed != null) {
                System.out.println("Successfully removed booking ID: " + removed.bookingID);
                System.out.println("Removed booking details:");
                System.out.println(removed);

                releaseSeats(movieList, removed);
                System.out.println("Seats released: " + removed.ticketSeat + " (" + removed.movieTitle + ")");

                saveBookingsToFile(charityBookingList, "bookings.txt");
            }
            else {
                System.out.println("Booking ID '" + cancelId + "' not found. Nothing removed.");
            }
        }
        else {
            System.out.println("Invalid choice!");
        }
    }

    // Search a booking by Booking ID using LinkedList traversal
    public static BookingNode findBookingById(LinkedList<BookingNode> list, String bookingId) {
        BookingNode current = list.getFirst();
        while (current != null) {
            if (current.bookingID.equalsIgnoreCase(bookingId)) {
                return current;
            }
            current = list.getNext();
        }
        return null;
    }

    // Remove a booking by chosen Booking ID using custom LinkedList operations
    public static BookingNode removeBookingById(LinkedList<BookingNode> list, String bookingId) {
        LinkedList<BookingNode> tempList = new LinkedList<>();
        BookingNode removed = null;
        BookingNode current = list.getFirst();

        while (current != null) {
            if (removed == null && current.bookingID.equalsIgnoreCase(bookingId)) {
                removed = current;
            }
            else {
                tempList.addLast(current);
            }
            current = list.getNext();
        }

        if (removed == null) {
            return null;
        }

        list.clear();
        BookingNode node = tempList.getFirst();
        while (node != null) {
            list.addLast(node);
            node = tempList.getNext();
        }
        return removed;
    }

    // charity funds
    public static void runCharityFunds(Scanner in, LinkedList<BookingNode> charityBookingList) {
        DecimalFormat df = new DecimalFormat("#,##0.00");
        int fundChoice = 0;
        do {
            System.out.println("\n--- CHARITY FUNDS ---");
            System.out.println("1. Charity Tabung (Round-Up Donations)");
            System.out.println("2. Charity Collected Fund (All Booking Payments)");
            System.out.println("3. Back");
            System.out.print("Enter Choice: ");
            fundChoice = in.nextInt();

            if (fundChoice == 1) {
                double totalTabung = 0;
                int roundUpBookings = 0;
                BookingNode current = charityBookingList.getFirst();
                while (current != null) {
                    totalTabung += current.roundUpAmount;
                    if (current.roundUpAmount > 0) {
                        roundUpBookings++;
                    }
                    current = charityBookingList.getNext();
                }

                System.out.println("\n--- CHARITY TABUNG (ROUND-UP) ---");
                System.out.println("Bookings with round-up: " + roundUpBookings);
                System.out.println("Total Charity Tabung collected: RM " + df.format(totalTabung));
            }
            else if (fundChoice == 2) {
                double totalCollected = 0;
                double totalDonations = 0;
                double totalRoundUp = 0;
                int totalBookings = 0;

                BookingNode current = charityBookingList.getFirst();
                while (current != null) {
                    totalCollected += current.totalPaid;
                    totalDonations += current.donationAmount;
                    totalRoundUp += current.roundUpAmount;
                    totalBookings++;
                    current = charityBookingList.getNext();
                }

                System.out.println("\n--- CHARITY COLLECTED FUND ---");
                System.out.println("Total bookings: " + totalBookings);
                System.out.println("Extra education donations: RM " + df.format(totalDonations));
                System.out.println("Charity Tabung round-up: RM " + df.format(totalRoundUp));
                System.out.println("Total Charity Collected Fund: RM " + df.format(totalCollected));
            }
        } while (fundChoice != 3);
    }

    // reset data
    public static int resetDemoData(Scanner in, Movie[] movieList, LinkedList<BookingNode> charityBookingList,
            WaitListManager waitlistManager, int currentCounter) {
        System.out.print("Reset data? This will clears all seats, bookings, bookings.txt, CinemaHall.txt and the snack waiting list. (Y/N): ");
        String confirm = in.next();

        if (!confirm.equalsIgnoreCase("Y")) {
            System.out.println("Reset cancelled.");
            return currentCounter;
        }

        for (int i = 0; i < movieList.length; i++) {
            if (movieList[i] != null) {
                movieList[i].getHall().resetHall();
            }
        }
        CinemaHallFile.clearSeats("CinemaHall.txt");

        charityBookingList.clear();
        saveBookingsToFile(charityBookingList, "bookings.txt");
        waitlistManager.clearAll();

        System.out.println("Data reset complete.");
        //return 101 as bookID start B101
        return 101;
    }

    //customer type
    public static Customer makeCustomer(String name, String ic, boolean vipStatus) {
        try {
            int birthYear = Integer.parseInt(ic.substring(0, 2));
            if (birthYear <= 26) {
                birthYear += 2000;
            }
            else {
                birthYear += 1900;
            }
            int age = 2026 - birthYear;

            if (age <= 21) {
                return new StudentCustomer(name, ic, vipStatus);
            }
            else if (age >= 60) {
                return new SeniorCustomer(name, ic, vipStatus);
            }
            else {
                return new NormalCustomer(name, ic, vipStatus);
            }
        } catch (Exception e) {
            return null;
        }
    }

    public static void displayActiveMovies(Movie[] movieList) {
        int num = 1;
        for (int i = 0; i < movieList.length; i++) {
            if (movieList[i] != null) {
                System.out.println(num + ". " + movieList[i].getTitle() + " - RM " + movieList[i].getBasePrice());
                num++;
            }
        }
    }

    public static void displayActiveSnacks(Snack[] snackList) {
        int num = 1;
        for (int i = 0; i < snackList.length; i++) {
            if (snackList[i] != null) {
                System.out.println(num + ". " + snackList[i].getSnackName() + " - RM " + snackList[i].getSnackPrice());
                num++;
            }
        }
    }

    public static int getMovieIndex(Movie[] movieList, int choiceNum) {
        int activeCount = 0;
        for (int i = 0; i < movieList.length; i++) {
            if (movieList[i] != null) {
                activeCount++;
                if (activeCount == choiceNum) {
                    return i;
                }
            }
        }
        return -1;
    }

    public static int getSnackIndex(Snack[] snackList, int choiceNum) {
        int activeCount = 0;
        for (int i = 0; i < snackList.length; i++) {
            if (snackList[i] != null) {
                activeCount++;
                if (activeCount == choiceNum) {
                    return i;
                }
            }
        }
        return -1;
    }

    public static int getFirstEmptyMovieSlot(Movie[] movieList) {
        for (int i = 0; i < movieList.length; i++) {
            if (movieList[i] == null) {
                return i;
            }
        }
        return -1;
    }

    public static int getFirstEmptySnackSlot(Snack[] snackList) {
        for (int i = 0; i < snackList.length; i++) {
            if (snackList[i] == null) {
                return i;
            }
        }
        return -1;
    }

    public static int getNextBookingNumber(LinkedList<BookingNode> bookingList) {
        int max = 100;
        BookingNode current = bookingList.getFirst();
        while (current != null) {
            try {
                int number = Integer.parseInt(current.bookingID.substring(1));
                if (number > max) {
                    max = number;
                }
            } catch (Exception e) {
            }
            current = bookingList.getNext();
        }
        return max + 1;
    }

    public static void restoreBookedSeats(Movie[] movieList, LinkedList<BookingNode> bookingList) {
        Pattern pattern = Pattern.compile("\\(([A-E]),(\\d+)\\)");
        BookingNode current = bookingList.getFirst();
        while (current != null) {
            for (int i = 0; i < movieList.length; i++) {
                if (movieList[i] != null && movieList[i].getTitle().equalsIgnoreCase(current.movieTitle)) {
                    Matcher matcher = pattern.matcher(current.ticketSeat);
                    while (matcher.find()) {
                        char rowChar = matcher.group(1).charAt(0);
                        int r = rowChar - 'A' + 1;
                        int c = Integer.parseInt(matcher.group(2));
                        if (r >= 1 && r <= 5 && c >= 1 && c <= 8) {
                            // If not already loaded from CinemaHall.txt, mark it and save to file
                            if (movieList[i].getHall().bookSeat(r, c)) {
                                CinemaHallFile.saveSeat(movieList[i].getTitle(), rowChar, c, "CinemaHall.txt");
                            }
                        }
                    }
                }
            }
            current = bookingList.getNext();
        }
    }

    public static void releaseSeats(Movie[] movieList, BookingNode booking) {
        Pattern pattern = Pattern.compile("\\(([A-E]),(\\d+)\\)");
        Matcher matcher = pattern.matcher(booking.ticketSeat);

        while (matcher.find()) {
            char rowChar = matcher.group(1).charAt(0);
            int r = rowChar - 'A' + 1;
            int c = Integer.parseInt(matcher.group(2));

            if (r >= 1 && r <= 5 && c >= 1 && c <= 8) {
                for (int i = 0; i < movieList.length; i++) {
                    if (movieList[i] != null && movieList[i].getTitle().equalsIgnoreCase(booking.movieTitle)) {
                        movieList[i].getHall().releaseSeat(r, c);
                        break;
                    }
                }
                CinemaHallFile.removeSeat(booking.movieTitle, rowChar, c, "CinemaHall.txt");
            }
        }
    }

    // IO File
    public static void saveCustomerToFile(String name, String ic, boolean vipStatus) {
        try {
            FileWriter fw = new FileWriter("daily_sales.txt", true);
            PrintWriter pw = new PrintWriter(fw);

            Date currentDate = new Date();

            pw.println("\n\n---------------------------------");
            pw.println("Date: " + currentDate.toString());
            pw.println("Name: " + name);
            pw.println("IC Number: " + ic);
            pw.println("VIP Status: " + vipStatus);
            pw.println("*******************");

            pw.close();
        } catch (IOException e) {
            System.out.println("Error");
        }
    }

    public static void saveSaleToFile(String bookingID, String name, String movie, int qty, String bookedSeats,
            String orderedSnack, double snackTotal, double discountTotal, double tax, double donation,
            double totalBeforeRoundUp, double roundUp, double grandTotal) {
        try {
            FileWriter fw = new FileWriter("daily_sales.txt", true);
            PrintWriter pw = new PrintWriter(fw);
            pw.println("Booking ID: " + bookingID);
            pw.println("Name: " + name);
            pw.println("Movie: " + movie);
            pw.println("Ticket Quantity: " + qty);
            pw.println("Ticket Seats: " + bookedSeats);
            pw.println("Snack: " + orderedSnack + " (Total RM " + snackTotal + ")");
            pw.println("Discount: RM " + discountTotal);
            pw.println("Tax: RM " + tax);
            pw.println("Extra Donation: RM " + donation);
            pw.println("Total Before Round-Up: RM " + totalBeforeRoundUp);
            pw.println("Charity Round-Up: RM " + roundUp);
            pw.println("Total Bill (inc Donation & Round-Up): RM " + grandTotal);
            pw.println("---------------------------------");
            pw.close();
        } catch (IOException e) {
            System.out.println("Error saving to file.");
        }
    }

    public static void saveBookingsToFile(LinkedList<BookingNode> list, String filename) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            BookingNode current = list.getFirst();
            while (current != null) {
                pw.println(current.bookingID + "|" + current.customerName + "|" + current.movieTitle + "|" + current.tickets + "|" + current.ticketSeat + "|" + current.donationAmount + "|" + current.totalPaid + "|" + current.roundUpAmount);
                current = list.getNext();
            }
        } catch (IOException e) {
            System.out.println("Error saving bookings to file: " + e.getMessage());
        }
    }

    public static void loadBookingsFromFile(LinkedList<BookingNode> list, String filename) {
        File file = new File(filename);
        if (!file.exists()) {
            return;
        }
        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                if (!line.trim().isEmpty()) {
                    BookingNode node = null;

                    if (line.contains("|")) {
                        String[] parts = line.split("\\|");
                        if (parts.length >= 7) {
                            String bID = parts[0];
                            String name = parts[1];
                            String movie = parts[2];
                            int qty = Integer.parseInt(parts[3]);
                            String seats = parts[4];
                            double donation = Double.parseDouble(parts[5]);
                            double totalPaid = Double.parseDouble(parts[6]);
                            double roundUp = 0.0;
                            if (parts.length >= 8) {
                                roundUp = Double.parseDouble(parts[7]);
                            }
                            node = new BookingNode(bID, name, movie, qty, seats, donation, totalPaid, roundUp);
                        }
                    }
                    else {
                        String[] parts = line.split(",");
                        if (parts.length >= 7) {
                            String bID = parts[0];
                            String name = parts[1];
                            String movie = parts[2];
                            int qty = Integer.parseInt(parts[3].trim());

                            StringBuilder seats = new StringBuilder();
                            for (int i = 4; i < parts.length - 2; i++) {
                                if (seats.length() > 0) {
                                    seats.append(",");
                                }
                                seats.append(parts[i]);
                            }

                            double donation = Double.parseDouble(parts[parts.length - 2].trim());
                            double totalPaid = Double.parseDouble(parts[parts.length - 1].trim());
                            node = new BookingNode(bID, name, movie, qty, seats.toString(), donation, totalPaid);
                        }
                    }
                    if (node != null) {
                        list.addLast(node);
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading bookings from file: " + e.getMessage());
        }
    }
}
