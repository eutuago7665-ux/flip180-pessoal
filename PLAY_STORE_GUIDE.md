# Guia de Publicação na Google Play Store — Flip 180

Este projeto está configurado para compilação de **Android App Bundle (`.aab`)** assinado, com **R8/ProGuard**, **targetSdk 35 (Android 15)**, **edge-to-edge**, ícones adaptativos, localização PT-BR/EN e política de privacidade pronta.

---

## 1. Gerar sua chave de upload (Upload Keystore)

> **Atenção:** guarde o arquivo `.jks` e as senhas em local seguro (ex.: gerenciador de senhas). Nunca envie o `.jks` nem `keystore.properties` para o Git (ambos já estão no `.gitignore`).

```bash
keytool -genkeypair -v \
  -keystore upload-keystore.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias upload
```

### Para gerar o `.aab` localmente
1. Copie `keystore.properties.example` para `keystore.properties` e preencha suas senhas.
2. Execute:
   ```bash
   gradle lintRelease bundleRelease --no-daemon
   ```
3. Envie o arquivo gerado para a Play Console:
   - `app/build/outputs/bundle/release/app-release.aab`
   - (Opcional, recomendado) `app/build/outputs/mapping/release/mapping.txt` para desofuscar relatórios de falha.

### Para gerar o `.aab` via GitHub Actions
Adicione estes 4 **Repository Secrets** no GitHub (`Settings → Secrets and variables → Actions`):
- `KEYSTORE_BASE64`: saída de `base64 -w 0 upload-keystore.jks`
- `KEYSTORE_PASSWORD`: senha da keystore
- `KEY_ALIAS`: `upload`
- `KEY_PASSWORD`: senha da chave

Depois execute o workflow **Build Play Store Release (AAB)** manualmente (ou crie uma tag `v1.0.0`).

---

## 2. Publicar a Política de Privacidade (obrigatório na Play Store)

O arquivo `docs/privacy-policy.html` já está pronto. Para obter a URL pública gratuita:
1. Envie este projeto para um repositório no GitHub.
2. Vá em **Settings → Pages → Build and deployment**:
   - Source: **Deploy from a branch**
   - Branch: `main` / pasta `/docs`
3. A URL será:
   `https://<seu-usuario>.github.io/flip180-pessoal/privacy-policy.html`
4. Cole essa URL em **Play Console → Conteúdo do app → Política de privacidade**.

---

## 3. Textos prontos para a Ficha da Loja (PT-BR)

- **Nome do app:** `Flip 180`
- **Descrição curta (máx. 80 caracteres):**
  `Trave a tela em retrato invertido (180°) sobre qualquer app, 100% offline.`
- **Descrição completa:**
  > O Flip 180 permite inverter a orientação da tela do seu Android em 180° (retrato invertido) sobre outros aplicativos — ideal para usar o celular enquanto carrega ou quando você prefere a porta USB voltada para cima.
  >
  > **Principais recursos:**
  > • Ativação e desativação em um toque.
  > • Funciona sobre outros aplicativos usando sobreposição leve e invisível.
  > • Notificação persistente com botão rápido "Desativar" para voltar ao normal a qualquer momento.
  > • 100% offline, sem anúncios, sem rastreamento e sem coleta de dados.
  >
  > **Permissões:**
  > • Exibir sobre outros apps: usada apenas para manter a tela invertida em 180° (o app nunca lê o conteúdo da tela).
  > • Notificações: exibe o atalho rápido para desativar o serviço.

---

## 4. Formulários obrigatórios na Play Console

### Segurança dos dados (Data Safety)
- **Seu app coleta ou compartilha algum dos tipos de dados obrigatórios do usuário?** → **Não**
- O app não solicita permissão `INTERNET`, não possui SDKs de terceiros de analytics/anúncios e não armazena dados pessoais.

### Permissões de Serviço em Primeiro Plano (`FOREGROUND_SERVICE_SPECIAL_USE`)
Em **Conteúdo do app → Permissões de serviço em primeiro plano**, selecione `specialUse` e informe:

> **Justificativa (em inglês ou português):**
> Flip 180 allows users to manually lock their device screen into 180-degree reverse-portrait orientation across other apps (for example, while charging with the cable facing upward). None of the standard foreground service types (media, location, camera, connectedDevice, etc.) apply to a system-wide screen orientation overlay utility. The service only starts after explicit user interaction, displays a persistent notification with a one-tap "Disable" action, and stops immediately when disabled by the user.

> **Dica de aprovação:** a Google Play pede um **vídeo curto (15–30s)** gravado na tela do celular mostrando: (1) abrir o Flip 180, (2) conceder a permissão de sobreposição, (3) tocar em "Ativar rotação 180°", (4) a tela virando 180° e a notificação persistente aparecendo, e (5) tocar em "Desativar" na notificação restaurando a tela normal.

---

## 5. Recursos gráficos inclusos (`play-store-assets/`)

- `play-store-assets/icon-512x512.png` — Ícone de alta resolução (512×512 px, PNG).
- `play-store-assets/feature-graphic-1024x500.png` — Gráfico de recursos (1024×500 px, PNG).
- **Capturas de tela (Screenshots):** tire pelo menos 2 prints no seu celular (tela inicial desativado + tela ativo/notificação) em proporção vertical 9:16 e envie na Play Console.

---

## 6. Lembrete sobre conta pessoal na Play Console

Para contas pessoais criadas após novembro de 2023, o Google exige um **teste fechado com pelo menos 12 testadores por 14 dias consecutivos** antes de liberar a publicação em Produção.
