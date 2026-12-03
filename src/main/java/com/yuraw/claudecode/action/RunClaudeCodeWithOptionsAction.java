package com.yuraw.claudecode.action;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.Project;
import com.yuraw.claudecode.launch.ClaudeCodeLauncher;
import com.yuraw.claudecode.ui.RunClaudeCodeWithOptionsDialog;
import org.jetbrains.annotations.NotNull;

// Opens a dialog with the saved command line (e.g. "claude --resume");
// pressing Run saves it and launches Claude Code with it.
public final class RunClaudeCodeWithOptionsAction extends AnAction {

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        Project project = e.getProject();
        if (project == null) {
            return;
        }

        RunClaudeCodeWithOptionsDialog dialog = new RunClaudeCodeWithOptionsDialog(project);
        if (dialog.showAndGet()) {
            ClaudeCodeLauncher.launch(project, dialog.getCommand());
        }
    }
}
