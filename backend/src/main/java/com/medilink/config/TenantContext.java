package com.medilink.config;

public class TenantContext {
    private static final ThreadLocal<java.util.UUID> CURRENT = new ThreadLocal<>();
    public static void set(java.util.UUID id) { CURRENT.set(id); }
    public static java.util.UUID get() { return CURRENT.get(); }
    public static void clear() { CURRENT.remove(); }
}
