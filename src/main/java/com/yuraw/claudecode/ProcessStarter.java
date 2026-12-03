package com.yuraw.claudecode;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

// Starts an OS process; a seam so launchers can be tested without running one.
@FunctionalInterface
interface ProcessStarter {

    Process start(List<String> commandLine, Path directory) throws IOException;
}
