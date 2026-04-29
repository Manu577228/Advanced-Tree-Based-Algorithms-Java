package org.bharadwaj.PersistentBalancedBST;

//A Persistent Balanced BST maintains multiple
//versions of a balanced tree (like AVL) where every update
//    (insert/delete) creates a new version without
//modifying old ones.
//It uses path copying to preserve previous states
//        while ensuring O(log n) operations.

import java.io.*;

public class PersistentBalancedBSTAlgorithm {
    static class Node {
        int val, height;
        Node left, right;

        Node(int v) {
            val = v;
            height = 1;
        }
    }

    static int h(Node n) {
        return n == null ? 0 : n.height;
    }

    static int bf(Node n) {
        return n == null ? 0 : h(n.left) - h(n.right);
    }

    static Node clone(Node n) {
        if (n == null) return null;
        Node x = new Node(n.val);
        x.left = n.left;
        x.right = n.right;
        x.height = n.height;
        return x;
    }

    static Node rRotate(Node y) {
        Node x = clone(y.left);
        Node T = x.right;

        x.right = y;
        y.left = T;

        y.height = Math.max(h(y.left), h(y.right)) + 1;
        x.height = Math.max(h(x.left), h(x.right)) + 1;

        return x;
    }

    static Node lRotate(Node x) {
        Node y = clone(x.right);
        Node T = y.left;

        y.left = x;
        x.right = T;

        x.height = Math.max(h(x.left), h(x.right)) + 1;
        y.height = Math.max(h(y.left), h(y.right)) + 1;

        return y;
    }

    static Node insert(Node root, int key) {
        if (root == null) return new Node(key);

        Node newRoot = clone(root);

        if (key < root.val) {
            newRoot.left = insert(newRoot.left, key);
        } else {
            newRoot.right = insert(newRoot.right, key);
        }

        newRoot.height = 1 + Math.max(h(newRoot.left), h(newRoot.right));

        int balance = bf(newRoot);

        if (balance > 1 && key < newRoot.left.val)
            return rRotate(newRoot);

        if (balance < -1 && key > newRoot.right.val)
            return lRotate(newRoot);

        if (balance > 1 && key > newRoot.left.val) {
            newRoot.left = lRotate(newRoot.left);
            return rRotate(newRoot);
        }

        if (balance < -1 && key < newRoot.right.val) {
            newRoot.right = rRotate(newRoot.left);
            return lRotate(newRoot);
        }

        return newRoot;
    }

    static void inorder(Node root) {
        if (root == null) return;
        inorder(root.left);
        System.out.print(root.val + " ");
        inorder(root.right);
    }

    public static void main(String[] args) {


        Node[] versions = new Node[4];


        versions[1] = insert(null, 10);


        versions[2] = insert(versions[1], 20);


        versions[3] = insert(versions[2], 30);


        System.out.print("V1: ");
        inorder(versions[1]);

        System.out.print("\nV2: ");
        inorder(versions[2]);

        System.out.print("\nV3: ");
        inorder(versions[3]);
    }
}
