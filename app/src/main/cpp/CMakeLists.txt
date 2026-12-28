cmake_minimum_required(VERSION 3.22.1)
project(sketch LANGUAGES C CXX)
include(FetchContent)
set(CMAKE_POSITION_INDEPENDENT_CODE ON)
foreach(opt BUILD_SHARED_LIBS tiff-tests tiff-tools tiff-contrib tiff-docs tiff-install cxx jpeg jbig lerc lzma zstd webp libdeflate)
    set(${opt} OFF CACHE BOOL "" FORCE)
endforeach()
set(tiff-static ON CACHE BOOL "" FORCE)
FetchContent_Declare(rastertiff
  URL https://download.osgeo.org/libtiff/tiff-4.7.2.tar.gz
  URL_HASH SHA256=672bd7d10aee4606171afb864f3570b83340f6a33e2c186dc0512f7145ffdf6a
  TLS_VERIFY ON)
FetchContent_MakeAvailable(rastertiff)
add_library(sketch SHARED ink.cpp)
target_compile_features(sketch PRIVATE cxx_std_20)
target_compile_options(sketch PRIVATE -Wall -Wextra -fvisibility=hidden $<$<CONFIG:Release,RelWithDebInfo>:-O3> $<$<CONFIG:Release,RelWithDebInfo>:-flto=thin>)
target_link_options(sketch PRIVATE "-Wl,--exclude-libs,ALL" "-Wl,-z,max-page-size=16384" $<$<CONFIG:Release,RelWithDebInfo>:-flto=thin>)
target_link_libraries(sketch PRIVATE TIFF::tiff jnigraphics z)
