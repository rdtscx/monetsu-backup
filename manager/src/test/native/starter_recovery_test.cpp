#include "../../main/jni/starter_recovery.h"

#include <cassert>
#include <fstream>
#include <string>

int main() {
    RecoveryTarget target;
    assert(parse_recovery_target("1234:987654321", target));
    assert(target.pid == 1234 && target.start_ticks == 987654321ULL);
    assert(!parse_recovery_target("0:123", target));
    assert(!parse_recovery_target("1:123", target));
    assert(!parse_recovery_target("-10:123", target));
    assert(!parse_recovery_target("1234:0", target));
    assert(!parse_recovery_target("1234:5;id", target));
    assert(!parse_recovery_target("1234:5:6", target));
    assert(!parse_recovery_target("1234:", target));
    assert(!parse_recovery_target("2147483648:1", target));
    assert(!parse_recovery_target("1234:18446744073709551616", target));

    std::string stat = "1234 (monet (test) server) S";
    for (int field = 4; field <= 21; ++field) stat += " 0";
    stat += " 987654321 0 0";
    unsigned long long ticks = 0;
    assert(parse_proc_start_ticks(stat.c_str(), ticks));
    assert(ticks == 987654321ULL);
    assert(!parse_proc_start_ticks("broken", ticks));
    assert(!parse_proc_start_ticks("1234 (monet) S 0", ticks));
    assert(!parse_proc_start_ticks("1234 (monet) S 0\n", ticks));
#ifdef __linux__
    std::ifstream live("/proc/self/stat");
    std::string line;
    assert(std::getline(live, line));
    assert(parse_proc_start_ticks(line.c_str(), ticks) && ticks > 0);
#endif
}
