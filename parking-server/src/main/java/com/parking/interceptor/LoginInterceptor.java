package com.parking.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.parking.common.Result;
import com.parking.controller.AuthController;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 登录拦截器
 * 校验请求头中的token是否有效
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 请求预处理
     * 验证用户是否已登录（检查token是否有效）
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // OPTIONS预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 从请求头中获取token
        String token = request.getHeader("Authorization");
        if (token == null || token.isEmpty()) {
            // token为空，返回未登录提示
            sendError(response, "请先登录");
            return false;
        }

        // 验证token是否存在于登录用户缓存中
        if (AuthController.getLoginUser(token) == null) {
            // token无效，返回登录过期提示
            sendError(response, "登录已过期，请重新登录");
            return false;
        }

        return true;
    }

    /**
     * 向客户端发送错误响应
     */
    private void sendError(HttpServletResponse response, String message) throws Exception {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(401);
        Result result = Result.error(401, message);
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
