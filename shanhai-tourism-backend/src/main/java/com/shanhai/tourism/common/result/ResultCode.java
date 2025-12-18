package com.shanhai.tourism.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 响应状态码枚举
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    // 成功
    SUCCESS(200, "操作成功"),

    // 客户端错误
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权，请登录"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),
    CONFLICT(409, "数据冲突"),

    // 服务器错误
    INTERNAL_SERVER_ERROR(500, "服务器内部错误"),
    SERVICE_UNAVAILABLE(503, "服务暂不可用"),

    // 业务错误码（1000-1999）
    BUSINESS_ERROR(1000, "业务处理失败"),

    // 用户相关（1100-1199）
    USER_NOT_FOUND(1100, "用户不存在"),
    USER_ALREADY_EXISTS(1101, "用户已存在"),
    USERNAME_OR_PASSWORD_ERROR(1102, "用户名或密码错误"),
    USER_DISABLED(1103, "用户已被禁用"),
    TOKEN_INVALID(1104, "Token无效或已过期"),
    TOKEN_EXPIRED(1105, "Token已过期"),

    // 景点相关（1200-1299）
    ATTRACTION_NOT_FOUND(1200, "景点不存在"),
    ATTRACTION_ALREADY_EXISTS(1201, "景点已存在"),

    // 社区相关（1300-1399）
    POST_NOT_FOUND(1300, "帖子不存在"),
    COMMENT_NOT_FOUND(1301, "评论不存在"),

    // 权限相关（1400-1499）
    NO_PERMISSION(1400, "无操作权限"),
    ROLE_NOT_FOUND(1401, "角色不存在"),

    // 参数验证（1500-1599）
    VALIDATION_ERROR(1500, "参数校验失败"),
    UPLOAD_FILE_ERROR(1501, "文件上传失败");

    private final Integer code;
    private final String message;
}
