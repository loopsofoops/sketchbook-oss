package com.sketchbook.oss

import kotlin.math.*

internal class Dial(val label:String,val value:Float,val low:Float,val high:Float,val unit:String="%",val set:(Float)->Unit){
    val fraction get()=((value-low)/(high-low)).coerceIn(0f,1f)
    val text get()=(if(unit=="×" || unit==" px")String.format(java.util.Locale.ROOT,"%.1f",value) else value.roundToInt().toString())+unit
}
internal fun SketchBrushItem.controls():Map<String,List<Dial>>{
    val sections=linkedMapOf<String,List<Dial>>()
    val motion=modMode=="time_animated" || modMode=="vm_anim"
    val special=modMode.isNotBlank()
    fun param(title:String,key:String,default:Float,lo:Float,hi:Float,unit:String="")=
        Dial(title,modParams[key]?.toFloatOrNull()?:default,lo,hi,unit){v->
            modParams=modParams+(key to if(unit=="")v.roundToInt().toString() else v.toString())
        }
    if(motion){
        val d=mutableListOf(param("Motion speed","speed",3.8f,.1f,12f,"×"))
        if(modMode=="time_animated")d.add(param("Wave amplitude","wave",14f,0f,120f," px"))
        sections["Animation"]=d
        if(Scores.isInk(modParams["code"]))sections["Shape controls"]=Scores.knobs(this)
        else MotionControls.add(this,sections)
    }else if(modMode=="procedural_web")sections["Web"]=listOf(
        param("Connection radius","reach",135f,10f,400f," px"),param("Branches","branches",3f,1f,8f))
    else if(modMode=="custom_harmonic_nib")sections["Petals"]=listOf(
        param("Lobes","lobes",5f,3f,12f),Dial("Petal angle",rotation,-180f,180f,"°"){rotation=it},
        Dial("Petal width",roundness,18f,100f){roundness=it})
    val stamp=mutableListOf(Dial("Spacing",spacing,if(motion)10f else 3f,if(motion)160f else 100f){spacing=it})
    if(!special && brushType!=SketchBrushType.GLOW){
        stamp.add(Dial("Roundness",roundness,12f,100f){roundness=it})
        if(roundness<99f || iconStyle in listOf(BrushIconStyle.FLAT_BRISTLE,BrushIconStyle.FAN_BRUSH,BrushIconStyle.CHISEL_MARKER,
            BrushIconStyle.PASTEL_BLOCK,BrushIconStyle.CHARCOAL_STICK,BrushIconStyle.TEXTURE_HATCH,BrushIconStyle.TEXTURE_FROST,BrushIconStyle.TEXTURE_SPLATTER))
            stamp.add(Dial("Rotation",rotation,-180f,180f,"°"){rotation=it})
    }
    sections["Tip & spacing"]=stamp
    if(!special && brushType!=SketchBrushType.GLOW){
        val nib=mutableListOf(Dial(when(brushType){
            SketchBrushType.SMUDGE->"Blending edge"
            SketchBrushType.ERASER->"Eraser edge"
            else->"Hardness"
        },hardness,2f,98f){hardness=it})
        if(brushType!=SketchBrushType.SMUDGE && iconStyle in listOf(BrushIconStyle.WOOD_PENCIL,BrushIconStyle.PASTEL_BLOCK,BrushIconStyle.CHARCOAL_STICK,
            BrushIconStyle.FLAT_BRISTLE,BrushIconStyle.FAN_BRUSH))nib.add(Dial("Paper grain",grainStrength,0f,100f){grainStrength=it})
        if(brushType==SketchBrushType.SMUDGE)nib.add(Dial("Color pickup",grainStrength,0f,100f){grainStrength=it})
        sections["Edge & material"]=nib
    }
    sections["Pressure response"]=listOf(
        Dial("Light pressure size",sizeLightPressure,10f,100f){sizeLightPressure=it},
        Dial("Heavy pressure size",sizeHeavyPressure,10f,100f){sizeHeavyPressure=it},
        Dial("Light pressure opacity",opacityLightPressure,5f,100f){opacityLightPressure=it},
        Dial("Heavy pressure opacity",opacityHeavyPressure,5f,100f){opacityHeavyPressure=it})
    if(!motion)sections["Variation"]=listOf(
        Dial("Size jitter",sizeJitter,0f,100f){sizeJitter=it},
        Dial("Opacity jitter",opacityJitter,0f,100f){opacityJitter=it},
        Dial("Scatter",scatterJitter,0f,100f){scatterJitter=it})
    return sections
}
