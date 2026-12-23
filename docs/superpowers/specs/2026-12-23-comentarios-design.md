# Comentários de capítulo — design

Status: aguardando aprovação (2026-12-23)

## Intenção
Ler, dentro do app, o que os leitores comentaram no site da fonte sobre o capítulo.
Pedido do usuário: funcionar "que nem quando ele puxa o mangá ou novel", ou seja, a fonte
busca os dados e o app desenha a tela.

## Objetivos
- Funciona no leitor de mangá e no de novel.
- Extensões Kotlin e plugins JS (LNReader) podem fornecer comentários.
- Extensões antigas continuam funcionando sem mudança.

## Fora do escopo desta versão
- Escrever, curtir ou responder; login; comentários da obra inteira.
- Salvar comentários para ler offline.
- Disqus e outros sistemas carregados por JavaScript.

## Abordagens
- A. Mostrar o site num painel: cobre muitos sites, mas com o visual do site.
- **B. A fonte puxa e o app mostra (escolhida pelo usuário)**: visual nativo; exige suporte por site.
- C. A agora e B depois: descartada, porque o usuário quer o nativo.

## O que o usuário vê
- Botão "Comentários" no leitor: na barra personalizável das novels (ligado por padrão) e na
  barra inferior do leitor de mangá.
- Painel que sobe de baixo com autor, data, texto, curtidas (se houver) e respostas recuadas.
- Spoilers marcados pela fonte ficam escondidos até o toque.
- Só busca quando o painel abre. Carrega mais ao chegar no fim da lista.
- Estados: carregando; nenhum comentário; erro com "Tentar de novo" e "Abrir no navegador".
- O botão só aparece se a fonte suporta comentários (inclui a leitura padrão abaixo).

## Como funciona (decisões minhas, a revisar)
1. **Contrato em `Source`** (`source-api`), com valores padrão, no mesmo modelo de `fetchPageText`:
   `supportsComments = false` e `getChapterComments(chapter, page): CommentsPage`.
   `CommentsPage(comments, hasNextPage)`; `SComment(id, author, avatarUrl, date, content, likes, isSpoiler, replies)`.
2. **Plugins JS**: função opcional `plugin.parseComments(chapterPath, page)`, detectada com `typeof`,
   como já é feito com `parsePage`. Devolve o mesmo formato em JSON.
3. **Leitura padrão para WordPress**: se a fonte não implementa comentários, o app baixa a página do
   capítulo e procura a lista de comentários padrão do WordPress. Sem isso nada apareceria no
   lançamento, porque nenhuma extensão atual fornece comentários. Se não achar, mostra
   "Esta fonte ainda não tem comentários" e "Abrir no navegador".
4. O HTML dos comentários é limpo antes de exibir: sem scripts; links abrem no navegador.
5. Cache em memória por capítulo enquanto o leitor está aberto.

## Testes
- Leitor de WordPress: respostas aninhadas, paginação, datas, página sem comentários.
- JSON dos plugins JS: completo, campos faltando, função ausente.
- Fonte antiga sem os métodos novos continua funcionando.

## Deixado para quem implementar
Nomes finais, ícone, textos em i18n e ajuste visual.
