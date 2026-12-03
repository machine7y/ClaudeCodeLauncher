package com.yuraw.claudecode.settings;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.util.xmlb.XmlSerializerUtil;
import org.jetbrains.annotations.NotNull;

// IDE-wide settings, stored in the IDE's options/claudeCodeLauncher.xml: how the
// terminal window opens is a preference of the user, not of a project.
//
// The XML serializer writes the bean properties, so the fields can't be final,
// and the component name, file name and property names must stay as they are,
// or the saved values are lost.
@State(name = "ClaudeCodeAppSettings", storages = @Storage("claudeCodeLauncher.xml"))
public final class ClaudeCodeAppSettingsState implements PersistentStateComponent<ClaudeCodeAppSettingsState> {

    private boolean maximizeTerminal = true;

    public static ClaudeCodeAppSettingsState getInstance() {
        return ApplicationManager.getApplication().getService(ClaudeCodeAppSettingsState.class);
    }

    public boolean isMaximizeTerminal() {
        return maximizeTerminal;
    }

    public void setMaximizeTerminal(boolean maximizeTerminal) {
        this.maximizeTerminal = maximizeTerminal;
    }

    @Override
    public @NotNull ClaudeCodeAppSettingsState getState() {
        return this;
    }

    @Override
    public void loadState(@NotNull ClaudeCodeAppSettingsState state) {
        XmlSerializerUtil.copyBean(state, this);
    }
}
