package com.yuraw.claudecode.action;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.yuraw.claudecode.ClaudeCodeBundle;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.jetbrains.annotations.NotNull;

public final class CreateClaudeFolderAction extends AnAction {

    private static final Logger LOG = Logger.getInstance(CreateClaudeFolderAction.class);

    private static final String CLAUDE_FOLDER_NAME = ".claude";

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        Project project = e.getProject();
        String basePath = project == null ? null : project.getBasePath();
        if (basePath == null) {
            return;
        }

        Path claudeDir = Path.of(basePath, CLAUDE_FOLDER_NAME);
        String title = ClaudeCodeBundle.message("dialog.title");
        if (Files.exists(claudeDir)) {
            Messages.showInfoMessage(project, ClaudeCodeBundle.message("createFolder.alreadyExists"), title);
            return;
        }

        try {
            Files.createDirectory(claudeDir);
            LocalFileSystem.getInstance().refreshAndFindFileByNioFile(claudeDir);
        } catch (IOException ex) {
            LOG.warn("Failed to create .claude folder", ex);
            Messages.showErrorDialog(project, ClaudeCodeBundle.message("createFolder.error", ex.getMessage()), title);
        }
    }
}
