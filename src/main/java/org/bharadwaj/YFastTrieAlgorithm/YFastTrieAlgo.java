package org.bharadwaj.YFastTrieAlgorithm;

//A Y-Fast Trie is a hybrid data structure that supports
//fast predecessor/successor queries in O(log log U) time by
//combining an X-Fast Trie (for indexing)
//with multiple balanced BSTs (for storage).
//It reduces space from X-Fast Trie by grouping elements
//into buckets of size O(log U).

import java.io.*;
import java.util.*;

public class YFastTrieAlgo {
    static final int B = 32;

    static class Node {
        Node[] c = new Node[2];
        Integer val;
    }

    static class MiniTrie {
        Node root = new Node();

        void insert(int x) {
            Node n = root;

            for (int i = B - 1; i >= 0; i--) {
                int b = (x >> i) & 1;

                if (n.c[b] == null)
                    n.c[b] = new Node();

                n = n.c[b];
            }

            n.val = x;
        }

        int pred(int x) {
            Node n = root;
            int res = -1;

            for (int i = B - 1; i >= 0; i--) {

                if (n == null) break;

                int b = (x >> i) & 1;

                if (n.c[b] != null) {
                    n = n.c[b];
                } else {
                    if (b == 1 && n.c[0] != null) {
                        n = n.c[0];
                    } else {
                        break;
                    }
                }
            }

            if (n != null && n.val != null)
                res = n.val;

            return res;
        }
    }

    static class YFastTrie {
        HashMap<Integer, MiniTrie> buckets = new HashMap<>();

        TreeSet<Integer> reps = new TreeSet<>();

        int bucketSize = 2;

        void insert(int x) {
            if (reps.isEmpty()) {
                MiniTrie mt = new MiniTrie();
                mt.insert(x);

                buckets.put(x, mt);
                reps.add(x);
                return;
            }

            Integer r = reps.floor(x);

            if (r == null)
                r = reps.first();

            MiniTrie mt = buckets.get(r);

            mt.insert(x);

            if (count(mt.root) > bucketSize) {

            }
        }

        int count(Node n) {
            if (n == null) return 0;
            int cnt = (n.val != null) ? 1 : 0;
            return cnt + count(n.c[0]) + count(n.c[1]);
        }

        void split(int r) {
            MiniTrie old = buckets.get(r);

            MiniTrie t1 = new MiniTrie();
            MiniTrie t2 = new MiniTrie();

            List<Integer> vals = new ArrayList<>();

            collect(old.root, vals);
            Collections.sort(vals);

            int mid = vals.size() / 2;

            for (int i = 0; i < mid; i++)
                t1.insert(vals.get(i));

            for (int i = mid; i < vals.size(); i++)
                t2.insert(vals.get(i));

            buckets.remove(r);
            reps.remove(r);

            int r1 = vals.get(0);
            int r2 = vals.get(mid);

            buckets.put(r1, t1);
            buckets.put(r2, t2);

            reps.add(r1);
            reps.add(r2);
        }

        void collect(Node n, List<Integer> l) {
            if (n == null) return;

            if (n.val != null)
                l.add(n.val);

            collect(n.c[0], l);
            collect(n.c[1], l);
        }

        int predecessor(int x) {
            Integer r = reps.floor(x);

            if (r == null)
                r = reps.first();

            MiniTrie mt = buckets.get(r);

            return mt.pred(x);
        }
    }

    public static void main(String[] args) throws Exception {

        YFastTrie y = new YFastTrie();

        int[] arr = {5, 8, 12, 15};

        for (int x : arr)
            y.insert(x);

        int query = 10;

        int ans = y.predecessor(query);

        System.out.println("Predecessor of " + query + " = " + ans);
    }
}
