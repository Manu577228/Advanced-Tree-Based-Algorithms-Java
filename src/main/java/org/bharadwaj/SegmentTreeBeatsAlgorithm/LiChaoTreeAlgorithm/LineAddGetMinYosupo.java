package org.bharadwaj.SegmentTreeBeatsAlgorithm.LiChaoTreeAlgorithm;

import java.io.*;
import java.util.*;

public class LineAddGetMinYosupo {
    static final long INF = Long.MAX_VALUE / 2;
    static final int MAXN = 800005;
    static long[] slope = new long[MAXN];
    static long[] intercept = new long[MAXN];
    static boolean[] hasLine = new boolean[MAXN];
    static int[] left = new int[MAXN];
    static int[] right = new int[MAXN];
    static int nodeCount = 0;

    static final long X_MIN = -1_000_000_000L;
    static final long X_MAX = 1_000_000_000L;

    static long eval(int node, long x) {
        if (!hasLine[node]) return INF;
        return slope[node] * x + intercept[node];
    }

    static int newNode() {
        nodeCount++;
        left[nodeCount] = 0;
        right[nodeCount] = 0;
        hasLine[nodeCount] = false;
        return nodeCount;
    }

    static int root = 0;

    static void addLine(int node, long lo, long hi, long a, long b) {
        long mid = (lo + hi) >> 1;

        boolean leftBetter = a * lo + b < eval(node, lo);
        boolean midBetter = a * mid + b < eval(node, mid);

        if (midBetter) {
            long tempA = slope[node], tempB = intercept[node];
            boolean had = hasLine[node];

            slope[node] = a;
            intercept[node] = b;
            hasLine[node] = true;

            if (!had) return;

            a = tempA;
            b = tempB;

            leftBetter = !leftBetter;
        }

        if (lo == hi) return;

        if (leftBetter) {
            if (left[node] == 0) left[node] = newNode();
            addLine(left[node], lo, mid, a, b);
        } else {
            if (right[node] == 0) right[node] = newNode();
            addLine(right[node], mid + 1, hi, a, b);
        }
    }

    static long query(int node, long lo, long hi, long x) {
        if (node == 0) return INF;

        long res = eval(node, x);

        long mid = lo + (hi - lo) / 2;

        if (x <= mid) {
            return Math.min(res, query(left[node], lo, mid, x));
        } else {
            return Math.min(res, query(right[node], mid + 1, hi, x));
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringBuilder sb = new StringBuilder();

        StringTokenizer st = new StringTokenizer(br.readLine());
        int N = Integer.parseInt(st.nextToken());
        int Q = Integer.parseInt(st.nextToken());

        root = newNode();

        for (int i = 0; i < N; i++) {
            st = new StringTokenizer(br.readLine());
            long a = Long.parseLong(st.nextToken());
            long b = Long.parseLong(st.nextToken());
            addLine(root, X_MIN, X_MAX, a, b);
        }

        for (int i = 0; i < Q; i++) {
            st = new StringTokenizer(br.readLine());
            int type = Integer.parseInt(st.nextToken());
            if (type == 0) {
                long a = Long.parseLong(st.nextToken());
                long b = Long.parseLong(st.nextToken());
                addLine(root, X_MIN, X_MAX, a, b);
            } else {
                long p = Long.parseLong(st.nextToken());
                sb.append(query(root, X_MIN, X_MAX, p)).append('\n');
            }
        }

        System.out.print(sb);
    }
}
