import java.util.*;
import java.io.*;

class Player {
    String name;
    int score;
    int streak;
    int totalRounds;
    int totalAttempts;
    List<Integer> guessHistory;

    Player(String name) {
        this.name = name;
        this.score = 0;
        this.streak = 0;
        this.totalRounds = 0;
        this.totalAttempts = 0;
        this.guessHistory = new ArrayList<>();
    }
}

public class Main {
    static Scanner sc = new Scanner(System.in);
    static Random rand = new Random();
    static Map<String, Integer> highScores = new HashMap<>();
    static final String HIGH_SCORE_FILE = "highscores.txt";
    static final String ACHIEVEMENTS_FILE = "achievements.txt";
    static Map<String, Set<String>> playerAchievements = new HashMap<>();

    public static void main(String[] args) {
        loadHighScores();
        loadAchievements();

        System.out.println("===  Number Guessing Game ===");

        boolean playAgain = true;

        while (playAgain) {
            System.out.print("\nEnter number of players: ");
            int playersCount = getValidInt(1, 10);
            List<Player> players = new ArrayList<>();

            for (int i = 0; i < playersCount; i++) {
                System.out.print("Enter name for Player " + (i + 1) + ": ");
                String name = sc.next();
                players.add(new Player(name));
                playerAchievements.putIfAbsent(name, new HashSet<>());
            }

            System.out.print("Enter number of rounds: ");
            int rounds = getValidInt(1, 10);

            for (int round = 1; round <= rounds; round++) {
                System.out.println("\n=== Round " + round + " ===");

                for (Player player : players) {
                    int difficulty = chooseDifficulty();
                    int lower = 1, upper = 50, maxTries = 10;
                    if (difficulty == 2) { upper = 100; maxTries = 7; }
                    else if (difficulty == 3) { upper = 500; maxTries = 10; }

                    upper += round * 20;
                    maxTries = Math.max(3, maxTries - round + 1);

                    int number = rand.nextInt(upper - lower + 1) + lower;
                    boolean guessed = false;
                    int attempts = 0;
                    player.guessHistory.clear();

                    System.out.println("\n" + player.name + "'s turn! Guess the number between " + lower + " and " + upper + ".");
                    System.out.println("You have " + maxTries + " attempts.");

                    long startTime = System.currentTimeMillis();

                    while (attempts < maxTries && !guessed) {
                        System.out.print("Enter your guess: ");
                        int guess = getValidInt(lower, upper);
                        attempts++;
                        player.guessHistory.add(guess);

                        if (guess < number) {
                            System.out.println("Too low!");
                            showHint(number, guess);
                        } else if (guess > number) {
                            System.out.println("Too high!");
                            showHint(number, guess);
                        } else {
                            guessed = true;
                            long endTime = System.currentTimeMillis();
                            int timeBonus = (int)((10000 - (endTime - startTime)) / 1000);
                            if (timeBonus < 0) timeBonus = 0;

                            player.streak++;
                            int score = (maxTries - attempts + 1) * 10 + player.streak * 5 + timeBonus;

                            if (rand.nextInt(100) < 25) {
                                int bonus = 10 + rand.nextInt(11);
                                score += bonus;
                                System.out.println("Lucky Bonus! +" + bonus + " points!");
                            }

                            System.out.println("Correct! Guessed in " + attempts + " tries.");
                            System.out.println("Time bonus: " + timeBonus + ", Streak bonus: " + (player.streak * 5));
                            checkAchievements(player, attempts);
                            player.score += score;
                            player.totalRounds++;
                            player.totalAttempts += attempts;

                            if (player.score > highScores.getOrDefault(player.name, 0))
                                highScores.put(player.name, player.score);

                            showAsciiWin();
                        }
                    }

                    if (!guessed) {
                        System.out.println("Out of attempts! The number was " + number + ".");
                        player.streak = 0;
                        player.totalRounds++;
                        player.totalAttempts += attempts;
                    }

                    showGuessHistory(player);
                }

                // Mini challenge
                runMiniChallenge(players.get(rand.nextInt(players.size())));
            }

            showRoundResults(players);
            showLeaderboard();

            System.out.print("\nPlay again? (yes/no): ");
            playAgain = sc.next().equalsIgnoreCase("yes");
        }

        saveHighScores();
        saveAchievements();
        System.out.println("Thanks for playing!");
    }

    // Get valid integer
    static int getValidInt(int min, int max) {
        while (true) {
            if (sc.hasNextInt()) {
                int val = sc.nextInt();
                if (val >= min && val <= max) return val;
                else System.out.print("Enter a number between " + min + " and " + max + ": ");
            } else {
                System.out.print("Invalid input. Enter an integer: ");
                sc.next();
            }
        }
    }

