package com.yoao.boot.permission.context;

import com.yoao.boot.permission.model.DataPermissionRule;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

public final class DataPermissionContext {

    private static final ThreadLocal<Deque<List<DataPermissionRule>>> HOLDER = new ThreadLocal<Deque<List<DataPermissionRule>>>();
    private static final ThreadLocal<Integer> IGNORE_HOLDER = new ThreadLocal<Integer>();

    private DataPermissionContext() {
    }

    public static void push(List<DataPermissionRule> rules) {
        Deque<List<DataPermissionRule>> stack = HOLDER.get();
        if (stack == null) {
            stack = new ArrayDeque<List<DataPermissionRule>>();
            HOLDER.set(stack);
        }
        stack.push(rules == null ? Collections.<DataPermissionRule>emptyList() : rules);
    }

    public static List<DataPermissionRule> currentRules() {
        Deque<List<DataPermissionRule>> stack = HOLDER.get();
        return stack == null || stack.isEmpty() ? Collections.<DataPermissionRule>emptyList() : stack.peek();
    }

    public static boolean enabled() {
        return !currentRules().isEmpty();
    }

    public static boolean ignored() {
        Integer count = IGNORE_HOLDER.get();
        return count != null && count.intValue() > 0;
    }

    public static void enterIgnore() {
        Integer count = IGNORE_HOLDER.get();
        IGNORE_HOLDER.set(count == null ? Integer.valueOf(1) : Integer.valueOf(count.intValue() + 1));
    }

    public static void exitIgnore() {
        Integer count = IGNORE_HOLDER.get();
        if (count == null || count.intValue() <= 1) {
            IGNORE_HOLDER.remove();
            return;
        }
        IGNORE_HOLDER.set(Integer.valueOf(count.intValue() - 1));
    }

    public static void pop() {
        Deque<List<DataPermissionRule>> stack = HOLDER.get();
        if (stack == null) {
            return;
        }
        if (!stack.isEmpty()) {
            stack.pop();
        }
        if (stack.isEmpty()) {
            HOLDER.remove();
        }
    }

    public static void clear() {
        HOLDER.remove();
        IGNORE_HOLDER.remove();
    }
}