package com.yuraw.claudecode.launch;

import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;

class LaunchDirectoryResolverTest {

    @TempDir
    private Path tempDir;

    @Test
    void resolve_returnsProjectFolder_whenFlagIsOff() {
        Path projectDir = tempDir.resolve("app");

        Optional<Path> result = LaunchDirectoryResolver.resolve(projectDir, false);

        assertThat(result).contains(projectDir.toAbsolutePath().normalize());
    }

    @Test
    void resolve_returnsParentFolder_whenFlagIsOn() {
        Path projectDir = tempDir.resolve("app");

        Optional<Path> result = LaunchDirectoryResolver.resolve(projectDir, true);

        assertThat(result).contains(tempDir.toAbsolutePath().normalize());
    }

    @Test
    void resolve_returnsParentOfNormalizedPath_whenPathIsNotNormalized() {
        Path projectDir = tempDir.resolve("app").resolve("src").resolve("..");

        Optional<Path> result = LaunchDirectoryResolver.resolve(projectDir, true);

        assertThat(result).contains(tempDir.toAbsolutePath().normalize());
    }

    @Test
    void resolve_returnsEmpty_whenFlagIsOnAndProjectFolderIsRoot() {
        Path rootDir = tempDir.toAbsolutePath().getRoot();

        Optional<Path> result = LaunchDirectoryResolver.resolve(rootDir, true);

        assertThat(result).isEmpty();
    }
}
