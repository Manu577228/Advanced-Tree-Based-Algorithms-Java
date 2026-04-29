package org.bharadwaj.VanEmdeBoasTreeAlgorithm;

//A Van Emde Boas Tree (vEB Tree) is a recursive
//data structure that supports operations like insert, delete, predecessor,
//and successor in O(log log U) time, where U is the universe size.
//It works by recursively splitting keys into high and low parts.

import java.io.*;

class VanEmdeBoasTree {
    int u;
    int min, max;

    VanEmdeBoasTree summary;
    VanEmdeBoasTree[] cluster;

    int upperSqrt, lowerSqrt;

    VanEmdeBoasTree(int size) {
        u = size;
        min = -1;
        max = -1;

        if (u <= 2) return;

        upperSqrt = (int) Math.ceil(Math.sqrt(u));
        lowerSqrt = (int) Math.floor(Math.sqrt(u));

        summary = new VanEmdeBoasTree(upperSqrt);

        cluster = new VanEmdeBoasTree[upperSqrt];

        for (int i = 0; i < upperSqrt; i++) {
            cluster[i] = new VanEmdeBoasTree(lowerSqrt);
        }
    }

    int high(int x) {
        return x / lowerSqrt;
    }

    int low(int x) {
        return x % lowerSqrt;
    }

    int index(int x, int y) {
        return x * lowerSqrt + y;
    }

    void insert(int x) {
        if (min == -1) {

            min = max = x;
            return;
        }

        if (x < min) {
            int temp = x;
            x = min;
            min = temp;
        }

        if (u > 2) {
            int h = high(x);
            int l = low(x);

            if (cluster[h].min == -1) {
                summary.insert(h);
                cluster[h].insert(l);
            } else {
                cluster[h].insert(l);
            }
        }

        if (x > max) {
            max = x;
        }
    }

    boolean member(int x) {
        if (x == min || x == max) return true;

        if (u <= 2) return false;

        return cluster[high(x)].member(low(x));
    }

    int successor(int x) {
        if (u <= 2) {
            if (x == 0 && max == 1) return 1;
            else return -1;
        }

        if (min != -1 && x < min) return min;

        int h = high(x);
        int l = low(x);

        int maxLow = cluster[h].max;

        if (maxLow != -1 && l < maxLow) {
            int offset = cluster[h].successor(l);
            return index(h, offset);
        }

        int succCluster = summary.successor(h);
        if (succCluster == -1) return -1;

        int offset = cluster[succCluster].min;
        return index(succCluster, offset);
    }
}

public class VanEmdeBoasTreeAlgo {
    public static void main(String[] args) throws Exception {

        PrintWriter out = new PrintWriter(System.out);

        VanEmdeBoasTree tree = new VanEmdeBoasTree(16);

        tree.insert(2);
        tree.insert(3);
        tree.insert(4);
        tree.insert(5);

        out.println("Member(3): " + tree.member(3));
        out.println("Member(6): " + tree.member(6));

        out.println("Successor of 3: " + tree.successor(3));
        out.println("Successor of 5: " + tree.successor(5));

        out.flush();
    }
}


