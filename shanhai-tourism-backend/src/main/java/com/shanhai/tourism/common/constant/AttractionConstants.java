package com.shanhai.tourism.common.constant;

import java.util.Arrays;
import java.util.List;

/**
 * 景点常量
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
public class AttractionConstants {

    /**
     * 景点分类
     */
    public static final List<String> CATEGORIES = Arrays.asList(
            "自然风光",
            "历史文化",
            "主题乐园",
            "海滨海岛",
            "山岳名山",
            "古镇村落",
            "宗教寺庙",
            "博物馆",
            "动植物园",
            "城市公园",
            "红色旅游",
            "温泉度假",
            "其他"
    );

    /**
     * 景点等级
     */
    public static final List<String> LEVELS = Arrays.asList(
            "5A",
            "4A",
            "3A",
            "2A",
            "1A",
            "未评级"
    );

    /**
     * 热门标签
     */
    public static final List<String> POPULAR_TAGS = Arrays.asList(
            "网红打卡",
            "亲子游",
            "情侣推荐",
            "摄影圣地",
            "古迹遗址",
            "徒步登山",
            "观光游览",
            "休闲度假",
            "民俗风情",
            "美食推荐"
    );

    /**
     * 省份列表
     */
    public static final List<String> PROVINCES = Arrays.asList(
            "北京市", "天津市", "上海市", "重庆市",
            "河北省", "山西省", "辽宁省", "吉林省", "黑龙江省",
            "江苏省", "浙江省", "安徽省", "福建省", "江西省", "山东省",
            "河南省", "湖北省", "湖南省", "广东省", "海南省",
            "四川省", "贵州省", "云南省", "陕西省", "甘肃省", "青海省", "台湾省",
            "内蒙古自治区", "广西壮族自治区", "西藏自治区", "宁夏回族自治区", "新疆维吾尔自治区",
            "香港特别行政区", "澳门特别行政区"
    );
}
