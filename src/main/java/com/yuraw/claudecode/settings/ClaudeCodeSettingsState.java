package com.yuraw.claudecode.settings;

import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.openapi.project.Project;
import com.intellij.util.xmlb.XmlSerializerUtil;
import com.yuraw.claudecode.command.ClaudeCommand;
import org.jetbrains.annotations.NotNull;

// Stored per project in <project>/.idea/claudeCodeLauncher.xml (not shared
// via VCS by default, similar to workspace.xml).
//
// The XML serializer writes the `command` bean property, so the field can't be
// final, and the component name, file name and property name must stay as
// they are, or the command saved by earlier versions is lost.
@State(name = "ClaudeCodeSettings", storages = @Storage("claudeCodeLauncher.xml"))
public final class ClaudeCodeSettingsState implements PersistentStateComponent<ClaudeCodeSettingsState> {

    private String command = ClaudeCommand.DEFAULT_COMMAND;

    public static ClaudeCodeSettingsState getInstance(@NotNull Project project) {
        return project.getService(ClaudeCodeSettingsState.class);
    }

    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    @Override
    public @NotNull ClaudeCodeSettingsState getState() {
        return this;
    }

    @Override
    public void loadState(@NotNull ClaudeCodeSettingsState state) {
        XmlSerializerUtil.copyBean(state, this);
    }
}
