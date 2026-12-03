package com.yuraw.claudecode;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;

// Launches plain `claude` with no extra arguments.
public final class RunClaudeCodeAction extends AnAction {

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        Project project = e.getProject();
        if (project != null) {
            ClaudeCodeLauncher.launch(project, ClaudeCodeLauncher.DEFAULT_COMMAND);
        }
    }
}
