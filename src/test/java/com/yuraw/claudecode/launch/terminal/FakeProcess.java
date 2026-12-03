package com.yuraw.claudecode.launch.terminal;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

// A process whose outcome is fixed up front; waitFor never blocks.
final class FakeProcess extends Process {

    private final boolean isFinished;
    private final boolean isWaitInterrupted;
    private final int exitValue;
    private final InputStream inputStream;

    private boolean isDestroyed;

    private FakeProcess(boolean isFinished, boolean isWaitInterrupted, int exitValue, InputStream inputStream) {
        this.isFinished = isFinished;
        this.isWaitInterrupted = isWaitInterrupted;
        this.exitValue = exitValue;
        this.inputStream = inputStream;
    }

    static FakeProcess finished(int exitValue, String output) {
        return new FakeProcess(
                true, false, exitValue, new ByteArrayInputStream(output.getBytes(StandardCharsets.UTF_8)));
    }

    static FakeProcess finishedWithUnreadableOutput(int exitValue) {
        return new FakeProcess(true, false, exitValue, new UnreadableInputStream());
    }

    static FakeProcess neverFinishing() {
        return new FakeProcess(false, false, 0, InputStream.nullInputStream());
    }

    static FakeProcess interruptedWhileWaiting() {
        return new FakeProcess(false, true, 0, InputStream.nullInputStream());
    }

    boolean isDestroyed() {
        return isDestroyed;
    }

    @Override
    public boolean waitFor(long timeout, TimeUnit unit) throws InterruptedException {
        if (isWaitInterrupted) {
            throw new InterruptedException();
        }
        return isFinished;
    }

    @Override
    public int waitFor() throws InterruptedException {
        if (!waitFor(0, TimeUnit.MILLISECONDS)) {
            throw new IllegalStateException("The fake process never finishes");
        }
        return exitValue;
    }

    @Override
    public int exitValue() {
        if (!isFinished) {
            throw new IllegalThreadStateException("process hasn't exited");
        }
        return exitValue;
    }

    @Override
    public InputStream getInputStream() {
        return inputStream;
    }

    @Override
    public InputStream getErrorStream() {
        return InputStream.nullInputStream();
    }

    @Override
    public OutputStream getOutputStream() {
        return OutputStream.nullOutputStream();
    }

    @Override
    public void destroy() {
        isDestroyed = true;
    }

    private static final class UnreadableInputStream extends InputStream {

        @Override
        public int read() throws IOException {
            throw new IOException("stream closed");
        }
    }
}
