package org.bharadwaj.ImplicitPersistentSegmentTree;

//An Implicit Persistent Segment Tree is a segment tree that:
//Builds nodes only when needed (implicit/lazy creation)
//instead of full array size
//Preserves previous versions after every update (persistence)
//using node copying

import java.io.*;
import java.util.*;

public class ImplicitPersistentSegmentTree {
    static class Node {
        long val;
        Node left, right;

        Node(long v, Node l, Node r) {
            val = v;
            left = l;
            right = r;
        }
    }

    static int L = 0, R = 7;

    static Node update(Node prev, int l, int r, int idx, int value) {
        if (l == r) {
            return new Node(value, null, null);
        }

        int mid = (l + r) >> 1;

        Node left = (prev != null) ? prev.left : null;
        Node right = (prev != null) ? prev.right : null;

        if (idx <= mid) {
            left = update(left, l, mid, idx, value);
        } else {
            right = update(right, mid + 1, r, idx, value);
        }

        long sum = 0;

        if (left != null) sum += left.val;
        if (right != null) sum += right.val;

        return new Node(sum, left, right);
    }

    static long query(Node node, int l, int r, int ql, int qr) {
        if (node == null || ql > r || qr < l) return 0;

        if (ql <= l && r <= qr) return node.val;

        int mid = (l + r) >> 1;

        return query(node.left, l, mid, ql, qr) + query(node.right, mid + 1, r, ql, qr);
    }

    public static void main(String[] args) throws Exception {

        Node v0 = null;

        Node v1 = update(v0, L, R, 2, 5);

        Node v2 = update(v1, L, R, 5, 3);

        System.out.println(query(v1, L, R, 0, 7));

        System.out.println(query(v2, L, R, 0, 7));

        System.out.println(query(v2, L, R, 2, 5));
    }
}
