package Hash;

public class HashMap<K,V> {
    public LinkList[]linkLists;
    public static int lne=16;
    private int size;
    private double percent=0.75;
    private int threshold;
    private int newsiz;

    public HashMap(){
        this(lne);
    }

    //初始化
    public HashMap(int lne){
        this.newsiz=lne;
        linkLists=new LinkList[lne];
        for (int i=0;i<lne;i++){
            linkLists[i]=new LinkList<>();
        }
        this.threshold=(int)(lne*percent);
    }

    //散列函数
    public int hash(K key){
        if (key==null){
            return 0;
        }
        int h=key.hashCode()%newsiz;
        if (h<0){
         h+=newsiz;
        }
        return h;
    }

    //扩容后专用散列函数
    private int hash(K key,int capacity) {
        if (key==null){
            return 0;
        }
        int h=key.hashCode()%capacity;
        return h<0?h+capacity:h;
    }

    //添加
    public void put(K key,V value){
        int index=hash(key);
        LinkList<K,V>list=linkLists[index];
        boolean ifNew=linkLists[index].add(key,value);
        if (ifNew){
            size++;
//            if (list.getSize()>=8){
//                if (linkLists.length<64){
//                    resize();
//                }else {
//                    treeifyBin(index);
//                }
//            }
            if (size>threshold){
                resize();
            }
        }
    }

    //读取
    public V get(K key){
        int index=hash(key);
        return (V) linkLists[index].get(key);
    }

    //扩容
    public void resize(){
        newsiz=linkLists.length*2;
        LinkList<K,V>[]newlist=new LinkList[newsiz];

        for (int i=0;i<newsiz;i++){
            newlist[i]=new LinkList<>();
        }
        for (int i=0;i<linkLists.length;i++) {
            LinkList<K,V>oldList=linkLists[i];
            Node<K,V>curr=oldList.first;
            while (curr!=null){
                int newIndex=hash(curr.key, newsiz);
                newlist[newIndex].addlast(curr.key, curr.value);
                curr=curr.next;
            }
        }

        threshold=(int)(newsiz*percent);
        linkLists=newlist;
    }

//    //树化
//    public void treeifyBin(int index){
//        Node<K,V>curr=linkLists[index].first;
//        if (curr==null){
//            return;
//        }
//        Node.TreeNode<K,V>first=null;
//        Node.TreeNode<K,V>last=null;
//
//        while (curr!=null){
//            Node.TreeNode<K,V>treeNode=new Node.TreeNode<>(curr.key,curr.value,curr.hash,null);
//            if (first==null){
//                first=treeNode;
//            }else {
//                last.next=treeNode;
//            }
//            last=treeNode;
//            curr=curr.next;
//        }
//        Node.TreeNode<K,V>root=buildTree(first);
//        linkLists[index].first=first;
//        System.out.println("桶 " + index + " 的第一个节点类型：" + linkLists[index].first.getClass().getName());
//    }

//    //开始造树
//    private Node.TreeNode<K,V> buildTree(Node.TreeNode<K,V> head){
//        System.out.println("构建树，根节点 hash="+head.hash);
//        return head;
//    }

    //测试
    public static void main(String[] args) {
        HashMap<String, Integer> map = new HashMap<>();
    }
}
