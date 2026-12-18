# Referência da CLI

## Comando

```text
nexo dictionary diff <current.csv> <proposed.csv> [--format human|json|sarif] [--fail-on none|review|blocker]
```

Compara duas exportações do REDCap Data Dictionary em modo somente leitura. Padrão: `--format human --fail-on review`.

## Saídas

- `human`: uma linha por achado, severidade e nome do campo; resumo no final.
- `json`: objeto com `schema: nexo-redcap-dictionary-diff/1` e array `changes`.
- `sarif`: SARIF 2.1.0 para consumo por scanners e ferramentas de revisão.

Cada achado tem `code`, `severity` (`blocker`, `review`, `info`), `field` e `summary`. Nenhum valor de célula, rótulo, lógica ou opção do dicionário é emitido.

## Limiares de falha

| Valor | Código de saída `1` quando… |
| --- | --- |
| `none` | Nunca por achados |
| `review` | Existe `review` ou `blocker` (padrão) |
| `blocker` | Existe `blocker` |

`0` significa que o comando foi executado e não cruzou o limiar. `2` indica uso inválido, CSV malformado, arquivo ilegível ou estrutura fora do formato documentado. Erros estruturais usam mensagem genérica em `stderr`; conteúdo de células nunca é impresso.

## Exemplos

```sh
nexo dictionary diff current.csv proposed.csv
nexo dictionary diff current.csv proposed.csv --format json --fail-on blocker
nexo dictionary diff current.csv proposed.csv --format sarif --fail-on review
```

Arquivos de dicionário ainda podem carregar nomes de campos sensíveis ao contexto do estudo. Reveja artefatos e logs antes de compartilhá-los publicamente. No PowerShell, o wrapper local é `scripts/run.ps1`; no Linux/macOS, `scripts/run.sh`.
