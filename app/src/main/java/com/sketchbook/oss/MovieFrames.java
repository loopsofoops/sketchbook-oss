package com.sketchbook.oss;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/** One reusable CPU bitmap. Only the export thread samples it or calls EGL.
 * A source rate of zero means the artwork must be evaluated at every timestamp. */
public final class MovieFrames {
    private final int fps, sourceRate, sourceCount;
    public MovieFrames(int fps, int sourceRate, int sourceCount) {
        if (fps < 1 || sourceRate < 0 || sourceCount < 0 ||
                (sourceRate == 0) != (sourceCount == 0)) {
            throw new IllegalArgumentException("Invalid movie clock");
        }
        this.fps = fps;
        this.sourceRate = sourceRate;
        this.sourceCount = sourceCount;
    }

    public int source(int i) {
        if (sourceRate == 0) return i;
        return (int)Math.min(sourceCount - 1L, (long)i * sourceRate / fps);
    }

    public boolean changed(int i) {
        return i == 0 || source(i) != source(i - 1);
    }

    public boolean sample(int i, int count) {
        return i == 0 || i == count - 1 || i == fps + 1 ||
                i % Math.max(1, Math.max(fps / 2, count / 20)) == 0;
    }

    public interface Paint { void run(int frame, int source); }
    public interface Upload { void run(int frame, boolean changed); }
    public interface Present { void run(int frame); }

    // A completed upload hands ownership of the pixels back to the producer.
    // The texture remains available for any number of repeated timestamps.
    public long pump(int count, Paint paint, Upload upload, Present present)
            throws Exception {
        if (count < 1) throw new IllegalArgumentException("Empty movie");
        ExecutorService worker = Executors.newSingleThreadExecutor();
        long waitNs = 0;
        try {
            Future<?> job = worker.submit(() -> paint.run(0, source(0)));
            for (int i = 0; i < count; ++i) {
                if (job != null) {
                    long before = System.nanoTime();
                    try {
                        job.get();
                    } catch (ExecutionException failure) {
                        Throwable cause = failure.getCause();
                        if (cause instanceof Error) throw (Error)cause;
                        if (cause instanceof Exception) throw (Exception)cause;
                        throw failure;
                    }
                    waitNs += System.nanoTime() - before;
                }
                upload.run(i, job != null);
                final int next = i + 1;
                job = next < count && changed(next)
                        ? worker.submit(() -> paint.run(next, source(next))) : null;
                present.run(i);
            }
            return waitNs;
        } finally {
            // Never let a codec failure race a bitmap recycle or the next attempt.
            worker.shutdown();
            boolean interrupted = false;
            while (!worker.isTerminated()) {
                try { worker.awaitTermination(1, TimeUnit.SECONDS); }
                catch (InterruptedException ex) { interrupted = true; }
            }
            if (interrupted) Thread.currentThread().interrupt();
        }
    }
}