    // Choose difficulty
    static int chooseDifficulty() {
        System.out.println("\nSelect Difficulty: 1. Easy 2. Medium 3. Hard");
        return getValidInt(1,3);
    }

    // Show hints
    static void showHint(int number, int guess) {
        if (Math.abs(number - guess) <= 5) System.out.println("You're very close!");
        if (number % 2 == 0) System.out.println("Hint: The number is even.");
        else System.out.println("Hint: The number is odd.");
        if (number % 3 == 0) System.out.println("Hint: The number is divisible by 3.");
    }

    // Check achievements
    static void checkAchievements(Player player, int attempts) {
        if (player.streak >= 3) unlockAchievement(player, "Streak King");
        if (attempts <= 2) unlockAchievement(player, "Quick Guess Master");
        if (player.totalRounds % 5 == 0) unlockAchievement(player, "Level Up!");
    }

    static void unlockAchievement(Player player, String achievement) {
        if (!playerAchievements.get(player.name).contains(achievement)) {
            playerAchievements.get(player.name).add(achievement);
            System.out.println("Achievement Unlocked: " + achievement + "!");
        }
    }

    // ASCII art for wins
    static void showAsciiWin() {
        System.out.println("  \\o/  You Win!  \\o/ ");
        System.out.println("   |\\  ********  /| ");
        System.out.println("  / \\            / \\");
    }

    // Show guess history
    static void showGuessHistory(Player player) {
        System.out.println(player.name + "'s guesses this round: " + player.guessHistory);
    }

    // Mini challenge for bonus points
    static void runMiniChallenge(Player player) {
        System.out.println("\nMini Challenge for " + player.name + "! Solve quickly for +5 points:");
        int a = rand.nextInt(20)+1, b = rand.nextInt(20)+1;
        System.out.println("What is " + a + " + " + b + "?");
        int answer = getValidInt(0, 100);
        if (answer == a+b) {
            System.out.println("Correct! +5 points!");
            player.score += 5;
        } else {
            System.out.println("Incorrect. The answer was " + (a+b));
        }
    }

    // Show round results
    static void showRoundResults(List<Player> players) {
        System.out.println("\n=== Round Results ===");
        for (Player p : players) {
            double avgAttempts = p.totalRounds == 0 ? 0 : (double)p.totalAttempts / p.totalRounds;
            System.out.println(p.name + ": Score=" + p.score + ", AvgAttempts=" + String.format("%.2f", avgAttempts)
                    + ", Streak=" + p.streak + ", Achievements=" + playerAchievements.get(p.name));
        }
    }

    // Leaderboard
    static void showLeaderboard() {
        System.out.println("\n--- High Scores ---");
        highScores.entrySet().stream()
                .sorted(Map.Entry.<String,Integer>comparingByValue().reversed())
                .limit(10)
                .forEach(e -> System.out.println(e.getKey() + ": " + e.getValue()));
    }

    // File I/O
    static void loadHighScores() {
        try (Scanner fileScanner = new Scanner(new File(HIGH_SCORE_FILE))) {
            while (fileScanner.hasNextLine()) {
                String[] parts = fileScanner.nextLine().split(",");
                if (parts.length == 2) highScores.put(parts[0], Integer.parseInt(parts[1]));
            }
        } catch (Exception e) {}
    }

    static void saveHighScores() {
        try (PrintWriter writer = new PrintWriter(new File(HIGH_SCORE_FILE))) {
            for (Map.Entry<String,Integer> entry : highScores.entrySet()) {
                writer.println(entry.getKey() + "," + entry.getValue());
            }
        } catch (Exception e) { System.out.println("Error saving high scores."); }
    }

    static void loadAchievements() {
        try (Scanner fileScanner = new Scanner(new File(ACHIEVEMENTS_FILE))) {
            while (fileScanner.hasNextLine()) {
                String[] parts = fileScanner.nextLine().split(":");
                if (parts.length == 2) {
                    String name = parts[0];
                    String[] ach = parts[1].split(",");
                    playerAchievements.put(name, new HashSet<>(Arrays.asList(ach)));
                }
            }
        } catch (Exception e) {}
    }

    static void saveAchievements() {
        try (PrintWriter writer = new PrintWriter(new File(ACHIEVEMENTS_FILE))) {
            for (Map.Entry<String,Set<String>> entry : playerAchievements.entrySet()) {
                writer.println(entry.getKey() + ":" + String.join(",", entry.getValue()));
            }
        } catch (Exception e) { System.out.println("Error saving achievements."); }
    }
}
