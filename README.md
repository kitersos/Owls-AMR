# Owl's AMR

Xbox 360판 매드니스 리턴즈와 아메리칸 맥기의 앨리스를 각각 실행할 수 있는 한국어 Android 런처입니다. 개인 취미로 작업한 비공식 테스트 버전이며 후원을 받지 않습니다.

## 시작하기

1. [릴리스](https://github.com/kitersos/Owls-AMR/releases)에서 APK를 설치합니다.
2. 본편은 직접 덤프한 ISO 또는 Default.xex가 있는 폴더를 지정하고 **매드니스 리턴즈 실행**을 누릅니다.
3. 1편은 **1편 ZIP**으로 호환되는 한글 R5 DLC를 가져온 뒤 **아메리칸 맥기 앨리스**를 누릅니다. 임의의 DLC ZIP은 인식되지 않을 수 있습니다.
4. 기기 설정에서 그래픽 드라이버와 해상도를 선택합니다. 게임 중 상단 **종료**를 누르면 게임 선택 화면으로 돌아갑니다. 종료 전에 저장을 확인하세요.

## UI20-h 테스트 안내

- 화면에 가상 패드가 없어도 FPS를 볼 수 있습니다. 1편에서 0 FPS로 고정되던 표시를 수정했습니다.
- 1편 메뉴의 ‘본편으로’를 ‘종료’로 변경했습니다. R5 불러오기 화면의 저장 장치 변경 항목을 없애고 하단 버튼 글자 위치를 조정했습니다. 설치된 R5 메뉴만 갱신하며 원본 ZIP은 유지합니다.
- 드라이버 7종이 포함됩니다. 기기별로 호환성이 다릅니다.
- 레트로이드 포켓 4 프로에서 1280×720으로 시험했습니다. 1편 초기 로딩 중 GPU 명령 오류가 기록되는 경우가 있으며 기기별 실행과 전체 구간의 안정성은 보장되지 않습니다. 오류 제보 시 기기, 드라이버, 재현 순서를 알려주세요. 게임 파일이나 개인 정보는 첨부하지 마세요.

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