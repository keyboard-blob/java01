package dynamicArrlist;

import java.util.ArrayList;

public class Array<E> {
    private Object[] dataarr;
    private static int len = 10;
    private int size = 0;

    //自定义动态数组长度
    public Array(int len){
        dataarr = new Object[len];
    }
    //设置默认长度
    public Array(){
        this(len);
    }

    //末尾添加
    public void add(E data) {
        //判断是否需要扩容
        if(size >= dataarr.length){
            Object[] newArr = new Object[dataarr.length*2];
            for (int i = 0; i < dataarr.length; i++) {
                newArr[i] = dataarr[i];
            }
            dataarr = newArr;
        }

       dataarr[size] = data;
       size++;
    }

    //插入添加
    public void add(int index, E data) {
        if (index > size || index < 0) {
            return;
        }
        if(size >= dataarr.length){
            Object[] newArr = new Object[dataarr.length*2];
            for (int i = 0; i < size; i++) {
                newArr[i] = dataarr[i];
            }
            dataarr = newArr;
        }
        for (int i = size - 1; i >= index; i--) {
            dataarr[i + 1] = dataarr[i];
        }
        dataarr[index] = data;
        size++;
    }

    //删除指定位置然后返回它
    public E remove(int index) {
        if (index < 0 || index >= size) {
            return null;
        }

        E removed = (E) dataarr[index];
        for (int i = index + 1; i < size; i++) {
            dataarr[i - 1] = dataarr[i];
        }
        size--;
        return removed;
    }

    //删除匹配数据
    public boolean removes(Object data) {
        for (int i = 0; i < size; i++) {
            if (dataarr[i].equals(data)) {
                remove(i);
                return true;
            }
        }
        return false;
    }

    //删除所有匹配数据
    public boolean removeAll(Object data) {
        boolean removed = false;
        for (int i = size - 1; i >= 0; i--) {
            if (dataarr[i].equals(data)) {
                remove(i);
                removed = true;
            }
        }
        return removed;
    }

    //获取指定位置数据
    public E get(int index) {
        if (index>=size){
            return null;
        }
        Object obj = dataarr[index];
        E result = (E) obj;
        return result;
    }

    //获取数组大小
    public int size() {

        return size;
    }

    public static void main(String[] args) {
        Array<Integer> list = new Array<>();
        long start = System.currentTimeMillis();
        for (int i = 0; i < 100000; i++) {
            list.add(i);
        }
        long end = System.currentTimeMillis();
        System.out.println("耗时：" + (end - start));

        //内置动态数组
        ArrayList<Integer> arrayList = new ArrayList<>();
        start = System.currentTimeMillis();
        for (int i = 0; i < 100000; i++) {
            arrayList.add(i);
        }
        end = System.currentTimeMillis();
        System.out.println("耗时：" + (end - start));
    }
}
