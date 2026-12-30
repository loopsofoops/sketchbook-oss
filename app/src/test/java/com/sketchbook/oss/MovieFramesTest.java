package com.sketchbook.oss;

import org.junit.Test;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;

public class MovieFramesTest {
    @Test public void coversAllPlaybackRates() {
        for (int fps : new int[]{24,30,60}) for (int rate=1; rate<=30; rate++) {
            MovieFrames plan = new MovieFrames(fps,rate,2400);
            int n = Math.round(2400f / rate * fps);
            int previous = -1;
            for (int i=0; i<n; i++) {
                int original = Math.min(2399,(int)((float)i/fps*rate+.0001f));
                assertEquals(original,plan.source(i));
                assertEquals(original != previous,plan.changed(i));
                assertEquals(i==0 || i==n-1 || i==fps+1 || i%Math.max(fps/2,n/20)==0,
                        plan.sample(i,n));
                previous = original;
            }
        }
    }

    @Test public void oneBitmapAndAllTimestamps() throws Exception {
        for (int rate : new int[]{0,1,12,23,30}) {
            MovieFrames plan = new MovieFrames(60,rate,rate);
            Thread caller = Thread.currentThread();
            int[] pixels = {-1}, texture = {-1}, presented = {0}, uploads = {0};
            plan.pump(60,(i,source) -> {
                assertNotSame(caller,Thread.currentThread());
                pixels[0] = source;
            },(i,changed) -> {
                assertSame(caller,Thread.currentThread());
                assertEquals(plan.source(i),pixels[0]);
                if (changed) { texture[0] = pixels[0]; uploads[0]++; }
            },i -> {
                assertSame(caller,Thread.currentThread());
                assertEquals(presented[0]++,i);
                assertEquals(plan.source(i),texture[0]);
            });
            assertEquals(60,presented[0]);
            assertEquals(rate==0?60:rate,uploads[0]);
        }
        MovieFrames still = new MovieFrames(24,30,1);
        assertTrue(still.changed(0));
        assertFalse(still.changed(11));
    }

    @Test public void joinsInFlightWorkOnCodecFailure() throws Exception {
        CountDownLatch next = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        AtomicBoolean done = new AtomicBoolean();
        RuntimeException failure = new RuntimeException("codec");
        try {
            new MovieFrames(60,0,0).pump(3,(i,s) -> {
                if (i==1) {
                    next.countDown();
                    await(release);
                    done.set(true);
                }
            },(i,c) -> {},i -> {
                try { await(next); } finally { release.countDown(); }
                throw failure;
            });
            fail();
        } catch (RuntimeException e) { assertSame(failure,e); }
        assertTrue(done.get());
    }

    private static void await(CountDownLatch latch) {
        try { assertTrue(latch.await(5,TimeUnit.SECONDS)); }
        catch (InterruptedException e) { throw new AssertionError(e); }
    }

    @Test public void propagatesRenderFailureBeforeUpload() throws Exception {
        IllegalStateException failure = new IllegalStateException("render");
        try {
            new MovieFrames(30,0,0).pump(2,(i,s) -> { throw failure; },
                    (i,c) -> fail(),i -> fail());
            fail();
        } catch (IllegalStateException e) { assertSame(failure,e); }
    }
}
