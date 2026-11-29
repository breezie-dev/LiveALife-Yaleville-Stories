/*
 * LiveALifeYalevilleStories.exe - peluncur Windows asli (native) untuk Live a Life: Yaleville Stories.
 *
 * Program kecil ini BUKAN file .jar yang diganti nama. Ia adalah program Windows (PE x64)
 * yang mencari runtime Java bawaan di folder "runtime", membaca daftar opsi JVM dari
 * "app\LiveALifeYalevilleStories.cfg", lalu menjalankan game dengan javaw.exe (tanpa jendela konsol).
 * Bila runtime hilang atau game gagal mulai, pesan kesalahan ditampilkan dengan MessageBox.
 *
 * Format LiveALifeYalevilleStories.cfg (UTF-8, satu entri per baris, baris '#' diabaikan):
 *   java=runtime\bin\javaw.exe
 *   option=<opsi JVM>          (boleh berulang; token $APPDIR diganti folder .exe)
 *   main=<kelas main>
 *   arg=<argumen program>      (opsional, boleh berulang)
 *
 * Dibangun dengan MinGW-w64:
 *   x86_64-w64-mingw32-windres launcher.rc -O coff -o launcher.res
 *   x86_64-w64-mingw32-gcc -O2 -municode -mwindows -o LiveALifeYalevilleStories.exe launcher.c launcher.res -lshlwapi -lshell32
 * atau dengan MSVC (lihat build-launcher-msvc.bat).
 */
#define WIN32_LEAN_AND_MEAN
#ifndef UNICODE
#define UNICODE
#endif
#ifndef _UNICODE
#define _UNICODE
#endif
#include <windows.h>
#include <shellapi.h>
#include <shlwapi.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <wchar.h>

#define APP_TITLE L"Live a Life: Yaleville Stories"
#define MAX_ITEMS 128
#define LINE_MAX_CHARS 4096

static wchar_t g_appDir[MAX_PATH * 2];

static void fail(const wchar_t *msg)
{
    MessageBoxW(NULL, msg, APP_TITLE, MB_OK | MB_ICONERROR);
}

/* Mengganti semua "$APPDIR" dengan folder aplikasi. Hasil dialokasikan dengan malloc. */
static wchar_t *expand(const wchar_t *in)
{
    const wchar_t *token = L"$APPDIR";
    size_t tlen = wcslen(token), dlen = wcslen(g_appDir);
    size_t count = 0;
    const wchar_t *p = in;
    while ((p = wcsstr(p, token)) != NULL) { count++; p += tlen; }
    size_t outLen = wcslen(in) + count * (dlen + 1) + 1;
    wchar_t *out = (wchar_t *)malloc(outLen * sizeof(wchar_t));
    if (!out) return NULL;
    wchar_t *o = out;
    p = in;
    for (;;) {
        const wchar_t *hit = wcsstr(p, token);
        if (!hit) { wcscpy(o, p); break; }
        size_t n = (size_t)(hit - p);
        wmemcpy(o, p, n);
        o += n;
        wmemcpy(o, g_appDir, dlen);
        o += dlen;
        p = hit + tlen;
    }
    return out;
}

/* Menambahkan satu argumen ke baris perintah dengan aturan kutip Windows (CommandLineToArgvW). */
static void appendArg(wchar_t *cmd, size_t cap, const wchar_t *arg)
{
    size_t len = wcslen(cmd);
    if (len > 0 && len + 1 < cap) { cmd[len++] = L' '; cmd[len] = 0; }
    int needQuote = (*arg == 0) || wcspbrk(arg, L" \t\"") != NULL;
    if (!needQuote) {
        wcsncat(cmd, arg, cap - len - 1);
        return;
    }
    wchar_t *o = cmd + len;
    wchar_t *end = cmd + cap - 2;
    if (o < end) *o++ = L'"';
    for (const wchar_t *p = arg;; p++) {
        unsigned slashes = 0;
        while (*p == L'\\') { slashes++; p++; }
        if (*p == 0) {
            for (unsigned i = 0; i < slashes * 2 && o < end; i++) *o++ = L'\\';
            break;
        } else if (*p == L'"') {
            for (unsigned i = 0; i < slashes * 2 + 1 && o < end; i++) *o++ = L'\\';
            if (o < end) *o++ = L'"';
        } else {
            for (unsigned i = 0; i < slashes && o < end; i++) *o++ = L'\\';
            if (o < end) *o++ = *p;
        }
    }
    if (o < end + 1) *o++ = L'"';
    *o = 0;
}

