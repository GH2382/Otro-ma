package com.aegimobile.studio

data class AssEvent(
    var layer:String="0", var start:String="0:00:00.00", var end:String="0:00:01.00",
    var style:String="Default", var actor:String="", var marginL:String="0", var marginR:String="0",
    var marginV:String="0", var effect:String="", var text:String="", var comment:Boolean=false
)
data class AssStyle(
    var name:String="Default", var fontName:String="Arial", var fontSize:String="48",
    var primary:String="&H00FFFFFF", var secondary:String="&H000000FF",
    var outlineColor:String="&H00000000", var backColor:String="&H80000000",
    var outline:String="2", var shadow:String="2", var alignment:String="2"
)
data class AssDocument(
    val events:MutableList<AssEvent> = mutableListOf(),
    val styles:MutableList<AssStyle> = mutableListOf(AssStyle()),
    var playResX:Int=1920, var playResY:Int=1080, var isSrt:Boolean=false
) {
    companion object {
        fun parse(src:String):AssDocument {
            val d=AssDocument()
            val lines=src.removePrefix("\uFEFF").split(Regex("\\r\\n|\\n|\\r"))
            var section=""
            var ef=listOf("Layer","Start","End","Style","Name","MarginL","MarginR","MarginV","Effect","Text")
            var sf=listOf("Name","Fontname","Fontsize","PrimaryColour","SecondaryColour","OutlineColour","BackColour","Bold","Italic","BorderStyle","Outline","Shadow","Alignment","MarginL","MarginR","MarginV","Encoding")
            var ass=false
            for (line in lines) {
                val t=line.trim()
                if(t.startsWith("[") && t.endsWith("]")) { section=t.lowercase(); ass=true; continue }
                if(section=="[events]" && t.startsWith("Format:",true)) { ef=t.substringAfter(":").split(",").map{it.trim()}; continue }
                if((section=="[v4+ styles]" || section=="[v4 styles]") && t.startsWith("Format:",true)) { sf=t.substringAfter(":").split(",").map{it.trim()}; continue }
                if(section=="[events]" && (t.startsWith("Dialogue:",true)||t.startsWith("Comment:",true))) {
                    val comment=t.startsWith("Comment:",true)
                    val payload=line.substringAfter(":")
                    val parts=splitFields(payload,ef.size)
                    val m=ef.mapIndexedNotNull{i,k->parts.getOrNull(i)?.let{k.lowercase() to it}}.toMap()
                    d.events.add(AssEvent(m["layer"]?:m["marked"]?:"0",m["start"]?:"0:00:00.00",m["end"]?:"0:00:01.00",m["style"]?:"Default",m["name"]?:m["actor"]?:"",m["marginl"]?:"0",m["marginr"]?:"0",m["marginv"]?:"0",m["effect"]?:"",m["text"]?:parts.lastOrNull().orEmpty(),comment))
                    continue
                }
                if((section=="[v4+ styles]"||section=="[v4 styles]") && t.startsWith("Style:",true)) {
                    val p=line.substringAfter(":").split(",")
                    val m=sf.mapIndexedNotNull{i,k->p.getOrNull(i)?.trim()?.let{k.lowercase() to it}}.toMap()
                    d.styles.add(AssStyle(m["name"]?:"Default",m["fontname"]?:"Arial",m["fontsize"]?:"48",m["primarycolour"]?:"&H00FFFFFF",m["secondarycolour"]?:"&H000000FF",m["outlinecolour"]?:"&H00000000",m["backcolour"]?:"&H80000000",m["outline"]?:"2",m["shadow"]?:"2",m["alignment"]?:"2"))
                }
                if(t.startsWith("PlayResX:",true)) d.playResX=t.substringAfter(":").trim().toIntOrNull()?:d.playResX
                if(t.startsWith("PlayResY:",true)) d.playResY=t.substringAfter(":").trim().toIntOrNull()?:d.playResY
            }
            if(!ass) return parseSrt(src)
            if(d.styles.isEmpty()) d.styles.add(AssStyle())
            return d
        }
        private fun splitFields(s:String,n:Int):List<String> {
            val a=mutableListOf<String>(); var from=0
            repeat((n-1).coerceAtLeast(0)) { val i=s.indexOf(',',from); if(i<0)return@repeat; a.add(s.substring(from,i)); from=i+1 }
            a.add(s.substring(from)); return a
        }
        private fun parseSrt(src:String):AssDocument {
            val d=AssDocument(isSrt=true)
            val blocks=src.replace("\r\n","\n").replace('\r','\n').split(Regex("\n\\s*\n"))
            val re=Regex("(\\d{2}:\\d{2}:\\d{2}[,.]\\d{3})\\s+-->\\s+(\\d{2}:\\d{2}:\\d{2}[,.]\\d{3})")
            for(b in blocks) {
                val ls=b.lines(); val ix=ls.indexOfFirst{re.containsMatchIn(it)}; if(ix<0)continue
                val m=re.find(ls[ix])?:continue
                fun cv(v:String)=v.replace(',', '.').dropLast(1)
                d.events.add(AssEvent(start=cv(m.groupValues[1]),end=cv(m.groupValues[2]),text=ls.drop(ix+1).joinToString("\\N")))
            }
            return d
        }
    }
    fun toAss():String = buildString {
        appendLine("[Script Info]"); appendLine("ScriptType: v4.00+"); appendLine("PlayResX: $playResX"); appendLine("PlayResY: $playResY"); appendLine("WrapStyle: 0"); appendLine("ScaledBorderAndShadow: yes"); appendLine()
        appendLine("[V4+ Styles]"); appendLine("Format: Name, Fontname, Fontsize, PrimaryColour, SecondaryColour, OutlineColour, BackColour, Bold, Italic, BorderStyle, Outline, Shadow, Alignment, MarginL, MarginR, MarginV, Encoding")
        styles.forEach{appendLine("Style: ${it.name}, ${it.fontName}, ${it.fontSize}, ${it.primary}, ${it.secondary}, ${it.outlineColor}, ${it.backColor}, 0, 0, 1, ${it.outline}, ${it.shadow}, ${it.alignment}, 10, 10, 10, 1")}
        appendLine(); appendLine("[Events]"); appendLine("Format: Layer, Start, End, Style, Name, MarginL, MarginR, MarginV, Effect, Text")
        events.forEach{appendLine("${if(it.comment)"Comment" else "Dialogue"}: ${listOf(it.layer,it.start,it.end,it.style,it.actor,it.marginL,it.marginR,it.marginV,it.effect,it.text).joinToString(",")}")}
    }
    fun toSrt():String=events.mapIndexed{i,e->"${i+1}\n${e.start.replace('.',',')} --> ${e.end.replace('.',',')}\n${e.text.replace("\\N","\n").replace(Regex("\\{[^}]*}"),"")}"}.joinToString("\n\n")
}
