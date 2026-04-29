package org.bharadwaj.YFastTrieAlgorithm;

import java.util.*;
import java.io.*;

public class OrderStatisticSetSPOJ {

    static final int BITS = 18;
    static final int MAXN = 1 << BITS;
    static final int CLUSTER_SIZE = BITS;

    static HashMap<Integer, int[]>[] lss;
    static int[] nxt = new int[MAXN + 2];
    static int[] prv = new int[MAXN + 2];

    static TreeMap<Integer, TreeMap<Integer, Boolean>> clusters = new TreeMap<>();

    static int[] bit = new int[MAXN + 2];
    static int sz = 0;

    static int[] vals;

    static void bitUpd(int i, int v) {
        for (i++; i <= MAXN; i += i & -i) bit[i] += v;
    }

    static int bitQry(int i) {
        int s = 0;
        for (i++; i > 0; i -= i & -i) s += bit[i];
        return s;
    }

    static int bitKth(int k) {
        int pos = 0;
        for (int pw = 1 << 17; pw > 0; pw >>= 1) {
            int npos = pos + pw;
            if (npos <= MAXN && bit[npos] < k) {
                pos = npos;
                k -= bit[pos];
            }
        }
        return pos;
    }

    @SuppressWarnings("unchecked")
    static void xftInit() {
        lss = new HashMap[BITS + 1];
        for (int i = 0; i <= BITS; i++) lss[i] = new HashMap<>();
        nxt[MAXN + 1] = MAXN;
        prv[MAXN] = MAXN + 1;
    }

    static int xftFindSucc(int x) {
        if (!lss[0].containsKey(0)) return MAXN;
        int lo = 0, hi = BITS, best = -1, bestLvl = -1;
        for (; lo <= hi; ) {
            int mid = (lo + hi) / 2;
            int pfx = x >> (BITS - mid);
            if (lss[mid].containsKey(pfx)) { best = pfx; bestLvl = mid; lo = mid + 1; }
            else hi = mid - 1;
        }
        if (bestLvl == BITS) return best;
        int[] node = lss[bestLvl].get(best);
        int cb = (x >> (BITS - bestLvl - 1)) & 1;
        if (cb == 0) return node[2] != -1 ? node[2] : MAXN;
        else { int pred = node[3] != -1 ? node[3] : -1; return pred != -1 ? nxt[pred] : MAXN; }
    }

    static void xftInsert(int x) {
        if (lss[BITS].containsKey(x)) return;
        int succ = xftFindSucc(x);
        int pred = succ == MAXN ? prv[MAXN] : prv[succ];
        nxt[x] = succ; prv[x] = pred;
        if (succ == MAXN) prv[MAXN] = x; else prv[succ] = x;
        if (pred == MAXN + 1) nxt[MAXN + 1] = x; else nxt[pred] = x;
        for (int lvl = 0; lvl <= BITS; lvl++) {
            int pfx = x >> (BITS - lvl);
            if (lvl == BITS) { lss[lvl].put(pfx, new int[]{-1,-1,-1,-1}); break; }
            int[] node = lss[lvl].computeIfAbsent(pfx, k -> new int[]{-1,-1,-1,-1});
            int cb = (x >> (BITS - lvl - 1)) & 1;
            if (cb == 0) { node[0] = 1; if (node[1] == -1 && (node[3] == -1 || x > node[3])) node[3] = x; }
            else          { node[1] = 1; if (node[0] == -1 && (node[2] == -1 || x < node[2])) node[2] = x; }
        }
    }

    static void xftDelete(int x) {
        if (!lss[BITS].containsKey(x)) return;
        int p = prv[x], n = nxt[x];
        if (p == MAXN + 1) nxt[MAXN + 1] = n; else nxt[p] = n;
        if (n == MAXN) prv[MAXN] = p; else prv[n] = p;
        lss[BITS].remove(x);
        for (int lvl = BITS - 1; lvl >= 0; lvl--) {
            int pfx = x >> (BITS - lvl);
            int cb = (x >> (BITS - lvl - 1)) & 1;
            int childPfx = x >> (BITS - lvl - 1);
            int[] node = lss[lvl].get(pfx);
            if (node == null) break;
            if (!lss[lvl + 1].containsKey(childPfx)) {
                if (cb == 0) { node[0] = -1; if (node[1] == -1) node[3] = -1; else if (node[3] == x) node[3] = (p != MAXN + 1 ? p : -1); }
                else          { node[1] = -1; if (node[0] == -1) node[2] = -1; else if (node[2] == x) node[2] = (n != MAXN ? n : -1); }
                if (node[0] == -1 && node[1] == -1) lss[lvl].remove(pfx);
            } else {
                if (cb == 0 && node[1] == -1 && node[3] == x) node[3] = (p != MAXN + 1 ? p : -1);
                if (cb == 1 && node[0] == -1 && node[2] == x) node[2] = (n != MAXN ? n : -1);
                break;
            }
        }
    }

    static Map.Entry<Integer, TreeMap<Integer, Boolean>> findCluster(int x) {
        Map.Entry<Integer, TreeMap<Integer, Boolean>> e = clusters.floorEntry(x);
        if (e == null) e = clusters.ceilingEntry(x);
        return e;
    }

