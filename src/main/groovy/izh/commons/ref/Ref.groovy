package izh.commons.ref

/**
 * 
 * @author yzhu02
 *
 */
interface Ref<T> {

    T get();

    void set(T referent);

}
