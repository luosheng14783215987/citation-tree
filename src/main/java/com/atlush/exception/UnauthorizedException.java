package com.atlush.exception;

import com.atlush.common.ResultCode;
import lombok.Getter;

/**
 * 鉴权异常类
 * 用于处理用户未登录、无权访问等鉴权相关异常
 *
 * @author atlush
 */
@Getter
public class UnauthorizedException extends RuntimeException {
    
    private final Integer code;
    
    public UnauthorizedException(String message) {
        super(message);
        this.code = ResultCode.UNAUTHORIZED.getCode();
    }
    
    public UnauthorizedException(Integer code, String message) {
        super(message);
        this.code = code;
    }
    
    public UnauthorizedException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }
    
    public UnauthorizedException(ResultCode resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
    }
}
