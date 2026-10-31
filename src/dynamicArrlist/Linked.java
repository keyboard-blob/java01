package dynamicArrlist;

public class Linked<E> {

    private static class Node<E>{
        public E data;
        public Node<E> next;
        public Node<E> prev;

        public Node(E data){
            this.data=data;
        }
    }

    private Node<E> first;
    private Node<E> last;
    private int size;

    //末尾添加
    public void add(E data){
        Node<E> newNode =new Node<>(data);
        if (first==null){
            first= newNode;
            last= newNode;
            first.prev=last;
            last.next=first;
        }else {
            last.next= newNode;
            newNode.prev=last;
            newNode.next=first;
            first.prev=newNode;
            last= newNode;
        }
        size++;
    }

    //获取指定位置数据
    public E get(int index){
        if (index<0||index>=size){
            return null;
        }
        Node<E> curr;

        if (index<size/2){
            curr=first;
            for (int i=0;i<index;i++){
                curr=curr.next;
                if (curr==null) {
                    return null;
                }
            }
        }else {
            curr=last;
            for (int i=size-1;i>index;i--){
                curr=curr.prev;
                if (curr==null) {
                    return null;
                }
            }
        }
        return curr.data;
    }

    //插入添加
    public void add(int index,E data){
        if (index<0||index>size){
            return;
        }
        Node<E>newNode=new Node<>(data);
        Node<E>prev=null;
        Node<E>curr=first;

        if (size==0){
            first=newNode;
            last=newNode;
            first.prev=last;
            last.next=first;
            size++;
            return;
        }
        for (int i=0;i<index;i++){
            prev=curr;
            curr=curr.next;
        }
        if(prev==null){
            newNode.prev=last;
            newNode.next=first;
            first.prev=newNode;
            last.next=newNode;
            first=newNode;
        }else {
            if (curr==null){
                newNode.next=first;
            }else {
                newNode.next=curr;
                curr.prev=newNode;
            }
            newNode.prev=prev;
            prev.next=newNode;
            if (index==size){
                first.prev=newNode;
                last=newNode;
            }
        }
        size++;
    }


    //删除并返回指定位置
    public E remove(int index){
        if (index<0||index>=size) {
            return null;
        }
        Node<E>curr=first;
        for (int i=0;i<index;i++) {
            curr=curr.next;
        }
        Node<E>prev=curr.prev;
        Node<E>next=curr.next;

        if (prev==null) {
            first=next;
            last.next=first;
        }else {
            prev.next=next;
        }
        if (next==null) {
            last=prev;
            first.prev=last;
        }else {
            next.prev=prev;
        }
        curr.prev=null;
        curr.next=null;
        size--;
        return curr.data;
    }

    //删除匹配数据
    public boolean removes(Object data){
        Node<E> curr=first;
        int index=0;
        while (curr!=null){
            if (curr.data.equals(data)){
                remove(index);
                return true;
            }
            curr=curr.next;
            index++;
        }
        return false;
    }

    //删除所有匹配数据
    public boolean removeall(Object data){
        boolean removed=false;
        Node<E> curr=first;
        int index=0;
        while (curr!=null){
            if (curr.data.equals(data)){
                remove(index);
                removed=true;
                index--;
            }
            curr=curr.next;
            index++;
        }
        return removed;
    }

    //链表翻转
    public void reversal(){
        if (size==0){
            return;
        }
        Node<E>curr=first;
        for (int i=0;i<size;i++){
            Node<E>temp=curr.next;
            curr.next=curr.prev;
            curr.prev=temp;
            curr=temp;
        }
        Node<E>temp=first;
        first=last;
        last=temp;
        first.prev=last;
        last.next=first;
    }

    //获取链表长度
    public int getSize(){
        return size;
    }

    public static void main(String[] args) {
        Linked<Integer> lin=new Linked<>();
        lin.add(1);
        lin.add(2);
        lin.add(3);

        int size= lin.getSize();
        for (int i=0;i<size;i++)
            System.out.print(lin.get(i));
        System.out.println();

        lin.reversal();

        size= lin.getSize();
        for (int i=0;i<size;i++)
            System.out.print(lin.get(i));
        System.out.println();

        lin.add(3,5);

        size= lin.getSize();
        for (int i=0;i<size;i++)
            System.out.print(lin.get(i));
        System.out.println();

        lin.add(3,8);

        size= lin.getSize();
        for (int i=0;i<size;i++)
            System.out.print(lin.get(i));
        System.out.println();

        lin.add(4,3);

        size= lin.getSize();
        for (int i=0;i<size;i++)
            System.out.print(lin.get(i));
        System.out.println();

        lin.removeall(3);

        size= lin.getSize();
        for (int i=0;i<size;i++)
            System.out.print(lin.get(i));
        System.out.println();

    }
}
