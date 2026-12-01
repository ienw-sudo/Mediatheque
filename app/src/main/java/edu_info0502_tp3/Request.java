package edu_info0502_tp3;

import java.io.Serializable;

public class Request implements Serializable {
    public static long SerialVersionUID = 1L;
    private String message;

    public Request(String m) {
        this.message = m;
    }

    public String getMessage() {
        return message;
    }

    public static long getSerialVersionUID() {
        return SerialVersionUID;
    }
}

