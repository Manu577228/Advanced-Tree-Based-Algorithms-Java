package org.bharadwaj.ImplicitPersistentSegmentTree;

import java.io.*;
import java.util.*;

public class DQUERYSPOJ {
    static int[] l;
    static int[] r;
    static int[] cnt;
    static int sz = 0;

    static int update(int prev, int lo, int hi, int pos, int val) {
        int node = ++sz;
        l[node] = l[prev];
        r[node] = r[prev];

        cnt[node] = cnt[prev] + val;

        if (lo == hi) return node;

        int mid = (lo + hi) >> 1;

        if (pos <= mid)
            l[node] = update(l[prev], lo, mid, pos, val);
        else
            r[node] = update(r[prev], mid + 1, hi, pos, val);

        return node;
    }

    static int query(int node, int lo, int hi, int ql, int qr) {
        if (node == 0 || ql > qr) return 0;

        if (ql <= lo && hi <= qr) return cnt[node];

        int mid = (lo + hi) >> 1;

        int res = 0;

        if (ql <= mid)
            res += query(l[node], lo, mid, ql, qr);

        if (qr > mid)
            res += query(r[node], mid + 1, hi, ql, qr);

        return res;
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        int n = Integer.parseInt(br.readLine().trim());
        StringTokenizer st = new StringTokenizer(br.readLine());
        int[] a = new int[n+1];
        for (int i = 1; i <= n; i++) a[i] = Integer.parseInt(st.nextToken());

        int MAXNODES = n * 40 + 10;
        l = new int[MAXNODES]; r = new int[MAXNODES]; cnt = new int[MAXNODES];

        int[] roots = new int[n+1];
        int[] last  = new int[1_000_001];

        for (int i = 1; i <= n; i++) {
            int tmp = roots[i-1];
            if (last[a[i]] != 0) tmp = update(tmp, 1, n, last[a[i]], -1);
            roots[i] = update(tmp, 1, n, i, +1);
            last[a[i]] = i;
        }

        int q = Integer.parseInt(br.readLine().trim());
        StringBuilder sb = new StringBuilder();
        while (q-- > 0) {
            st = new StringTokenizer(br.readLine());
            int ql = Integer.parseInt(st.nextToken());
            int qr = Integer.parseInt(st.nextToken());
            sb.append(query(roots[qr], 1, n, ql, qr)).append('\n');
        }
        System.out.print(sb);
    }
}
