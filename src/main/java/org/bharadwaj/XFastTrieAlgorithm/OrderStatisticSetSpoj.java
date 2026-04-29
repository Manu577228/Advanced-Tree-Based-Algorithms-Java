package org.bharadwaj.XFastTrieAlgorithm;

import java.util.*;
import java.io.*;

public class OrderStatisticSetSpoj {
    static final int BITS = 18;
    static final int MAXN = 1 << BITS;
    static int[] ch0, ch1, dmin, dmax;
    static int nodeCount = 0;
    static final int MAX_NODES = BITS * MAXN / 4 + 10;
    static HashMap<Integer, Integer>[] levelMap;
    static int[] nxt = new int[MAXN + 2];
    static int[] prv = new int[MAXN + 2];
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
            int np = pos + pw;
            if (np <= MAXN && bit[np] < k) {
                pos = np;
                k -= bit[pos];
            }
        }

        return pos;
    }

    static int newNode() {
        int id = ++nodeCount;
        ch0[id] = ch1[id] = -1;
        dmin[id] = dmax[id] = -1;
        return id;
    }

    static void init() {
        ch0 = new int[MAX_NODES];
        ch1 = new int[MAX_NODES];
        dmin = new int[MAX_NODES];
        dmax = new int[MAX_NODES];

        levelMap = new HashMap[BITS + 1];
        for (int i = 0; i <= BITS; i++) levelMap[i] = new HashMap<>();

        nxt[MAXN + 1] = MAXN;
        prv[MAXN] = MAXN + 1;
    }

    static int findSucc(int x) {
        int lo = 0, hi = BITS;
        int bestLevl = -1, bestNode = -1;

        while (lo <= hi) {
            int mid = (lo + hi) >> 1;

            int pfx = x >>> (BITS - mid);

            Integer nid = levelMap[mid].get(pfx);

            if (nid != null) {
                bestLevl = mid;
                bestNode = nid;
                lo = mid + 1;
            } else {
                hi = mid - 1;
            }
        }

        if (bestLevl < 0) return MAXN;

        if (bestLevl == BITS)
            return nxt[x] == MAXN ? MAXN : nxt[x];

        int cb = (x >>> (BITS - bestLevl - 1)) & 1;

        if (cb == 0) {
            int rc = ch1[bestNode];
            return (rc == -1) ? MAXN : dmin[rc];
        } else {
            int maxLeaf = dmax[bestNode];
            if (maxLeaf == -1) return MAXN;
            return nxt[maxLeaf] == MAXN ? MAXN : nxt[maxLeaf];
        }
    }

    static void insert(int x) {
        if (levelMap[BITS].containsKey(x)) return;

        int succ = findSucc(x);
        int pred = (succ == MAXN) ? prv[MAXN] : prv[succ];

        nxt[x] = succ;
        prv[x] = pred;

        if (pred == MAXN + 1) nxt[MAXN + 1] = x;
        else nxt[pred] = x;

        if (succ == MAXN) prv[MAXN] = x;
        else prv[succ] = x;

        for (int lvl = 0; lvl <= BITS; lvl++) {
            int pfx = x >>> (BITS - lvl);
            int nid;

            if (levelMap[lvl].containsKey(pfx)) {
                nid = levelMap[lvl].get(pfx);
            } else {
                nid = newNode();
                levelMap[lvl].put(pfx, nid);

                if (lvl > 0) {
                    int parentPfx = pfx >>> 1;
                    int parentId = levelMap[lvl - 1].get(parentPfx);

                    if ((pfx & 1) == 0) ch0[parentId] = nid;
                    else ch1[parentId] = nid;
                }
            }

            if (dmin[nid] == -1 || x < dmin[nid]) dmin[nid] = x;
            if (dmax[nid] == -1 || x > dmax[nid]) dmax[nid] = x;
        }

        bitUpd(x, 1);
        sz++;
    }

    static void delete(int x) {
        if (!levelMap[BITS].containsKey(x)) return;

        int p = prv[x], n = nxt[x];

        if (p == MAXN + 1) nxt[MAXN + 1] = n;
        else nxt[p] = n;

        if (n == MAXN) prv[MAXN] = p;
        else prv[n] = p;

        for (int lvl = BITS; lvl >= 0; lvl--) {
            int pfx = x >>> (BITS - lvl);
            int nid = levelMap[lvl].get(pfx);

            if (lvl == BITS) {
                levelMap[lvl].remove(pfx);

                if (lvl > 0) {
                    int parentPfx = pfx >>> 1;
                    int parentId = levelMap[lvl - 1].get(parentPfx);

                    if ((pfx & 1) == 0) ch0[parentId] = -1;
                    else ch1[parentId] = -1;
                }
            } else {
                int lc = ch0[nid], rc = ch1[nid];
                if (lc == -1 && rc == -1) {
                    levelMap[lvl].remove(pfx);

                    if (lvl > 0) {
                        int parentPfx = pfx >>> 1;
                        int parentId = levelMap[lvl - 1].get(parentPfx);

                        if ((pfx & 1) == 0) ch0[parentId] = -1;
                        else ch1[parentId] = -1;
                    }
                } else {
                    if (lc != -1 && rc != -1) {
                        dmin[nid] = dmin[lc];
                        dmax[nid] = dmax[rc];
                    } else if (lc != -1) {
                        dmin[nid] = dmin[lc];
                        dmax[nid] = dmax[lc];
                    } else {
                        dmin[nid] = dmin[rc];
                        dmax[nid] = dmax[rc];
                    }
                }
            }
        }

        bitUpd(x, -1);
        sz--;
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
        for (int i = 0; i < vc; i++)
            if (i == 0 || valsBuf[i] != valsBuf[i - 1]) valsBuf[ulen++] = valsBuf[i];
        vals = Arrays.copyOf(valsBuf, ulen);

        init();
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < Q; i++) {
            char op = ops[i];
            int param = params[i];

            if (op == 'I') {
                int c = Arrays.binarySearch(vals, param);
                if (c >= 0) insert(c);

            } else if (op == 'D') {
                int c = Arrays.binarySearch(vals, param);
                if (c >= 0) delete(c);

            } else if (op == 'C') {
                int c = Arrays.binarySearch(vals, param);
                int cnt;
                if (c >= 0) cnt = c > 0 ? bitQry(c - 1) : 0;
                else {
                    int ins = -c - 1;
                    cnt = ins > 0 ? bitQry(ins - 1) : 0;
                }
                sb.append(cnt).append('\n');

            } else {
                if (param > sz) sb.append("invalid\n");
                else sb.append(vals[bitKth(param)]).append('\n');
            }
        }

        System.out.print(sb);
    }
}
