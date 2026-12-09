cmake_minimum_required(VERSION 3.16)
project(QRCodeGen CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

find_package(CURL REQUIRED)
find_package(JPEG REQUIRED)
find_package(nlohmann_json REQUIRED)
find_package(PkgConfig REQUIRED)
pkg_check_modules(QRENCODE REQUIRED IMPORTED_TARGET libqrencode)
pkg_check_modules(RABBITMQ REQUIRED IMPORTED_TARGET librabbitmq)

add_executable(QRCodeGen src/main.cpp src/Config.cpp src/ApiClient.cpp src/QrImage.cpp src/Ecouteur.cpp)
target_compile_options(QRCodeGen PRIVATE -Wall -Wextra)
target_link_libraries(QRCodeGen PRIVATE CURL::libcurl JPEG::JPEG nlohmann_json::nlohmann_json PkgConfig::QRENCODE PkgConfig::RABBITMQ)
