package org.bharadwaj.SegmentTreeBeatsAlgorithm.LiChaoTreeAlgorithm;

//Li Chao Tree is a segment-tree-like structure used to maintain
//a dynamic set of linear functions and efficiently query
//the minimum (or maximum) value at a given x.
//It works by storing the best line in each segment and
//recursively resolving conflicts.

import java.io.*;
import java.util.*;

public class LiChaoTree {
    static class Line {
        long m, b;

        Line(long m, long b) {
            this.m = m;
            this.b = b;
        }

        long value(long x) {
            return m * x + b;
        }
    }

    static class Node {
        Line line;
        Node left;
        Node right;

        Node(Line line) {
            this.line = line;
        }
    }

    static class LiChao {
        Node root;
        long minX, maxX;

        LiChao(long minX, long maxX) {
            this.minX = minX;
            this.maxX = maxX;
        }

        void addLine(Line newLine) {
            root = insert(root, minX, maxX, newLine);
        }

        Node insert(Node node, long l, long r, Line newLine) {
            if (node == null) {
                return new Node(newLine);
            }

            long mid = (l + r) >> 1;

            boolean leftBetter = newLine.value(l) < node.line.value(l);
            boolean midBetter = newLine.value(mid) < node.line.value(mid);

            if (midBetter) {
                Line temp = node.line;
                node.line = newLine;
                newLine = temp;
            }

            if (l == r) return node;

            if (leftBetter != midBetter) {
                node.left = insert(node.left, l, mid, newLine);
            } else {
                node.right = insert(node.right, mid + 1, r, newLine);
            }

            return node;
        }

        long query(long x) {
            return query(root, minX, maxX, x);
        }

        long query(Node node, long l, long r, long x) {
            if (node == null) return Long.MAX_VALUE;

            long res = node.line.value(x);

            if (l == r) return res;

            long mid = (l + r) >> 1;

            if (x <= mid && node.left != null) {
                long childval = query(node.left, l, mid, x);
                return Math.min(res, childval);
            } else if (x > mid && node.right != null) {
                long childVal = query(node.right, mid + 1, r, x);
                return Math.min(res, childVal);
            }

            return res;
        }
    }

    public static void main(String[] args) throws Exception {

        PrintWriter out = new PrintWriter(System.out);

        LiChao tree = new LiChao(0, 10);


        tree.addLine(new Line(2, 3));
        tree.addLine(new Line(-1, 10));

        long result = tree.query(2);

        out.println("Minimum value at x=2 is: " + result);

        out.flush();
    }
}
