package org.bharadwaj.KineticHeapAlgorithm;


import java.util.*;

public class KineticHeap {
    public static class Element {
        final int id;
        double slope;
        double intercept;

        public Element(int id, double slope, double intercept) {
            this.id = id;
            this.slope = slope;
            this.intercept = intercept;
        }

        double posAt(double t) {
            return slope * t + intercept;
        }

        @Override
        public String toString() {
            return String.format("E%d(%.1ft%+.1f)", id, slope, intercept);
        }
    }

    private static class Certificate implements Comparable<Certificate> {
        final int parentIdx, childIdx;
        double failTime;
        boolean valid;

        Certificate(int parentIdx, int childIdx, double failTime) {
            this.parentIdx = parentIdx;
            this.childIdx = childIdx;
            this.failTime = failTime;
            this.valid = true;
        }

        @Override
        public int compareTo(Certificate o) {
            return Double.compare(this.failTime, o.failTime);
        }
    }

    private final List<Element> heap;
    private final List<Certificate> certs;
    private final PriorityQueue<Certificate> eventQueue;
    private double currentTime;

    public KineticHeap() {
        heap = new ArrayList<>();
        certs = new ArrayList<>();
        eventQueue = new PriorityQueue<>();
        currentTime = 0;
    }

    private static int parent(int i) { return (i - 1) / 2; }
    private static int left(int i)   { return 2 * i + 1; }
    private static int right(int i)  { return 2 * i + 2; }

    private double failTime(int pIdx, int cIdx) {
        Element p = heap.get(pIdx), c = heap.get(cIdx);
        double ds = c.slope - p.slope;
        double di = c.intercept - p.intercept;
        if (ds >= 0) return Double.MAX_VALUE;
        double t = -di / ds;
        return t > currentTime ? t : Double.MAX_VALUE;
    }

    private void invalidCert(int i) {
        if (i < certs.size() && certs.get(i) != null) {
            certs.get(i).valid = false;
            certs.set(i, null);
        }
    }

    private void createCert(int i) {
        if (i == 0) {
            if (!certs.isEmpty()) certs.set(0, null);
            return;
        }
        Certificate cert = new Certificate(parent(i), i, failTime(parent(i), i));
        certs.set(i, cert);
        eventQueue.add(cert);
    }

    private void swap(int i, int j) {
        Collections.swap(heap, i, j);
        invalidCert(i);
        invalidCert(j);
    }

    private void siftUp(int i) {
        while (i > 0) {
            int p = parent(i);
            if (heap.get(i).posAt(currentTime) < heap.get(p).posAt(currentTime)) {
                swap(p, i);
                invalidCert(i);
                createCert(i);
                i = p;
            } else break;
        }
        invalidCert(i);
        createCert(i);
    }

    private void siftDown(int i) {
        int n = heap.size();
        while (true) {
            int s = i, l = left(i), r = right(i);
            if (l < n && heap.get(l).posAt(currentTime) < heap.get(s).posAt(currentTime)) s = l;
            if (r < n && heap.get(r).posAt(currentTime) < heap.get(s).posAt(currentTime)) s = r;
            if (s == i) break;
            swap(i, s);
            invalidCert(s);
            createCert(s);
            i = s;
        }
        invalidCert(i);
        createCert(i);
    }

    public void insert(Element e) {
        heap.add(e);
        certs.add(null);
        siftUp(heap.size() - 1);
    }

    public Element peekMin() {
        if (heap.isEmpty()) throw new NoSuchElementException();
        return heap.get(0);
    }

    public Element deleteMin() {
        if (heap.isEmpty()) throw new NoSuchElementException();
        Element min = heap.get(0);
        int last = heap.size() - 1;
        invalidCert(0);
        heap.set(0, heap.get(last));
        certs.set(0, null);
        heap.remove(last);
        certs.remove(last);
        if (!heap.isEmpty()) siftDown(0);
        return min;
    }

    public void advance(double t) {
        if (t < currentTime) throw new IllegalArgumentException();
        while (!eventQueue.isEmpty()) {
            Certificate cert = eventQueue.peek();
            if (!cert.valid) { eventQueue.poll(); continue; }
            if (cert.failTime > t) break;
            eventQueue.poll();
            cert.valid = false;
            int pIdx = cert.parentIdx, cIdx = cert.childIdx;
            if (pIdx >= heap.size() || cIdx >= heap.size()) continue;
            if (parent(cIdx) != pIdx) continue;
            currentTime = cert.failTime;
            swap(pIdx, cIdx);
            siftUp(pIdx);
            siftDown(cIdx);
        }
        currentTime = t;
    }

    public int size() { return heap.size(); }
    public double currentTime() { return currentTime; }

    public static void main(String[] args) {
        KineticHeap kh = new KineticHeap();
        kh.insert(new Element(1, -3.0, 10.0));
        kh.insert(new Element(2,  1.0,  5.0));
        kh.insert(new Element(3, -1.0,  8.0));
        kh.insert(new Element(4,  2.0,  2.0));
        double[] checkpoints = {0.0, 1.0, 1.6, 2.0, 3.0, 5.0, 8.0};
        System.out.println("time  |  min element  |  pos at t");
        for (double t : checkpoints) {
            kh.advance(t);
            Element min = kh.peekMin();
            System.out.printf("t=%.1f -> %s -> %.3f%n", t, min, min.posAt(t));
        }
    }
}