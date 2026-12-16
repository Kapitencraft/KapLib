package benchmark;

import java.util.Arrays;
import java.util.Random;

/** CPU-only traversal model. Run with Java 21 source-file mode. */
public final class Traversal {
    private static volatile long checksum;
    private final int[][] sections;
    private final int[][] lists;
    private final int[] sizes;
    private final int[] expected;

    private Traversal(int distance, int layers, double density) {
        int count = (2 * distance + 1) * (2 * distance + 1) * 5;
        sections = new int[count][];
        lists = new int[layers][count];
        sizes = new int[layers];
        expected = new int[layers];
        Random rng = new Random(42);
        for (int i = 0; i < count; i++) {
            int[] ids = new int[layers];
            int n = 0;
            for (int l = 0; l < layers; l++) {
                if (rng.nextDouble() < density) ids[n++] = l;
            }
            sections[i] = Arrays.copyOf(ids, n);
        }
    }

    private long original() {
        long hash = 0;
        for (int l = 0; l < lists.length; l++) {
            for (int i = 0; i < sections.length; i++) {
                for (int id : sections[i]) {
                    if (id == l) {
                        hash = hash * 31 + i;
                        break;
                    }
                }
            }
        }
        return hash;
    }

    private long sparse() {
        if (lists.length == 0) return 0;
        Arrays.fill(sizes, 0);
        for (int i = 0; i < sections.length; i++) {
            for (int id : sections[i]) lists[id][sizes[id]++] = i;
        }
        long hash = 0;
        for (int l = 0; l < lists.length; l++) {
            for (int i = 0; i < sizes[l]; i++) hash = hash * 31 + lists[l][i];
        }
        return hash;
    }

    private void run(String name, int distance) {
        long[] old = new long[101], indexed = new long[101];
        for (int frame = -100; frame < old.length; frame++) {
            if (name.equals("dynamic")) {
                for (int i = 0; i < sections.length; i += 10) {
                    sections[i] = new int[]{Math.floorMod(i + frame, lists.length)};
                }
            }
            long start = System.nanoTime();
            long a = original();
            long middle = System.nanoTime();
            long b = sparse();
            long end = System.nanoTime();
            checksum = b;
            Arrays.fill(expected, 0);
            for (int[] section : sections) {
                for (int id : section) expected[id]++;
            }
            if (a != b || !Arrays.equals(expected, sizes)) throw new AssertionError(name);
            if (frame >= 0) {
                old[frame] = middle - start;
                indexed[frame] = end - middle;
            }
        }
        Arrays.sort(old);
        Arrays.sort(indexed);
        System.out.printf("%d %s %d %d %d %d %d%n", distance, name, sections.length * lists.length,
                lists.length == 0 ? 0 : sections.length, Arrays.stream(sizes).sum(), old[50], indexed[50]);
    }

    public static void main(String[] args) {
        System.out.println("radius scenario oldVisits newVisits memberships oldNs newNs");
        for (int distance : new int[]{8, 16}) {
            new Traversal(distance, 0, 0).run("baseline", distance);
            new Traversal(distance, 1, .002).run("small", distance);
            new Traversal(distance, 5, .002).run("moderate", distance);
            new Traversal(distance, 20, .002).run("large", distance);
            new Traversal(distance, 50, .0002).run("stress", distance);
            new Traversal(distance, 10, .9).run("dense", distance);
            new Traversal(distance, 20, .002).run("dynamic", distance);
            new Traversal(distance, 50, 0).run("empty", distance);
        }
    }
}
