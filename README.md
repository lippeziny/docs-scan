# DocScan Open

App Android de código aberto para fotografar documentos e recriá-los
digitalmente em arquivo — sem conta, sem nuvem e sem anúncios.

## O que ele faz

- Fotografa o documento com a câmera ou importa uma foto da galeria.
- Recorta o documento com cantos ajustáveis e corrige a perspectiva.
- Aplica filtros: original, cinza, preto e branco e cor realçada.
- Reconhece o texto da foto com OCR no próprio aparelho (ML Kit).
- Classifica o documento e sugere a exportação:
  - **Tabela** → planilha `.xlsx`
  - **Texto** → documento `.docx`
  - **Apostila** (texto longo) → `.pdf`
  - **Slides** → apresentação `.pptx`
- Também exporta em **PDF, JPG, PNG e TXT**, como os scanners de documento.
- **A foto original é sempre guardada** ao lado do arquivo exportado,
  na pasta `DocScan`, dentro dos arquivos do app.

Tudo é processado localmente. Nada é enviado para nenhum servidor.

## Como compilar

Pré-requisitos: JDK 17 e Android SDK (API 34).

```bash
./gradlew assembleDebug
```

O APK fica em `app/build/outputs/apk/debug/app-debug.apk`.

Ou deixe o GitHub Actions compilar para você: a cada push na
branch `main`, o workflow `.github/workflows/android.yml` compila o
APK de depuração e o publica como artefato `docscan-open-debug`.

## Como instalar

1. Baixe o APK (do Actions ou da compilação local).
2. No Android, toque no arquivo e permita instalar de fonte desconhecida.
3. Conceda a permissão de câmera quando o app pedir.

## Como usar

1. Toque em **Fotografar documento** e enquadre a folha.
2. Ajuste os cantos do recorte, se precisar.
3. Escolha um filtro.
4. Veja o tipo detectado e a exportação sugerida.
5. Toque no formato que você quer: Excel, Word, Slides, PDF, JPG ou TXT.
6. O arquivo vai para a pasta `DocScan`, e a foto original fica salva junto.

## Tecnologias

- Kotlin + Jetpack Compose
- CameraX
- ML Kit Text Recognition (no aparelho)
- Apache POI (`.xlsx`, `.docx`, `.pptx`)
- `PdfDocument` do Android (`.pdf`)

## Licença

Apache 2.0 — veja o arquivo `LICENSE`. Você pode usar, copiar,
modificar e distribuir o app, desde que mantenha o aviso de licença.

## Origem do projeto

O app foi criado do zero, inspirado no conjunto de recursos de
scanners de documento (fotografar, recortar, filtrar, OCR e exportar
em vários formatos). Nenhum código, imagem, texto ou marca de outro
app foi copiado.
