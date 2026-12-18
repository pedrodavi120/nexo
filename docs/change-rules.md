# Regras de impacto

Nexo compara definições de esquema pelo nome de variável. Os achados são triagem de revisão, não previsão de impacto nos registros.

| Código | Severidade | Regra |
| --- | --- | --- |
| `FIELD_REMOVED` | `blocker` | Campo da versão atual não existe na proposta |
| `RECORD_ID_CHANGED` | `blocker` | Primeiro campo do dicionário mudou |
| `FIELD_TYPE_CHANGED` | `review` | Tipo de campo mudou |
| `FIELD_OPTIONS_CHANGED` | `review` | Opções, cálculo ou rótulos de slider mudaram |
| `BRANCHING_LOGIC_CHANGED` | `review` | Texto de branching logic mudou |
| `FIELD_LABEL_CHANGED` | `review` | Rótulo do campo mudou |
| `VALIDATION_CHANGED` | `review` | Tipo ou limite de validação mudou |
| `FIELD_METADATA_CHANGED` | `review` | Outro metadado do campo mudou |
| `FIELD_ADDED` | `info` | Campo novo presente na proposta |

Uma remoção é bloqueante porque pode deixar dados preexistentes inacessíveis ou provocar perda em determinadas rotas de atualização. O Nexo não inspeciona instâncias do projeto, portanto não afirma que o campo contém valores ou que haverá perda.

Alterações semânticas são `review` por padrão: mudança em um rótulo, opção ou lógica pode alterar interpretação ou elegibilidade analítica, mas o efeito depende do estudo. Campo adicionado é informativo e pode exigir adaptação de exportações e análises.

Os códigos fazem parte do contrato JSON versionado `/1`. Novas regras devem documentar motivação, falso positivo esperado e efeito sobre `--fail-on`.
