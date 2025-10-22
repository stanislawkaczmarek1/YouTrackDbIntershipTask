public class Main {
    public static void main(String[] args) {
        BPlusTree dataTree = new BPlusTree(3);

        dataTree.put(intToBytes(1), intToBytes(1));
        dataTree.put(intToBytes(4), intToBytes(1));
        dataTree.put(intToBytes(7), intToBytes(1));
        dataTree.put(intToBytes(10), intToBytes(1));
        dataTree.put(intToBytes(17), intToBytes(1));
        dataTree.put(intToBytes(21), intToBytes(1));
        dataTree.put(intToBytes(31), intToBytes(1));
        dataTree.put(intToBytes(25), intToBytes(1));
        dataTree.put(intToBytes(19), intToBytes(1));
        dataTree.put(intToBytes(20), intToBytes(1));
        dataTree.put(intToBytes(28), intToBytes(1));
        dataTree.put(intToBytes(42), intToBytes(1));


        System.out.println(dataTree.get(intToBytes(1)));
        System.out.println(dataTree.get(intToBytes(42)));
        System.out.println(dataTree.get(intToBytes(99)));
    }

    public static byte[] intToBytes(int value) {
        return new byte[] {
                (byte)(value >> 24),
                (byte)(value >> 16),
                (byte)(value >> 8),
                (byte)value
        };
    }

}
