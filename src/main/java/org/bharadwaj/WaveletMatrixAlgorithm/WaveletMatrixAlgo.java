package org.bharadwaj.WaveletMatrixAlgorithm;

//A Wavelet Matrix is a compact data structure that
//stores an array in a layered bitwise form to
//support fast range queries.
//It allows operations like k-th smallest, rank (frequency),
//and range count in log(maxValue) time.
//It is a refinement of the Wavelet Tree with better memory
//locality and simpler indexing.

import java.io.*;
import java.util.*;

public class WaveletMatrixAlgo {
    static class WaveletMatrix {
        int n;
        int maxLog;
        int[][] bit;
        int[][] pref;
        int[] mid;

        WaveletMatrix(int[] arr, int maxLog) {
            this.n = arr.length;
            this.maxLog = maxLog;

            bit = new int[maxLog][n];
            pref = new int[maxLog][n + 1];
            mid = new int[maxLog];

            int[] curr = arr.clone();
            int[] next = new int[n];

            for (int level = maxLog - 1; level >= 0; level--) {
                int zeroCount = 0;

                for (int i = 0; i < n; i++) {
                    bit[level][i] = (curr[i] >> level) & 1;
                    if (bit[level][i] == 0) zeroCount++;
                }

                mid[level] = zeroCount;

                for (int i = 0; i < n; i++) {
                    pref[level][i + 1] = pref[level][i] + bit[level][i];
                }

                int left = 0, right = zeroCount;

                for (int i = 0; i < n; i++) {
                    if (bit[level][i] == 0) {
                        next[left++] = curr[i];
                    } else {
                        next[right++] = curr[i];
                    }
                }

                System.arraycopy(next, 0, curr, 0, n);
            }
        }

        int kth(int l, int r, int k) {
            int res = 0;

            for (int level = maxLog - 1; level >= 0; level--) {
                int onesLeft = pref[level][l];
                int onesRight = pref[level][r];
                int ones = onesRight - onesLeft;

                int zeros = (r - l) - ones;

                if (k < zeros) {
                    l = l - onesLeft;
                    r = r - onesRight;
                } else {
                    res |= (1 << level);
                    k -= zeros;

                    l = mid[level] + onesLeft;
                    r = mid[level] + onesRight;
                }
            }

            return res;
        }

        int countLessEqual(int l, int r, int x) {
            int cnt = 0;

            for (int level = maxLog - 1; level >= 0; level--) {
                int bitVal = (x >> level) & 1;

                int onesLeft = pref[level][l];
                int onesRight = pref[level][r];

                if (bitVal == 1) {
                    int zeros = (r - l) - (onesRight - onesLeft);
                    cnt += zeros;

                    l = mid[level] + onesLeft;
                    r = mid[level] + onesRight;
                } else {
                    l = l - onesLeft;
                    r = r - onesRight;
                }
            }

            return cnt;
        }

        int access(int i) {
            int res = 0;

            for (int level = maxLog - 1; level >= 0; level--) {
                int b = bit[level][i];

                if (b == 1) {
                    res |= (1 << level);

                    i = mid[level] + pref[level][i];
                } else {
                    i = i - pref[level][i];
                }
            }

            return res;
        }
    }

    public static void main(String[] args) throws Exception {

        PrintWriter out = new PrintWriter(System.out);


        int[] arr = {5, 1, 4, 2};

        WaveletMatrix wm = new WaveletMatrix(arr, 3);


        out.println("kth smallest (0,4,2): " + wm.kth(0, 4, 2));


        out.println("count <= 3: " + wm.countLessEqual(0, 4, 3));


        out.println("access index 2: " + wm.access(2));


        out.flush();
    }
}
