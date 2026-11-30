package com.aegimobile.studio

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.documentfile.provider.DocumentFile
import java.io.BufferedReader
import java.io.InputStreamReader

private val BG=Color(0xFF10131A); private val PANEL=Color(0xFF1B202B); private val PURPLE=Color(0xFFA78BFA); private val MUTED=Color(0xFF9AA4B2)

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{MaterialTheme(colorScheme=darkColorScheme(primary=PURPLE,background=BG,surface=PANEL)){Studio()}}}
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun Studio(){
 val ctx=androidx.compose.ui.platform.LocalContext.current
 var doc by remember{mutableStateOf<AssDocument?>(null)}
 var name by remember{mutableStateOf("untitled.ass")}
 var page by remember{mutableStateOf("home")}
 var selected by remember{mutableIntStateOf(0)}
 var note by remember{mutableStateOf("Listo")}
 fun save(){val d=doc?:return; val body=if(d.isSrt)d.toSrt() else d.toAss();ctx.getSharedPreferences("studio",0).edit().putString("body",body).putString("name",name).apply()}
 val exporter=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")){uri:Uri?->if(uri!=null){try{val d=doc!!;val body=if(d.isSrt)d.toSrt() else d.toAss();ctx.contentResolver.openOutputStream(uri)?.use{it.write(body.toByteArray(Charsets.UTF_8))};note="Archivo exportado"}catch(e:Exception){note="Error al exportar: ${e.message}"}}}\n val opener=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){uri:Uri?->if(uri!=null)try{val body=ctx.contentResolver.openInputStream(uri)!!.use{BufferedReader(InputStreamReader(it,Charsets.UTF_8)).readText()};name=DocumentFile.fromSingleUri(ctx,uri)?.name?:"subtitle.ass";doc=AssDocument.parse(body);selected=0;page="edit";note="Archivo abierto"}catch(e:Exception){note="Error: ${e.message}"}}
 Scaffold(containerColor=BG,topBar={TopAppBar(title={Text(if(page=="home")"AegiMobile Studio" else name,fontWeight=FontWeight.Bold)},navigationIcon={if(page!="home")IconButton(onClick={save();page="home"}){Icon(Icons.Default.ArrowBack,null)}},actions={IconButton(onClick={page="settings"}){Icon(Icons.Default.Settings,null)}},colors=TopAppBarDefaults.topAppBarColors(containerColor=BG,titleContentColor=Color.White,actionIconContentColor=Color.White,navigationIconContentColor=Color.White))}){pad->
 when(page){
 "home"->Column(Modifier.padding(pad).fillMaxSize().padding(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){
 Text("Tu espacio de subtitulado",color=MUTED)
 Button(onClick={opener.launch(arrayOf("text/*","application/octet-stream"))},Modifier.fillMaxWidth().height(56.dp)){Icon(Icons.Default.FolderOpen,null);Spacer(Modifier.width(8.dp));Text("Abrir archivo ASS / SRT")}
 OutlinedButton(onClick={doc=AssDocument().also{it.events.add(AssEvent())};name="untitled.ass";selected=0;page="edit";save()},Modifier.fillMaxWidth().height(56.dp)){Icon(Icons.Default.Add,null);Text(" Proyecto vacío")}
 Text("Proyectos recientes",fontWeight=FontWeight.Bold,fontSize=18.sp)
 val prefs=ctx.getSharedPreferences("studio",0); val saved=prefs.getString("body",null)
 if(saved!=null)Card(Modifier.fillMaxWidth().clickable{name=prefs.getString("name","untitled.ass")?:"untitled.ass";doc=AssDocument.parse(saved);page="edit"},colors=CardDefaults.cardColors(containerColor=PANEL)){Column(Modifier.padding(16.dp)){Text(name);Text("Continuar proyecto guardado",color=MUTED,fontSize=12.sp)}}
 Spacer(Modifier.weight(1f));Text("Exportar solo está disponible dentro de un proyecto.",color=MUTED,fontSize=12.sp)
 }
 "settings"->Column(Modifier.padding(pad).padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
 Text("Configuración",fontSize=22.sp,fontWeight=FontWeight.Bold)
 var x by remember{mutableStateOf((doc?.playResX?:1920).toString())};var y by remember{mutableStateOf((doc?.playResY?:1080).toString())}
 OutlinedTextField(x,{x=it},label={Text("PlayResX")});OutlinedTextField(y,{y=it},label={Text("PlayResY")})
 Button(onClick={doc?.let{it.playResX=x.toIntOrNull()?:1920;it.playResY=y.toIntOrNull()?:1080;save()};page=if(doc==null)"home" else "edit"}){Text("Guardar")}
 Text("Idioma y paleta global: pendiente.",color=MUTED)
 }
 else->{
 val d=doc
 if(d==null)Text("Sin proyecto",Modifier.padding(pad)) else Column(Modifier.padding(pad).fillMaxSize()){
 Column(Modifier.fillMaxWidth().background(PANEL).padding(12.dp)){
 Text("Previsualización multimedia",fontWeight=FontWeight.Bold)
 Box(Modifier.fillMaxWidth().height(115.dp).background(Color(0xFF080A0F)),contentAlignment=Alignment.Center){Text("Renderizador libass / vídeo pendiente",color=MUTED,fontSize=12.sp)}
 Row(verticalAlignment=Alignment.CenterVertically){IconButton(onClick={note="No hay pista multimedia cargada"}){Icon(Icons.Default.PlayArrow,null)};IconButton(onClick={note="Pausado"}){Icon(Icons.Default.Pause,null)};Text(note,color=MUTED,fontSize=12.sp)}
 Text("Timeline · 00:00:00.000",color=MUTED,fontSize=11.sp)
 }
 Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(4.dp)){
 TextButton(onClick={page="grid"}){Text("Grilla")};TextButton(onClick={page="styles"}){Text("Estilos")};TextButton(onClick={page="karaoke"}){Text("Karaoke")};TextButton(onClick={page="lua"}){Text("Automatizaciones")};TextButton(onClick={save();note="Guardado local"}){Text("Guardar")};TextButton(onClick={exporter.launch(name)}){Text("Exportar")}
 }
 when(page){
 "grid"->LazyColumn(Modifier.weight(1f)){itemsIndexed(d.events){i,e->Row(Modifier.fillMaxWidth().clickable{selected=i;page="edit"}.padding(10.dp)){Text("${i+1}",Modifier.width(32.dp),color=MUTED);Column{Text("${e.start} → ${e.end}",fontSize=12.sp);Text(e.text.replace("\\N"," "),maxLines=1)}};HorizontalDivider(color=PANEL)}}
 "styles"->StyleEditor(d){save()}
 "karaoke"->Column(Modifier.padding(12.dp)){Text("Karaoke",fontSize=20.sp,fontWeight=FontWeight.Bold);val e=d.events.getOrNull(selected);Text("Etiquetas k/K/kf/ko detectadas: ${e?.text?.let{Regex("\\\\\\\\(k|K|kf|ko)(\\\\d+)").findAll(it).count()}?:0}");Text("Edición elástica por arrastre pendiente.",color=MUTED)}
 "lua"->Column(Modifier.padding(12.dp)){Text("Automatizaciones Lua",fontSize=20.sp,fontWeight=FontWeight.Bold);Text("Runtime Lua y API Automation 4 todavía no integrados.",color=MUTED);Button(onClick={note="Importador Lua pendiente"}){Text("Añadir .lua")}}
 else->{
 val e=d.events.getOrNull(selected)
 if(e!=null)Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
 Text("Línea ${selected+1} / ${d.events.size}",fontWeight=FontWeight.Bold)
 Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){OutlinedTextField(e.start,{e.start=it;save()},Modifier.weight(1f),label={Text("Inicio")});OutlinedTextField(e.end,{e.end=it;save()},Modifier.weight(1f),label={Text("Fin")})}
 OutlinedTextField(e.style,{e.style=it;save()},Modifier.fillMaxWidth(),label={Text("Estilo")})
 Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){OutlinedTextField(e.layer,{e.layer=it;save()},Modifier.weight(1f),label={Text("Capa")});OutlinedTextField(e.actor,{e.actor=it;save()},Modifier.weight(1f),label={Text("Actor")})}
 OutlinedTextField(e.effect,{e.effect=it;save()},Modifier.fillMaxWidth(),label={Text("Efecto")})
 OutlinedTextField(e.text,{e.text=it;save()},Modifier.fillMaxWidth().heightIn(min=130.dp),label={Text("Texto ASS / etiquetas")})
 Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){OutlinedButton(onClick={d.events.add(selected+1,e.copy());selected++;save()}){Text("Duplicar")};OutlinedButton(onClick={e.comment=!e.comment;save()}){Text(if(e.comment)"Descomentar" else "Comentar")};OutlinedButton(onClick={if(d.events.size>1){d.events.removeAt(selected);selected=(selected-1).coerceAtLeast(0);save()}}){Text("Eliminar")}}
 Text("Cruceta de posición",fontWeight=FontWeight.Bold)
 Dpad{dx,dy->val re=Regex("\\\\\\\\pos\\\\((-?\\\\d+),(-?\\\\d+)\\\\)");val m=re.find(e.text);if(m!=null){val xx=m.groupValues[1].toInt()+dx;val yy=m.groupValues[2].toInt()+dy;e.text=e.text.replaceRange(m.range,"\\\\pos($xx,$yy)")}else e.text="{\\\\pos($dx,$dy)}"+e.text;save()}
 }
 }
 }
 }
 }
 }
}
@Composable private fun Dpad(move:(Int,Int)->Unit){
 var step by remember{mutableIntStateOf(1)}
 Column(Modifier.fillMaxWidth().background(PANEL,RoundedCornerShape(12.dp)).padding(12.dp)){Text("Paso: $step px");Row(verticalAlignment=Alignment.CenterVertically){listOf(1,2,5,10).forEach{OutlinedButton(onClick={step=it}){Text("$it")}}}
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.Center){Column(horizontalAlignment=Alignment.CenterHorizontally){IconButton(onClick={move(0,-step)}){Icon(Icons.Default.KeyboardArrowUp,null)};Row{IconButton(onClick={move(-step,0)}){Icon(Icons.Default.KeyboardArrowLeft,null)};IconButton(onClick={move(0,step)}){Icon(Icons.Default.KeyboardArrowDown,null)};IconButton(onClick={move(step,0)}){Icon(Icons.Default.KeyboardArrowRight,null)}}}}
 }
}
@Composable private fun StyleEditor(d:AssDocument,save:()->Unit){
 val s=d.styles.firstOrNull()?:AssStyle().also{d.styles.add(it)}
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
 Text("Editor de estilos",fontSize=20.sp,fontWeight=FontWeight.Bold)
 @Composable fun field(label:String,v:String,change:(String)->Unit){OutlinedTextField(v,change,Modifier.fillMaxWidth(),label={Text(label)},singleLine=true)}
 field("Nombre",s.name){s.name=it;save()};field("Fuente",s.fontName){s.fontName=it;save()};field("Tamaño",s.fontSize){s.fontSize=it;save()}
 field("Principal ASS BGR + alfa",s.primary){s.primary=it;save()};field("Secundario",s.secondary){s.secondary=it;save()};field("Borde",s.outlineColor){s.outlineColor=it;save()};field("Sombra",s.backColor){s.backColor=it;save()}
 field("Grosor borde",s.outline){s.outline=it;save()};field("Sombra",s.shadow){s.shadow=it;save()};field("Alineación",s.alignment){s.alignment=it;save()}
 Row{Button(onClick=save){Text("Guardar estilo")};OutlinedButton(onClick={d.styles.add(s.copy(name=s.name+" copia"));save()}){Text("Copiar estilo")}}
 Text("Paleta cuadrada e historial de 10 colores: pendiente.",color=MUTED)
 }
}