static void trim(char *s)
{
    size_t n = strlen(s);
    while (n > 0 && (s[n - 1] == '\r' || s[n - 1] == '\n' || s[n - 1] == ' ' || s[n - 1] == '\t')) s[--n] = 0;
    size_t i = 0;
    while (s[i] == ' ' || s[i] == '\t') i++;
    if (i > 0) memmove(s, s + i, n - i + 1);
}

static wchar_t *utf8ToWide(const char *s)
{
    int n = MultiByteToWideChar(CP_UTF8, 0, s, -1, NULL, 0);
    if (n <= 0) return NULL;
    wchar_t *w = (wchar_t *)malloc((size_t)n * sizeof(wchar_t));
    if (w) MultiByteToWideChar(CP_UTF8, 0, s, -1, w, n);
    return w;
}

int WINAPI wWinMain(HINSTANCE hInst, HINSTANCE hPrev, LPWSTR lpCmdLine, int nShow)
{
    (void)hInst; (void)hPrev; (void)lpCmdLine; (void)nShow;

    /* 1. folder tempat .exe berada */
    DWORD n = GetModuleFileNameW(NULL, g_appDir, (DWORD)(sizeof(g_appDir) / sizeof(wchar_t)));
    if (n == 0 || n >= sizeof(g_appDir) / sizeof(wchar_t)) {
        fail(L"Tidak dapat menentukan lokasi LiveALifeYalevilleStories.exe.");
        return 1;
    }
    PathRemoveFileSpecW(g_appDir);

    /* 2. baca konfigurasi */
    wchar_t cfgPath[MAX_PATH * 2];
    _snwprintf(cfgPath, sizeof(cfgPath) / sizeof(wchar_t), L"%ls\\app\\LiveALifeYalevilleStories.cfg", g_appDir);
    cfgPath[sizeof(cfgPath) / sizeof(wchar_t) - 1] = 0;
    FILE *f = _wfopen(cfgPath, L"rb");
    if (!f) {
        wchar_t msg[MAX_PATH * 3];
        _snwprintf(msg, sizeof(msg) / sizeof(wchar_t),
                   L"File konfigurasi tidak ditemukan:\n%ls\n\nPastikan seluruh isi folder game diekstrak dari ZIP, "
                   L"bukan hanya file .exe-nya.", cfgPath);
        msg[sizeof(msg) / sizeof(wchar_t) - 1] = 0;
        fail(msg);
        return 1;
    }
    wchar_t *java = NULL, *mainClass = NULL;
    wchar_t *options[MAX_ITEMS];
    wchar_t *args[MAX_ITEMS];
    int nOpt = 0, nArg = 0;
    char line[LINE_MAX_CHARS];
    int first = 1;
    while (fgets(line, sizeof(line), f)) {
        char *s = line;
        if (first && (unsigned char)s[0] == 0xEF && (unsigned char)s[1] == 0xBB && (unsigned char)s[2] == 0xBF) s += 3;
        first = 0;
        trim(s);
        if (*s == 0 || *s == '#') continue;
        char *eq = strchr(s, '=');
        if (!eq) continue;
        *eq = 0;
        char *key = s, *val = eq + 1;
        trim(key);
        wchar_t *wv = utf8ToWide(val);
        if (!wv) continue;
        wchar_t *ev = expand(wv);
        free(wv);
        if (!ev) continue;
        if (strcmp(key, "java") == 0) { free(java); java = ev; }
        else if (strcmp(key, "main") == 0) { free(mainClass); mainClass = ev; }
        else if (strcmp(key, "option") == 0 && nOpt < MAX_ITEMS) options[nOpt++] = ev;
        else if (strcmp(key, "arg") == 0 && nArg < MAX_ITEMS) args[nArg++] = ev;
        else free(ev);
    }
    fclose(f);
    if (!java || !mainClass) {
        fail(L"File konfigurasi LiveALifeYalevilleStories.cfg tidak lengkap (butuh 'java=' dan 'main=').");
        return 1;
    }

    /* 3. lokasi javaw.exe (relatif terhadap folder aplikasi) */
    wchar_t javaPath[MAX_PATH * 2];
    if (PathIsRelativeW(java)) {
        _snwprintf(javaPath, sizeof(javaPath) / sizeof(wchar_t), L"%ls\\%ls", g_appDir, java);
    } else {
        _snwprintf(javaPath, sizeof(javaPath) / sizeof(wchar_t), L"%ls", java);
    }
    javaPath[sizeof(javaPath) / sizeof(wchar_t) - 1] = 0;
    if (GetFileAttributesW(javaPath) == INVALID_FILE_ATTRIBUTES) {
        wchar_t msg[MAX_PATH * 3];
        _snwprintf(msg, sizeof(msg) / sizeof(wchar_t),
                   L"Runtime Java bawaan game tidak ditemukan:\n%ls\n\nEkstrak ulang seluruh isi "
                   L"LiveALifeYalevilleStories_Windows_Final.zip (folder 'runtime' dan 'app' harus berada di samping .exe).",
                   javaPath);
        msg[sizeof(msg) / sizeof(wchar_t) - 1] = 0;
        fail(msg);
        return 1;
    }

    /* 4. susun baris perintah: javaw [opsi] main [arg cfg] [arg pengguna] */
    size_t cap = 32768;
    wchar_t *cmd = (wchar_t *)calloc(cap, sizeof(wchar_t));
    if (!cmd) return 1;
    appendArg(cmd, cap, javaPath);
    for (int i = 0; i < nOpt; i++) appendArg(cmd, cap, options[i]);
    appendArg(cmd, cap, mainClass);
    for (int i = 0; i < nArg; i++) appendArg(cmd, cap, args[i]);
    int argc = 0;
    LPWSTR *argv = CommandLineToArgvW(GetCommandLineW(), &argc);
    if (argv) {
        for (int i = 1; i < argc; i++) appendArg(cmd, cap, argv[i]);
        LocalFree(argv);
    }

    /* 5. jalankan game */
    STARTUPINFOW si;
    PROCESS_INFORMATION pi;
    ZeroMemory(&si, sizeof(si));
    si.cb = sizeof(si);
    ZeroMemory(&pi, sizeof(pi));
    if (!CreateProcessW(javaPath, cmd, NULL, NULL, FALSE, 0, NULL, g_appDir, &si, &pi)) {
        wchar_t msg[512];
        _snwprintf(msg, sizeof(msg) / sizeof(wchar_t), L"Gagal menjalankan runtime Java (kode %lu).",
                   (unsigned long)GetLastError());
        msg[sizeof(msg) / sizeof(wchar_t) - 1] = 0;
        fail(msg);
        free(cmd);
        return 1;
    }
    free(cmd);
    WaitForSingleObject(pi.hProcess, INFINITE);
    DWORD code = 0;
    GetExitCodeProcess(pi.hProcess, &code);
    CloseHandle(pi.hThread);
    CloseHandle(pi.hProcess);
    if (code != 0) {
        wchar_t logPath[MAX_PATH * 2] = L"%APPDATA%\\LiveALifeYalevilleStories\\yaleville.log";
        wchar_t expanded[MAX_PATH * 2];
        if (ExpandEnvironmentStringsW(logPath, expanded, MAX_PATH * 2) > 0) wcscpy(logPath, expanded);
        wchar_t msg[MAX_PATH * 3];
        _snwprintf(msg, sizeof(msg) / sizeof(wchar_t),
                   L"Game berhenti dengan kode %lu.\n\nCatatan kesalahan (bila ada) tersimpan di:\n%ls",
                   (unsigned long)code, logPath);
        msg[sizeof(msg) / sizeof(wchar_t) - 1] = 0;
        fail(msg);
    }
    return (int)code;
}
