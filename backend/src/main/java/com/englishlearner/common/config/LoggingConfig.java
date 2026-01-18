package com.englishlearner.common.config;

import com.englishlearner.common.util.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

/**
 * 日志配置 - 添加请求/响应日志拦截器
 */
@Configuration
public class LoggingConfig implements WebMvcConfigurer {

    private static final Logger log = LoggerFactory.getLogger("HTTP_ACCESS");

    @Bean
    public LoggingInterceptor loggingInterceptor() {
        return new LoggingInterceptor();
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loggingInterceptor())
            .addPathPatterns("/api/**")
            .excludePathPatterns("/actuator/**");
    }

    public static class LoggingInterceptor implements HandlerInterceptor {

        private static final Logger logger = LoggerFactory.getLogger(LoggingInterceptor.class);

        @Override
        public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
            long startTime = System.currentTimeMillis();
            request.setAttribute("startTime", startTime);

            if (logger.isInfoEnabled()) {
                Map<String, String> headers = new HashMap<>();
                Enumeration<String> headerNames = request.getHeaderNames();
                while (headerNames.hasMoreElements()) {
                    String headerName = headerNames.nextElement();
                    // 不记录敏感的 Authorization 头
                    if (!"authorization".equalsIgnoreCase(headerName)) {
                        headers.put(headerName, request.getHeader(headerName));
                    } else {
                        headers.put(headerName, "***");
                    }
                }

                logger.info(">>> 请求: method={}, uri={}, queryParams={}, remoteAddr={}, headers={}",
                    request.getMethod(),
                    request.getRequestURI(),
                    request.getQueryString(),
                    SecurityUtils.maskIpAddress(request.getRemoteAddr()),
                    headers);
            }

            return true;
        }

        @Override
        public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
            Object handler, Exception ex) {
            Long startTime = (Long) request.getAttribute("startTime");
            long duration = System.currentTimeMillis() - (startTime != null ? startTime : 0);

            logger.info("<<< 响应: method={}, uri={}, status={}, duration={}ms{}",
                request.getMethod(),
                request.getRequestURI(),
                response.getStatus(),
                duration,
                ex != null ? ", exception=" + ex.getClass().getSimpleName() : "");
        }
    }
}
