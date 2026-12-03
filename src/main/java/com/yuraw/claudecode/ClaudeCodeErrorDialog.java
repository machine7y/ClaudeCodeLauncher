package com.yuraw.claudecode;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import org.jetbrains.annotations.Nls;

final class ClaudeCodeErrorDialog {

    private ClaudeCodeErrorDialog() {
    }

    // Safe to call from any thread: the dialog is shown on the EDT.
    static void showLater(Project project, @Nls String message) {
        ApplicationManager.getApplication().invokeLater(() -> {
            if (!project.isDisposed()) {
                Messages.showErrorDialog(project, message, ClaudeCodeBundle.message("dialog.title"));
            }
        });
    }
}
