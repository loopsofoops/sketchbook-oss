package com.sketchbook.oss

internal object Lessons {
    val examples=linkedMapOf(
        "01  Your first mark" to ("Try changing 60 to 85. The two size numbers measure half the mark." to
            "oval 0 0 60 25 0 4 0 100"),
        "02  Hollow or solid" to ("Weight zero fills a closed form. Outline a large blade and fill the smaller core." to
            "tri 0 0 90 46 0 5 0 100\ntri -16 0 39 19 0 0 0 100"),
        "03  Make a slider" to ("Declare a knob before its first use. Open Controls and drag the new slider." to
            "knob reach 46 10 88\nleaf 0 0 reach 19 0 4 0 100"),
        "04  Breathe" to ("Time t is measured in seconds. A sine wave adds and subtracts 14 units." to
            "knob pulse 14 1 26\noval 0 0 62 32+pulse*sin(t*3) 0 4 0 100"),
        "05  Rotate a dial" to ("Angles are degrees. Negative speed reverses the inner arc." to
            "arc 0 0 74 74 t*48 6 0 100\narc 0 0 51 51 -t*73 4 0 86"),
        "06  Hatch shadows" to ("The ninth value repeats a line. q spreads copies evenly from −1 to 1." to
            "knob tilt 34 -80 80\nline 0 q*54 58 1 tilt+6*sin(t) 3 0 84 8"),
        "07  Crosshatch" to ("Overlap two transparent screens. The crossing lines darken without changing your ink." to
            "hatch 0 0 63 58 39 3 0 74\nhatch 0 0 53 56 -39+11*sin(t) 2 0 68"),
        "08  Draw with pressure" to ("In stroke mode p follows pressure. Press harder to open the fork." to
            "chevron 0 0 56 8+p*50 0 5 0 100\ndot 55 0 6 6 0 0 0 100"),
        "09  Send a wave" to ("i is the stamp index. Delay each pulse slightly to send a wave down your stroke." to
            "line 0 0 36+24*sin(4*t-i*.7) 1 90 6 0 100"),
        "10  Taper the tip" to ("u runs from the start to the end of a stroke. sin(u*3.14159) peaks in the middle." to
            "leaf 0 0 79 4+32*sin(u*3.14159) 6*cos(t+i) 0 0 94"),
        "11  Six satellites" to ("k starts at zero for each set of copies. Use radians for sin and cos." to
            "oval 0 0 54 54 0 2 0 60\ndot 54*cos(t+k*1.0472) 54*sin(t+k*1.0472) 8 8 0 0 0 98 6"),
        "12  Scatter without flicker" to ("rand returns the same fraction for the same input. Move a stable cloud by adding a wave outside rand." to
            "dot q*76 110*rand(k+23*i)-55+6*sin(t+k) 4 4 0 0 0 87 14"),
        "13  Split light" to ("Shift hue by opposite amounts. The last value lifts lightness, even with dark ink." to
            "wave 0 q*8 80 32*sin(t) 0 6 240+55*q 100 2 35\nwave 0 0 80 32*sin(t) 0 3 0 100 1 80"),
        "14  Build a crest" to ("Turn on vertical symmetry in the drawing tools. Draw a long arc, then add a few short spines." to
            "knob wing 39 8 62\nsail 0 wing*q 78 24 15*q+5*sin(t+k) 4 0 96 3\ntri 0 0 62 12 0 0 0 90"),
        "15  Loop on a beat" to ("frac resets once per cycle. Set seconds to the export duration for a repeating rise." to
            "knob seconds 3 1 12\nspark 60*q 88-176*frac(t/seconds+k*.2) 12 22 360*t/seconds 0 194 90 5 28")
    )
    val notes=linkedMapOf(
        "Reading a line" to "shape x y halfWidth halfHeight angle weight hue alpha copies light. Use spaces between columns and no spaces inside a formula. The last two columns are optional. Start a comment line with #.",
        "Coordinates" to "100 units equal one brush radius. Positive x follows the stroke. Positive y points across it. The stamp turns with the pen. Paper uses the center as its origin and scales each axis to the page.",
        "Color" to "Alpha goes from 0 to 100. For brushes, hue shifts the selected ink around the color wheel. Light adds percentage points. Try 30 for bright edges. Tap Paper to check contrast on a different preview surface.",
        "Names and math" to "knob name value minimum maximum. Use two or more letters, digits or underscores, starting with a letter. Formulas accept + − * / and parentheses. Type a normal minus sign. Functions are sin, cos, abs, frac, floor and rand.",
        "Clock and copies" to "t is time, i the stamp number, p pressure, u stroke progress, k copy number and q centered copy position. Paper uses i = 0, p = 1 and u = 0. Use k or q for repeating backgrounds.",
        "Build a tool" to "Start with one shape. Expose two dimensions as knobs. Add an outline, then animate just one dimension. Use spacing in the brush settings to tune the overlap. Save a copy before experimenting.",
        "Cost and limits" to "Up to 24 shapes, 24 knobs and 4096 characters. Each brush shape can repeat 32 times with 128 marks total per stamp. Paper allows 128 copies and 512 marks per frame. Large stamps and tight spacing take more time.",
        "Working with motion" to "A stroke remembers its code. Changing your brush affects future strokes. Select an area or a layer, open Transform and use the sliders icon for Morph. Apply with the checkmark. Save an editable TIFF to keep animation."
    )
}
