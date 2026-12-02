import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Random;
import java.util.Scanner;

// Project 3 - Pokemon Stat Battle using PokeAPI
// https://pokeapi.co/docs/v2
public class PokemonBattle {

    static final String[] STAT_NAMES = {"HP", "Attack", "Defense", "Sp. Atk", "Sp. Def", "Speed"};

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        System.out.println("=== Pokemon Stat Battle ===");

        String again = "y";
        while (again.equalsIgnoreCase("y")) {
            // user's pokemon (keeps asking until it finds a real one)
            String userJson = null;
            while (userJson == null) {
                String choice = getUserPokemon(input);
                userJson = getPokemon(buildUrl(choice));
                if (userJson == null) {
                    System.out.println("Couldn't find that pokemon, try again.");
                }
            }

            // computer's pokemon
            String compJson = null;
            while (compJson == null) {
                compJson = getPokemon(buildUrl(pickComputerPokemon()));
            }

            String userName = getName(userJson);
            String compName = getName(compJson);
            int[] userStats = getStats(userJson);
            int[] compStats = getStats(compJson);

            System.out.println("\nYou chose " + userName + "!");
            System.out.println("The computer chose " + compName + "!\n");

            String winner = battle(userName, userStats, compName, compStats);
            showResults(userName, userStats, compName, compStats, winner);

            System.out.print("\nPlay again? (y/n): ");
            again = input.nextLine().trim();
        }
        System.out.println("Thanks for playing!");
    }

    // builds the request URL for a pokemon name or number
    public static String buildUrl(String pokemon) {
        return "https://pokeapi.co/api/v2/pokemon/" + pokemon.toLowerCase().trim().replace(" ", "-");
    }

    // sends the request and returns the response text if the code is 200
    public static String getPokemon(String url) {
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return response.body();
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        return null;
    }

    // asks the user which pokemon they want
    public static String getUserPokemon(Scanner input) {
        System.out.print("\nEnter a pokemon name: ");
        return input.nextLine();
    }

    // picks a random pokemon number (1-1025) for the computer
    public static String pickComputerPokemon() {
        Random rand = new Random();
        return "" + (rand.nextInt(1025) + 1);
    }

    // pulls the pokemon's name out of the JSON
    public static String getName(String json) {
        String key = "\"species\":{\"name\":\"";
        int start = json.indexOf(key) + key.length();
        int end = json.indexOf("\"", start);
        String name = json.substring(start, end);
        return name.substring(0, 1).toUpperCase() + name.substring(1);
    }

    // pulls the 6 base stats out of the JSON (hp, attack, defense, sp atk, sp def, speed)
    public static int[] getStats(String json) {
        int[] stats = new int[6];
        String key = "\"base_stat\":";
        int index = 0;
        for (int i = 0; i < 6; i++) {
            index = json.indexOf(key, index) + key.length();
            int end = index;
            while (Character.isDigit(json.charAt(end))) {
                end++;
            }
            stats[i] = Integer.parseInt(json.substring(index, end));
        }
        return stats;
    }

    // compares the stats round by round and returns who won
    public static String battle(String name1, int[] stats1, String name2, int[] stats2) {
        int wins1 = 0;
        int wins2 = 0;

        for (int i = 0; i < 6; i++) {
            String result;
            if (stats1[i] > stats2[i]) {
                wins1++;
                result = name1 + " wins";
            } else if (stats2[i] > stats1[i]) {
                wins2++;
                result = name2 + " wins";
            } else {
                result = "tie";
            }
            System.out.println("Round " + (i + 1) + " - " + STAT_NAMES[i] + ": "
                    + stats1[i] + " vs " + stats2[i] + " -> " + result);
        }

        System.out.println("\nRounds won: " + name1 + " " + wins1 + ", " + name2 + " " + wins2);

        if (wins1 > wins2) {
            return name1;
        } else if (wins2 > wins1) {
            return name2;
        }

        // if rounds are tied, higher total stats wins
        int total1 = getTotal(stats1);
        int total2 = getTotal(stats2);
        System.out.println("Rounds tied! Checking total stats: " + total1 + " vs " + total2);
        if (total1 > total2) {
            return name1;
        } else if (total2 > total1) {
            return name2;
        }
        return "tie";
    }

    // adds up all the stats
    public static int getTotal(int[] stats) {
        int total = 0;
        for (int stat : stats) {
            total += stat;
        }
        return total;
    }

    // prints both pokemon's stats side by side and the winner
    public static void showResults(String name1, int[] stats1, String name2, int[] stats2, String winner) {
        System.out.println();
        System.out.printf("%-10s %12s %12s%n", "Stat", name1, name2);
        for (int i = 0; i < 6; i++) {
            System.out.printf("%-10s %12d %12d%n", STAT_NAMES[i], stats1[i], stats2[i]);
        }
        System.out.printf("%-10s %12d %12d%n", "Total", getTotal(stats1), getTotal(stats2));

        if (winner.equals("tie")) {
            System.out.println("\nIt's a tie!");
        } else if (winner.equals(name1)) {
            System.out.println("\n" + winner + " wins! You win!");
        } else {
            System.out.println("\n" + winner + " wins! The computer wins!");
        }
    }
}
