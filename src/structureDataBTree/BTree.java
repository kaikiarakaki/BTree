
package structureDataBTree;

/**
 * Árvore B de ordem configurável com inserção, remoção e impressão.
 */
public class BTree {

    private final int ORDER;
    private final int MIN_KEYS;
    private BTreeNode root;

    static class BTreeNode {
        int[] keys;
        BTreeNode[] children;
        int keyCount;
        boolean isLeaf;

        BTreeNode(int order, boolean isLeaf) {
            keys = new int[order - 1];
            children = new BTreeNode[order];
            keyCount = 0;
            this.isLeaf = isLeaf;
        }
    }

    public BTree(int order) {
        ORDER = order;
        MIN_KEYS = (int) Math.ceil(order / 2.0) - 1;
        root = new BTreeNode(order, true);
    }

    public void insert(int key) {
        BTreeNode r = root;

        if (r.keyCount == ORDER - 1) {
            BTreeNode s = new BTreeNode(ORDER, false);
            root = s;
            s.children[0] = r;
            splitChild(s, 0);
            insertNonFull(s, key);
        } else {
            insertNonFull(r, key);
        }
    }

    private void insertNonFull(BTreeNode node, int key) {
        int i = node.keyCount - 1;

        if (node.isLeaf) {
            while (i >= 0 && key < node.keys[i]) {
                node.keys[i + 1] = node.keys[i];
                i--;
            }
            node.keys[i + 1] = key;
            node.keyCount++;
        } else {
            while (i >= 0 && key < node.keys[i]) i--;
            i++;

            if (node.children[i].keyCount == ORDER - 1) {
                splitChild(node, i);

                if (key > node.keys[i]) i++;
            }

            insertNonFull(node.children[i], key);
        }
    }

    private void splitChild(BTreeNode parent, int index) {
        BTreeNode full = parent.children[index];
        int mid = (ORDER - 1) / 2;

        BTreeNode newNode = new BTreeNode(ORDER, full.isLeaf);
        newNode.keyCount = full.keyCount - mid - 1;

        for (int j = 0; j < newNode.keyCount; j++)
            newNode.keys[j] = full.keys[mid + 1 + j];

        if (!full.isLeaf) {
            for (int j = 0; j <= newNode.keyCount; j++)
                newNode.children[j] = full.children[mid + 1 + j];
        }

        full.keyCount = mid;

        for (int j = parent.keyCount; j >= index + 1; j--)
            parent.children[j + 1] = parent.children[j];

        parent.children[index + 1] = newNode;

        for (int j = parent.keyCount - 1; j >= index; j--)
            parent.keys[j + 1] = parent.keys[j];

        parent.keys[index] = full.keys[mid];
        parent.keyCount++;
    }

    /**
     * Remove key da árvore B.
     */
    public void delete(int key) {
        deleteFromNode(root, key);

        if (root.keyCount == 0 && !root.isLeaf)
            root = root.children[0];
    }

    private void deleteFromNode(BTreeNode node, int key) {
        int idx = findKey(node, key);

        if (idx < node.keyCount && node.keys[idx] == key) {

            if (node.isLeaf) {
                System.out.println("Remoção " + key + ": folha");
                removeFromLeaf(node, idx);
            } else {
                System.out.println("Remoção " + key + ": nó interno");
                removeFromNonLeaf(node, idx);
            }

        } else {

            if (node.isLeaf) return;

            boolean flag = (idx == node.keyCount);

            if (node.children[idx].keyCount <= MIN_KEYS)
                fill(node, idx);

            if (flag && idx > node.keyCount)
                deleteFromNode(node.children[idx - 1], key);
            else
                deleteFromNode(node.children[idx], key);
        }
    }

    private int findKey(BTreeNode node, int key) {
        int idx = 0;
        while (idx < node.keyCount && node.keys[idx] < key)
            idx++;
        return idx;
    }

    private void removeFromLeaf(BTreeNode node, int idx) {
        for (int i = idx + 1; i < node.keyCount; i++)
            node.keys[i - 1] = node.keys[i];

        node.keyCount--;
    }

    private void removeFromNonLeaf(BTreeNode node, int idx) {
        int key = node.keys[idx];

        if (node.children[idx].keyCount > MIN_KEYS) {
            int pred = getPredecessor(node, idx);
            System.out.println("Substituto (predecessor): " + pred);
            node.keys[idx] = pred;
            deleteFromNode(node.children[idx], pred);
        }
        else if (node.children[idx + 1].keyCount > MIN_KEYS) {
            int succ = getSuccessor(node, idx);
            System.out.println("Substituto (sucessor): " + succ);
            node.keys[idx] = succ;
            deleteFromNode(node.children[idx + 1], succ);
        }
        else {
            merge(node, idx);
            deleteFromNode(node.children[idx], key);
        }
    }

