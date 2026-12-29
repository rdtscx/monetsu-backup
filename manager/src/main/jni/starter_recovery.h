#ifndef MONETSU_STARTER_RECOVERY_H
#define MONETSU_STARTER_RECOVERY_H

#include <cerrno>
#include <climits>
#include <cstdlib>
#include <cstring>
#include <sys/types.h>

// Only accept the exact identity token emitted by the starter, not a shell
// expression, signal number or arbitrary process name.
struct RecoveryTarget {
    pid_t pid = 0;
    unsigned long long start_ticks = 0;
};

inline bool parse_positive_number(const char *begin, const char *end, unsigned long long &value) {
    if (!begin || !end || begin >= end) return false;
    value = 0;
    for (const char *p = begin; p < end; ++p) {
        if (*p < '0' || *p > '9') return false;
        unsigned digit = static_cast<unsigned>(*p - '0');
        if (value > (ULLONG_MAX - digit) / 10) return false;
        value = value * 10 + digit;
    }
    return value != 0;
}

inline bool parse_recovery_target(const char *argument, RecoveryTarget &target) {
    if (!argument) return false;
    const char *separator = strchr(argument, ':');
    unsigned long long pid = 0, ticks = 0;
    if (!separator || !parse_positive_number(argument, separator, pid) ||
        pid <= 1 || pid > INT_MAX ||
        !parse_positive_number(separator + 1, argument + strlen(argument), ticks)) return false;
    target = {static_cast<pid_t>(pid), ticks};
    return true;
}

inline bool parse_proc_start_ticks(const char *stat_line, unsigned long long &ticks) {
    // /proc/<pid>/stat: pid (comm) state ... starttime (field 22). The
    // command name itself may contain whitespace or parentheses.
    const char *end_comm = stat_line ? strrchr(stat_line, ')') : nullptr;
    if (!end_comm || end_comm[1] != ' ') return false;
    const char *p = end_comm + 2;
    for (int field = 3; field < 22; ++field) {
        if (*p == '\0' || *p == '\n' || *p == ' ') return false;
        p = strchr(p, ' ');
        if (!p) return false;
        ++p;
    }
    const char *end = p + strcspn(p, " \n");
    return parse_positive_number(p, end, ticks);
}

#endif
