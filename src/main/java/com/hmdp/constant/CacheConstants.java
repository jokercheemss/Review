package com.hmdp.constant;

public class CacheConstants {
    public static final Long NULL_TTL = 2L;

    public static final String SHOP_KEY = "cache:shop:";
    public static final Long SHOP_TTL = 30L;
    public static final String LOCK_SHOP_KEY = "lock:shop:";
    public static final Long LOCK_SHOP_TTL = 10L;

    public static final String SHOP_TYPE_KEY = "cache:shop-type:list";
    public static final Long SHOP_TYPE_TTL = 30L;

    public static final String SHOP_GEO_KEY = "shop:geo:";
}
