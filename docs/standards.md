# Referências e interoperabilidade

## REDCap

O formato alvo é a exportação Data Dictionary documentada pelo REDCap, um arquivo de metadados do projeto. Nexo lê um CSV de 18 colunas e compara campos. Consulte o guia institucional de gerenciamento do REDCap da [University of Wisconsin–Madison](https://kb.wisc.edu/smph/informatics/118374), incluindo as notas sobre exclusão de campos e alterações de rótulos. Os efeitos finais dependem do projeto e da versão do servidor.

## Ferramentas relacionadas

- [redcap-data-dictionary-diff](https://github.com/mskcc/redcap-data-dictionary-diff): compara dicionários, gera saída orientada a planilha.
- [redcap-dictionary-merger](https://github.com/johnatorres226/redcap-dictionary-merger): trabalha na fusão de dicionários.
- [linkml-redcap](https://github.com/linkml/linkml-redcap): aproxima REDCap de modelos/esquemas LinkML.
- [DictVahti](https://vahtian.com/dictvahti/): linter de dicionário executado no navegador.

Nexo busca uma integração CLI Java com semântica explícita de change-impact e saída para CI. Isso é diferenciação pretendida, não prova de demanda nem uma afirmação de superioridade. Compare os projetos antes de escolher uma ferramenta para o seu fluxo.

## CSV

O parser suporta quoting compatível com padrões comuns descritos em [RFC 4180](https://www.rfc-editor.org/rfc/rfc4180/). O formato REDCap tem convenções próprias além de CSV genérico. Aceitar CSV estruturalmente não confirma que o servidor REDCap aceitará o arquivo.
