public class Node {
    private byte[][] keys;
    private int keyCounter = 0;
    private byte[][] values;
    private Node[] children;
    private int childCounter = 0;
    private final int orderOf;

    private Node parent;

    private Node next;
    private Node prev;


    public Node(int orderOf) {
        if (orderOf < 2) {
            throw new IllegalArgumentException();
        }
        this.orderOf = orderOf;
        keys = new byte[orderOf - 1][];
        values = new byte[orderOf - 1][];
        children = new Node[orderOf];
    }

    public Node insert(byte[] key) {
        if (childCounter == 0) {
            //leaf node
            boolean added = addKey(key);

            if (!added) {
                split(key,null);
            }
        }
        else {
            //internal node
            int correctChildIndex = findCorrectChildIndex(key);
            children[correctChildIndex].insert(key);
        }

        if (parent == null) {
            return this;
        } else {
            Node root = parent;
            while (root.parent != null) {
                root = root.parent;
            }
            return root;
        }

    }

    public boolean get(byte[] key){
        // TODO: implement value retrieval
        if (childCounter == 0){
            for (int i = 0; i < keys.length; i++) {
                if(compareByteArrays(keys[i], key) == 0){
                    return true;
                }
            }
            return false;
        }
        else {
            int correctChildIndex = findCorrectChildIndex(key);
            if (children[correctChildIndex].get(key)) {
                return true;
            } else {
                return false;
            }
        }
    }

    private boolean addKey(byte[] key) {
        boolean canInsertKeyIntoKeysArr = checkIfCanInsertKeyIntoKeysArr();
        if (canInsertKeyIntoKeysArr) {
            int index = findKeyInsertionIndex(key);
            insertKeyIntoKeyArrAndRewriteArr(index, key);
            return true;
        } else {
            return false;
        }
    }

    private boolean checkIfCanInsertKeyIntoKeysArr(){
        if (keyCounter < orderOf - 1) {
            return true;
        } else {
            return false;
        }
    }

    private int findKeyInsertionIndex(byte[] key){
        if (keyCounter == 0) {
            return 0;
        }
        for (int i = 0; i < keys.length; i++) {
            //keys[i] > key
            if (compareByteArrays(keys[i], key) > 0) {
                return i;
            }
        }
        return keyCounter;
    }

    private void insertKeyIntoKeyArrAndRewriteArr(int index, byte[] key) {
        if (index == keyCounter) {
            keys[index] = key;
            keyCounter++;
            return;
        }

        for (int i = index; i < keyCounter; i++) {
            byte[] temp = keys[i];
            keys[i] = key;
            key = temp;

        }
        keys[keyCounter] = key;
        keyCounter++;

    }

    private int findCorrectChildIndex(byte[] key) {
        int index = 0;
        for (int i = 0; i < keyCounter; i++) {
            //key >= keys[i]
            if (compareByteArrays(key, keys[i]) >= 0){
                index = i + 1;
            }
        }
        return index;
    }

    private void split(byte[] key, Node missing) {

        int insertionIndex = findKeyInsertionIndex(key);
        byte[][] tempKeyArr = createTempKeysArr(insertionIndex, key);
        int promIndex = calculatePromotionIndex();

        keys = getCroppedKeys(tempKeyArr, promIndex);
        keyCounter = calculateNumberOfKeysAfterCrop(tempKeyArr);


        Node brother = createBrother(missing, tempKeyArr, promIndex);
        makeConnectionWithLeafBrother(brother);

        if (parent == null) {
            parent = createParent(brother, tempKeyArr, promIndex);
        }
        else {
            byte[] promKey = tempKeyArr[promIndex];
            if (parentNeedSplit()) {
                parent.split(promKey, brother);
            }
            else {
                insertPromKeyIntoParentKeysAndAddChildToParentChildren(promKey, brother);
            }
        }
    }

    private byte[][] createTempKeysArr(int index, byte[] key){
        byte[][] newKeys = new byte[keys.length + 1][];
        if (index == keys.length + 1) {
            newKeys[keys.length] = key;
            for (int i = 0; i < keys.length; i++) {
                newKeys[i] = keys[i];
            }
            return newKeys;
        }

        for (int i = 0; i < index; i++) {
            newKeys[i] = keys[i];
        }

        for (int i = index; i < keys.length; i++) {
            byte[] temp = keys[i];
            newKeys[i] = key;
            key = temp;
        }
        newKeys[keys.length] = key;

        return newKeys;
    }

    private int calculatePromotionIndex(){
        return (int) Math.ceil(((keyCounter) / 2.0));
    }

