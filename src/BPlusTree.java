public class BPlusTree {
    private Node root;
    private int readers = 0;
    private boolean writing = false;

    public BPlusTree(int orderOf) {
        root = new Node(orderOf);
    }

    public void put(byte[] key, byte[] value) {
        try {
            acquireWriteLock();
            root = root.insert(key);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            releaseWriteLock();
        }
    }

    // Unfortunately, I didn’t manage to add value handling before the deadline.
    // Currently, the get method only returns whether the given key exists in the tree.
    // TODO: implement value retrieval
    public boolean get(byte[] key) {
        try {
            acquireReadLock();
            return root.get(key);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        } finally {
            releaseReadLock();
        }
    }

    private synchronized void acquireReadLock() throws InterruptedException {
        while (writing) wait();
        readers++;
    }

    private synchronized void releaseReadLock() {
        readers--;
        if (readers == 0) notifyAll();
    }

    private synchronized void acquireWriteLock() throws InterruptedException {
        while (writing || readers > 0) wait();
        writing = true;
    }

    private synchronized void releaseWriteLock() {
        writing = false;
        notifyAll();
    }
}
