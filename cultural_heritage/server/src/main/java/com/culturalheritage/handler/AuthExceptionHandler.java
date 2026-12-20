package com.culturalheritage.handler;

import com.culturalheritage.controller.admin.AdminAuthController;
import com.culturalheritage.controller.app.UserAuthController;
import com.culturalheritage.controller.merchant.MerchantWorkspaceController;
import com.culturalheritage.exception.AuthException;
import com.culturalheritage.result.Result;
import org.springframework.core.MethodParameter;
import org.springframework.dao.DataAccessException;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;

@RestControllerAdvice(assignableTypes = {UserAuthController.class, AdminAuthController.class, MerchantWorkspaceController.class})
public class AuthExceptionHandler implements ResponseBodyAdvice<Object> {
    @ExceptionHandler(AuthException.class)
    public ResponseEntity<Result<Void>> handleAuth(AuthException exception) {
        return ResponseEntity.status(exception.status()).body(Result.error(exception.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Result<Void>> handleInvalidBody() {
        return ResponseEntity.badRequest().body(Result.error("请求格式有误"));
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Result<Void>> handleDatabaseUnavailable() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Result.error("账号服务暂时不可用，请稍后再试"));
    }

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converter) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType contentType,
                                  Class<? extends HttpMessageConverter<?>> converter,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        response.getHeaders().setCacheControl(CacheControl.noStore());
        return body;
    }
}
