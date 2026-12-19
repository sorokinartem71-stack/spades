package spades.cli;

import spades.model.*;
import spades.strategy.*;

import java.util.*;

public class ConsoleApp {

    private static final Map<Suit, String> SUIT_RU = Map.of(
            Suit.CLUBS, "трефы",
            Suit.DIAMONDS, "бубны",
            Suit.HEARTS, "червы",
            Suit.SPADES, "пики"
    );

    private static String suitRu(Suit s) {
        return s == null ? "—" : SUIT_RU.get(s);
    }

    public static void main(String[] args) {
        long seed = args.length > 0 ? Long.parseLong(args[0]) : 42L;
        SpadesGame game = new SpadesGame(seed);

        game.getPlayers()[1].setBot(true);
        game.getPlayers()[1].setStrategy(new AggressiveBidStrategy());
        game.getPlayers()[2].setBot(true);
        game.getPlayers()[2].setStrategy(new ConservativeBidStrategy());
        game.getPlayers()[3].setBot(true);
        game.getPlayers()[3].setStrategy(new NilBidStrategy());

        Scanner scanner = new Scanner(System.in);

        while (!game.isGameOver()) {
            game.startNewHand();
            System.out.println("=== Раздача " + game.getHandNumber() + " ===");

            // Заказы
            for (Player p : game.getPlayers()) {
                if (p.isBot()) {
                    int bid = p.getStrategy().decideBid(p);
                    game.placeBid(p.getId(), bid);
                    System.out.println(p.getName() + " (бот) заказывает: " + bidRu(bid));
                } else {
                    System.out.println(p.getName() + ", ваша рука: " + p.getHand());
                    int bid = readBid(scanner);
                    game.placeBid(p.getId(), bid);
                }
            }

            // Ходы
            while (game.getPlayers()[0].getHand().size() > 0) {
                int cur = game.getCurrentPlayerIndex();
                Player p = game.getPlayers()[cur];

                if (p.isBot()) {
                    Card card = chooseBotCard(game, p);
                    game.playCard(cur, card);
                    System.out.println(p.getName() + " (бот) ходит: " + card);
                } else {
                    Suit led = game.getCurrentTrick().getLedSuit();
                    System.out.println("Ваша рука: " + p.getHand());
                    System.out.println("Масть на столе: " + suitRu(led));
                    if (led != null && p.hasSuit(led)) {
                        System.out.println("Вы обязаны сходить в масть " + suitRu(led)
                                + ". Подходящие карты: " + p.getCardsOfSuit(led));
                    }
                    Card card = readCard(scanner, game, cur);
                    System.out.println(p.getName() + " ходит: " + card);
                }
            }

            game.scoreHand();
            System.out.println("Счёт: Команда0=" + game.getTeams()[0].getTotalScore()
                    + " (мешки=" + game.getTeams()[0].getBags() + ")"
                    + " | Команда1=" + game.getTeams()[1].getTotalScore()
                    + " (мешки=" + game.getTeams()[1].getBags() + ")");
        }

        System.out.println("Игра окончена! Победила команда "
                + (game.getTeams()[0].getTotalScore() > game.getTeams()[1].getTotalScore() ? 0 : 1));
    }

    private static String bidRu(int bid) {
        return bid == -1 ? "НИЛЬ (0 взяток)" : String.valueOf(bid);
    }

    private static int readBid(Scanner scanner) {
        while (true) {
            System.out.print("Ваш заказ (-1 для ниля): ");
            try {
                int bid = scanner.nextInt();
                scanner.nextLine();
                if (bid < -1 || bid > 13) {
                    System.out.println("Заказ должен быть от -1 до 13.");
                    continue;
                }
                return bid;
            } catch (InputMismatchException e) {
                System.out.println("Введите число от -1 до 13.");
                scanner.nextLine();
            }
        }
    }

    private static Card readCard(Scanner scanner, SpadesGame game, int cur) {
        while (true) {
            System.out.print("Какой картой ходите (например, 7D, AS, TH): ");
            try {
                Card card = parseCard(scanner.next());
                game.playCard(cur, card);
                return card;
            } catch (RuntimeException e) {
                System.out.println("Нельзя: " + e.getMessage());
            }
        }
    }

    private static Card chooseBotCard(SpadesGame game, Player p) {
        Suit led = game.getCurrentTrick().getLedSuit();
        if (led != null && p.hasSuit(led)) {
            return p.getCardsOfSuit(led).stream()
                    .min(Comparator.naturalOrder()).orElseThrow();
        }
        boolean hasNonSpade = p.getHand().stream().anyMatch(c -> !c.isSpade());
        if (!game.isSpadesBroken() && hasNonSpade) {
            return p.getHand().stream()
                    .filter(c -> !c.isSpade())
                    .min(Comparator.naturalOrder()).orElseThrow();
        }
        return p.getHand().stream().min(Comparator.naturalOrder()).orElseThrow();
    }

    private static Card parseCard(String s) {
        if (s == null || s.length() < 2) {
            throw new IllegalArgumentException("Ожидается карта вида AS, 7D, TH");
        }
        String rankStr = s.substring(0, s.length() - 1).toUpperCase();
        Rank r = switch (rankStr) {
            case "2" -> Rank.TWO;
            case "3" -> Rank.THREE;
            case "4" -> Rank.FOUR;
            case "5" -> Rank.FIVE;
            case "6" -> Rank.SIX;
            case "7" -> Rank.SEVEN;
            case "8" -> Rank.EIGHT;
            case "9" -> Rank.NINE;
            case "T", "10" -> Rank.TEN;
            case "J" -> Rank.JACK;
            case "Q" -> Rank.QUEEN;
            case "K" -> Rank.KING;
            case "A" -> Rank.ACE;
            default -> throw new IllegalArgumentException("Неизвестный ранг: " + rankStr);
        };
        Suit su = switch (s.substring(s.length() - 1).toUpperCase()) {
            case "C" -> Suit.CLUBS;
            case "D" -> Suit.DIAMONDS;
            case "H" -> Suit.HEARTS;
            case "S" -> Suit.SPADES;
            default -> throw new IllegalArgumentException("Неизвестная масть");
        };
        return new Card(su, r);
    }
}