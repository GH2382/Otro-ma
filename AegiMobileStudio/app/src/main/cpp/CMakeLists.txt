cmake_minimum_required(VERSION 3.22.1)
project(aegimobile_native)
# Add Android-built libass, FriBidi, FreeType and HarfBuzz here; desktop Aegisub sources
# cannot be linked directly as an Android renderer.
add_library(aegimobile_native SHARED native_stub.cpp)
