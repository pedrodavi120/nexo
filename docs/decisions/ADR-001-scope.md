# ADR-001: Começar por um quality gate local e limitado

- **Status:** Aceita
- **Data:** 2026-12-18

## Contexto

Dados tabulares usados em pesquisa podem falhar por problemas simples de estrutura antes de uma análise. Logs de validação também podem vazar dados de participantes se incluírem a célula inválida. A primeira versão precisa provar parsing e regras reproduzíveis sem fingir validar significado clínico.

## Decisão

Construir uma CLI Java 17 local que valida um perfil CSV próprio. Relatórios mostram somente o identificador do perfil, contagens, linha física e código da regra. A entrada não é modificada e não há serviço de rede.

## Alternativas consideradas

### Aplicação web com Spring Boot e banco

- **Vantagem:** interface e histórico multiusuário.
- **Desvantagem:** cria superfície de rede, autenticação, retenção e governança antes de haver um fluxo que precise disso.
- **Decisão:** rejeitada para o primeiro corte; CLI local é suficiente.

### Pipeline que interpreta medidas ou calcula risco

- **Vantagem:** poderia oferecer uma conclusão imediata.
- **Desvantagem:** exigiria semântica clínica, referência científica, validação de domínio e governança muito além de checagem estrutural.
- **Decisão:** fora do produto.

### Emitir conteúdo da célula que falhou

- **Vantagem:** facilita depuração pontual.
- **Desvantagem:** pode expor dado de saúde em terminal, CI e logs retidos.
- **Decisão:** rejeitada; issue contém regra e linha, nunca valor.

## Consequências

- A ferramenta é útil como etapa inicial de pipeline, não como aprovação do conjunto.
- O usuário deve manter os dados em um ambiente aprovado; `subject_key` e `record_key` continuam sensíveis.
- O conjunto de regras é deliberadamente pequeno, e a heurística de cabeçalho é incompleta.
- Perfil, parser e relatório são fronteiras separadas para permitir evolução sem confundir parsing com interpretação.
