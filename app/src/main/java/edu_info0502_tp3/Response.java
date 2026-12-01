package edu_info0502_tp3;

import java.io.Serializable;

public class Response implements Serializable {
    public static long SerialVersionUID = 1L;
    private String result;

    public Response(String r) {
        this.result = r;
    }

    public String getResult() {
        return result;
    }

    public static long getSerialVersionUID() {
        return SerialVersionUID;
    }
}
