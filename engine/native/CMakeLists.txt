# Builds the vendored Stockfish as a standalone UCI executable.
#
# The same file serves Android (through :engine:stockfish) and the development machine (through
# :engine:native:buildHostEngine), so the JVM integration tests talk to the engine the app ships.
cmake_minimum_required(VERSION 3.22)
project(chessforge_engine CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_CXX_EXTENSIONS OFF)
set(CMAKE_INTERPROCEDURAL_OPTIMIZATION OFF)

set(SF ${CMAKE_CURRENT_SOURCE_DIR}/stockfish/src)
file(GLOB SF_SOURCES CONFIGURE_DEPENDS ${SF}/*.cpp ${SF}/nnue/*.cpp ${SF}/nnue/features/*.cpp ${SF}/syzygy/*.cpp)

if(NOT DEFINED NETWORK_DIR)
    message(FATAL_ERROR "Pass -DNETWORK_DIR=<directory containing the .nnue file>")
endif()

add_executable(stockfish ${SF_SOURCES})

# The assembler embeds the network, which the compiler cannot see as a dependency.
file(GLOB SF_NETWORK CONFIGURE_DEPENDS ${NETWORK_DIR}/*.nnue)
set_source_files_properties(${SF}/nnue/network.cpp PROPERTIES OBJECT_DEPENDS "${SF_NETWORK}")
target_include_directories(stockfish PRIVATE ${NETWORK_DIR})

# Flags follow stockfish/src/Makefile. The engine is always optimised: a -O0 engine would make debug
# builds of the app unusably slow and change how the difficulty levels play.
target_compile_definitions(stockfish PRIVATE NDEBUG IS_64BIT)
target_compile_options(stockfish PRIVATE -O3 -funroll-loops -fno-exceptions -w)
if(CMAKE_CXX_COMPILER_ID MATCHES "Clang")
    target_compile_options(stockfish PRIVATE -fconstexpr-steps=500000000)
else()
    target_compile_options(stockfish PRIVATE -fconstexpr-ops-limit=500000000)
endif()

if(ANDROID_ABI)
    set(TARGET_CPU ${ANDROID_ABI})
else()
    set(TARGET_CPU ${CMAKE_SYSTEM_PROCESSOR})
endif()

if(TARGET_CPU MATCHES "arm64-v8a|aarch64|arm64")
    target_compile_definitions(stockfish PRIVATE ARCH=armv8 USE_POPCNT USE_NEON=8)
elseif(TARGET_CPU MATCHES "x86_64|AMD64")
    # SSE4.1 + POPCNT are guaranteed by the Android x86_64 ABI and by any current development machine.
    target_compile_definitions(stockfish PRIVATE ARCH=x86-64-sse41-popcnt USE_POPCNT USE_SSE2 USE_SSSE3 USE_SSE41)
    target_compile_options(stockfish PRIVATE -msse -msse2 -msse3 -mssse3 -msse4.1 -mpopcnt)
else()
    message(FATAL_ERROR "Unsupported CPU '${TARGET_CPU}': ChessForge ships arm64-v8a and x86_64 only")
endif()

if(ANDROID)
    # Android only installs, and only allows executing, files named lib*.so from the native library
    # directory. This is a position-independent executable wearing a library's name.
    set_target_properties(stockfish PROPERTIES
        OUTPUT_NAME "stockfish" PREFIX "lib" SUFFIX ".so"
        RUNTIME_OUTPUT_DIRECTORY "${CMAKE_LIBRARY_OUTPUT_DIRECTORY}")
else()
    find_package(Threads REQUIRED)
    target_link_libraries(stockfish PRIVATE Threads::Threads)
    if(UNIX AND NOT APPLE)
        target_link_libraries(stockfish PRIVATE rt)
    endif()
endif()
