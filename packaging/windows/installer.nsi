; Installer Live a Life: Yaleville Stories (NSIS 3)
; Dibangun dari folder app-image hasil build: makensis -DSRCDIR=<folder LiveALifeYalevilleStories> -DOUTFILE=<setup.exe> installer.nsi
Unicode true
SetCompressor /SOLID lzma
RequestExecutionLevel user

!ifndef SRCDIR
  !error "Gunakan -DSRCDIR=<folder LiveALifeYalevilleStories hasil build>"
!endif
!ifndef OUTFILE
  !define OUTFILE "LiveALifeYalevilleStories_Setup.exe"
!endif
!define APPNAME "Live a Life Yaleville Stories"
!define APPVER "3.1.0"
!define UNINSTKEY "Software\Microsoft\Windows\CurrentVersion\Uninstall\LiveALifeYalevilleStories"

!include "MUI2.nsh"

Name "${APPNAME}"
OutFile "${OUTFILE}"
InstallDir "$LOCALAPPDATA\Programs\LiveALifeYalevilleStories"
InstallDirRegKey HKCU "Software\LiveALifeYalevilleStories" "InstallDir"
BrandingText "Live a Life: Yaleville Stories ${APPVER}"
VIProductVersion "3.1.0.0"
VIAddVersionKey "ProductName" "Live a Life: Yaleville Stories"
VIAddVersionKey "FileDescription" "Installer Live a Life: Yaleville Stories"
VIAddVersionKey "FileVersion" "${APPVER}"
VIAddVersionKey "ProductVersion" "${APPVER}"
VIAddVersionKey "LegalCopyright" "Live a Life Yaleville Stories"

!define MUI_ICON "LiveALifeYalevilleStories.ico"
!define MUI_UNICON "LiveALifeYalevilleStories.ico"
!define MUI_ABORTWARNING
!define MUI_FINISHPAGE_RUN "$INSTDIR\LiveALifeYalevilleStories.exe"
!define MUI_FINISHPAGE_RUN_TEXT "Mainkan Live a Life: Yaleville Stories sekarang"

!insertmacro MUI_PAGE_WELCOME
!insertmacro MUI_PAGE_DIRECTORY
!insertmacro MUI_PAGE_INSTFILES
!insertmacro MUI_PAGE_FINISH
!insertmacro MUI_UNPAGE_CONFIRM
!insertmacro MUI_UNPAGE_INSTFILES
!insertmacro MUI_LANGUAGE "Indonesian"

Section "Game" SecGame
  SectionIn RO
  SetOutPath "$INSTDIR"
  ; hapus sisa versi lama (data simpanan ada di %APPDATA% dan tidak tersentuh)
  RMDir /r "$INSTDIR\app"
  RMDir /r "$INSTDIR\runtime"
  File /r "${SRCDIR}\*.*"
  WriteUninstaller "$INSTDIR\Uninstall.exe"
  CreateDirectory "$SMPROGRAMS\Live a Life Yaleville Stories"
  CreateShortcut "$SMPROGRAMS\Live a Life Yaleville Stories\Live a Life Yaleville Stories.lnk" "$INSTDIR\LiveALifeYalevilleStories.exe" "" "$INSTDIR\LiveALifeYalevilleStories.exe" 0
  CreateShortcut "$SMPROGRAMS\Live a Life Yaleville Stories\Hapus Live a Life Yaleville Stories.lnk" "$INSTDIR\Uninstall.exe"
  CreateShortcut "$DESKTOP\Live a Life Yaleville Stories.lnk" "$INSTDIR\LiveALifeYalevilleStories.exe" "" "$INSTDIR\LiveALifeYalevilleStories.exe" 0
  WriteRegStr HKCU "Software\LiveALifeYalevilleStories" "InstallDir" "$INSTDIR"
  WriteRegStr HKCU "${UNINSTKEY}" "DisplayName" "Live a Life: Yaleville Stories"
  WriteRegStr HKCU "${UNINSTKEY}" "DisplayVersion" "${APPVER}"
  WriteRegStr HKCU "${UNINSTKEY}" "Publisher" "Live a Life Yaleville Stories"
  WriteRegStr HKCU "${UNINSTKEY}" "DisplayIcon" "$INSTDIR\LiveALifeYalevilleStories.exe"
  WriteRegStr HKCU "${UNINSTKEY}" "InstallLocation" "$INSTDIR"
  WriteRegStr HKCU "${UNINSTKEY}" "UninstallString" '"$INSTDIR\Uninstall.exe"'
  WriteRegDWORD HKCU "${UNINSTKEY}" "NoModify" 1
  WriteRegDWORD HKCU "${UNINSTKEY}" "NoRepair" 1
SectionEnd

Section "Uninstall"
  Delete "$DESKTOP\Live a Life Yaleville Stories.lnk"
  RMDir /r "$SMPROGRAMS\Live a Life Yaleville Stories"
  RMDir /r "$INSTDIR\app"
  RMDir /r "$INSTDIR\runtime"
  Delete "$INSTDIR\LiveALifeYalevilleStories.exe"
  Delete "$INSTDIR\Mode Aman (grafis software).bat"
  Delete "$INSTDIR\BACA-SAYA.txt"
  Delete "$INSTDIR\THIRD-PARTY-NOTICES.txt"
  RMDir /r "$INSTDIR\licenses"
  Delete "$INSTDIR\Uninstall.exe"
  RMDir "$INSTDIR"
  DeleteRegKey HKCU "${UNINSTKEY}"
  DeleteRegKey HKCU "Software\LiveALifeYalevilleStories"
  ; data simpanan di %APPDATA%\LiveALifeYalevilleStories sengaja tidak dihapus
SectionEnd
