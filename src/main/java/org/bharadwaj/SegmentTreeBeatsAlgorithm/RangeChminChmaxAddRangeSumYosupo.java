package org.bharadwaj.SegmentTreeBeatsAlgorithm;

import java.io.*;
import java.util.*;

public class RangeChminChmaxAddRangeSumYosupo {
    static final long INF = (long) 2e18;
    static long[] fl, sl, fs, ss, sum;
    static int[] flc, fsc, sz;
    static long[] dirty;
    static int[] left, right;
    static int cnt = 0;

    static int newNode() {
        return ++cnt;
    }

    static void pushUp(int o) {
        int l = left[o], r = right[o];
        sum[o] = sum[l] + sum[r];
        sz[o] = sz[l] + sz[r];

        fl[o] = Math.max(fl[l], fl[r]);
        flc[o] = (fl[l] == fl[o] ? flc[l] : 0) + (fl[r] == fl[o] ? flc[r] : 0);
        sl[o] = Math.max(fl[l] == fl[o] ? sl[l] : fl[l], fl[r] == fl[o] ? sl[r] : fl[r]);

        fs[o] = Math.min(fs[l], fs[r]);
        fsc[o] = (fs[l] == fs[o] ? fsc[l] : 0) + (fs[r] == fs[o] ? fsc[r] : 0);
        ss[o] = Math.min(fs[l] == fs[o] ? ss[l] : fs[l], fs[r] == fs[o] ? ss[r] : fs[r]);
    }

    static void setMin(int o, long x) {
        if (fl[o] <= x) return;
        sum[o] -= (fl[o] - x) * flc[o];
        fl[o] = x;
        if (fs[o] >= x) {
            fs[o] = x;
            fsc[o] = sz[o];
        }
        ss[o] = Math.min(ss[o], x);
        if (ss[o] == fs[o]) ss[o] = INF;
    }

    static void setMax(int o, long x) {
        if (fs[o] >= x) return;
        sum[o] += (x - fs[o]) * fsc[o];
        fs[o] = x;
        if (fl[o] <= x) {
            fl[o] = x;
            flc[o] = sz[o];
        }
        sl[o] = Math.max(sl[o], x);
        if (sl[o] == fl[o]) sl[o] = -INF;
    }

    static void modify(int o, long x) {
        dirty[o] += x;
        sum[o] += x * sz[o];
        fs[o] += x;
        fl[o] += x;
        if (ss[o] != INF) ss[o] += x;
        if (sl[o] != -INF) sl[o] += x;
    }

    static void pushDown(int o) {
        if (dirty[o] != 0) {
            modify(left[o], dirty[o]);
            modify(right[o], dirty[o]);
            dirty[o] = 0;
        }
        setMin(left[o], fl[o]);
        setMin(right[o], fl[o]);
        setMax(left[o], fs[o]);
        setMax(right[o], fs[o]);
    }

    static int build(long[] a, int l, int r) {
        int o = newNode();
        dirty[o] = 0;

        if (l == r) {
            sum[o] = fs[o] = fl[o] = a[l];
            fsc[o] = flc[o] = sz[o] = 1;
            ss[o] = INF;
            sl[o] = -INF;
            left[o] = right[o] = 0;
            return o;
        }

        int m = (l + r) >> 1;
        left[o] = build(a, l, m);
        right[o] = build(a, m + 1, r);
        pushUp(o);
        return o;
    }

    static void updMin(int o, int l, int r, int ql, int qr, long x) {
        if (ql > r || qr < l || fl[o] <= x) return;
        if (ql <= l && r <= qr && sl[o] < x) {
            setMin(o, x);
            return;
        }
        pushDown(o);
        int m = (l + r) >> 1;
        updMin(left[o], l, m, ql, qr, x);
        updMin(right[o], m + 1, r, ql, qr, x);
        pushUp(o);
    }

    static void updMax(int o, int l, int r, int ql, int qr, long x) {
        if (ql > r || qr < l || fs[o] >= x) return;
        if (ql <= l && r <= qr && ss[o] > x) {
            setMax(o, x);
            return;
        }
        pushDown(o);
        int m = (l + r) >> 1;
        updMax(left[o], l, m, ql, qr, x);
        updMax(right[o], m + 1, r, ql, qr, x);
        pushUp(o);
    }

    static void updAdd(int o, int l, int r, int ql, int qr, long x) {
        if (ql > r || qr < l) return;
        if (ql <= l && r <= qr) {
            modify(o, x);
            return;
        }
        pushDown(o);
        int m = (l + r) >> 1;
        updAdd(left[o], l, m, ql, qr, x);
        updAdd(right[o], m + 1, r, ql, qr, x);
        pushUp(o);
    }

    static long qSum(int o, int l, int r, int ql, int qr) {
        if (ql > r || qr < l) return 0;
        if (ql <= l && r <= qr) {
            return sum[o];
        }
        pushDown(o);
        int m = (l + r) >> 1;
        return qSum(left[o], l, m, ql, qr) +
                qSum(right[o], m + 1, r, ql, qr);

    }

    public static void main(String[] args) throws Exception {
        Thread thread = new Thread(null, () -> {
            try {
                run();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }, "", 1 << 26);
        thread.start();
        thread.join();
    }

    static void run() throws Exception {
        StreamTokenizer in = new StreamTokenizer(new BufferedInputStream(System.in));
        StringBuilder sb = new StringBuilder();

        in.nextToken();
        int N = (int) in.nval;
        in.nextToken();
        int Q = (int) in.nval;

        int MAXN = (N + 1) * 4;
        fl = new long[MAXN];
        sl = new long[MAXN];
        flc = new int[MAXN];
        fs = new long[MAXN];
        ss = new long[MAXN];
        fsc = new int[MAXN];
        sum = new long[MAXN];
        dirty = new long[MAXN];
        sz = new int[MAXN];
        left = new int[MAXN];
        right = new int[MAXN];

        long[] a = new long[N];
        for (int i = 0; i < N; i++) {
            in.nextToken();
            a[i] = (long) in.nval;
        }

        int root = build(a, 0, N - 1);

        while (Q-- > 0) {
            in.nextToken();
            int t = (int) in.nval;
            in.nextToken();
            int l = (int) in.nval;
            in.nextToken();
            int r = (int) in.nval;
            r--;
            if (t == 3) {
                sb.append(qSum(root, 0, N - 1, l, r)).append('\n');
            } else {
                in.nextToken();
                long b = (long) in.nval;
                if (t == 0) updMin(root, 0, N - 1, l, r, b);
                else if (t == 1) updMax(root, 0, N - 1, l, r, b);
                else updAdd(root, 0, N - 1, l, r, b);
            }
        }
        System.out.print(sb);
    }
}
