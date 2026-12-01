# VCam Android

Aplicativo Android inicial para selecionar vídeos locais, pré-visualizar e reproduzir em loop.

## Estado atual

Este primeiro MVP é um **reprodutor/preview local**. Ele não injeta vídeo na câmera do Android nem substitui a câmera de outros aplicativos. Isso é intencional: compatibilidade de câmera virtual depende de mecanismos privilegiados e varia por versão do Android e por app.

## Requisitos
- Android 8.0 ou superior (API 26+)
- Android Studio / Gradle
- JDK 17

## Build
```bash
gradle assembleDebug
```
O APK fica em `app/build/outputs/apk/debug/app-debug.apk`.

O GitHub Actions também compila automaticamente a cada push em `main`. Baixe o artefato **VCam-Android-debug** na execução em Actions.

## Referência técnica
A arquitetura e as funcionalidades de câmera do projeto de referência podem ser estudadas em [Yaahua/vcam](https://github.com/Yaahua/vcam). O projeto original é um módulo Xposed/LSPosed/LSPatch, não um aplicativo autônomo que substitui globalmente a câmera sem requisitos adicionais.

## Créditos e licença
A referência Yaahua/vcam declara licença MIT. Qualquer redistribuição de código derivado deve preservar o aviso de copyright e a licença original. Este repositório começa com uma implementação independente de preview local e não copia os arquivos-fonte do módulo original.

Uso responsável: utilize vídeos próprios e não apresente mídia gravada como captura ao vivo para enganar pessoas, serviços ou verificações.


## Próxima etapa: câmera virtual real

A avaliação técnica da arquitetura oficial do Android 15/16 e suas restrições está em [docs/ANDROID16_VIRTUAL_CAMERA_FEASIBILITY.md](docs/ANDROID16_VIRTUAL_CAMERA_FEASIBILITY.md). O projeto não deve ser apresentado como câmera virtual funcional até que um app cliente de teste descubra a câmera pelas APIs do Android e receba quadros do vídeo selecionado.
