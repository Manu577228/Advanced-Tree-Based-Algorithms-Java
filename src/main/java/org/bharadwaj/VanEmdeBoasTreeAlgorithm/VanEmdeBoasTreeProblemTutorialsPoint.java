package org.bharadwaj.VanEmdeBoasTreeAlgorithm;

import java.io.*;
import java.util.*;

public class VanEmdeBoasTreeProblemTutorialsPoint {
    static class VEB {
        int u, min, max;
        VEB summary;
        VEB[] clusters;

        VEB(int u) {
            this.u = u;

            this.min = -1;
            this.max = -1;

            if (u > 2) {
                int up = upperSqrt(u);
                int lo = lowerSqrt(u);

                summary = new VEB(up);
                clusters = new VEB[up];

                for (int i = 0; i < up; i++)
                    clusters[i] = new VEB(lo);
            }
        }

        int upperSqrt(int u) {
            return (int) Math.pow(2, Math.ceil(Math.log(u) / Math.log(2) / 2));
        }

        int lowerSqrt(int u) {
            return (int) Math.pow(2, Math.floor(Math.log(u) / Math.log(2) / 2));
        }

        int high(int x) {
            return x / lowerSqrt(u);
        }

        int low(int x) {
            return x % lowerSqrt(u);
        }

        int idx(int x, int y) {
            return x * lowerSqrt(u) + y;
        }

        boolean contains(int x) {
            if (x == min || x == max) return true;
            if (u <= 2) return false;
            return clusters[high(x)].contains(low(x));
        }

        void insert(int x) {
            if (min == -1) {
                min = max = x;
                return;
            }

            if (x < min) {
                int t = x;
                x = min;
                min = t;
            }

            if (u > 2) {
                int h = high(x);
                int l = low(x);

                if (clusters[h].min == -1) {
                    summary.insert(h);
                    clusters[h].min = clusters[h].max = l;
                } else {
                    clusters[h].insert(l);
                }
            }

            if (x > max) max = x;
        }

        void delete(int x) {
            if (min == max) {
                min = max = -1;
                return;
            }

            if (u <= 2) {
                min = max = (x == 0) ? 1 : 0;
                return;
            }

            if (x == min) {
                int fc = summary.min;
                x = idx(fc, clusters[fc].min);
                min = x;
            }

            int h = high(x);
            int l = low(x);

            clusters[h].delete(l);

            if (clusters[h].min == -1) {
                summary.delete(h);

                if (x == max)
                    max = (summary.max == -1) ? min : idx(summary.max, clusters[summary.max].max);
            } else if (x == max) {
                max = idx(h, clusters[h].max);
            }
        }

        int successor(int x) {
            if (u <= 2)
                return (x == 0 && max == 1) ? 1 : -1;

            if (min != -1 && x < min)
                return min;

            int h = high(x);
            int l = low(x);

            if (clusters[h].max != -1 && l < clusters[h].max)
                return idx(h, clusters[h].successor(l));

            int sc = summary.successor(h);

            if (sc == -1) return -1;

            return idx(sc, clusters[sc].min);
        }

        int predecessor(int x) {
            if (u <= 2)
                return (x == 1 && min == 0) ? 0 : -1;

            if (max != -1 && x > max)
                return max;

            int h = high(x);
            int l = low(x);

            if (clusters[h].min != -1 && l > clusters[h].min)
                return idx(h, clusters[h].predecessor(l));

            int pc = summary.predecessor(h);

            if (pc == -1)
                return (min != -1 && x > min) ? min : -1;

            return idx(pc, clusters[pc].max);

        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String full = "";
        String line;
        while ((line = br.readLine()) != null)
            full += line.trim() + " ";
        full = full.trim();

        // strip outer brackets if present: [["insert",5],["insert",10],...]
        if (full.startsWith("[")) full = full.substring(1);
        if (full.endsWith("]")) full = full.substring(0, full.length() - 1);

        // split into individual operation tokens like ["insert",5]
        List<String[]> ops = new ArrayList<>();
        int i = 0;
        while (i < full.length()) {
            if (full.charAt(i) == '[') {
                int j = full.indexOf(']', i);
                String token = full.substring(i + 1, j); // insert",5  or  "predecessor",12
                token = token.replace("\"", "").trim();
                String[] parts = token.split(",");
                if (parts.length >= 2)
                    ops.add(new String[]{parts[0].trim(), parts[1].trim()});
                i = j + 1;
            } else {
                i++;
            }
        }

        VEB veb = new VEB(65536);
        List<String> results = new ArrayList<>();

        for (String[] op : ops) {
            int x = Integer.parseInt(op[1]);
            switch (op[0]) {
                case "insert":      veb.insert(x); break;
                case "delete":      veb.delete(x); break;
                case "contains":    results.add(String.valueOf(veb.contains(x))); break;
                case "successor":   results.add(String.valueOf(veb.successor(x))); break;
                case "predecessor": results.add(String.valueOf(veb.predecessor(x))); break;
            }
        }

        StringBuilder sb = new StringBuilder("[");
        for (int k = 0; k < results.size(); k++) {
            sb.append(results.get(k));
            if (k < results.size() - 1) sb.append(", ");
        }
        sb.append("]");
        System.out.println(sb.toString());
    }

}
