package zd0828;

import java.util.Stack;

public class Tree {
    public TNode root;

    //插入
    public void insert(int value){
        TNode newNode=new TNode(value);

        if (root==null){
            root=newNode;
            return;
        }
        TNode curr=root;
        while (true){
            if (value<curr.value){
                if (curr.left==null){
                    curr.left=newNode;
                    newNode.parent=curr;
                }else {
                    curr=curr.left;
                }
            }else if (value>curr.value){
                if (curr.right==null){
                    curr.right=newNode;
                    newNode.parent=curr;
                }else {
                    curr=curr.right;
                }
            }else {
                return;
            }
        }
    }

    //搜索
    public boolean search(int value){
        TNode curr=root;
        while (curr!=null){
            if (value==curr.value){
                return true;
            }else if (value<curr.value){
                curr=curr.left;
            }else {
                curr=curr.right;
            }
        }

        return false;
    }

    //前序遍历
    public void preOrder(){
        if (root==null){
            System.out.println("树是空的");
            return;
        }
        Stack<TNode>stack=new Stack<>();
        stack.push(root);
        while (!stack.isEmpty()){
            TNode node=stack.pop();
            System.out.print(node.value+" ");
            if (node.right!=null){
                stack.push(node.right);
            }
            if (node.left!=null){
                stack.push(node.left);
            }
        }
        System.out.println();
    }

    //中序遍历
    public void inOrder(){
        if (root==null){
            System.out.println("树是空的");
            return;
        }
        TNode curr=root;
        Stack<TNode>stack=new Stack<>();
        while (curr!=null||!stack.isEmpty()){
            while (curr!=null){
                stack.push(curr);
                curr=curr.left;
            }
            curr=stack.pop();
            System.out.print(curr.value+" ");
            curr=curr.right;
        }
        System.out.println();
    }

    //后序遍历
    public void postOrder(){
        if (root==null){
            System.out.println("树是空的");
            return;
        }
        Stack<TNode>stack=new Stack<>();
        Stack<TNode>s=new Stack<>();
        stack.push(root);
        while (!stack.isEmpty()){
            TNode node=stack.pop();
            s.push(node);
            if (node.left!=null){
                stack.push(node.left);
            }
            if (node.right!=null){
                stack.push(node.right);
            }
        }
        while (!s.isEmpty()){
            System.out.print(s.pop().value+" ");
        }
        System.out.println();

    }

    public static void main(String[] args) {
        Tree t=new Tree();
        t.insert(5);
        t.insert(3);
        t.insert(7);
        t.insert(2);
        t.insert(4);

        System.out.println("根节点是："+t.root.value);
        System.out.println("根节点的左子节："+t.root.left.value);    //3
        System.out.println("根节点的右子节："+t.root.right.value);   //7

        System.out.println("节点 2 的父节点是："+t.root.left.left.parent.value);   //3
        System.out.println("节点 4 的父节点是："+t.root.left.right.parent.value);   //3

        System.out.println("查找 3: "+t.search(3));   //true
        System.out.println("查找 6: "+t.search(6));   //false

        System.out.print("中序遍历: ");
        t.inOrder();
        System.out.print("前序遍历: ");
        t.preOrder();
        System.out.print("后序遍历: ");
        t.postOrder();
    }
}
class TNode{
    public int value;
    public TNode left;
    public TNode right;
    public TNode parent;

    TNode(int value){
        this.value=value;
    }
}
