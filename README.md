# AutoVídeo 7.7 Backend

Este pacote cria uma API HTTPS para receber uma foto e devolver um MP4 vertical 9:16.
**Importante:** esta primeira versão faz montagem automatizada com FFmpeg (zoom suave e textos). Ela NÃO cria movimento generativo real por IA. Para isso será necessário integrar um provedor/modelo de vídeo por IA e configurar uma chave/API, que pode ter custos.

## Publicar no Render pelo celular

1. Extraia este ZIP.
2. Envie os arquivos e a pasta para um repositório GitHub novo, por exemplo `autovideo-77-backend`.
3. No Render, toque em **New + > Web Service** e conecte esse repositório.
4. Selecione runtime **Docker**. O arquivo `render.yaml` também descreve o serviço.
5. Publique. O Render fornecerá um endereço como `https://nome-do-servico.onrender.com`.
6. Teste abrindo `https://SEU-ENDERECO/health`. Deve aparecer `{"ok":true,...}`.
7. Coloque a URL base no campo HTTPS do aplicativo somente depois do teste.

## API

- `GET /health`: verifica se o servidor está ativo.
- `POST /generate`: campos multipart:
  - `photo`: arquivo JPG, PNG ou WEBP
  - `product_name`: opcional
  - `price`: opcional
  - `duration`: inteiro entre 5 e 30 segundos

A resposta é um arquivo MP4. A tela do aplicativo precisa enviar esses campos para `/generate` e tratar a resposta como vídeo.

## Limitações

- O plano gratuito pode dormir após inatividade e tem limites de CPU, memória e armazenamento temporário.
- O armazenamento local do serviço pode ser temporário.
- Não envie fotos privadas ou dados sensíveis.
- Este servidor não substitui a integração de IA generativa.
