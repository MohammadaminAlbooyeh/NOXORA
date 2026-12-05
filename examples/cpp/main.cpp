#include <iostream>
#include <vector>

#define MAX_ITEMS 64

template <typename T>
T sum(const std::vector<T>& values) {
    T total{};
    for (const auto& v : values) total += v;
    return total;
}

int main() {
    std::vector<double> xs{1.5, 2.25, 0x10};
    std::cout << "sum = " << sum(xs) << '\n';
    return 0;
}
