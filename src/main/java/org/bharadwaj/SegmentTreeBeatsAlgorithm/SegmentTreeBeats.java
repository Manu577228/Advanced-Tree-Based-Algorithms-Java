package org.bharadwaj.SegmentTreeBeatsAlgorithm;

//Segment Tree Beats is an advanced extension of a segment tree that
//efficiently handles range updates with constraints
//        (like range chmin/chmax) while still
//supporting fast queries.
//It “beats” normal lazy propagation by storing
//extra information (like second max/min) to avoid unnecessary propagation.

import java.io.*;
import java.util.*;

public class SegmentTreeBeats {
    static int n = 4;

    static long[] max = new long[4 * n];
    static long[] smax = new long[4 * n];
    static long[] sum = new long[4 * n];

    static int[] cnt = new int[4 * n];
    static long[] arr = {5, 3, 8, 6};

    static void build(int idx, int l, int r) {
        if (l == r) {
            max[idx] = arr[l];
            smax[idx] = Long.MIN_VALUE;
            sum[idx] = arr[l];
            cnt[idx] = 1;
            return;
        }

        int mid = (l + r) >> 1;

        build(2 * idx, l, mid);
        build(2 * idx + 1, mid + 1, r);

        merge(idx);
    }

    static void merge(int idx) {
        sum[idx] = sum[2 * idx] + sum[2 * idx + 1];

        if (max[2 * idx] > max[2 * idx + 1]) {
            max[idx] = max[2 * idx];
            cnt[idx] = cnt[2 * idx];
            smax[idx] = Math.max(smax[2 * idx], max[2 * idx + 1]);
        } else if (max[2 * idx] < max[2 * idx + 1]) {
            max[idx] = max[2 * idx + 1];
            cnt[idx] = cnt[2 * idx + 1];
            smax[idx] = Math.max(max[2 * idx], smax[2 * idx + 1]);
        } else {
            max[idx] = max[2 * idx];
            cnt[idx] = cnt[2 * idx] + cnt[2 * idx + 1];
            smax[idx] = Math.max(smax[2 * idx], smax[2 * idx + 1]);
        }
    }

    static void pushMin(int idx, long x) {
        if (max[idx] <= x) return;

        sum[idx] -= (max[idx] - x) * cnt[idx];

        max[idx] = x;
    }

    static void pushdown(int idx) {
        pushMin(2 * idx, max[idx]);
        pushMin(2 * idx + 1, max[idx]);
    }

    static void update(int idx, int l, int r, int ql, int qr, long x) {
        if (l > qr || r < ql || max[idx] <= x) return;

        if (ql <= l && r <= qr && smax[idx] < x) {
            pushMin(idx, x);
            return;
        }

        pushdown(idx);
        int mid = (l + r) >> 1;

        update(2 * idx, l, mid, ql, qr, x);
        update(2 * idx + 1, mid + 1, r, ql, qr, x);

        merge(idx);
    }

    static long query(int idx, int l, int r, int ql, int qr) {
        if (l > qr || r < ql) return 0;

        if (ql <= l && r <= qr) return sum[idx];

        pushdown(idx);

        int mid = (l + r) >> 1;

        return query(2 * idx, l, mid, ql, qr) + query(2 * idx + 1, mid + 1, r, ql, qr);
    }

    public static void main(String[] args) throws Exception {

        build(1, 0, n - 1);

        update(1, 0, n - 1, 0, 3, 6);

        long result = query(1, 0, n - 1, 0, 3);

        System.out.println(result);
    }
}
