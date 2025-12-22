package com.shanhai.tourism.common.constant;

/**
 * Redis常量
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
public class RedisConstants {

    /**
     * Token键前缀
     */
    public static final String TOKEN_KEY = "token:";

    /**
     * 用户信息键前缀
     */
    public static final String USER_KEY = "user:";

    /**
     * 验证码键前缀
     */
    public static final String CAPTCHA_KEY = "captcha:";

    /**
     * 点赞键前缀
     */
    public static final String LIKE_KEY = "like:";

    /**
     * 浏览量键前缀
     */
    public static final String VIEW_KEY = "view:";

    /**
     * 热门帖子键
     */
    public static final String HOT_POST_KEY = "hot:post";

    /**
     * 热门景点键
     */
    public static final String HOT_ATTRACTION_KEY = "hot:attraction";

    /**
     * 推荐内容键前缀
     */
    public static final String RECOMMEND_KEY = "recommend:";

    /**
     * Token过期时间（7天）
     */
    public static final Long TOKEN_EXPIRE = 7 * 24 * 60 * 60L;

    /**
     * 验证码过期时间（5分钟）
     */
    public static final Long CAPTCHA_EXPIRE = 5 * 60L;

    /**
     * 热门内容缓存时间（1小时）
     */
    public static final Long HOT_CACHE_EXPIRE = 60 * 60L;
}
