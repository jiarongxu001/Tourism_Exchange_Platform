package com.shanhai.tourism.config;

import cn.hutool.core.util.StrUtil;
import com.shanhai.tourism.common.utils.JwtUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * JWT认证过滤器
 *
 * @author shanhai-tourism
 * @since 1.0.0
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;

    @Value("${shanhai.jwt.header:Authorization}")
    private String header;

    @Value("${shanhai.jwt.prefix:Bearer }")
    private String prefix;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        // 获取请求头中的token
        String authHeader = request.getHeader(header);

        if (StrUtil.isNotBlank(authHeader) && authHeader.startsWith(prefix)) {
            // 提取token
            String token = authHeader.substring(prefix.length());

            try {
                // 验证token
                if (jwtUtils.validateToken(token)) {
                    // 从token中获取用户名
                    String username = jwtUtils.getUsernameFromToken(token);
                    Long roleId = jwtUtils.getRoleIdFromToken(token);

                    // 构建角色权限
                    String role = "ROLE_USER"; // 默认角色
                    if (roleId != null) {
                        if (roleId == 1) {
                            role = "ROLE_ADMIN";
                        } else if (roleId == 2) {
                            role = "ROLE_MANAGER";
                        }
                    }

                    // 创建认证对象
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    username,
                                    null,
                                    Collections.singletonList(new SimpleGrantedAuthority(role))
                            );

                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // 设置到SecurityContext中
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            } catch (Exception e) {
                logger.error("JWT认证失败: " + e.getMessage());
            }
        }

        filterChain.doFilter(request, response);
    }
}
