# Perfil `nexo-research-csv/1`

Este perfil valida estrutura e campos mínimos para um arquivo tabular de pesquisa. Ele não é um modelo clínico, não corresponde a FHIR/OMOP e não define códigos ou unidades aceitos.

## Cabeçalho

```text
record_key,subject_key,observed_at,concept_code,value,unit
```

| Coluna | Obrigatória | Regra atual |
| --- | --- | --- |
| `record_key` | Sim | Não vazio e único dentro do arquivo; ainda tratado como sensível |
| `subject_key` | Sim | Não vazio; pseudonímia não é anonimização |
| `observed_at` | Sim | Data/hora ISO-8601 com offset ou `Z` |
| `concept_code` | Sim | Não vazio; sistema de códigos não é verificado |
| `value` | Sim | Não vazio; tipo, faixa e significado não são verificados |
| `unit` | Sim | A coluna deve existir; valor vazio é permitido |

Colunas extras são permitidas, mas nomes suspeitos de identificadores diretos fazem o perfil parar antes de ler os registros. Colunas extras não são avaliadas por conteúdo.

## Normalização do cabeçalho

O perfil remove espaços ao redor e compara sem diferenciar maiúsculas/minúsculas. Um BOM UTF-8 no primeiro nome é removido. Colunas vazias e duplicadas são inválidas.

## Regras e códigos

| Regra | Quando aparece |
| --- | --- |
| `EMPTY_FILE` | Arquivo sem cabeçalho |
| `EMPTY_COLUMN_NAME` | Nome de coluna vazio |
| `DUPLICATE_COLUMN` | Cabeçalho repetido após normalização |
| `MISSING_COLUMN_*` | Coluna obrigatória ausente; o sufixo identifica a coluna |
| `SUSPECTED_IDENTIFIER_COLUMN` | Nome corresponde à heurística de campos identificadores |
| `COLUMN_COUNT_MISMATCH` | Registro não tem o mesmo número de campos do cabeçalho |
| `CSV_SYNTAX_INVALID` | Aspas ou delimitadores não formam um registro válido |
| `RECORD_KEY_REQUIRED` | `record_key` vazio |
| `DUPLICATE_RECORD_KEY` | `record_key` repetido no arquivo |
| `SUBJECT_KEY_REQUIRED` | `subject_key` vazio |
| `OBSERVED_AT_INVALID` | Timestamp não parseia como ISO-8601 com fuso |
| `CONCEPT_CODE_REQUIRED` | `concept_code` vazio |
| `VALUE_REQUIRED` | `value` vazio |

Cada issue contém a linha física inicial do registro e um código. Registros multilinha são associados à linha em que começam.

## Interpretação

Um arquivo sem issues passou apenas estas regras mecânicas. Isso não valida a origem, consentimento, completude, escala, unidade, codificação clínica, distribuição, viés, anonimização ou adequação do conjunto à pergunta de pesquisa. Não use um resultado Nexo como autorização para compartilhar dados.
