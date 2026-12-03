import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class BankFinder {

    private static final String URL = "https://ewib.nbp.pl/plewibnra?dokNazwa=plewibnra.txt";

    // Downloads the file from NBP and returns its content as text
    public static String downloadFile(String url) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).GET().build();
        HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
        // The NBP file uses the old Central European encoding CP852
        return new String(response.body(), Charset.forName("IBM852"));
    }

    // Builds a map: abbreviated bank number -> bank name
    public static Map<String, String> parseBanks(String text) {
        Map<String, String> banks = new HashMap<>();
        for (String line : text.split("\\R")) {          // \R = any line ending
            String[] fields = line.split("\t");           // columns are separated by tabs
            if (fields.length < 2) {
                continue;                                 // skip empty / broken lines
            }
            String number = fields[0].trim();             // e.g. "102"
            String name = fields[1].trim();               // bank name without extra spaces
            if (number.matches("\\d+") && !banks.containsKey(number)) {
                banks.put(number, name);                  // keep the first occurrence only
            }
        }
        return banks;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter the first three digits of the bank number: ");
        String digits = scanner.nextLine().trim();
        while (!digits.matches("\\d{3}")) {
            System.out.print("Please enter exactly 3 digits: ");
            digits = scanner.nextLine().trim();
        }

        System.out.println("Loading the bank list from NBP...");
        Map<String, String> banks;
        try {
            banks = parseBanks(downloadFile(URL));
        } catch (Exception e) {
            System.out.println("Could not load the file: " + e.getMessage());
            return;
        }

        if (banks.containsKey(digits)) {
            System.out.println("Your account is in: " + banks.get(digits));
        } else {
            System.out.println("No bank with the number " + digits + " was found.");
        }
    }
}