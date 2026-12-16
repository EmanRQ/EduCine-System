import java.io.*;
import java.util.*;

/**
 * Handles saving and loading booked cinema seats in CinemaHall.txt
 * so that seat availability is persistent between program runs.
 * File format (one booked seat per line): MovieTitle|Row|Column
 * Example: Wonder|A|1
 *
 * @author (Nabil, Ahmad Adam, Rafiq, Eman)
 * @version (16/12/2026)
 */
public class CinemaHallFile {
    // mark booked seats from CinemaHall.txt onto the halls of the loaded movies
    public static void loadSeats(Movie[] movieList, String filename) {
        File file = new File(filename);
        if (!file.exists()) {
            return;
        }
        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|");
                if (parts.length >= 3) {
                    String movieTitle = parts[0].trim();
                    String rowText = parts[1].trim().toUpperCase();
                    int col = Integer.parseInt(parts[2].trim());

                    if (!rowText.isEmpty()) {
                        char rowChar = rowText.charAt(0);
                        int r = rowChar - 'A' + 1;

                        for (int i = 0; i < movieList.length; i++) {
                            if (movieList[i] != null && movieList[i].getTitle().equalsIgnoreCase(movieTitle)) {
                                movieList[i].getHall().bookSeat(r, col);
                                break;
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading seats from file: " + e.getMessage());
        }
    }

    // append one booked seat to CinemaHall.txt
    public static void saveSeat(String movieTitle, char row, int col, String filename) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename, true))) {
            pw.println(movieTitle + "|" + row + "|" + col);
        } catch (IOException e) {
            System.out.println("Error saving seat to file: " + e.getMessage());
        }
    }
}
