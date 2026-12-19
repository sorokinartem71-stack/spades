package spades.model;

public record Card(Suit suit, Rank rank) implements Comparable<Card> {
    public boolean isSpade() { return suit == Suit.SPADES; }

    @Override
    public int compareTo(Card other) {
        if (this.suit == Suit.SPADES && other.suit != Suit.SPADES) return 1;
        if (this.suit != Suit.SPADES && other.suit == Suit.SPADES) return -1;
        return Integer.compare(this.rank.getValue(), other.rank.getValue());
    }

    @Override
    public String toString() {
        String r = switch (rank) {
            case TWO -> "2";   case THREE -> "3"; case FOUR -> "4";
            case FIVE -> "5";  case SIX -> "6";   case SEVEN -> "7";
            case EIGHT -> "8"; case NINE -> "9";  case TEN -> "T";
            case JACK -> "J";  case QUEEN -> "Q"; case KING -> "K";
            case ACE -> "A";
        };
        String s = switch (suit) {
            case CLUBS -> "Т"; case DIAMONDS -> "Б";
            case HEARTS -> "Ч"; case SPADES -> "П";
        };
        return r + s;
    }
}