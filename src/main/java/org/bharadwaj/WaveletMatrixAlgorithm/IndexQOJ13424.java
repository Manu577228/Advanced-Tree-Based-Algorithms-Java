package org.bharadwaj.WaveletMatrixAlgorithm;

import java.io.*;
import java.util.*;

public class IndexQOJ13424 {
    static int n, LOG;

    static int[][] prefix;

    static int[] zerosCount;

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine());

        n = Integer.parseInt(st.nextToken());
        int q = Integer.parseInt(st.nextToken());

        st = new StringTokenizer(br.readLine());
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = Integer.parseInt(st.nextToken());

        LOG = 18;

        prefix = new int[LOG][n + 1];
        zerosCount = new int[LOG];

        int[] curr = Arrays.copyOf(a, n);

        for (int lev = LOG - 1; lev >= 0; lev--) {
            int[] left = new int[n];
            int[] right = new int[n];

            int lc = 0;
            int rc = 0;

            for (int i = 0; i < n; i++) {
                int bit = (curr[i] >> lev) & 1;
                prefix[lev][i + 1] = prefix[lev][i] + (1 - bit);

                if (bit == 0) left[lc++] = curr[i];
                else right[rc++] = curr[i];
            }

            zerosCount[lev] = lc;

            System.arraycopy(left, 0, curr, 0, lc);
            System.arraycopy(right, 0, curr, lc, rc);
        }

        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < q; i++) {
            st = new StringTokenizer(br.readLine());

            int l = Integer.parseInt(st.nextToken()) - 1;
            int r = Integer.parseInt(st.nextToken());

            sb.append(hindex(l, r)).append('\n');
        }

        System.out.println(sb);
    }

    static int countGeq(int l, int r, int val) {
        int geq = 0;

        int cl = l;
        int cr = r;

        for (int lev = LOG - 1; lev >= 0; lev--) {

            int zerosL = prefix[lev][cl];
            int zerosR = prefix[lev][cr];

            int bit = (val >> lev) & 1;

            if (bit == 0) {
                geq += (cr - cl) - (zerosR - zerosL);

                cl = zerosL;
                cr = zerosR;
            } else {
                cl = zerosCount[lev] + (cl - zerosL);
                cr = zerosCount[lev] + (cr - zerosR);
            }
        }

        geq += (cr - cl);
        return geq;
    }

    static int hindex(int l, int r) {
        int lo = 1;
        int hi = r - l;
        int ans = 0;

        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;

            if (countGeq(l, r, mid) >= mid) {
                ans = mid;
                lo = mid + 1;
            } else {
                hi = mid - 1;
            }
        }

        return ans;
    }
}