    static void yftInsert(int x) {
        if (sz > 0 && x < MAXN && bitQry(x) - (x > 0 ? bitQry(x - 1) : 0) > 0) return;

        if (clusters.isEmpty()) {
            TreeMap<Integer, Boolean> c = new TreeMap<>();
            c.put(x, Boolean.TRUE);
            clusters.put(x, c);
            xftInsert(x);
            bitUpd(x, 1);
            sz++;
            return;
        }

        Map.Entry<Integer, TreeMap<Integer, Boolean>> ce = clusters.floorEntry(x);
        if (ce == null) ce = clusters.ceilingEntry(x);
        TreeMap<Integer, Boolean> cluster = ce.getValue();
        int oldRep = ce.getKey();

        cluster.put(x, Boolean.TRUE);
        bitUpd(x, 1);
        sz++;

        if (x < oldRep) {
            clusters.remove(oldRep);
            clusters.put(x, cluster);
            xftDelete(oldRep);
            xftInsert(x);
        }

        if (cluster.size() > 2 * CLUSTER_SIZE) {
            int curRep = (x < oldRep) ? x : oldRep;
            splitCluster(curRep, cluster);
        }
    }

    static void splitCluster(int rep, TreeMap<Integer, Boolean> cluster) {
        int half = cluster.size() / 2;
        TreeMap<Integer, Boolean> right = new TreeMap<>();
        Iterator<Integer> it = cluster.keySet().iterator();
        int cnt = 0;
        List<Integer> toMove = new ArrayList<>();
        while (it.hasNext()) {
            int v = it.next();
            if (cnt >= half) toMove.add(v);
            cnt++;
        }
        for (int v : toMove) { cluster.remove(v); right.put(v, Boolean.TRUE); }
        int newRep = right.firstKey();
        clusters.put(newRep, right);
        xftInsert(newRep);
    }

    static void yftDelete(int x) {
        Map.Entry<Integer, TreeMap<Integer, Boolean>> ce = clusters.floorEntry(x);
        if (ce == null) ce = clusters.ceilingEntry(x);
        if (ce == null) return;
        TreeMap<Integer, Boolean> cluster = ce.getValue();
        if (!cluster.containsKey(x)) return;

        int oldRep = ce.getKey();
        cluster.remove(x);
        bitUpd(x, -1);
        sz--;

        if (cluster.isEmpty()) {
            clusters.remove(oldRep);
            xftDelete(oldRep);
            return;
        }

        if (x == oldRep) {
            int newRep = cluster.firstKey();
            clusters.remove(oldRep);
            clusters.put(newRep, cluster);
            xftDelete(oldRep);
            xftInsert(newRep);
        }

        if (cluster.size() < CLUSTER_SIZE / 2) {
            int curRep = cluster.isEmpty() ? -1 : cluster.firstKey();
            if (curRep == -1) return;
            Map.Entry<Integer, TreeMap<Integer, Boolean>> neighbor = clusters.higherEntry(curRep);
            if (neighbor == null) neighbor = clusters.lowerEntry(curRep);
            if (neighbor == null) return;

            TreeMap<Integer, Boolean> nbCluster = neighbor.getValue();
            int nbRep = neighbor.getKey();

            if (curRep < nbRep) {
                for (int v : nbCluster.keySet()) cluster.put(v, Boolean.TRUE);
                clusters.remove(nbRep);
                xftDelete(nbRep);
                if (cluster.size() > 2 * CLUSTER_SIZE) splitCluster(curRep, cluster);
            } else {
                for (int v : cluster.keySet()) nbCluster.put(v, Boolean.TRUE);
                clusters.remove(curRep);
                xftDelete(curRep);
                if (nbCluster.size() > 2 * CLUSTER_SIZE) splitCluster(nbRep, nbCluster);
            }
        }
    }

    static int yftCountLess(int x) {
        return x > 0 ? bitQry(x - 1) : 0;
    }

    static int yftKth(int k) {
        return bitKth(k);
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        int Q = Integer.parseInt(br.readLine().trim());
        char[] ops = new char[Q];
        int[] params = new int[Q];
        int[] valsBuf = new int[Q];
        int vc = 0;
        for (int i = 0; i < Q; i++) {
            StringTokenizer st = new StringTokenizer(br.readLine());
            ops[i] = st.nextToken().charAt(0);
            params[i] = Integer.parseInt(st.nextToken());
            if (ops[i] != 'K') valsBuf[vc++] = params[i];
        }
        valsBuf = Arrays.copyOf(valsBuf, vc);
        Arrays.sort(valsBuf);
        int ulen = 0;
        for (int i = 0; i < vc; i++) if (i == 0 || valsBuf[i] != valsBuf[i-1]) valsBuf[ulen++] = valsBuf[i];
        vals = Arrays.copyOf(valsBuf, ulen);

        xftInit();
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < Q; i++) {
            char op = ops[i];
            int param = params[i];
            if (op == 'I') {
                int c = Arrays.binarySearch(vals, param);
                if (c >= 0) yftInsert(c);
            } else if (op == 'D') {
                int c = Arrays.binarySearch(vals, param);
                if (c >= 0) yftDelete(c);
            } else if (op == 'C') {
                int c = Arrays.binarySearch(vals, param);
                int cnt;
                if (c >= 0) cnt = yftCountLess(c);
                else { int ins = -c - 1; cnt = ins > 0 ? bitQry(ins - 1) : 0; }
                sb.append(cnt).append('\n');
            } else {
                if (param > sz) sb.append("invalid\n");
                else sb.append(vals[yftKth(param)]).append('\n');
            }
        }
        System.out.print(sb);
    }
}
