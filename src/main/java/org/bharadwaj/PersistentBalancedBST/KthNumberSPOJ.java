package org.bharadwaj.PersistentBalancedBST;

import java.io.*;
import java.util.*;

public class KthNumberSPOJ {
    static int[] lc, rc, ht, sz, key;
    static int nc;

    static int node(int k) {
        int p = nc++;
        key[p] = k;
        ht[p] = 1;
        sz[p] = 1;
        lc[p] = rc[p] = 0;
        return p;
    }

    static int copy(int p) {
        int c = nc++;
        key[c] = key[p];
        ht[c] = ht[p];
        sz[c] = sz[p];
        lc[c] = lc[p];
        rc[c] = rc[p];
        return c;
    }

    static void pull(int p) {
        ht[p] = 1 + Math.max(ht[lc[p]], ht[rc[p]]);
        sz[p] = 1 + sz[lc[p]] + sz[rc[p]];
    }

    static int bal(int p) {
        return ht[lc[p]] - ht[rc[p]];
    }

    static int rotR(int p) {
        int cp = copy(p);
        int cl = copy(lc[cp]);

        lc[cp] = rc[cl];
        rc[cl] = cp;

        pull(cp);
        pull(cl);
        return cl;
    }

    static int rotL(int p) {
        int cp = copy(p);
        int cr = copy(rc[cp]);

        rc[cp] = lc[cr];
        lc[cr] = cp;

        pull(cp);
        pull(cr);
        return cr;
    }

    static int fix(int p) {
        pull(p);
        int b = bal(p);

        if (b > 1) {
            if (bal(lc[p]) < 0) lc[p] = rotL(lc[p]);
            return rotR(p);
        }

        if (b < -1) {
            if (bal(rc[p]) > 0) rc[p] = rotR(rc[p]);
            return rotL(p);
        }

        return p;
    }

    static int ins(int p, int k) {
        if (p == 0) return node(k);

        int c = copy(p);

        if (k < key[c]) lc[c] = ins(lc[c], k);
        else if (k > key[c]) rc[c] = ins(rc[c], k);
        else {
            sz[c]++;
            return c;
        }

        return fix(c);
    }

    static int countLeq(int p, int k) {
        int res = 0;

        while (p != 0) {
            if (key[p] == k) {
                res += sz[lc[p]] + 1;
                break;
            } else if (k > key[p]) {
                res += sz[lc[p]] + 1;
                p = rc[p];
            } else {
                p = lc[p];
            }
        }

        return res;
    }

    public static void main(String[] args) throws IOException {

        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine());

        int N = Integer.parseInt(st.nextToken());
        int M = Integer.parseInt(st.nextToken());

        int[] a = new int[N+1];
        int[] s = new int[N];

        st = new StringTokenizer(br.readLine());
        for (int i = 1; i <= N; i++)
            s[i-1] = a[i] = Integer.parseInt(st.nextToken());

        Arrays.sort(s);
        int[] comp = s;
        int csz = N;

        int[] ca = new int[N+1];
        for (int i = 1; i <= N; i++)
            ca[i] = Arrays.binarySearch(comp, 0, csz, a[i]);

        int POOL = N * 40 + 10;
        lc  = new int[POOL];
        rc  = new int[POOL];
        ht  = new int[POOL];
        sz  = new int[POOL];
        key = new int[POOL];
        nc  = 1;

        int[] roots = new int[N+1];
        for (int i = 1; i <= N; i++)
            roots[i] = ins(roots[i-1], ca[i]);

        StringBuilder sb = new StringBuilder();

        for (int q = 0; q < M; q++) {

            st = new StringTokenizer(br.readLine());

            int l = Integer.parseInt(st.nextToken());
            int r = Integer.parseInt(st.nextToken());
            int k = Integer.parseInt(st.nextToken());

            int lo = 0, hi = csz - 1, ans = hi;

            while (lo <= hi) {
                int mid = (lo + hi) >>> 1;

                int cnt = countLeq(roots[r], mid)
                        - countLeq(roots[l-1], mid);

                if (cnt >= k) {
                    ans = mid;
                    hi = mid - 1;
                } else {
                    lo = mid + 1;
                }
            }

            sb.append(comp[ans]).append('\n');
        }

        System.out.print(sb);
    }
}
