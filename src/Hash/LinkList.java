package Hash;

public class LinkList<K,V> {

    public Node<K,V> first;
    public Node<K,V> last;
    private int size;

    //添加
    public boolean add(K key,V value){
        Node<K,V>curr=first;
        while (curr!=null){
            if (curr.key==null?key==null:curr.key.equals(key)){
                curr.value=value;
                return false;
            }
            curr=curr.next;
        }
        Node<K,V>newNode=new Node<>(key,value);
        if (first==null){
            first=newNode;
            last=newNode;
        }else {
            last.next=newNode;
            last=newNode;
        }
        size++;
        return true;
    }

    //扩容后加到尾部
    public void addlast(K key, V value) {
        Node<K,V>newNode=new Node<>(key,value);
        if (first==null){
            first=newNode;
        } else{
            last.next=newNode;
        }
        last=newNode;
        size++;
    }

    //读取
    public V get(K key){
        Node<K,V>curr=first;
        while (curr!=null){
            if (curr.key==null?key==null:curr.key.equals(key)){
                return curr.value;
            }
            curr=curr.next;
        }
        return null;
    }

    public int getSize(){
        return size;
    }
}
class Node<K,V>{
    public K key;
    public V value;
    public Node<K,V> next;
    public int hash;

//    //树用构造方法
//    Node(K key,V value,int hash,Node<K,V> next){
//        this.key=key;
//        this.value=value;
//        this.hash=hash;
//        this.next=next;
//    }

    //普通链表构造方法
    public Node(K key,V value){
        this.key=key;
        this.value=value;
        this.hash=key==null?0:key.hashCode();
        this.next=null;
    }
    public Node(){

    }

//    static final class TreeNode<K,V>extends Node<K,V>{
//        TreeNode<K,V>parent;
//        TreeNode<K,V>left;
//        TreeNode<K,V>right;
//        boolean red;
//
//        TreeNode(K key,V value,int hash,Node<K,V> next){
//            super(key,value,hash,next);
//        }
//    }
}


