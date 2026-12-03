package com.yuraw.claudecode.ui;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.ui.components.JBTextField;
import com.intellij.util.ui.FormBuilder;
import com.yuraw.claudecode.ClaudeCodeBundle;
import com.yuraw.claudecode.command.ClaudeCommand;
import com.yuraw.claudecode.settings.ClaudeCodeSettingsState;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import org.jetbrains.annotations.NotNull;

public final class RunClaudeCodeWithOptionsDialog extends DialogWrapper {

    private static final int COMMAND_FIELD_COLUMNS = 40;

    private final Project project;
    private final JBTextField commandField;

    // Written by doOKAction(), so it can't be final.
    private String command = ClaudeCommand.DEFAULT_COMMAND;

    public RunClaudeCodeWithOptionsDialog(@NotNull Project project) {
        super(project);
        this.project = project;
        this.commandField = new JBTextField(
                ClaudeCodeSettingsState.getInstance(project).getCommand(), COMMAND_FIELD_COLUMNS);
        setTitle(ClaudeCodeBundle.message("runWithOptions.dialog.title"));
        setOKButtonText(ClaudeCodeBundle.message("runWithOptions.dialog.ok"));
        // The platform selects the whole text when the field gets focus;
        // undo that afterwards so the caret sits at the end, ready to append.
        commandField.addFocusListener(new FocusAdapter() {

            @Override
            public void focusGained(FocusEvent e) {
                SwingUtilities.invokeLater(() -> {
                    int end = commandField.getDocument().getLength();
                    commandField.select(end, end);
                });
            }
        });
        init();
    }

    public String getCommand() {
        return command;
    }

    @Override
    protected @NotNull JComponent createCenterPanel() {
        return FormBuilder.createFormBuilder()
                .addLabeledComponent(ClaudeCodeBundle.message("runWithOptions.dialog.command.label"), commandField)
                .addComponentFillVertically(new JPanel(), 0)
                .getPanel();
    }

    @Override
    public @NotNull JComponent getPreferredFocusedComponent() {
        return commandField;
    }

    @Override
    protected void doOKAction() {
        command = ClaudeCommand.normalize(commandField.getText());
        ClaudeCodeSettingsState.getInstance(project).setCommand(command);
        super.doOKAction();
    }
}
