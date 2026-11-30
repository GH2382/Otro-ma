# Aegisub source porting notes

The uploaded source README describes desktop build paths based on Visual Studio or Autotools,
wxWidgets and platform dependencies. It is not an Android build recipe. The source archive is
included unchanged under vendor/Aegisub-master.zip.

Next engineering milestones: build Android ABI variants of libass/FreeType/FriBidi/HarfBuzz;
expose libass via JNI; composite ASS onto Media3 video; add waveform/spectrogram; add a sandboxed
Lua runtime and Automation 4 compatibility layer; validate macros against desktop Aegisub output;
implement elastic karaoke boundaries; add persistent font and project storage.
