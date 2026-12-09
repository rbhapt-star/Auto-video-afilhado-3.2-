# Auto Vídeo

Projeto Android inicial para o aplicativo **Auto Vídeo**, com interface em português e fluxo-base:
1. Importar/colar link de produto.
2. Preparar roteiro automático de demonstração.
3. Editar roteiro e legendas, selecionar voz/avatar.
4. Visualizar o texto e compartilhar pelo menu do Android.
5. Preservar o roteiro original para restauração.

## Estado desta versão
Este ZIP é um **protótipo compilável da interface e do fluxo**, não um gerador completo de vídeos por IA. O botão de geração cria um roteiro local demonstrativo. Ainda não estão implementados:
- extração real de catálogo/imagens dos links Shopee e Mercado Livre;
- modelos de IA para análise do produto e roteiro fundamentado nos dados reais;
- síntese de voz, sincronização labial ou avatares;
- montagem/renderização de MP4 e efeitos;
- publicação direta nas plataformas.

Essas partes exigem serviços/modelos, permissões, chaves de API e integração de renderização. Não coloque chaves secretas dentro do APK. A publicação em redes deve usar APIs oficiais quando disponíveis ou o compartilhamento/exportação padrão do Android.

## Como compilar no GitHub pelo celular
1. Crie um repositório novo no GitHub.
2. Envie **todo o conteúdo deste ZIP** para a raiz do repositório.
3. Abra a aba **Actions** e aguarde o workflow `Build APK` terminar.
4. Entre na execução concluída e baixe o artefato `AutoVideo-debug-apk`.
5. Extraia o arquivo e instale `app-debug.apk` no Xiaomi. Se o Android pedir, permita instalação para o app usado para baixar o APK.

## Requisitos
- Android Studio/Gradle: Android Gradle Plugin 8.7.3, Gradle 8.9, JDK 17.
- `minSdk 23`, `targetSdk 35`.
- Pacote: `com.compraclique.autovideo`.

## Próxima etapa técnica
Conectar um backend de IA modular: importador de produto, validação de atributos e mídia, gerador de roteiro com fatos verificados, TTS, biblioteca de avatares autorizados e compositor MP4. A edição deve preservar a versão original e gerar uma nova versão derivada.
