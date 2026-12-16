package com.yuraw.claudecode.action;

import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.DumbAwareToggleAction;
import com.intellij.openapi.project.Project;
import com.yuraw.claudecode.settings.ClaudeCodeSettingsState;
import org.jetbrains.annotations.NotNull;

// Check box in the dropdown: whether Claude Code starts one level above the
// project folder. Off by default; the choice is stored per project.
public final class RunInParentFolderAction extends DumbAwareToggleAction {

    @Override
    public void update(@NotNull AnActionEvent e) {
        super.update(e);
        e.getPresentation().setEnabled(e.getProject() != null);
    }

    @Override
    public boolean isSelected(@NotNull AnActionEvent e) {
        Project project = e.getProject();
        return project != null && ClaudeCodeSettingsState.getInstance(project).isRunInParentFolder();
    }

    @Override
    public void setSelected(@NotNull AnActionEvent e, boolean state) {
        Project project = e.getProject();
        if (project != null) {
            ClaudeCodeSettingsState.getInstance(project).setRunInParentFolder(state);
        }
    }

    @Override
    public @NotNull ActionUpdateThread getActionUpdateThread() {
        return ActionUpdateThread.BGT;
    }
}
