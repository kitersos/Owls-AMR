#include <android/log.h>
#include <cerrno>
#include <climits>
#include <cstdlib>
#include <cstring>
#include <fcntl.h>

extern "C" int __open_2(const char*, int);

// A Storage Access Framework descriptor grants access to the open file.
// Reopening its /proc path can lose that grant on scoped-storage devices.
extern "C" __attribute__((visibility("default")))
int kr_open2(const char* path, int flags) {
  constexpr char prefix[] = "/proc/self/fd/";
  if (path && std::strncmp(path, prefix, sizeof(prefix) - 1) == 0 &&
      (flags & O_ACCMODE) == O_RDONLY) {
    const char* number = path + sizeof(prefix) - 1;
    if (*number >= '0' && *number <= '9') {
      char* end = nullptr;
      errno = 0;
      const long fd = std::strtol(number, &end, 10);
      if (errno == 0 && *end == '\0' && fd <= INT_MAX) {
        const int result = fcntl(static_cast<int>(fd), F_DUPFD_CLOEXEC, 0);
        const int saved_errno = errno;
        __android_log_print(ANDROID_LOG_INFO, "AliceISO", "reuse ISO fd %ld -> %d", fd, result);
        errno = saved_errno;
        return result;
      }
    }
  }
  return __open_2(path, flags);
}
