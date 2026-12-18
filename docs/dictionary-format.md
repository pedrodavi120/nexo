# Formato REDCap Data Dictionary

## Entrada aceita

Uma exportação CSV UTF-8 do Data Dictionary com 18 colunas, usando cabeçalhos longos da interface REDCap ou cabeçalhos curtos da API de metadados. O parser aceita aspas em estilo RFC 4180, vírgulas/aspas/quebras de linha embutidas em campos e BOM UTF-8. Cada linha de campo deve ter exatamente 18 colunas.

As colunas são, na ordem: nome da variável, formulário, cabeçalho de seção, tipo, rótulo, opções/cálculo/slider, nota, tipo de validação, mínimo, máximo, indicador de identificador, lógica condicional, obrigatório, alinhamento, número da pergunta, grupo de matriz, ranking da matriz e anotação.

O primeiro cabeçalho precisa corresponder a `Variable / Field Name` (ou `field_name` na exportação API), o segundo ao nome equivalente de `Form Name` e o quarto ao equivalente de `Field Type`; exige-se o total de 18 colunas. O primeiro campo é tratado como identificador de registro, conforme a convenção do REDCap. As variáveis seguem `[A-Za-z][A-Za-z0-9_]*` e são únicas sem distinção entre maiúsculas/minúsculas.

## O que o Nexo não valida

O parser confirma a estrutura necessária ao diff, não valida todas as regras internas do REDCap. Não avalia a sintaxe completa de Branching Logic, dependências entre campos, configurações do projeto, eventos longitudinais, surveys, módulos, customizations ou versão instalada do REDCap. Um CSV estruturalmente aceito pode ainda ser rejeitado pelo servidor.

## Privacidade

O leitor mantém os campos do esquema em memória para comparação. O relatório deliberadamente omite valores de células e textos de rótulos/opções/lógica. Nomes de variáveis são incluídos para permitir que o data manager encontre o item; nomes raros podem revelar detalhes do estudo e devem ser tratados com a política local.
