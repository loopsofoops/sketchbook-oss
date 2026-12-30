package com.sketchbook.oss

import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34],manifest=Config.NONE)
class MotionCacheTest {
    @Test fun editsAndMaterialInvalidateCachedRanges() {
        val s=DiagnosticsTests.sample("",96)
        val range=MotionRange(s,0,2)
        check(range.matches(s,0,2))
        check(!range.matches(s.copy(color=0),0,2))
        check(!range.matches(s,0,1))
        s.nodes[95]=s.nodes[95].copy(x=500f)
        check(range.matches(s,0,2))
        s.nodes[1]=s.nodes[1].copy(radius=99f)
        check(!range.matches(s,0,2))
    }

    @Test fun ribbonEndpointAndDuplicateBounds() {
        val s=DiagnosticsTests.sample(MotionSet.codes[1],65)
        check(s.kernel==1)
        val next=MotionRange(s,1,2)
        val before=s.deepCopy()
        s.nodes[31]=s.nodes[31].copy(x=5000f)
        check(!next.matches(s,1,2))
        val b=s.nodes.blocks[1]
        check(b.right>5000f && b.discs.right>5000f && b.gears.right>5000f)
        check(before.nodes.blocks[1].right<5000f)
        val copy=s.deepCopy()
        for(i in s.nodes.blocks.indices){
            val a=s.nodes.blocks[i]
            val d=copy.nodes.blocks[i]
            check(a!==d && a.f.contentEquals(d.f) && a.revision==d.revision)
            check(a.gears==d.gears && a.discs==d.discs && a.count==d.count)
        }
    }
}
