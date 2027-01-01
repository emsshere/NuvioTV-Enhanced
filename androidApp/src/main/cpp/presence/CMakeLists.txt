cmake_minimum_required(VERSION 3.22.1)
project(presence LANGUAGES CXX)
find_package(discord_partner_sdk REQUIRED CONFIG)
add_library(presence SHARED presence.cpp)
target_compile_features(presence PRIVATE cxx_std_20)
target_link_libraries(presence PRIVATE discord_partner_sdk::discord_partner_sdk log android)

