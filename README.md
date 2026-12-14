# Owl's AMR

Xbox 360판 매드니스 리턴즈와 아메리칸 맥기의 앨리스를 각각 실행할 수 있는 한국어 Android 런처입니다. 개인 취미로 작업한 비공식 테스트 버전이며 후원을 받지 않습니다.

## 시작하기

1. [릴리스](https://github.com/kitersos/Owls-AMR/releases)에서 APK를 설치합니다.
2. 본편은 직접 덤프한 ISO 또는 Default.xex가 있는 폴더를 지정하고 **매드니스 리턴즈 실행**을 누릅니다.
3. 1편은 **1편 ZIP**으로 호환되는 한글 R5 DLC를 가져온 뒤 **아메리칸 맥기 앨리스**를 누릅니다. 임의의 DLC ZIP은 인식되지 않을 수 있습니다.
4. 기기 설정에서 그래픽 드라이버와 해상도를 선택합니다. 게임 중 상단 **종료**를 누르면 게임 선택 화면으로 돌아갑니다. 종료 전에 저장을 확인하세요.

## UI21 업데이트

- 일부 기기에서 ISO를 선택하고 실행하면 게임 화면이 닫히던 문제를 수정했습니다. 파일 선택으로 허용받은 핸들을 재사용하도록 변경했습니다.
- **기기 설정 → 패드 · FPS**에서 본편을 **30 FPS 기본 / 60 FPS 시험**으로 선택할 수 있습니다. 다음 실행부터 적용됩니다. 엔진 특성상 60 FPS 설정에서 약 58 FPS로 표시될 수 있습니다.
- 왼쪽의 한 줄에 **1편 실행 / 파이프라인 캐시 지우기**를 배치했습니다. 캐시 버튼 문구는 두 줄로 표시합니다.
- **1편 DLC ZIP** 선택은 오른쪽 게임 파일 설정으로 옮겼습니다.
- 그래픽 드라이버 7종을 계속 포함합니다. 기존 앱 위에 업데이트 설치할 수 있습니다.

### 확인한 범위

갤럭시 S26 Ultra에서 기존 UI20-h의 ISO 실행 실패를 재현했습니다. UI21에 포함한 핸들 처리 수정으로 같은 ISO의 오프닝과 메뉴에 진입했으며, 시스템 Vulkan과 1280×720에서 60 FPS 설정을 시험했습니다. 오딘3와 Adreno 830 기기는 직접 시험하지 못했습니다. 이 수정으로 모든 엘리트 계열의 실행 문제가 해결됐다는 의미는 아닙니다.

레트로이드 포켓 4 프로의 본편과 1편 실행 경로는 유지합니다. 1편 초기 로딩 중 검은 화면이 발생하는 문제는 남아 있습니다. 이번 프레임 제한 옵션은 본편에 적용되며, 1편은 자체 설정을 사용합니다. 전체 챕터의 안정성과 모든 기기의 호환성은 아직 검증하지 못했습니다.

오류 제보에는 앱 버전, 기기명, 선택한 그래픽 드라이버, ISO 또는 폴더 실행 여부와 종료되는 단계를 적어 주세요. 게임 파일과 개인 정보는 첨부하지 마세요.

## 출처와 구성

원작 게임과 원본 포트, 드라이버의 권리는 각 권리자에게 있습니다. 원본 포트의 명시적인 재배포 라이선스는 확인하지 못했습니다. APK는 포트와 리컴파일된 실행 모듈을 포함합니다. 게임 디스크 이미지와 DLC 데이터는 제공하지 않습니다.


[원본 Android 포트 ALMR-Liddell](https://github.com/Wonderland123-pts/ALMR-Liddell) v0.5.3-beta 기반의 비공식 로컬 빌드 도구입니다.
본편은 ReNUT을 사용합니다. 1편은 Xenos를 쓰는 별도 실행 경로를 개발 중입니다.
Xbox 360 게임과 DLC는 각자 보유한 원본에서 준비합니다. 게임 데이터, 원본 APK, 리컴파일한 게임 모듈, 드라이버, 서명키는 이 소스 묶음에 포함하지 않습니다.

## 빌드 범위
이 저장소는 런처와 연결 코드의 소스 스냅샷입니다. 게임 모듈을 처음부터 생성하는 완전한 자동 빌드는 아직 지원하지 않습니다.
Python 3.14, JDK 21, Android SDK 35, Build Tools 36.0.0, Command-line Tools 19.0, NDK r29, ReXGlue 0.10 환경에서 개발했습니다.
아이콘은 build.py 옆의 owl-amr.png를 사용합니다.
build.py는 같은 디렉터리에 준비된 libwonder1_fakk2.so, libwonder1_fgame.so, libwonder1_cgame.so를 사용합니다.
실행 작업 폴더에 build.py에 명시된 7종 드라이버 ZIP이 있어야 합니다. 모든 입력 해시를 확인한 뒤 로컬 APK에 포함합니다.
UI21은 NDK r29로 iso_fd.cpp를 빌드하고 핀이 지정된 런타임의 파일 열기 경로에 연결합니다. ANDROID_NDK_HOME을 설정하거나 SDK와 같은 상위 폴더에 android-ndk-r29를 준비하세요. 공개 소스에는 서명키와 비밀번호가 포함되지 않습니다.
서명 비밀번호는 ALMR_PASS 환경 변수에 지정합니다. 키와 비밀번호는 게시하지 마세요.

```
python build.py ALMR-Liddell-v0.5.3-beta.apk SDK경로 output.apk 개인서명키.p12
```

## 드라이버 원본
- [Mesa-PanVK-Android-v26.3.1-795ca7ff-adrenotools.zip](https://github.com/zenithblue-oss/panvk-kbase-android/releases/tag/panvk-kbase-v26.3.1)
- [panvk_faux123_universal_v2.0.0.adpkg.zip](https://github.com/faux123/panvk-faux123-driver-rp4pro/releases/tag/v2.0.0)
- [BonesDriver-Stable-1.3.zip](https://github.com/aedurappa/BonesTurnipDriver/releases/tag/stable-1.3)
- [panvk_faux123_v1.1.7.adpkg.zip](https://github.com/faux123/panvk-faux123-driver-rp4pro/releases/tag/v1.1.7)
- [v863.1.zip](https://github.com/StevenMXZ/Adreno-Tools-Drivers/releases/tag/v863.1)
- [Turnip_v27.0.0-R3.zip](https://github.com/StevenMXZ/Adreno-Tools-Drivers/releases/tag/v40)
- [TurnipZ-0.5.0.zip](https://github.com/AlexSanz0902/turnip-sd865-z/releases/tag/v0.5.0)