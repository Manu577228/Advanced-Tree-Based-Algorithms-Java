package org.bharadwaj.XFastTrieAlgorithm;

//X-Fast Trie is a bitwise trie optimized using hash
//tables to support fast predecessor/successor queries.
//It stores prefixes at every level, enabling O(log w)
//search time where w = number of bits.
//Space is higher due to storing all prefixes explicitly.

import java.util.*;

public class XFastTrie {
    static class Node {
        int value;
        Node left, right;

        Node(int v) {
            value = v;
        }
    }

    static int w = 4;
    static Map<Integer, Set<Integer>> levelMap = new HashMap<>();

    static Node root = new Node(-1);

    public static void main(String[] args) {
        int[] arr = {3, 5, 8};

        for (int i = 0; i <= w; i++) {
            levelMap.put(i, new HashSet<>());
        }

        for (int x : arr) insert(x);

        int query = 6;

        int pred = predecessor(query);

        System.out.println("Predecessor of " + query + " = " + pred);

    }

    static void insert(int num) {
        Node curr = root;

        for (int i = 1; i <= w; i++) {
            int prefix = num >> (w - i);
            levelMap.get(i).add(prefix);
        }

        for (int i = w - 1; i >= 0; i--) {
            int bit = (num >> i) & 1;

            if (bit == 0) {
                if (curr.left == null) curr.left = new Node(-1);
                curr = curr.left;
            } else {
                if (curr.right == null) curr.right = new Node(-1);
                curr = curr.right;
            }
        }

        curr.value = num;
    }

    static int predecessor(int num) {
        int low = 0, high = w, mid;
        int lastPrefix = 0;

        while (low <= high) {
            mid = (low + high) / 2;
            int prefix = num >> (w - mid);

            if (levelMap.get(mid).contains(prefix)) {
                lastPrefix = mid;
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        Node curr = root;

        for (int i = w - 1; i >= w - lastPrefix; i--) {
            int bit = (num >> i) & 1;
            curr = (bit == 0) ? curr.left : curr.right;
        }

        if (curr.left != null) {
            curr = curr.left;
            while (curr.right != null) curr = curr.right;
            return curr.value;
        }

        return -1;
    }
}