    private int getPredecessor(BTreeNode node, int idx) {
        BTreeNode cur = node.children[idx];
        while (!cur.isLeaf)
            cur = cur.children[cur.keyCount];
        return cur.keys[cur.keyCount - 1];
    }

    private int getSuccessor(BTreeNode node, int idx) {
        BTreeNode cur = node.children[idx + 1];
        while (!cur.isLeaf)
            cur = cur.children[0];
        return cur.keys[0];
    }

    private void fill(BTreeNode node, int idx) {

        if (idx != 0 && node.children[idx - 1].keyCount > MIN_KEYS) {
            System.out.println("Redistribuição com irmão esquerdo");
            borrowFromPrev(node, idx);
        }
        else if (idx != node.keyCount && node.children[idx + 1].keyCount > MIN_KEYS) {
            System.out.println("Redistribuição com irmão direito");
            borrowFromNext(node, idx);
        }
        else {
            System.out.println("Fusão (merge)");
            if (idx != node.keyCount)
                merge(node, idx);
            else
                merge(node, idx - 1);
        }
    }

    private void borrowFromPrev(BTreeNode node, int idx) {
        BTreeNode child = node.children[idx];
        BTreeNode sibling = node.children[idx - 1];

        for (int i = child.keyCount - 1; i >= 0; --i)
            child.keys[i + 1] = child.keys[i];

        if (!child.isLeaf) {
            for (int i = child.keyCount; i >= 0; --i)
                child.children[i + 1] = child.children[i];
        }

        child.keys[0] = node.keys[idx - 1];

        if (!child.isLeaf)
            child.children[0] = sibling.children[sibling.keyCount];

        node.keys[idx - 1] = sibling.keys[sibling.keyCount - 1];

        child.keyCount++;
        sibling.keyCount--;
    }

    private void borrowFromNext(BTreeNode node, int idx) {
        BTreeNode child = node.children[idx];
        BTreeNode sibling = node.children[idx + 1];

        child.keys[child.keyCount] = node.keys[idx];

        if (!child.isLeaf)
            child.children[child.keyCount + 1] = sibling.children[0];

        node.keys[idx] = sibling.keys[0];

        for (int i = 1; i < sibling.keyCount; ++i)
            sibling.keys[i - 1] = sibling.keys[i];

        if (!sibling.isLeaf) {
            for (int i = 1; i <= sibling.keyCount; ++i)
                sibling.children[i - 1] = sibling.children[i];
        }

        child.keyCount++;
        sibling.keyCount--;
    }

    private void merge(BTreeNode node, int idx) {
        BTreeNode child = node.children[idx];
        BTreeNode sibling = node.children[idx + 1];

        child.keys[MIN_KEYS] = node.keys[idx];

        for (int i = 0; i < sibling.keyCount; ++i)
            child.keys[i + MIN_KEYS + 1] = sibling.keys[i];

        if (!child.isLeaf) {
            for (int i = 0; i <= sibling.keyCount; ++i)
                child.children[i + MIN_KEYS + 1] = sibling.children[i];
        }

        for (int i = idx + 1; i < node.keyCount; ++i)
            node.keys[i - 1] = node.keys[i];

        for (int i = idx + 2; i <= node.keyCount; ++i)
            node.children[i - 1] = node.children[i];

        child.keyCount += sibling.keyCount + 1;
        node.keyCount--;
    }

    public void printTree() {
        print(root, 0);
    }

    private void print(BTreeNode node, int level) {
        System.out.print("Nível " + level + ": ");
        for (int i = 0; i < node.keyCount; i++)
            System.out.print(node.keys[i] + " ");
        System.out.println();

        if (!node.isLeaf) {
            for (int i = 0; i <= node.keyCount; i++)
                if (node.children[i] != null)
                    print(node.children[i], level + 1);
        }
    }

    public static void main(String[] args) {

        BTree tree = new BTree(4);

        int[] values = {
            1,3,7,10,11,13,14,15,18,16,19,24,25,26,21,4,5,20,22,2,17,12,6
        };

        for (int v : values)
            tree.insert(v);

        System.out.println("Árvore inicial:");
        tree.printTree();

        int[] removals = {6,13,7,4,2,16};

        for (int r : removals) {
            System.out.println("\n----------------------");
            tree.delete(r);
            tree.printTree();
        }
    }
}
