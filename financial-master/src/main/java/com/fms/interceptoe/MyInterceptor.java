package com.fms.interceptoe;

import com.alibaba.fastjson2.JSON;
import com.fms.common.utils.JwtUtil;
import com.fms.common.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Component
public class MyInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 如果不是映射到方法直接通过
        if(!(handler instanceof HandlerMethod)){
            return true;
        }
        
        // 1. 获取请求头中的 token
        String token = request.getHeader("X-Token");

        // 2. 判断 token 是否存在
        if (!StringUtils.hasLength(token)) {
            returnAuthFail(response, "未登录，请先登录");
            return false;
        }

        // 3. 验证 token 是否有效 (JWT 校验)
        if (!jwtUtil.validateToken(token)) {
            returnAuthFail(response, "登录已过期，请重新登录");
            return false;
        }

        // 4. token 有效，刷新 token 有效期 (JWT无法直接刷新，通常是前端判断临期换新Token，这里暂不处理)
        // 如果想做，可以检查有效期剩余时间，如果快过期了，生成新 Token 放到响应头里

        // 5. 放行
        return true;
    }

    private void returnAuthFail(HttpServletResponse response, String message) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        // 使用 20003 或其他前端约定的状态码表示认证失败，或者直接使用 HTTP 401
        // 这里为了配合 Result 结构，返回 JSON
        // 前端 request.js 判断 code !== 20000 就会报错，但我们需要区分是普通错误还是认证错误
        // 建议使用 HTTP 401 状态码，或者特定的业务 code
        // 这里设定 HTTP 状态码为 200 (让前端 axios 正常接收响应)，但业务 code 为 401
        Result<Object> result = Result.fail(401, message);
        response.getWriter().write(JSON.toJSONString(result));
    }
}
