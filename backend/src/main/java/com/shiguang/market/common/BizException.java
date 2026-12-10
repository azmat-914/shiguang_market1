package com.shiguang.market.common;

import lombok.Getter;

@Getter
public class BizException extends RuntimeException {
    private final int status;
    public BizException(int status, String message) {
        super(message);
        this.status = status;
    }
}

