#pragma once
#include <functional>

#include "Config.hpp"

void ecouter(const Config &config, const std::function<void(int)> &traiter);