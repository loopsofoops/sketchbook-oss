package com.sketchbook.oss

internal object ScoreLibrary {
    fun brush(id:String,name:String,code:String,size:Float=80f,spacing:Float=76f)=
        SketchBrushItem(id,name,BrushIconStyle.TEXTURE_FROST,size=size,spacing=spacing,modMode="vm_anim",
            modParams=mapOf("code" to InkScore.HEADER+code,"icon" to "score","speed" to "3.8"))
    fun sets():List<SketchBrushSet> {
        val groups=ArrayList<SketchBrushSet>()
        groups.add(SketchBrushSet("scoreSet0","Graphite  ·  Motion"))
        groups.last().brushes.add(brush("score0","Breathing HB","""knob line1_span 58 1 180
knob line1_edge 7 0 30
knob line1_tilt 0 -360 360
knob line1_ink 75 0 100
knob line2_span 48 1 180
knob line2_edge 2 0 30
knob line2_tilt 0 -360 360
knob line2_ink 26 0 100
knob line2_count 4 1 24
line 0 2*sin(t+i) line1_span 1 line1_tilt line1_edge 0 line1_ink
line 0 8*q line2_span 1 q*3+line2_tilt line2_edge 0 line2_ink line2_count""",23f,24f))
        groups.last().brushes.add(brush("score1","Blue construction","""knob rail1_span 73 1 180
knob rail1_height 100 1 200
knob rail1_edge 3 0 30
knob rail1_tilt 0 -360 360
knob rail1_ink 53 0 100
knob line2_span 37 1 180
knob line2_edge 2 0 30
knob line2_tilt 90 -360 360
knob line2_ink 36 0 100
rail 0 0 rail1_span (13+3*sin(t))*rail1_height/100 rail1_tilt rail1_edge 0 rail1_ink
line 0 0 line2_span 1 line2_tilt line2_edge 0 line2_ink""",34f,38f))
        groups.last().brushes.add(brush("score2","Soft willow","""knob line1_span 100 1 200
knob line1_edge 9 0 30
knob line1_tilt 0 -360 360
knob line1_ink 16 0 100
knob line1_count 7 1 24
knob dot2_span 3 1 180
knob dot2_height 4 1 160
knob dot2_tilt 0 -360 360
knob dot2_ink 30 0 100
knob dot2_count 8 1 24
line 0 q*30 (55+15*cos(i+k+t))*line1_span/100 1 q*9+line1_tilt line1_edge 0 line1_ink line1_count
dot 47*q 60*rand(k+i)-30 dot2_span dot2_height dot2_tilt 0 0 dot2_ink dot2_count""",46f,29f))
        groups.last().brushes.add(brush("score3","Broken lead","""knob line1_span 100 1 200
knob line1_edge 9 0 30
knob line1_tilt 0 -360 360
knob line1_ink 82 0 100
knob dot2_span 5 1 180
knob dot2_height 3 1 160
knob dot2_tilt 0 -360 360
knob dot2_ink 49 0 100
line 0 0 (55*rand(i+4)+12)*line1_span/100 1 sin(i+t)*7+line1_tilt line1_edge 0 line1_ink
dot -40 10*sin(t+i) dot2_span dot2_height dot2_tilt 0 0 dot2_ink""",21f,42f))
        groups.last().brushes.add(brush("score4","Needle contour","""knob leaf1_span 80 1 180
knob leaf1_height 100 1 200
knob leaf1_tilt 0 -360 360
knob leaf1_ink 83 0 100
knob line2_span 62 1 180
knob line2_edge 2 0 30
knob line2_tilt 0 -360 360
knob line2_ink 39 0 100
leaf 0 0 leaf1_span (2+p*9)*leaf1_height/100 3*sin(t+i)+leaf1_tilt 0 0 leaf1_ink
line 0 -16 line2_span 1 line2_tilt line2_edge 0 line2_ink""",29f,26f))
        groups.last().brushes.add(brush("score5","Side of stick","""knob box1_span 49 1 180
knob box1_height 42 1 160
knob box1_tilt 0 -360 360
knob box1_ink 13 0 100
knob hatch2_span 42 1 180
knob hatch2_height 41 1 160
knob hatch2_edge 4 0 30
knob hatch2_tilt 15 -360 360
knob hatch2_ink 38 0 100
box 0 0 box1_span box1_height 16+7*sin(t)+box1_tilt 0 0 box1_ink
hatch 0 0 hatch2_span hatch2_height hatch2_tilt hatch2_edge 0 hatch2_ink""",58f,39f))
        groups.last().brushes.add(brush("score6","Ghost gesture","""knob wave1_span 78 1 180
knob wave1_height 100 1 200
knob wave1_edge 3 0 30
knob wave1_tilt 0 -360 360
knob wave1_ink 41 0 100
knob wave1_count 3 1 24
wave 0 13*q wave1_span (7+6*sin(t+i*.4))*wave1_height/100 q*6+wave1_tilt wave1_edge 0 wave1_ink wave1_count""",49f,33f))
        groups.last().brushes.add(brush("score7","Chalk skip","""knob line1_span 23 1 180
knob line1_edge 6 0 30
knob line1_tilt 0 -360 360
knob line1_ink 44 0 100
knob line1_count 9 1 24
line q*32 29*cos(i+k*5) line1_span 1 8*sin(t+k)+line1_tilt line1_edge 0 line1_ink line1_count""",42f,34f))
        groups.last().brushes.add(brush("score8","Carbon dust","""knob oval1_span 100 1 200
knob oval1_height 4 1 160
knob oval1_tilt 0 -360 360
knob oval1_count 13 1 24
oval q*46 68*(rand(k+i)-.5) (3+4*rand(k))*oval1_span/100 oval1_height t*12+oval1_tilt 0 0 40+25*sin(t+k) oval1_count""",45f,22f))
        groups.last().brushes.add(brush("score9","Silver point","""knob line1_span 90 1 180
knob line1_edge 5 0 30
knob line1_tilt 0 -360 360
knob line1_ink 100 0 100
knob wave2_span 55 1 180
knob wave2_height 3 1 160
knob wave2_edge 2 0 30
knob wave2_tilt 0 -360 360
knob wave2_ink 59 0 100
line 0 0 line1_span 1 line1_tilt line1_edge 0 line1_ink
wave 0 6*sin(t+i) wave2_span wave2_height wave2_tilt wave2_edge 0 wave2_ink 1 23""",22f,31f))
        groups.add(SketchBrushSet("scoreSet10","Etching  ·  Motion"))
        groups.last().brushes.add(brush("score10","Copper bite","""knob line1_span 65 1 180
knob line1_edge 5 0 30
knob line1_tilt 0 -360 360
knob line1_ink 90 0 100
line 0 0 line1_span 1 54+9*sin(t+i*.12)+line1_tilt line1_edge 0 line1_ink""",46f,24f))
        groups.last().brushes.add(brush("score11","Drypoint burr","""knob rail1_span 54 1 180
knob rail1_height 6 1 160
knob rail1_edge 3 0 30
knob rail1_tilt 63 -360 360
knob rail1_ink 83 0 100
knob line2_span 28 1 180
knob line2_edge 2 0 30
knob line2_tilt 0 -360 360
knob line2_ink 46 0 100
rail 0 0 rail1_span rail1_height rail1_tilt rail1_edge 0 rail1_ink
line 12 12 line2_span 1 71+15*sin(t+i)+line2_tilt line2_edge 0 line2_ink""",45f,27f))
        groups.last().brushes.add(brush("score12","Crosscut","""knob hatch1_span 56 1 180
knob hatch1_height 52 1 160
knob hatch1_edge 3 0 30
knob hatch1_tilt 0 -360 360
knob hatch1_ink 72 0 100
knob hatch2_span 45 1 180
knob hatch2_height 48 1 160
knob hatch2_edge 2 0 30
knob hatch2_tilt -42 -360 360
knob hatch2_ink 55 0 100
hatch 0 0 hatch1_span hatch1_height 42+4*sin(t)+hatch1_tilt hatch1_edge 0 hatch1_ink
hatch 0 0 hatch2_span hatch2_height hatch2_tilt hatch2_edge 0 hatch2_ink""",64f,55f))
        groups.last().brushes.add(brush("score13","Silk moire","""knob line1_span 66 1 180
knob line1_edge 2 0 30
knob line1_tilt 35 -360 360
knob line1_ink 63 0 100
knob line1_count 9 1 24
knob line2_span 66 1 180
knob line2_edge 2 0 30
knob line2_tilt 0 -360 360
knob line2_ink 47 0 100
knob line2_count 8 1 24
line 0 q*68 line1_span 1 line1_tilt line1_edge 0 line1_ink line1_count
line 0 q*63 line2_span 1 28+12*sin(t)+line2_tilt line2_edge 0 line2_ink line2_count""",78f,71f))
        groups.last().brushes.add(brush("score14","Fan shading","""knob line1_span 57 1 180
knob line1_edge 4 0 30
knob line1_tilt 0 -360 360
knob line1_ink 69 0 100
knob line1_count 5 1 24
line 15*q 0 line1_span 1 65+25*q+10*cos(t+i)+line1_tilt line1_edge 0 line1_ink line1_count""",68f,49f))
        groups.last().brushes.add(brush("score15","Contour plate","""knob arch1_span 58 1 180
knob arch1_height 100 1 200
knob arch1_edge 3 0 30
knob arch1_tilt 4 -360 360
knob arch1_ink 70 0 100
knob arch1_count 4 1 24
arch 0 16*q arch1_span (18+9*sin(t+i*.35))*arch1_height/100 arch1_tilt arch1_edge 0 arch1_ink arch1_count""",72f,52f))
        groups.last().brushes.add(brush("score16","Banknote","""knob wave1_span 60 1 180
knob wave1_height 100 1 200
knob wave1_edge 2 0 30
knob wave1_tilt 0 -360 360
knob wave1_ink 78 0 100
knob wave1_count 8 1 24
knob rail2_span 63 1 180
knob rail2_height 56 1 160
knob rail2_edge 3 0 30
knob rail2_tilt 0 -360 360
knob rail2_ink 62 0 100
wave 0 q*42 wave1_span (16+5*sin(t+k))*wave1_height/100 wave1_tilt wave1_edge 0 wave1_ink wave1_count
rail 0 0 rail2_span rail2_height rail2_tilt rail2_edge 0 rail2_ink""",67f,61f))
        groups.last().brushes.add(brush("score17","Stipple wedge","""knob dot1_span 100 1 200
knob dot1_height 3 1 160
knob dot1_tilt 0 -360 360
knob dot1_count 8 1 24
dot 6*sin(i+k+t) q*55 (2+4*p)*dot1_span/100 dot1_height dot1_tilt 0 0 57+36*q dot1_count""",60f,30f))
        groups.last().brushes.add(brush("score18","Basket knife","""knob hatch1_span 60 1 180
knob hatch1_height 45 1 160
knob hatch1_edge 6 0 30
knob hatch1_tilt 0 -360 360
knob hatch1_ink 83 0 100
hatch 0 0 hatch1_span hatch1_height 45+90*floor(2*frac(i/2))+4*cos(t)+hatch1_tilt hatch1_edge 0 hatch1_ink""",56f,82f))
        groups.last().brushes.add(brush("score19","Crescent cut","""knob crescent1_span 42 1 180
knob crescent1_height 100 1 200
knob crescent1_tilt 62 -360 360
knob crescent1_ink 55 0 100
knob crescent1_count 3 1 24
crescent 0 q*22 crescent1_span (36+12*sin(i+t))*crescent1_height/100 crescent1_tilt 0 0 crescent1_ink crescent1_count""",64f,41f))
        groups.add(SketchBrushSet("scoreSet20","Architect  ·  Motion"))
        groups.last().brushes.add(brush("score20","Datum","""knob line1_span 64 1 180
knob line1_edge 3 0 30
knob line1_tilt 0 -360 360
knob line1_ink 85 0 100
knob line2_span 100 1 200
knob line2_edge 4 0 30
knob line2_tilt 90 -360 360
knob line2_ink 93 0 100
knob dot3_span 4 1 180
knob dot3_height 4 1 160
knob dot3_tilt 0 -360 360
knob dot3_ink 83 0 100
line 0 0 line1_span 1 line1_tilt line1_edge 0 line1_ink
line 0 0 (22+14*cos(t+i))*line2_span/100 1 line2_tilt line2_edge 0 line2_ink
dot 0 -33 dot3_span dot3_height dot3_tilt 0 0 dot3_ink""",50f,53f))
        groups.last().brushes.add(brush("score21","Vanishing ribs","""knob line1_span 69 1 180
knob line1_edge 3 0 30
knob line1_tilt 0 -360 360
knob line1_ink 68 0 100
knob line1_count 5 1 24
line 0 q*32 line1_span 1 -28*q+8*sin(t)+line1_tilt line1_edge 0 line1_ink line1_count""",80f,55f))
        groups.last().brushes.add(brush("score22","Section box","""knob box1_span 67 1 180
knob box1_height 54 1 160
knob box1_edge 4 0 30
knob box1_tilt 0 -360 360
knob box1_ink 95 0 100
knob hatch2_span 43 1 180
knob hatch2_height 34 1 160
knob hatch2_edge 2 0 30
knob hatch2_tilt 0 -360 360
knob hatch2_ink 71 0 100
box 0 0 box1_span box1_height box1_tilt box1_edge 0 box1_ink
hatch 0 0 hatch2_span hatch2_height 16*sin(t+i)+hatch2_tilt hatch2_edge 0 hatch2_ink""",82f,105f))
        groups.last().brushes.add(brush("score23","Compass point","""knob arc1_span 52 1 180
knob arc1_height 52 1 160
knob arc1_edge 4 0 30
knob arc1_tilt 0 -360 360
knob arc1_ink 99 0 100
knob line2_span 78 1 180
knob line2_edge 2 0 30
knob line2_tilt 0 -360 360
knob line2_ink 72 0 100
knob line3_span 66 1 180
knob line3_edge 2 0 30
knob line3_tilt 90 -360 360
knob line3_ink 62 0 100
arc 0 0 arc1_span arc1_height t*39+i*24+arc1_tilt arc1_edge 0 arc1_ink
line 0 0 line2_span 1 line2_tilt line2_edge 0 line2_ink
line 0 0 line3_span 1 line3_tilt line3_edge 0 line3_ink""",78f,92f))
        groups.last().brushes.add(brush("score24","Scaffold","""knob rail1_span 94 1 180
knob rail1_height 51 1 160
knob rail1_edge 4 0 30
knob rail1_tilt 0 -360 360
knob rail1_ink 88 0 100
knob line2_span 72 1 180
knob line2_edge 3 0 30
knob line2_tilt 0 -360 360
knob line2_ink 62 0 100
knob line2_count 2 1 24
knob box3_span 8 1 180
knob box3_height 8 1 160
knob box3_tilt 0 -360 360
knob box3_ink 100 0 100
rail 0 0 rail1_span rail1_height rail1_tilt rail1_edge 0 rail1_ink
line 0 0 line2_span 1 38*q+line2_tilt line2_edge 0 line2_ink line2_count
box 0 0 box3_span box3_height t*22+box3_tilt 0 0 box3_ink""",76f,90f))
        groups.last().brushes.add(brush("score25","Isometric stair","""knob chevron1_span 70 1 180
knob chevron1_height 32 1 160
knob chevron1_edge 3 0 30
knob chevron1_tilt 90 -360 360
knob chevron1_ink 88 0 100
knob chevron1_count 3 1 24
knob line2_span 32 1 180
knob line2_edge 4 0 30
knob line2_tilt 90 -360 360
chevron 0 q*32 chevron1_span chevron1_height chevron1_tilt chevron1_edge 0 chevron1_ink chevron1_count
line 0 0 line2_span 1 line2_tilt line2_edge 0 50+44*sin(t)""",80f,87f))
        groups.last().brushes.add(brush("score26","Cutaway","""knob diamond1_span 83 1 180
knob diamond1_height 59 1 160
knob diamond1_edge 4 0 30
knob diamond1_tilt 0 -360 360
knob diamond1_ink 88 0 100
knob hatch2_span 35 1 180
knob hatch2_height 24 1 160
knob hatch2_edge 3 0 30
knob hatch2_tilt 0 -360 360
knob hatch2_ink 84 0 100
knob dot3_span 7 1 180
knob dot3_height 7 1 160
knob dot3_tilt 0 -360 360
knob dot3_ink 100 0 100
diamond 0 0 diamond1_span diamond1_height diamond1_tilt diamond1_edge 0 diamond1_ink
hatch 0 0 hatch2_span hatch2_height 20+9*cos(t)+hatch2_tilt hatch2_edge 0 hatch2_ink
dot 72 0 dot3_span dot3_height dot3_tilt 0 0 dot3_ink""",82f,100f))
        groups.last().brushes.add(brush("score27","Parallel pen","""knob rail1_span 55 1 180
knob rail1_height 14 1 160
knob rail1_edge 4 0 30
knob rail1_tilt 0 -360 360
knob rail1_ink 97 0 100
knob line2_span 25 1 180
knob line2_edge 3 0 30
knob line2_tilt 0 -360 360
knob line2_ink 76 0 100
rail 0 0 rail1_span rail1_height rail1_tilt rail1_edge 0 rail1_ink
line 0 8*sin(i*.5+t) line2_span 1 line2_tilt line2_edge 0 line2_ink""",37f,35f))
        groups.last().brushes.add(brush("score28","Survey gate","""knob arch1_span 56 1 180
knob arch1_height 46 1 160
knob arch1_edge 4 0 30
knob arch1_tilt 0 -360 360
knob arch1_ink 95 0 100
knob line2_span 49 1 180
knob line2_edge 2 0 30
knob line2_tilt 90 -360 360
knob line2_ink 88 0 100
knob dot3_span 6 1 180
knob dot3_height 6 1 160
knob dot3_tilt 0 -360 360
knob dot3_ink 96 0 100
arch 0 0 arch1_span arch1_height arch1_tilt arch1_edge 0 arch1_ink
line -26 0 line2_span 1 line2_tilt line2_edge 0 line2_ink
dot 20 27*sin(t+i) dot3_span dot3_height dot3_tilt 0 0 dot3_ink""",73f,76f))
        groups.last().brushes.add(brush("score29","Plotter","""knob box1_span 49 1 180
knob box1_height 49 1 160
knob box1_edge 3 0 30
knob box1_tilt 0 -360 360
knob box1_ink 80 0 100
knob line2_span 48 1 180
knob line2_edge 3 0 30
knob line2_tilt 0 -360 360
knob line2_ink 94 0 100
knob line3_span 48 1 180
knob line3_edge 2 0 30
knob line3_tilt 90 -360 360
knob line3_ink 74 0 100
box 0 0 box1_span box1_height box1_tilt box1_edge 0 box1_ink
line 0 34*cos(t+i) line2_span 1 line2_tilt line2_edge 0 line2_ink
line 34*sin(t+i) 0 line3_span 1 line3_tilt line3_edge 0 line3_ink""",63f,67f))
        groups.add(SketchBrushSet("scoreSet30","Obsidian  ·  Motion"))
        groups.last().brushes.add(brush("score30","Spearhead","""knob tri1_span 94 1 180
knob tri1_height 41 1 160
knob tri1_edge 6 0 30
knob tri1_tilt 0 -360 360
knob tri1_ink 100 0 100
knob tri2_span 50 1 180
knob tri2_height 23 1 160
knob tri2_edge 4 0 30
knob tri2_tilt 0 -360 360
knob tri2_ink 98 0 100
knob tri3_span 100 1 200
knob tri3_height 10 1 160
knob tri3_tilt 0 -360 360
knob tri3_ink 88 0 100
tri 0 0 tri1_span tri1_height tri1_tilt tri1_edge 0 tri1_ink
tri -17 0 tri2_span tri2_height tri2_tilt tri2_edge 0 tri2_ink
tri -24 0 (24+9*sin(t+i))*tri3_span/100 tri3_height tri3_tilt 0 0 tri3_ink""",112f,126f))
        groups.last().brushes.add(brush("score31","Split lance","""knob sail1_span 94 1 180
knob sail1_height 29 1 160
knob sail1_edge 5 0 30
knob sail1_tilt 10 -360 360
knob sail1_ink 100 0 100
knob sail2_span 94 1 180
knob sail2_height 29 1 160
knob sail2_edge 4 0 30
knob sail2_tilt 190 -360 360
knob sail2_ink 95 0 100
knob line3_span 100 1 200
knob line3_edge 3 0 30
knob line3_tilt -11 -360 360
knob line3_ink 80 0 100
sail 0 -22 sail1_span sail1_height sail1_tilt sail1_edge 0 sail1_ink
sail 0 22 sail2_span sail2_height sail2_tilt sail2_edge 0 sail2_ink
line 0 0 (70+22*sin(t+i))*line3_span/100 1 line3_tilt line3_edge 0 line3_ink""",117f,140f))
        groups.last().brushes.add(brush("score32","Black glass","""knob shard1_span 83 1 180
knob shard1_height 65 1 160
knob shard1_edge 6 0 30
knob shard1_tilt 9 -360 360
knob shard1_ink 100 0 100
knob sail2_span 45 1 180
knob sail2_height 28 1 160
knob sail2_tilt 0 -360 360
knob sail2_ink 89 0 100
shard 0 0 shard1_span shard1_height shard1_tilt shard1_edge 0 shard1_ink
sail -5 0 sail2_span sail2_height 8+6*sin(t)+sail2_tilt 0 0 sail2_ink""",100f,112f))
        groups.last().brushes.add(brush("score33","Negative fang","""knob chevron1_span 64 1 180
knob chevron1_height 66 1 160
knob chevron1_edge 9 0 30
knob chevron1_tilt 0 -360 360
knob chevron1_ink 100 0 100
knob tri2_span 46 1 180
knob tri2_height 31 1 160
knob tri2_edge 3 0 30
knob tri2_tilt 0 -360 360
knob tri2_ink 96 0 100
knob dot3_span 100 1 200
knob dot3_height 7 1 160
knob dot3_tilt 0 -360 360
knob dot3_ink 99 0 100
chevron 0 0 chevron1_span chevron1_height chevron1_tilt chevron1_edge 0 chevron1_ink
tri -12 0 tri2_span tri2_height tri2_tilt tri2_edge 0 tri2_ink
dot -29 0 (6+3*sin(t*2+i))*dot3_span/100 dot3_height dot3_tilt 0 0 dot3_ink""",91f,97f))
        groups.last().brushes.add(brush("score34","Raven wing","""knob shard1_span 100 1 200
knob shard1_height 22 1 160
knob shard1_edge 3 0 30
knob shard1_tilt 0 -360 360
knob shard1_ink 100 0 100
knob shard1_count 4 1 24
knob line2_span 67 1 180
knob line2_edge 6 0 30
knob line2_tilt 83 -360 360
knob line2_ink 87 0 100
shard 0 q*35 (81-21*q)*shard1_span/100 shard1_height 14*q+6*sin(t+k)+shard1_tilt shard1_edge 0 shard1_ink shard1_count
line -39 0 line2_span 1 line2_tilt line2_edge 0 line2_ink""",112f,123f))
        groups.last().brushes.add(brush("score35","Nested relic","""knob tri1_span 100 1 200
knob tri1_height 100 1 200
knob tri1_edge 4 0 30
knob tri1_tilt 0 -360 360
knob tri1_ink 95 0 100
knob tri1_count 4 1 24
knob dot2_span 7 1 180
knob dot2_height 7 1 160
knob dot2_tilt 0 -360 360
knob dot2_ink 94 0 100
tri 0 0 (85-k*18)*tri1_span/100 (80-k*17)*tri1_height/100 30+3*sin(t+k)+tri1_tilt tri1_edge 0 tri1_ink tri1_count
dot 0 0 dot2_span dot2_height dot2_tilt 0 0 dot2_ink""",128f,138f))
        groups.last().brushes.add(brush("score36","Tooth lattice","""knob sail1_span 74 1 180
knob sail1_height 73 1 160
knob sail1_edge 5 0 30
knob sail1_tilt 0 -360 360
knob sail1_ink 100 0 100
knob tri2_span 12 1 180
knob tri2_height 10 1 160
knob tri2_tilt 0 -360 360
knob tri2_ink 100 0 100
knob tri2_count 4 1 24
sail 0 0 sail1_span sail1_height sail1_tilt sail1_edge 0 sail1_ink
tri q*26 -q*27 tri2_span tri2_height 45+8*sin(i+t)+tri2_tilt 0 0 tri2_ink tri2_count""",98f,103f))
        groups.last().brushes.add(brush("score37","Arrow fracture","""knob lightning1_span 92 1 180
knob lightning1_height 68 1 160
knob lightning1_edge 9 0 30
knob lightning1_tilt 0 -360 360
knob lightning1_ink 100 0 100
knob lightning2_span 75 1 180
knob lightning2_height 55 1 160
knob lightning2_edge 3 0 30
knob lightning2_tilt 0 -360 360
knob lightning2_ink 97 0 100
knob diamond3_span 17 1 180
knob diamond3_height 10 1 160
knob diamond3_tilt 0 -360 360
knob diamond3_ink 100 0 100
lightning 0 0 lightning1_span lightning1_height lightning1_tilt lightning1_edge 0 lightning1_ink
lightning 0 15 lightning2_span lightning2_height lightning2_tilt lightning2_edge 0 lightning2_ink
diamond 0 0 diamond3_span diamond3_height t*40+diamond3_tilt 0 0 diamond3_ink""",119f,112f))
        groups.last().brushes.add(brush("score38","Kite frame","""knob diamond1_span 89 1 180
knob diamond1_height 56 1 160
knob diamond1_edge 7 0 30
knob diamond1_tilt 0 -360 360
knob diamond1_ink 98 0 100
knob tri2_span 30 1 180
knob tri2_height 24 1 160
knob tri2_tilt 180 -360 360
knob tri2_ink 95 0 100
knob chevron3_span 26 1 180
knob chevron3_height 28 1 160
knob chevron3_edge 4 0 30
knob chevron3_tilt 0 -360 360
knob chevron3_ink 91 0 100
diamond 0 0 diamond1_span diamond1_height diamond1_tilt diamond1_edge 0 diamond1_ink
tri -25 0 tri2_span tri2_height tri2_tilt 0 0 tri2_ink
chevron 17+7*cos(t+i) 0 chevron3_span chevron3_height chevron3_tilt chevron3_edge 0 chevron3_ink""",105f,120f))
        groups.last().brushes.add(brush("score39","Zero blade","""knob tri1_span 96 1 180
knob tri1_height 16 1 160
knob tri1_edge 3 0 30
knob tri1_tilt 0 -360 360
knob tri1_ink 100 0 100
knob sail2_span 79 1 180
knob sail2_height 15 1 160
knob sail2_tilt 4 -360 360
knob sail2_ink 98 0 100
knob arc3_span 29 1 180
knob arc3_height 29 1 160
knob arc3_edge 5 0 30
knob arc3_tilt 0 -360 360
knob arc3_ink 88 0 100
tri 0 0 tri1_span tri1_height tri1_tilt tri1_edge 0 tri1_ink
sail -8 -24 sail2_span sail2_height sail2_tilt 0 0 sail2_ink
arc -66 0 arc3_span arc3_height t*80+arc3_tilt arc3_edge 0 arc3_ink""",130f,145f))
        groups.add(SketchBrushSet("scoreSet40","Mechanism  ·  Motion"))
        groups.last().brushes.add(brush("score40","Aperture key","""knob arc1_span 72 1 180
knob arc1_height 72 1 160
knob arc1_edge 6 0 30
knob arc1_tilt 0 -360 360
knob arc1_ink 100 0 100
knob arc2_span 54 1 180
knob arc2_height 54 1 160
knob arc2_edge 4 0 30
knob arc2_tilt 0 -360 360
knob arc2_ink 87 0 100
knob tri3_span 29 1 180
knob tri3_height 21 1 160
knob tri3_edge 4 0 30
knob tri3_tilt 0 -360 360
knob tri3_ink 97 0 100
arc 0 0 arc1_span arc1_height t*46+arc1_tilt arc1_edge 0 arc1_ink
arc 0 0 arc2_span arc2_height -t*71+arc2_tilt arc2_edge 0 arc2_ink
tri 0 0 tri3_span tri3_height t*32+tri3_tilt tri3_edge 0 tri3_ink""",102f,106f))
        groups.last().brushes.add(brush("score41","Escapement","""knob oval1_span 59 1 180
knob oval1_height 59 1 160
knob oval1_edge 5 0 30
knob oval1_tilt 0 -360 360
knob oval1_ink 100 0 100
knob box2_span 10 1 180
knob box2_height 7 1 160
knob box2_tilt 0 -360 360
knob box2_ink 98 0 100
knob box2_count 8 1 24
knob rail3_span 38 1 180
knob rail3_height 9 1 160
knob rail3_edge 4 0 30
knob rail3_tilt 0 -360 360
knob rail3_ink 92 0 100
oval 0 0 oval1_span oval1_height oval1_tilt oval1_edge 0 oval1_ink
box 65*cos(k*.785+t) 65*sin(k*.785+t) box2_span box2_height k*45+t*57.3+box2_tilt 0 0 box2_ink box2_count
rail 0 0 rail3_span rail3_height -t*31+rail3_tilt rail3_edge 0 rail3_ink""",110f,112f))
        groups.last().brushes.add(brush("score42","Orbital trace","""knob oval1_span 70 1 180
knob oval1_height 38 1 160
knob oval1_edge 3 0 30
knob oval1_tilt 0 -360 360
knob oval1_ink 77 0 100
knob oval1_count 3 1 24
knob dot2_span 10 1 180
knob dot2_height 10 1 160
knob dot2_tilt 0 -360 360
knob dot2_ink 99 0 100
oval 0 0 oval1_span oval1_height k*60+t*21+oval1_tilt oval1_edge 0 oval1_ink oval1_count
dot 70*cos(t) 38*sin(t) dot2_span dot2_height t*21+dot2_tilt 0 0 dot2_ink""",108f,130f))
        groups.last().brushes.add(brush("score43","Circuit fork","""knob rail1_span 80 1 180
knob rail1_height 15 1 160
knob rail1_edge 4 0 30
knob rail1_tilt 0 -360 360
knob rail1_ink 99 0 100
knob chevron2_span 18 1 180
knob chevron2_height 39 1 160
knob chevron2_edge 3 0 30
knob chevron2_tilt 0 -360 360
knob chevron2_ink 77 0 100
knob dot3_span 6 1 180
knob dot3_height 6 1 160
knob dot3_tilt 0 -360 360
knob dot3_ink 100 0 100
rail 0 0 rail1_span rail1_height rail1_tilt rail1_edge 0 rail1_ink
chevron 0 0 chevron2_span chevron2_height chevron2_tilt chevron2_edge 0 chevron2_ink
dot 54*sin(t+i) 15 dot3_span dot3_height dot3_tilt 0 0 dot3_ink""",84f,79f))
        groups.last().brushes.add(brush("score44","Turbine vane","""knob crescent1_span 78 1 180
knob crescent1_height 30 1 160
knob crescent1_tilt 0 -360 360
knob crescent1_ink 77 0 100
knob crescent1_count 8 1 24
knob oval2_span 19 1 180
knob oval2_height 19 1 160
knob oval2_edge 5 0 30
knob oval2_tilt 0 -360 360
knob oval2_ink 97 0 100
crescent 0 0 crescent1_span crescent1_height k*45+34*t+crescent1_tilt 0 0 crescent1_ink crescent1_count
oval 0 0 oval2_span oval2_height oval2_tilt oval2_edge 0 oval2_ink""",109f,126f))
        groups.last().brushes.add(brush("score45","Index ring","""knob arc1_span 58 1 180
knob arc1_height 58 1 160
knob arc1_edge 7 0 30
knob arc1_tilt 0 -360 360
knob arc1_ink 94 0 100
knob line2_span 10 1 180
knob line2_edge 4 0 30
knob line2_tilt 0 -360 360
knob line2_ink 96 0 100
knob line2_count 12 1 24
knob line3_span 45 1 180
knob line3_edge 4 0 30
knob line3_tilt 0 -360 360
knob line3_ink 95 0 100
arc 0 0 arc1_span arc1_height -45*t+arc1_tilt arc1_edge 0 arc1_ink
line 74*cos(k*.5236) 74*sin(k*.5236) line2_span 1 k*30+line2_tilt line2_edge 0 line2_ink line2_count
line 0 0 line3_span 1 t*66+line3_tilt line3_edge 0 line3_ink""",122f,132f))
        groups.last().brushes.add(brush("score46","Hinge","""knob hex1_span 57 1 180
knob hex1_height 57 1 160
knob hex1_edge 6 0 30
knob hex1_tilt 0 -360 360
knob hex1_ink 87 0 100
knob oval2_span 28 1 180
knob oval2_height 28 1 160
knob oval2_edge 5 0 30
knob oval2_tilt 0 -360 360
knob oval2_ink 99 0 100
knob rail3_span 17 1 180
knob rail3_height 7 1 160
knob rail3_edge 4 0 30
knob rail3_tilt 0 -360 360
knob rail3_ink 94 0 100
hex 0 0 hex1_span hex1_height hex1_tilt hex1_edge 0 hex1_ink
oval 0 0 oval2_span oval2_height oval2_tilt oval2_edge 0 oval2_ink
rail 0 0 rail3_span rail3_height 40*sin(t+i)+rail3_tilt rail3_edge 0 rail3_ink""",92f,90f))
        groups.last().brushes.add(brush("score47","Phase dial","""knob arc1_span 100 1 200
knob arc1_height 100 1 200
knob arc1_edge 4 0 30
knob arc1_tilt 0 -360 360
knob arc1_ink 98 0 100
knob arc1_count 5 1 24
arc 0 0 (75-k*12)*arc1_span/100 (75-k*12)*arc1_height/100 57*k+t*(27+9*k)+arc1_tilt arc1_edge 0 arc1_ink arc1_count""",106f,116f))
        groups.last().brushes.add(brush("score48","Sonar gate","""knob arc1_span 100 1 200
knob arc1_height 100 1 200
knob arc1_edge 3 0 30
knob arc1_tilt 180 -360 360
knob arc1_count 4 1 24
knob tri2_span 23 1 180
knob tri2_height 15 1 160
knob tri2_tilt 0 -360 360
knob tri2_ink 100 0 100
arc 0 0 (26+k*14)*arc1_span/100 (35+k*12)*arc1_height/100 arc1_tilt arc1_edge 0 50+40*sin(t*3-k) arc1_count
tri -43 0 tri2_span tri2_height tri2_tilt 0 0 tri2_ink""",93f,117f))
        groups.last().brushes.add(brush("score49","Latch spring","""knob coil1_span 62 1 180
knob coil1_height 50 1 160
knob coil1_edge 5 0 30
knob coil1_tilt 0 -360 360
knob coil1_ink 99 0 100
knob oval2_span 11 1 180
knob oval2_height 11 1 160
knob oval2_edge 3 0 30
knob oval2_tilt 0 -360 360
knob oval2_ink 99 0 100
knob oval2_count 2 1 24
knob line3_span 16 1 180
knob line3_edge 3 0 30
knob line3_tilt 0 -360 360
knob line3_ink 85 0 100
coil 0 0 coil1_span coil1_height coil1_tilt coil1_edge 0 coil1_ink
oval q*58 0 oval2_span oval2_height oval2_tilt oval2_edge 0 oval2_ink oval2_count
line 0 0 line3_span 1 t*64+line3_tilt line3_edge 0 line3_ink""",76f,76f))
        groups.add(SketchBrushSet("scoreSet50","Organic  ·  Motion"))
        groups.last().brushes.add(brush("score50","Porcelain cell","""knob oval1_span 70 1 180
knob oval1_height 100 1 200
knob oval1_edge 11 0 30
knob oval1_tilt 15 -360 360
knob oval1_ink 96 0 100
knob oval2_span 60 1 180
knob oval2_height 100 1 200
knob oval2_edge 3 0 30
knob oval2_tilt 15 -360 360
knob oval2_ink 99 0 100
knob dot3_span 7 1 180
knob dot3_height 7 1 160
knob dot3_tilt 0 -360 360
knob dot3_ink 90 0 100
oval 0 0 oval1_span (51+9*sin(t+i))*oval1_height/100 oval1_tilt oval1_edge 0 oval1_ink
oval 0 0 oval2_span (42+9*sin(t+i))*oval2_height/100 oval2_tilt oval2_edge 195 oval2_ink 1 16
dot 32 -16 dot3_span dot3_height dot3_tilt 0 299 dot3_ink""",120f,106f))
        groups.last().brushes.add(brush("score51","Bone web","""knob link1_span 95 1 180
knob link1_height 87 1 160
knob link1_edge 13 0 30
knob link1_tilt 0 -360 360
knob link1_ink 99 0 100
knob link2_span 95 1 180
knob link2_height 87 1 160
knob link2_edge 3 0 30
knob link2_tilt 0 -360 360
knob link2_ink 96 0 100
link 0 0 link1_span link1_height 12*sin(t+i)+link1_tilt link1_edge 0 link1_ink
link 0 0 link2_span link2_height 12*sin(t+i)+link2_tilt link2_edge 185 link2_ink 1 21""",128f,97f))
        groups.last().brushes.add(brush("score52","Marrow","""knob rail1_span 99 1 180
knob rail1_height 29 1 160
knob rail1_edge 9 0 30
knob rail1_tilt 0 -360 360
knob rail1_ink 97 0 100
knob oval2_span 37 1 180
knob oval2_height 100 1 200
knob oval2_edge 5 0 30
knob oval2_tilt 0 -360 360
knob oval2_ink 94 0 100
knob dot3_span 8 1 180
knob dot3_height 8 1 160
knob dot3_tilt 0 -360 360
knob dot3_ink 99 0 100
rail 0 0 rail1_span rail1_height rail1_tilt rail1_edge 0 rail1_ink
oval 0 0 oval2_span (19+7*sin(t+i))*oval2_height/100 oval2_tilt oval2_edge 0 oval2_ink
dot 62 0 dot3_span dot3_height dot3_tilt 0 0 dot3_ink""",98f,98f))
        groups.last().brushes.add(brush("score53","Moth scales","""knob droplet1_span 65 1 180
knob droplet1_height 25 1 160
knob droplet1_edge 4 0 30
knob droplet1_tilt 0 -360 360
knob droplet1_ink 86 0 100
knob droplet1_count 3 1 24
droplet 0 q*26 droplet1_span droplet1_height 26*q+7*sin(t+k)+droplet1_tilt droplet1_edge 0 droplet1_ink droplet1_count""",96f,74f))
        groups.last().brushes.add(brush("score54","Sea nerve","""knob wave1_span 83 1 180
knob wave1_height 100 1 200
knob wave1_edge 4 0 30
knob wave1_tilt 0 -360 360
knob wave1_ink 90 0 100
knob wave1_count 4 1 24
knob dot2_span 9 1 180
knob dot2_height 9 1 160
knob dot2_tilt 0 -360 360
knob dot2_ink 99 0 100
wave 0 q*27 wave1_span (21*sin(t+i+k))*wave1_height/100 q*6+wave1_tilt wave1_edge 0 wave1_ink wave1_count
dot 0 0 dot2_span dot2_height dot2_tilt 0 175 dot2_ink 1 20""",97f,65f))
        groups.last().brushes.add(brush("score55","Ghost orchid","""knob leaf1_span 78 1 180
knob leaf1_height 100 1 200
knob leaf1_edge 4 0 30
knob leaf1_tilt 0 -360 360
knob leaf1_ink 90 0 100
knob leaf1_count 5 1 24
knob star2_span 23 1 180
knob star2_height 23 1 160
knob star2_tilt 0 -360 360
knob star2_ink 95 0 100
leaf 0 0 leaf1_span (19+6*sin(t+k))*leaf1_height/100 k*36+leaf1_tilt leaf1_edge 0 leaf1_ink leaf1_count
star 0 0 star2_span star2_height -t*29+star2_tilt 0 0 star2_ink""",123f,124f))
        groups.last().brushes.add(brush("score56","Quill spine","""knob line1_span 67 1 180
knob line1_edge 5 0 30
knob line1_tilt 0 -360 360
knob line1_ink 100 0 100
knob leaf2_span 38 1 180
knob leaf2_height 9 1 160
knob leaf2_edge 3 0 30
knob leaf2_tilt 0 -360 360
knob leaf2_ink 86 0 100
knob leaf2_count 2 1 24
line 0 0 line1_span 1 line1_tilt line1_edge 0 line1_ink
leaf 10 32*q leaf2_span leaf2_height q*(58+13*sin(t+i))+leaf2_tilt leaf2_edge 0 leaf2_ink leaf2_count""",80f,44f))
        groups.last().brushes.add(brush("score57","Tendon","""knob hook1_span 80 1 180
knob hook1_height 100 1 200
knob hook1_edge 4 0 30
knob hook1_tilt 0 -360 360
knob hook1_ink 88 0 100
knob hook1_count 3 1 24
knob dot2_span 7 1 180
knob dot2_height 7 1 160
knob dot2_tilt 0 -360 360
knob dot2_ink 92 0 100
hook 0 q*12 hook1_span (32+9*cos(t+i))*hook1_height/100 hook1_tilt hook1_edge 0 hook1_ink hook1_count
dot -73 31 dot2_span dot2_height dot2_tilt 0 0 dot2_ink""",89f,52f))
        groups.last().brushes.add(brush("score58","Root system","""knob wave1_span 67 1 180
knob wave1_height 23 1 160
knob wave1_edge 3 0 30
knob wave1_tilt 0 -360 360
knob wave1_ink 68 0 100
knob wave1_count 5 1 24
knob line2_span 77 1 180
knob line2_edge 6 0 30
knob line2_tilt 0 -360 360
knob line2_ink 91 0 100
wave 0 q*24 wave1_span wave1_height 24*q+10*sin(i+t)+wave1_tilt wave1_edge 0 wave1_ink wave1_count
line 0 0 line2_span 1 line2_tilt line2_edge 0 line2_ink""",71f,55f))
        groups.last().brushes.add(brush("score59","Anemone","""knob arch1_span 15 1 180
knob arch1_height 74 1 160
knob arch1_edge 4 0 30
knob arch1_tilt 0 -360 360
knob arch1_ink 88 0 100
knob arch1_count 6 1 24
knob oval2_span 29 1 180
knob oval2_height 29 1 160
knob oval2_edge 6 0 30
knob oval2_tilt 0 -360 360
knob oval2_ink 99 0 100
arch 0 0 arch1_span arch1_height k*30+t*12+arch1_tilt arch1_edge 0 arch1_ink arch1_count
oval 0 0 oval2_span oval2_height oval2_tilt oval2_edge 0 oval2_ink""",104f,128f))
        groups.add(SketchBrushSet("scoreSet60","Ornament  ·  Motion"))
        groups.last().brushes.add(brush("score60","Cathedral","""knob arch1_span 66 1 180
knob arch1_height 76 1 160
knob arch1_edge 6 0 30
knob arch1_tilt 0 -360 360
knob arch1_ink 93 0 100
knob diamond2_span 31 1 180
knob diamond2_height 54 1 160
knob diamond2_edge 4 0 30
knob diamond2_tilt 0 -360 360
knob diamond2_ink 89 0 100
knob diamond3_span 14 1 180
knob diamond3_height 100 1 200
knob diamond3_tilt 0 -360 360
knob diamond3_ink 100 0 100
arch 0 0 arch1_span arch1_height arch1_tilt arch1_edge 0 arch1_ink
diamond 0 0 diamond2_span diamond2_height diamond2_tilt diamond2_edge 0 diamond2_ink
diamond 0 0 diamond3_span (29+8*cos(t))*diamond3_height/100 diamond3_tilt 0 0 diamond3_ink""",117f,107f))
        groups.last().brushes.add(brush("score61","Lace edge","""knob arch1_span 70 1 180
knob arch1_height 36 1 160
knob arch1_edge 5 0 30
knob arch1_tilt 0 -360 360
knob arch1_ink 97 0 100
knob arc2_span 34 1 180
knob arc2_height 17 1 160
knob arc2_edge 3 0 30
knob arc2_tilt 0 -360 360
knob arc2_ink 87 0 100
knob dot3_span 5 1 180
knob dot3_height 5 1 160
knob dot3_tilt 0 -360 360
knob dot3_ink 100 0 100
knob dot3_count 4 1 24
arch 0 0 arch1_span arch1_height arch1_tilt arch1_edge 0 arch1_ink
arc 0 0 arc2_span arc2_height t*19+arc2_tilt arc2_edge 0 arc2_ink
dot q*45 34 dot3_span dot3_height dot3_tilt 0 0 dot3_ink dot3_count""",79f,70f))
        groups.last().brushes.add(brush("score62","Rosette","""knob leaf1_span 76 1 180
knob leaf1_height 34 1 160
knob leaf1_edge 3 0 30
knob leaf1_tilt 0 -360 360
knob leaf1_ink 86 0 100
knob leaf1_count 6 1 24
knob hex2_span 29 1 180
knob hex2_height 29 1 160
knob hex2_edge 5 0 30
knob hex2_tilt 0 -360 360
knob hex2_ink 88 0 100
leaf 0 0 leaf1_span leaf1_height t*12+k*30+leaf1_tilt leaf1_edge 0 leaf1_ink leaf1_count
hex 0 0 hex2_span hex2_height -t*32+hex2_tilt hex2_edge 0 hex2_ink""",117f,137f))
        groups.last().brushes.add(brush("score63","Crown","""knob tri1_span 100 1 200
knob tri1_height 18 1 160
knob tri1_edge 5 0 30
knob tri1_tilt 0 -360 360
knob tri1_ink 92 0 100
knob tri1_count 3 1 24
knob line2_span 71 1 180
knob line2_edge 7 0 30
knob line2_tilt 0 -360 360
knob line2_ink 99 0 100
tri q*41 0 (42+21*cos(q*2+t))*tri1_span/100 tri1_height -90+q*25+tri1_tilt tri1_edge 0 tri1_ink tri1_count
line 0 41 line2_span 1 line2_tilt line2_edge 0 line2_ink""",112f,112f))
        groups.last().brushes.add(brush("score64","Talons","""knob hook1_span 66 1 180
knob hook1_height 59 1 160
knob hook1_edge 6 0 30
knob hook1_tilt 0 -360 360
knob hook1_ink 97 0 100
knob hook1_count 3 1 24
knob tri2_span 22 1 180
knob tri2_height 22 1 160
knob tri2_tilt 0 -360 360
knob tri2_ink 99 0 100
hook 0 0 hook1_span hook1_height t*26+k*120+hook1_tilt hook1_edge 0 hook1_ink hook1_count
tri 0 0 tri2_span tri2_height -t*23+tri2_tilt 0 0 tri2_ink""",98f,107f))
        groups.last().brushes.add(brush("score65","Hourglass","""knob tri1_span 30 1 180
knob tri1_height 40 1 160
knob tri1_edge 4 0 30
knob tri1_tilt 0 -360 360
knob tri1_ink 95 0 100
knob tri1_count 2 1 24
knob dot2_span 6 1 180
knob dot2_height 6 1 160
knob dot2_tilt 0 -360 360
knob dot2_ink 100 0 100
tri 0 q*30 tri1_span tri1_height -90*q+tri1_tilt tri1_edge 0 tri1_ink tri1_count
dot 0 39*sin(t) dot2_span dot2_height dot2_tilt 0 0 dot2_ink""",106f,99f))
        groups.last().brushes.add(brush("score66","Prayer beads","""knob line1_span 92 1 180
knob line1_edge 3 0 30
knob line1_tilt 0 -360 360
knob line1_ink 99 0 100
knob diamond2_span 35 1 180
knob diamond2_height 49 1 160
knob diamond2_edge 6 0 30
knob diamond2_tilt 0 -360 360
knob diamond2_ink 91 0 100
knob dot3_span 100 1 200
knob dot3_height 11 1 160
knob dot3_tilt 0 -360 360
knob dot3_ink 90 0 100
line 0 0 line1_span 1 line1_tilt line1_edge 0 line1_ink
diamond 0 0 diamond2_span diamond2_height diamond2_tilt diamond2_edge 0 diamond2_ink
dot 0 0 (11+5*cos(t+i))*dot3_span/100 dot3_height dot3_tilt 0 0 dot3_ink""",68f,84f))
        groups.last().brushes.add(brush("score67","Braided cord","""knob wave1_span 69 1 180
knob wave1_height 33 1 160
knob wave1_edge 7 0 30
knob wave1_tilt 0 -360 360
knob wave1_ink 85 0 100
knob wave2_span 69 1 180
knob wave2_height 33 1 160
knob wave2_edge 4 0 30
knob wave2_tilt 180 -360 360
knob wave2_ink 96 0 100
knob dot3_span 8 1 180
knob dot3_height 8 1 160
knob dot3_tilt 0 -360 360
wave 0 0 wave1_span wave1_height wave1_tilt wave1_edge 0 wave1_ink
wave 0 0 wave2_span wave2_height wave2_tilt wave2_edge 0 wave2_ink
dot 0 0 dot3_span dot3_height dot3_tilt 0 0 67+30*sin(i+t)""",68f,66f))
        groups.last().brushes.add(brush("score68","Sundial","""knob tri1_span 26 1 180
knob tri1_height 12 1 160
knob tri1_edge 4 0 30
knob tri1_tilt 0 -360 360
knob tri1_ink 99 0 100
knob tri1_count 10 1 24
knob oval2_span 38 1 180
knob oval2_height 38 1 160
knob oval2_edge 5 0 30
knob oval2_tilt 0 -360 360
knob oval2_ink 100 0 100
tri 59*cos(k*.628+t) 59*sin(k*.628+t) tri1_span tri1_height k*36+t*57.3+tri1_tilt tri1_edge 0 tri1_ink tri1_count
oval 0 0 oval2_span oval2_height oval2_tilt oval2_edge 0 oval2_ink""",130f,141f))
        groups.last().brushes.add(brush("score69","Seal script","""knob box1_span 63 1 180
knob box1_height 63 1 160
knob box1_edge 4 0 30
knob box1_tilt 45 -360 360
knob box1_ink 100 0 100
knob rail2_span 34 1 180
knob rail2_height 13 1 160
knob rail2_edge 6 0 30
knob rail2_tilt 0 -360 360
knob rail2_ink 88 0 100
knob chevron3_span 18 1 180
knob chevron3_height 33 1 160
knob chevron3_edge 5 0 30
knob chevron3_tilt 0 -360 360
knob chevron3_ink 93 0 100
box 0 0 box1_span box1_height box1_tilt box1_edge 0 box1_ink
rail 0 0 rail2_span rail2_height t*16+rail2_tilt rail2_edge 0 rail2_ink
chevron 0 0 chevron3_span chevron3_height -t*16+chevron3_tilt chevron3_edge 0 chevron3_ink""",114f,127f))
        groups.add(SketchBrushSet("scoreSet70","Light  ·  Motion"))
        groups.last().brushes.add(brush("score70","Chromatic rib","""knob wave1_span 85 1 180
knob wave1_height 100 1 200
knob wave1_edge 6 0 30
knob wave1_tilt 0 -360 360
knob wave1_ink 99 0 100
knob wave1_count 2 1 24
knob wave2_span 85 1 180
knob wave2_height 100 1 200
knob wave2_edge 3 0 30
knob wave2_tilt 0 -360 360
knob wave2_ink 99 0 100
wave 0 q*7 wave1_span (29+8*sin(t+i))*wave1_height/100 wave1_tilt wave1_edge 242+60*q wave1_ink wave1_count 20
wave 0 0 wave2_span (29+8*sin(t+i))*wave2_height/100 wave2_tilt wave2_edge 0 wave2_ink 1 48""",80f,51f))
        groups.last().brushes.add(brush("score71","Magenta wake","""knob leaf1_span 95 1 180
knob leaf1_height 100 1 200
knob leaf1_tilt 0 -360 360
knob leaf1_ink 21 0 100
knob line2_span 78 1 180
knob line2_edge 4 0 30
knob line2_tilt 0 -360 360
knob line2_ink 98 0 100
leaf 0 0 leaf1_span (26+8*sin(t+i))*leaf1_height/100 leaf1_tilt 0 301 leaf1_ink 1 31
line 0 0 line2_span 1 line2_tilt line2_edge 310 line2_ink 1 44""",103f,56f))
        groups.last().brushes.add(brush("score72","Polar shard","""knob shard1_span 47 1 180
knob shard1_height 55 1 160
knob shard1_tilt 0 -360 360
knob shard1_ink 78 0 100
knob shard1_count 3 1 24
knob line2_span 45 1 180
knob line2_edge 4 0 30
knob line2_tilt -45 -360 360
knob line2_ink 96 0 100
shard q*26 q*15 shard1_span shard1_height t*19+q*40+shard1_tilt 0 209+27*q shard1_ink shard1_count 27
line 0 0 line2_span 1 line2_tilt line2_edge 0 line2_ink 1 59""",105f,109f))
        groups.last().brushes.add(brush("score73","Pulse train","""knob line1_span 85 1 180
knob line1_edge 3 0 30
knob line1_tilt 0 -360 360
knob line1_ink 90 0 100
knob line2_span 100 1 200
knob line2_edge 8 0 30
knob line2_tilt 90 -360 360
knob line2_ink 95 0 100
line 0 0 line1_span 1 line1_tilt line1_edge 190 line1_ink 1 31
line 0 0 (14+54*abs(sin(t*4+i)))*line2_span/100 1 line2_tilt line2_edge 292 line2_ink 1 38""",61f,82f))
        groups.last().brushes.add(brush("score74","Night moth","""knob droplet1_span 80 1 180
knob droplet1_height 25 1 160
knob droplet1_edge 5 0 30
knob droplet1_tilt 0 -360 360
knob droplet1_ink 95 0 100
knob droplet1_count 2 1 24
knob dot2_span 10 1 180
knob dot2_height 10 1 160
knob dot2_tilt 0 -360 360
knob dot2_ink 95 0 100
droplet 0 0 droplet1_span droplet1_height 48*q+11*sin(t+i)+droplet1_tilt droplet1_edge 244+56*q droplet1_ink droplet1_count 29
dot 0 0 dot2_span dot2_height dot2_tilt 0 0 dot2_ink 1 70""",122f,121f))
        groups.last().brushes.add(brush("score75","Laser fold","""knob chevron1_span 73 1 180
knob chevron1_height 45 1 160
knob chevron1_edge 4 0 30
knob chevron1_tilt 0 -360 360
knob chevron1_ink 93 0 100
knob chevron1_count 4 1 24
chevron 0 q*15 chevron1_span chevron1_height 10*sin(t+i)+chevron1_tilt chevron1_edge 225+55*q chevron1_ink chevron1_count 30""",104f,98f))
        groups.last().brushes.add(brush("score76","Caustic vein","""knob link1_span 97 1 180
knob link1_height 100 1 200
knob link1_edge 4 0 30
knob link1_tilt 0 -360 360
knob link1_ink 81 0 100
knob link1_count 3 1 24
link 0 0 link1_span (62+14*sin(t+i+k))*link1_height/100 5*q+link1_tilt link1_edge 240+70*q link1_ink link1_count 36""",121f,80f))
        groups.last().brushes.add(brush("score77","Glacier sparks","""knob spark1_span 100 1 200
knob spark1_height 29 1 160
knob spark1_tilt 0 -360 360
knob spark1_ink 83 0 100
knob spark1_count 5 1 24
spark q*60 49*sin(t+k+i) (13+14*rand(k+i))*spark1_span/100 spark1_height k*23+t*28+spark1_tilt 0 180+25*q spark1_ink spark1_count 41""",92f,88f))
        groups.last().brushes.add(brush("score78","Plasma halo","""knob oval1_span 100 1 200
knob oval1_height 100 1 200
knob oval1_edge 4 0 30
knob oval1_tilt 0 -360 360
knob oval1_count 5 1 24
oval 0 0 (50+k*7)*oval1_span/100 (49+k*7)*oval1_height/100 oval1_tilt oval1_edge 222+k*13 52+40*sin(t*4-k) oval1_count 31""",108f,97f))
        groups.last().brushes.add(brush("score79","White filament","""knob wave1_span 89 1 180
knob wave1_height 100 1 200
knob wave1_edge 16 0 30
knob wave1_tilt 0 -360 360
knob wave1_ink 30 0 100
knob wave2_span 89 1 180
knob wave2_height 100 1 200
knob wave2_edge 4 0 30
knob wave2_tilt 0 -360 360
knob wave2_ink 100 0 100
wave 0 0 wave1_span (11*sin(t+i))*wave1_height/100 wave1_tilt wave1_edge 243 wave1_ink 1 30
wave 0 0 wave2_span (11*sin(t+i))*wave2_height/100 wave2_tilt wave2_edge 0 wave2_ink 1 85""",50f,39f))
        groups.add(SketchBrushSet("scoreSet80","Particles  ·  Motion"))
        groups.last().brushes.add(brush("score80","Dust orbit","""knob dot1_span 100 1 200
knob dot1_height 5 1 160
knob dot1_tilt 0 -360 360
knob dot1_ink 86 0 100
knob dot1_count 11 1 24
dot 65*cos(k*2+t) 31*sin(k*2+t) (2+6*rand(k))*dot1_span/100 dot1_height dot1_tilt 0 0 dot1_ink dot1_count""",109f,102f))
        groups.last().brushes.add(brush("score81","Prism rain","""knob sail1_span 7 1 180
knob sail1_height 17 1 160
knob sail1_tilt 17 -360 360
knob sail1_ink 87 0 100
knob sail1_count 8 1 24
sail q*61 120*frac(t*.5+k*.23)-60 sail1_span sail1_height sail1_tilt 0 183+110*rand(k) sail1_ink sail1_count 22""",83f,66f))
        groups.last().brushes.add(brush("score82","Confetti cut","""knob box1_span 11 1 180
knob box1_height 5 1 160
knob box1_tilt 0 -360 360
knob box1_ink 91 0 100
knob box1_count 6 1 24
box q*72 53*cos(t+i+k) box1_span box1_height k*45+t*55+box1_tilt 0 18*k box1_ink box1_count 20""",92f,90f))
        groups.last().brushes.add(brush("score83","Ember lift","""knob droplet1_span 19 1 180
knob droplet1_height 6 1 160
knob droplet1_tilt 90 -360 360
knob droplet1_ink 76 0 100
knob droplet1_count 6 1 24
droplet 41*sin(t+k) 70-130*frac(t*.4+k*.29) droplet1_span droplet1_height droplet1_tilt 0 19+k*6 droplet1_ink droplet1_count 33""",78f,53f))
        groups.last().brushes.add(brush("score84","Spore cloud","""knob oval1_span 100 1 200
knob oval1_height 11 1 160
knob oval1_edge 3 0 30
knob oval1_tilt 0 -360 360
knob oval1_ink 61 0 100
knob oval1_count 9 1 24
oval 68*q 45*sin(t+i+k*4) (7+5*cos(t+k))*oval1_span/100 oval1_height k*14+oval1_tilt oval1_edge 0 oval1_ink oval1_count""",114f,78f))
        groups.last().brushes.add(brush("score85","Salt stars","""knob star1_span 100 1 200
knob star1_height 12 1 160
knob star1_tilt 0 -360 360
knob star1_ink 88 0 100
knob star1_count 6 1 24
star q*74 55*cos(k*4+i) (10+8*sin(t*3+k))*star1_span/100 star1_height t*20+star1_tilt 0 0 star1_ink star1_count""",95f,83f))
        groups.last().brushes.add(brush("score86","Broken halo","""knob arc1_span 100 1 200
knob arc1_height 100 1 200
knob arc1_edge 3 0 30
knob arc1_tilt 0 -360 360
knob arc1_ink 66 0 100
knob arc1_count 5 1 24
knob dot2_span 5 1 180
knob dot2_height 5 1 160
knob dot2_tilt 0 -360 360
knob dot2_ink 92 0 100
arc 0 0 (19+50*rand(k+i))*arc1_span/100 (26+38*rand(k))*arc1_height/100 k*63+t*21+arc1_tilt arc1_edge 0 arc1_ink arc1_count
dot 0 0 dot2_span dot2_height dot2_tilt 0 0 dot2_ink""",127f,140f))
        groups.last().brushes.add(brush("score87","Firefly map","""knob line1_span 17 1 180
knob line1_edge 2 0 30
knob line1_tilt 0 -360 360
knob line1_ink 43 0 100
knob line1_count 5 1 24
knob dot2_span 6 1 180
knob dot2_height 6 1 160
knob dot2_tilt 0 -360 360
knob dot2_count 5 1 24
line q*50 33*cos(i+k) line1_span 1 k*50+line1_tilt line1_edge 0 line1_ink line1_count
dot q*50 33*cos(i+k) dot2_span dot2_height dot2_tilt 0 53 56+43*sin(t*3+k) dot2_count 36""",112f,90f))
        groups.last().brushes.add(brush("score88","Echo dots","""knob dot1_span 100 1 200
knob dot1_height 100 1 200
knob dot1_tilt 0 -360 360
knob dot1_ink 90 0 100
knob dot1_count 8 1 24
dot q*48 38*sin(t+q*3+i) (5+3*q)*dot1_span/100 (5+3*q)*dot1_height/100 dot1_tilt 0 0 dot1_ink dot1_count""",75f,68f))
        groups.last().brushes.add(brush("score89","Ion burst","""knob line1_span 100 1 200
knob line1_edge 4 0 30
knob line1_tilt 0 -360 360
knob line1_ink 92 0 100
knob line1_count 12 1 24
line 49*cos(k*.52) 49*sin(k*.52) (19+12*cos(t*3+k))*line1_span/100 1 k*30+line1_tilt line1_edge 178+k*6 line1_ink line1_count 30""",125f,124f))
        groups.add(SketchBrushSet("scoreSet90","Signal  ·  Motion"))
        groups.last().brushes.add(brush("score90","Scan line","""knob line1_span 100 1 200
knob line1_edge 3 0 30
knob line1_tilt 0 -360 360
knob line1_ink 66 0 100
knob line1_count 6 1 24
knob line2_span 70 1 180
knob line2_edge 5 0 30
knob line2_tilt 0 -360 360
knob line2_ink 91 0 100
line 0 q*53 (49+21*cos(t+i+k))*line1_span/100 1 line1_tilt line1_edge 0 line1_ink line1_count
line 0 53*sin(t) line2_span 1 line2_tilt line2_edge 185 line2_ink 1 28""",70f,45f))
        groups.last().brushes.add(brush("score91","Wire helix","""knob wave1_span 73 1 180
knob wave1_height 100 1 200
knob wave1_edge 4 0 30
knob wave1_tilt 0 -360 360
knob wave1_ink 100 0 100
knob wave2_span 73 1 180
knob wave2_height 100 1 200
knob wave2_edge 4 0 30
knob wave2_tilt 180 -360 360
knob wave2_ink 94 0 100
knob rail3_span 24 1 180
knob rail3_height 13 1 160
knob rail3_edge 2 0 30
knob rail3_tilt 90 -360 360
knob rail3_ink 84 0 100
wave 0 0 wave1_span (49*cos(t))*wave1_height/100 wave1_tilt wave1_edge 0 wave1_ink
wave 0 0 wave2_span (49*cos(t))*wave2_height/100 wave2_tilt wave2_edge 0 wave2_ink
rail 0 0 rail3_span rail3_height rail3_tilt rail3_edge 0 rail3_ink""",79f,60f))
        groups.last().brushes.add(brush("score92","Fault code","""knob box1_span 7 1 180
knob box1_height 100 1 200
knob box1_tilt 0 -360 360
knob box1_ink 87 0 100
knob box1_count 5 1 24
box q*48 17*sin(t+i+k) box1_span (14+28*rand(i+k))*box1_height/100 box1_tilt 0 0 box1_ink box1_count""",73f,71f))
        groups.last().brushes.add(brush("score93","Lissajous","""knob link1_span 76 1 180
knob link1_height 78 1 160
knob link1_edge 4 0 30
knob link1_tilt 0 -360 360
knob link1_ink 84 0 100
knob link1_count 2 1 24
knob dot2_span 6 1 180
knob dot2_height 6 1 160
knob dot2_tilt 0 -360 360
knob dot2_ink 93 0 100
link 0 0 link1_span link1_height t*16+k*90+link1_tilt link1_edge 0 link1_ink link1_count
dot 42*sin(t*2) 49*cos(t*3) dot2_span dot2_height dot2_tilt 0 0 dot2_ink""",105f,122f))
        groups.last().brushes.add(brush("score94","Vector field","""knob chevron1_span 15 1 180
knob chevron1_height 9 1 160
knob chevron1_edge 4 0 30
knob chevron1_tilt 0 -360 360
knob chevron1_ink 91 0 100
knob chevron1_count 4 1 24
chevron q*47 41*sin(i+k) chevron1_span chevron1_height t*54+k*21+chevron1_tilt chevron1_edge 0 chevron1_ink chevron1_count""",81f,76f))
        groups.last().brushes.add(brush("score95","Radar glyph","""knob arc1_span 72 1 180
knob arc1_height 72 1 160
knob arc1_edge 4 0 30
knob arc1_tilt 0 -360 360
knob arc1_ink 84 0 100
knob fan2_span 43 1 180
knob fan2_height 25 1 160
knob fan2_tilt 0 -360 360
knob fan2_ink 48 0 100
knob dot3_span 7 1 180
knob dot3_height 7 1 160
knob dot3_tilt 0 -360 360
knob dot3_ink 100 0 100
arc 0 0 arc1_span arc1_height arc1_tilt arc1_edge 0 arc1_ink
fan 0 0 fan2_span fan2_height t*61+fan2_tilt 0 0 fan2_ink
dot 38 15 dot3_span dot3_height dot3_tilt 0 0 dot3_ink""",109f,125f))
        groups.last().brushes.add(brush("score96","Folding grid","""knob box1_span 68 1 180
knob box1_height 100 1 200
knob box1_edge 3 0 30
knob box1_tilt 0 -360 360
knob box1_ink 85 0 100
knob box1_count 4 1 24
box 0 0 box1_span (15+42*abs(cos(t+i+k)))*box1_height/100 12*k+box1_tilt box1_edge 0 box1_ink box1_count""",109f,111f))
        groups.last().brushes.add(brush("score97","Oscillator","""knob wave1_span 83 1 180
knob wave1_height 100 1 200
knob wave1_edge 4 0 30
knob wave1_tilt 0 -360 360
knob wave1_ink 88 0 100
knob wave1_count 3 1 24
knob line2_span 74 1 180
knob line2_edge 2 0 30
knob line2_tilt 0 -360 360
knob line2_ink 61 0 100
wave 0 q*12 wave1_span (49*sin(t+i+k*.37))*wave1_height/100 wave1_tilt wave1_edge 0 wave1_ink wave1_count
line 0 0 line2_span 1 line2_tilt line2_edge 0 line2_ink""",91f,76f))
        groups.last().brushes.add(brush("score98","Rift map","""knob lightning1_span 69 1 180
knob lightning1_height 100 1 200
knob lightning1_edge 4 0 30
knob lightning1_tilt 0 -360 360
knob lightning1_ink 93 0 100
knob lightning1_count 3 1 24
knob diamond2_span 18 1 180
knob diamond2_height 12 1 160
knob diamond2_edge 3 0 30
knob diamond2_tilt 0 -360 360
knob diamond2_ink 95 0 100
lightning q*20 0 lightning1_span (55+14*sin(t+i+k))*lightning1_height/100 lightning1_tilt lightning1_edge 0 lightning1_ink lightning1_count
diamond 0 0 diamond2_span diamond2_height t*30+diamond2_tilt diamond2_edge 0 diamond2_ink""",122f,93f))
        groups.last().brushes.add(brush("score99","Mirror gate","""knob arch1_span 61 1 180
knob arch1_height 63 1 160
knob arch1_edge 6 0 30
knob arch1_tilt 0 -360 360
knob arch1_ink 99 0 100
knob arch1_count 2 1 24
knob shard2_span 38 1 180
knob shard2_height 45 1 160
knob shard2_tilt 0 -360 360
knob shard2_ink 88 0 100
knob arc3_span 45 1 180
knob arc3_height 45 1 160
knob arc3_edge 3 0 30
knob arc3_tilt 0 -360 360
knob arc3_ink 92 0 100
arch 0 0 arch1_span arch1_height k*180+arch1_tilt arch1_edge 0 arch1_ink arch1_count
shard 0 0 shard2_span shard2_height t*27+shard2_tilt 0 0 shard2_ink
arc 0 0 arc3_span arc3_height -t*41+arc3_tilt arc3_edge 0 arc3_ink""",128f,132f))
        return groups
    }
    val fields=linkedMapOf(
        "Event horizon" to """knob drift 21 -90 90
knob iris 74 15 160
linear 0 0 110 1 90 60 226 100 1 -46
radial 0 -12 iris 1 0 90 190 92 1 -12
oval 0 -12 50 26 0 0 235 100 1 -49
arc 0 -12 53 29 t*drift 1 190 84 1 35""",
        "Polar silk" to """knob fold 26 5 80
linear 0 0 120 1 50 75 230 100 1 -43
wave 0 53*q 144 fold+9*sin(t+k*.4) -14 2 206+52*q 48 33 12""",
        "Graphite vault" to """knob pitch 18 3 60
linear 0 0 120 1 90 0 215 100 1 41
diamond 0 96 9+k*pitch 5+k*pitch*.5 0 .7 220 14 30 -36
linear 0 -30 90 1 90+8*sin(t) 0 220 21 1 -44""",
        "Night garden" to """knob seeds 68 4 128
linear 0 0 96 1 90 140 245 100 1 -47
radial 68*cos(t*.3) 52 72 1 0 63 185 40 1 -12
spark 104*q 190*rand(k)-95 1+sin(t+k) 2 t*21 0 235+65*q 65  seeds 28""",
        "Mercury" to """knob spin 12 -80 80
sweep 0 0 100 1 t*spin 92 198 100 1 -32
leaf 0 0 146 31+k*3 k*15+t*spin 1 192+k*6 64 12 24""",
        "Blueprint" to """knob rolls 32 2 100
linear 0 0 100 1 90 13 209 100 1 -27
line 0 q*100 100 1 0 .4 202 29 rolls 38
line q*100 0 100 1 90 .4 202 29 rolls 38
line 0 100*sin(t*.4) 100 1 0 .65 185 79 1 35"""
    )
}
