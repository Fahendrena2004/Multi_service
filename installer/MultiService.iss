#define AppName "MultiService"
#define AppVersion "1.0.0"
#define AppPublisher "MultiService"
#define AppExe "MultiService.jar"

[Setup]
AppId={{89F8F34C-8859-4C43-AD5F-7E8D9C487E01}
AppName={#AppName}
AppVersion={#AppVersion}
AppPublisher={#AppPublisher}
DefaultDirName={autopf}\MultiService
DefaultGroupName={#AppName}
OutputDir=..\dist
OutputBaseFilename=MultiService-Setup
Compression=lzma
SolidCompression=yes
WizardStyle=modern
MinVersion=6.1

[Files]
Source: "..\target\MultiService-jar-with-dependencies.jar"; DestDir: "{app}"; DestName: "{#AppExe}"; Flags: ignoreversion
Source: "..\run.bat"; DestDir: "{app}"; Flags: ignoreversion

[Icons]
Name: "{group}\{#AppName}"; Filename: "{app}\run.bat"; WorkingDir: "{app}"
Name: "{autodesktop}\{#AppName}"; Filename: "{app}\run.bat"; WorkingDir: "{app}"

[Run]
Filename: "{app}\run.bat"; Description: "Lancer {#AppName}"; Flags: postinstall nowait skipifsilent
