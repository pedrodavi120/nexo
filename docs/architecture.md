# Arquitetura

## Contexto e fluxo

```mermaid
flowchart LR
    Manager[Data manager / pesquisador] --> CLI[Nexo CLI Java 17]
    Before[Data Dictionary atual] --> Reader[CsvRecordReader + reader de esquema]
    After[Data Dictionary proposto] --> Reader
    Reader --> Compare[Comparação por variável]
    Compare --> Report[Achados determinísticos]
    Report --> Human[Texto / JSON / SARIF]
```

Não há servidor, conexão com REDCap, banco, dependência de terceiros ou escrita de arquivos. Os caminhos dos dois CSVs são abertos localmente em leitura.

## Componentes

- `csv/CsvRecordReader`: streaming de registros CSV com quoting, aspas escapadas e linhas embutidas.
- `dictionary/RedcapDictionaryReader`: confirma os cabeçalhos e forma dos 18 campos; não retém a posição original ou o conteúdo da linha nos erros.
- `dictionary/RedcapDictionary`: indexa definições por nome de variável e compara atributos semânticos documentados.
- `dictionary/DictionaryChange`: achado imutável com código, severidade, variável e resumo sem texto sensível do esquema.
- `Nexo`: argumentos, limiar de falha e renderização human/JSON/SARIF.

## Invariantes

1. CSV fonte nunca é alterado.
2. Nenhuma chamada de rede é feita.
3. Mensagens de diagnóstico não imprimem conteúdo de campos.
4. Achados são determinísticos: os campos atuais aparecem na ordem da versão base; adições seguem a ordem da proposta.
5. Remoções são bloqueadoras como medida conservadora; só a revisão humana no contexto do projeto pode decidir ação.

## Memória e limites

O parsing é streaming por registro, mas a comparação guarda todos os campos de ambas as versões em memória: O(número de campos × largura total do esquema). Data Dictionaries normalmente são metadados pequenos comparados aos dados de participantes; o Nexo não lê esses dados. Não há limite de tamanho configurável neste corte.

O comparador cobre os atributos estruturais documentados em [change-rules.md](change-rules.md), não a gramática completa de REDCap nem efeitos de implantação. Não é garantia de migração segura ou validação do servidor.
