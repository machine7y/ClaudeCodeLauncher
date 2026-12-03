package com.yuraw.claudecode;

import com.intellij.DynamicBundle;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.NonNls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.PropertyKey;

public final class ClaudeCodeBundle {

    @NonNls
    private static final String BUNDLE = "messages.ClaudeCodeBundle";

    private static final DynamicBundle INSTANCE = new DynamicBundle(ClaudeCodeBundle.class, BUNDLE);

    private ClaudeCodeBundle() {
    }

    public static @NotNull @Nls String message(
            @NotNull @PropertyKey(resourceBundle = BUNDLE) String key,
            Object @NotNull ... params) {
        return INSTANCE.getMessage(key, params);
    }
}
