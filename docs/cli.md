# Referência da CLI

## Comando

```text
nexo validate <dataset.csv>
```

Valida o arquivo com o perfil `nexo-research-csv/1`. O arquivo é aberto em modo somente leitura. A aplicação não modifica o CSV.

## Saída

`stdout` usa linhas `chave=valor`: perfil aplicado, registros processados, número de issues e uma linha `line=... rule=...` por issue. Nenhum valor de célula, chave ou caminho do arquivo é impresso. Mensagem de erro de I/O é genérica para não expor caminho local.

As linhas são números físicos do arquivo. Para registros CSV com quebras de linha embutidas, é mostrada a linha física inicial.

## Códigos de saída

| Código | Significado |
| --- | --- |
| `0` | Arquivo legível e sem issues no perfil aplicado |
| `1` | Uma ou mais issues de sintaxe, cabeçalho ou conteúdo |
| `2` | Argumentos inválidos, caminho inválido ou erro de leitura |

## Entrada inválida

Um cabeçalho com campos suspeitos interrompe o processamento do corpo. Erro de parsing CSV vira `CSV_SYNTAX_INVALID`. Falhas de sistema de arquivos não reproduzem o caminho nem a mensagem da exceção no terminal.
