package com.yuraw.claudecode.action;

import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.DumbAwareToggleAction;
import com.yuraw.claudecode.settings.ClaudeCodeAppSettingsState;
import org.jetbrains.annotations.NotNull;

// Check box in the dropdown: whether the terminal opens maximized (full screen
// on macOS). On by default; the choice applies to all projects.
public final class MaximizeTerminalAction extends DumbAwareToggleAction {

    @Override
    public boolean isSelected(@NotNull AnActionEvent e) {
        return ClaudeCodeAppSettingsState.getInstance().isMaximizeTerminal();
    }

    @Override
    public void setSelected(@NotNull AnActionEvent e, boolean state) {
        ClaudeCodeAppSettingsState.getInstance().setMaximizeTerminal(state);
    }

    @Override
    public @NotNull ActionUpdateThread getActionUpdateThread() {
        return ActionUpdateThread.BGT;
    }
}
