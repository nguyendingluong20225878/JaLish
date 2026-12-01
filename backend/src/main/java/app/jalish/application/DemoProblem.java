package app.jalish.application;

public final class DemoProblem extends RuntimeException {
    private final int status;
    private final String code;

    public DemoProblem(int status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }
    public int status() { return status; }
    public String code() { return code; }
}
