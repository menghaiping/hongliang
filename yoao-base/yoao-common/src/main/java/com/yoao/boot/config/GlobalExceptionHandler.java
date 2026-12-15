package com.yoao.boot.config;

import com.yoao.boot.common.ApiResponse;
import com.yoao.boot.exception.BizException;
import com.yoao.boot.common.CommonMessageResolver;
import java.util.Set;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AccountExpiredException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Global exception handler.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final CommonMessageResolver messageResolver;

    public GlobalExceptionHandler(CommonMessageResolver messageResolver) {
        this.messageResolver = messageResolver;
    }

    @ExceptionHandler(BizException.class)
    public ApiResponse<Void> handleBiz(BizException ex) {
        log.error("Business exception: {}", currentRequestSummary(), ex);
        return ApiResponse.fail(ex.getCodeOrDefault(), resolveBizMessage(ex));
    }

    @ExceptionHandler({
        MethodArgumentNotValidException.class,
        BindException.class,
        ConstraintViolationException.class,
        HttpMessageNotReadableException.class
    })
    public ApiResponse<Void> handleBadRequest(Exception ex) {
        log.error("Bad request exception: {}", currentRequestSummary(), ex);
        return ApiResponse.fail(resolveBadRequestMessage(ex));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ApiResponse<Void> handleAccessDenied(AccessDeniedException ex) {
        log.error("Access denied exception: {}", currentRequestSummary(), ex);
        return ApiResponse.fail(messageResolver.message("error.access-denied"));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ApiResponse<Void> handleAuthentication(AuthenticationException ex) {
        log.error("Authentication exception: {}", currentRequestSummary(), ex);
        Throwable cause = ex.getCause();
        if (cause instanceof BizException) {
            BizException bizException = (BizException) cause;
            return ApiResponse.fail(bizException.getCodeOrDefault(), resolveBizMessage(bizException));
        }
        if (cause instanceof UsernameNotFoundException) {
            return ApiResponse.fail(messageResolver.message("error.auth.account-or-password"));
        }
        if (ex instanceof BadCredentialsException) {
            return ApiResponse.fail(messageResolver.message("error.auth.account-or-password"));
        }
        if (ex instanceof DisabledException) {
            return ApiResponse.fail(messageResolver.message("error.auth.account-disabled"));
        }
        if (ex instanceof LockedException) {
            return ApiResponse.fail(messageResolver.message("error.auth.account-locked"));
        }
        if (ex instanceof CredentialsExpiredException) {
            return ApiResponse.fail(messageResolver.message("error.auth.credentials-expired"));
        }
        if (ex instanceof AccountExpiredException) {
            return ApiResponse.fail(messageResolver.message("error.auth.account-expired"));
        }
        return ApiResponse.fail(messageResolver.message("error.auth.login-failed"));
    }

    @ExceptionHandler(Exception.class)
    public ApiResponse<Void> handleUnknown(Exception ex) {
        log.error("Unhandled exception: {}", currentRequestSummary(), ex);
        return ApiResponse.fail(messageResolver.message("error.system-busy"));
    }

    private String currentRequestSummary() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (!(attributes instanceof ServletRequestAttributes)) {
            return "request=unknown";
        }
        HttpServletRequest request = ((ServletRequestAttributes) attributes).getRequest();
        if (request == null) {
            return "request=unknown";
        }
        String queryString = request.getQueryString();
        if (queryString == null || queryString.trim().isEmpty()) {
            return request.getMethod() + " " + request.getRequestURI();
        }
        return request.getMethod() + " " + request.getRequestURI() + "?" + queryString;
    }

    private String resolveBizMessage(BizException ex) {
        String message = ex.getMessage();
        if (message == null || message.trim().isEmpty()) {
            return messageResolver.message("error.business.default");
        }
        return messageResolver.message(message, message, ex.getMessageArgs());
    }

    private String resolveBadRequestMessage(Exception ex) {
        if (ex instanceof MethodArgumentNotValidException) {
            return resolveBindingResultMessage(((MethodArgumentNotValidException) ex).getBindingResult());
        }
        if (ex instanceof BindException) {
            return resolveBindingResultMessage(((BindException) ex).getBindingResult());
        }
        if (ex instanceof ConstraintViolationException) {
            Set<ConstraintViolation<?>> violations = ((ConstraintViolationException) ex).getConstraintViolations();
            for (ConstraintViolation<?> violation : violations) {
                if (violation != null && violation.getMessage() != null && !violation.getMessage().trim().isEmpty()) {
                    return violation.getMessage();
                }
            }
        }
        return messageResolver.message("error.request.bad-request");
    }

    private String resolveBindingResultMessage(BindingResult bindingResult) {
        if (bindingResult == null) {
            return messageResolver.message("error.request.bad-request");
        }
        for (FieldError fieldError : bindingResult.getFieldErrors()) {
            if (fieldError != null && fieldError.getDefaultMessage() != null && !fieldError.getDefaultMessage().trim().isEmpty()) {
                return fieldError.getDefaultMessage();
            }
        }
        for (ObjectError objectError : bindingResult.getGlobalErrors()) {
            if (objectError != null && objectError.getDefaultMessage() != null && !objectError.getDefaultMessage().trim().isEmpty()) {
                return objectError.getDefaultMessage();
            }
        }
        return messageResolver.message("error.request.bad-request");
    }
}
