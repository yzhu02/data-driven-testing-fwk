package izh.commons.ref

import java.util.function.Supplier;

/**
 * 
 * @author yzhu02
 *
 */
class RefImpl<T> implements Ref<T> {

    private T referent;
    private Supplier<T> supplier;

    public RefImpl() {
    }

    public RefImpl(T referent) {
        set(referent);
    }

    public RefImpl(T referent, Supplier<T> supplier) {
        set(referent, supplier);
    }

    @Override
    public T get() {
        if (this.referent != null) {
            return this.referent;
        } else {
            if (supplier != null) {
                this.referent = supplier.get();
            }
            return this.referent;
        }
    }

    @Override
    public void set(T referent) {
        this.referent = referent;
    }

    public void set(T referent, Supplier<T> supplier) {
        this.referent = referent;
        this.supplier = supplier;
    }
}

