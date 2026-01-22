package org.core;

import java.util.*;

/**
 * 集合相关工具类
 * 此工具方法针对Collection及其实现类封装的工具。
 *
 * @author JFC2024
 */
public class CollectionUtil {
    /**
     * 扩容时的负载负载因子
     */
    static final float DEFAULT_LOAD_FACTOR = 0.75f;

    public static <K, V> HashMap<K, V> newHashMap(int size) {
        int initialCapacity = Math.max((int) (size / DEFAULT_LOAD_FACTOR) + 1, 16);
        return new HashMap<>(initialCapacity);
    }

    @SafeVarargs
    public static <T> Set<T> newHashSet(T... ts) {
        return set(false, ts);
    }

    /**
     *
     * @param isSorted
     * @param ts
     * @param <T>
     * @return
     */
    @SafeVarargs
    public static <T> HashSet<T> set(boolean isSorted, T... ts) {
        if (null == ts) {
            return isSorted ? new LinkedHashSet<>() : new HashSet<>();
        }
        int initialCapacity = Math.max((int) (ts.length / DEFAULT_LOAD_FACTOR) + 1, 16);
        final HashSet<T> set = isSorted ? new LinkedHashSet<>(initialCapacity) : new HashSet<>(initialCapacity);
        Collections.addAll(set, ts);
        return set;
    }
}
