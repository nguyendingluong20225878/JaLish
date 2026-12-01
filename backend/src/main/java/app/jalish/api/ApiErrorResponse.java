package app.jalish.api;

import java.util.UUID;

/** Error shape of the local demo API. */
public record ApiErrorResponse(String code, String message, UUID requestId) {}
