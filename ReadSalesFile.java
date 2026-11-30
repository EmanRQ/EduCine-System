import java.io.*;
import java.util.*;

public class ReadSalesFile {
    private String searchDate = "";
    public void processFile(String searchDate) {
        int count = 0;
        boolean isPrinting = false;

        try {
            File fn = new File("daily_sales.txt");
            BufferedReader br = new BufferedReader(new FileReader(fn));
            
            String line = br.readLine();
            while (line != null) {
                if (line.contains(searchDate)) {
                    isPrinting = true;
                }
                
                if (isPrinting) {
                    System.out.println(line);
                    
                    StringTokenizer token = new StringTokenizer(line, " ");
                    count = count + token.countTokens();
                }
                
                if (line.contains("---------------------------------") && isPrinting) {
                    System.out.println();
                    
                    isPrinting = false;
                }
                
                line = br.readLine();
            }
            
            System.out.println("Total tokens found for " + searchDate + ": " + count);
            br.close();
            
        } catch (Exception e) {
            System.out.println("Error, No Saved Entry, Date: " + searchDate);
        }
    }
}