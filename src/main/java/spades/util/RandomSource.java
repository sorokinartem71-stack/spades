package spades.util;

import java.util.*;

public class RandomSource {
    private final Random random;

    public RandomSource(long seed) {
        this.random = new Random(seed);
    }

    public <T> void shuffle(List<T> list) {
        Collections.shuffle(list, random);
    }

    public int nextInt(int bound) {
        return random.nextInt(bound);
    }
}