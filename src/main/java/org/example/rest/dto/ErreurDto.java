package org.example.rest.dto;

/** Corps JSON de toutes les erreurs : { "status": 404, "code": "...", "message": "..." }. */
public class ErreurDto {

    private int status;
    private String code;
    private String message;

    public ErreurDto() {
    }

    public ErreurDto(int status, String code, String message) {
        this.status = status;
        this.code = code;
        this.message = message;
    }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