    private byte[][] getCroppedKeys(byte[][] keys, int index) {
        byte[][] newKeys = new byte[keys.length - 1][];
        for (int i = 0; i < index; i++) {
            newKeys[i] = keys[i];
        }
        return newKeys;
    }


    private int calculateNumberOfKeysAfterCrop(byte[][] tempKeyArr) {
        return (int) Math.floor(((tempKeyArr.length) / 2.0));
    }

    private Node createBrother(Node missing, byte[][] tempKeyArr, int promIndex){
        Node brother = new Node(orderOf);
        if (childCounter == 0) {
            brother.keys = generateKeysForNewLeafBrother(tempKeyArr, promIndex);
            brother.keyCounter = (int) Math.ceil(((tempKeyArr.length) / 2.0));
        }
        else {
            brother.keys = generateKeysForNewInternalBrother(tempKeyArr, promIndex);
            brother.children = generateChildrenForNewInternalBrother(brother, missing, promIndex);
            missing.parent = brother;
            brother.keyCounter = (int) Math.ceil(((tempKeyArr.length) / 2.0)) - 1;
            brother.childCounter = ((int) Math.floor((orderOf) / 2.0)) + 1;
        }

        return brother;
    }

    private void makeConnectionWithLeafBrother(Node brother) {
        if (childCounter == 0) {
            next = brother;
            brother.prev = this;
        }
    }

    private byte[][] generateKeysForNewLeafBrother(byte[][] keys, int index) {
        byte[][] newKeys = new byte[keys.length - 1][];
        newKeys[0] = keys[index];
        for (int i = 0; i < keys.length - index - 1; i++) {
            newKeys[i + 1] = keys[i + index + 1];
        }
        return newKeys;
    }

    private byte[][] generateKeysForNewInternalBrother(byte[][] keys, int index) {
        byte[][] newKeys = new byte[keys.length - 1][];
        for (int i = 0; i < keys.length - index - 1; i++) {
            newKeys[i] = keys[i + index + 1];
        }
        return newKeys;
    }

    private Node[] generateChildrenForNewInternalBrother(Node newInternalBrother, Node missing, int index) {
        Node[] newChildren = new Node[orderOf];
        newChildren[0] = missing;
        for (int i = 0; i < newChildren.length - index - 1; i++) {
            newChildren[i + 1] = children[i + index + 1];
            newChildren[i + 1].parent = newInternalBrother;
            children[i + index + 1] = null;
            childCounter --;

        }
        return newChildren;
    }


    private Node createParent(Node brother, byte[][] tempKeyArr, int promIndex){
        Node newParent = new Node(orderOf);
        newParent.keys = getParentKeys(tempKeyArr, promIndex);
        newParent.keyCounter = newParent.keyCounter + 1;
        newParent.addChild(this);
        newParent.addChild(brother);
        brother.parent = newParent;
        return newParent;
    }

    private byte[][] getParentKeys(byte[][] keys, int index) {
        byte[][] parentKeys = new byte[keys.length - 1][];
        parentKeys[0] = keys[index];
        return parentKeys;
    }

    private void addChild(Node child) {
        if (childCounter < orderOf) {
            children[childCounter] = child;
            childCounter++;
        }
    }

    private boolean parentNeedSplit() {
        return !(parent.keyCounter < parent.orderOf - 1);
    }

    private void insertPromKeyIntoParentKeysAndAddChildToParentChildren(byte[] promKey, Node brother){
        int index = parent.findKeyInsertionIndex(promKey);
        parent.insertKeyIntoKeyArrAndRewriteArr(index, promKey);
        parent.insertChildIntoChildArrAndRewriteArr(index, brother);
        brother.parent = parent;
    }

    private void insertChildIntoChildArrAndRewriteArr(int index, Node brother) {
        if (index == childCounter - 1) {
            children[childCounter] = brother;
        }
        else {
            for (int i = index + 1; i < childCounter; i++) {
                Node temp = children[i];
                children[i] = brother;
                brother = temp;
            }
            children[childCounter] = brother;

        }
        childCounter++;
    }

    public static int compareByteArrays(byte[] a, byte[] b) {
        if (a == b) {
            return 0;
        }

        if (a == null) {
            return -1;
        }
        if (b == null) {
            return 1;
        }

        int minLength = Math.min(a.length, b.length);
        for (int i = 0; i < minLength; i++) {
            int unsignedA = a[i] & 0xFF;
            int unsignedB = b[i] & 0xFF;

            if (unsignedA < unsignedB) {
                return -1;
            }
            if (unsignedA > unsignedB) {
                return 1;
            }
        }

        if (a.length < b.length) {
            return -1;
        }
        if (a.length > b.length) {
            return 1;
        }

        return 0;
    }



}
