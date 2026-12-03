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

    public static String downloadFile(String url) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).GET().build();
        HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());

        return new String(response.body(), Charset.forName("IBM852"));
    }


    public static Map<String, String> parseBanks(String text) {
        Map<String, String> banks = new HashMap<>();
        for (String line : text.split("\\R")) {     
            String[] fields = line.split("\t");      
            if (fields.length < 2) {
                continue;                            
            }
            String number = fields[0].trim();    
            String name = fields[1].trim();            
            if (number.matches("\\d+") && !banks.containsKey(number)) {
                banks.put(number, name);                 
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
