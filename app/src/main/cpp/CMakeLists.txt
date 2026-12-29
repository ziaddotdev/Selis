cmake_minimum_required(VERSION 3.22)
project(selis_ncnn CXX)

set(CMAKE_CXX_STANDARD 17)

if(NOT DEFINED NCNN_BASE)
    message(FATAL_ERROR "NCNN_BASE is not set")
endif()

set(NCNN_ROOT "${NCNN_BASE}/${ANDROID_ABI}")

# Prebuilt ncnn static library for the ABI being built (downloaded by the fetchNcnn Gradle task).
add_library(ncnn SHARED IMPORTED)
set_target_properties(ncnn PROPERTIES IMPORTED_LOCATION ${NCNN_ROOT}/lib/libncnn.a)

add_library(selis_ncnn SHARED ncnn_jni.cpp)

target_include_directories(selis_ncnn PRIVATE ${NCNN_ROOT}/include/ncnn)

# The prebuilt ncnn archives are compiled with OpenMP.
target_compile_options(selis_ncnn PRIVATE -fopenmp)
target_link_options(selis_ncnn PRIVATE -fopenmp)

target_link_libraries(selis_ncnn ncnn android log)
