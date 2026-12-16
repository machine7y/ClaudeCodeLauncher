package com.yuraw.claudecode.launch;

import java.nio.file.Path;
import java.util.Optional;

final class LaunchDirectoryResolver {

    private LaunchDirectoryResolver() {
    }

    // Empty when the parent folder is requested but the project folder is a
    // filesystem root. Symlinks are not resolved.
    static Optional<Path> resolve(Path projectDir, boolean runInParentFolder) {
        Path normalizedDir = projectDir.toAbsolutePath().normalize();
        return runInParentFolder ? Optional.ofNullable(normalizedDir.getParent()) : Optional.of(normalizedDir);
    }
}
