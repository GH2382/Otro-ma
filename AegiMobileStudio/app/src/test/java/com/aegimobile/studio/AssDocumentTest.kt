package com.aegimobile.studio
import org.junit.Assert.assertEquals
import org.junit.Test
class AssDocumentTest {
 @Test fun keepsCommasInDialogueText(){
  val src="[Events]\nFormat: Layer, Start, End, Style, Name, MarginL, MarginR, MarginV, Effect, Text\nDialogue: 0,0:00:01.00,0:00:02.00,Default,,0,0,0,,Hello, comma, world"
  assertEquals("Hello, comma, world",AssDocument.parse(src).events.single().text)
 }
 @Test fun parsesMoreThan400Lines(){
  val body=(1..500).joinToString("\n"){"Dialogue: 0,0:00:01.00,0:00:02.00,Default,,0,0,0,,Line $it"}
  val d=AssDocument.parse("[Events]\nFormat: Layer, Start, End, Style, Name, MarginL, MarginR, MarginV, Effect, Text\n$body")
  assertEquals(500,d.events.size)
 }
}
