# Arquitetura

## C4 nível 1 — Contexto

```mermaid
flowchart LR
    Researcher[Pesquisador] --> Nexo[Nexo]
    Dataset[(CSV local)] --> Nexo
    Nexo --> Summary[Resumo de validação local]
```

O pesquisador controla entrada e destino do relatório. Nexo não consulta servidor, banco de terminologia ou serviço de identidade.

## C4 nível 2 — Container

```mermaid
flowchart LR
    CSV[Arquivo CSV UTF-8] --> CLI[CLI Java 17]
    CLI --> Stdout[stdout: perfil, contagens e issues]
    CLI --> Stderr[stderr: mensagens genéricas]
```

Há um container executável: processo Java 17. O arquivo é aberto em modo de leitura; nenhum armazenamento de aplicação é criado.

## C4 nível 3 — Componentes

```mermaid
flowchart LR
    CLI[Nexo] --> Reader[CsvRecordReader]
    Reader --> Validator[DatasetValidator]
    Validator --> Profile[ResearchCsvV1]
    Validator --> Report[ValidationReport]
    Report --> Output[Saída sem valores de células]
```

- `csv/CsvRecordReader`: parsing de registros, escapes, quebras de linha embutidas e linha física.
- `validation/ResearchCsvV1`: normalização do cabeçalho, colunas e heurística de identificadores.
- `validation/DatasetValidator`: valida estrutura, chaves, timestamp e campos obrigatórios.
- `validation/ValidationReport`: perfil aplicado, contagem e issues imutáveis com linha e código.
- `Nexo`: argumentos, códigos de saída e saída de terminal.

Não há nível 4 de código separado: os trechos críticos do parser são exercitados diretamente por testes unitários e descritos em `docs/csv-format.md`.

## Fluxo e invariantes

1. A CLI abre o arquivo como UTF-8 e cria o leitor CSV.
2. O cabeçalho é normalizado e verificado. Cabeçalho suspeito interrompe antes de ler registros.
3. Registros são lidos um por vez; linhas com quantidade errada de colunas recebem issue e não são indexadas.
4. O relatório retorna `profile`, quantidade de registros processados e issues contendo somente linha e regra.
5. O processo retorna `0` sem issues, `1` com issues e `2` para erro de uso ou leitura.

Invariantes de segurança: saída sem valores; `record_key` e `subject_key` tratados como sensíveis; nenhuma escrita ou chamada de rede; regras mecânicas sem interpretação clínica.

## Complexidade e limite de escala

O parser não materializa o arquivo inteiro. O validador guarda `record_key` para detectar duplicatas e acumula issues até o final; portanto o consumo de memória é O(chaves únicas + issues + maior registro). Nexo atende conjuntos locais moderados, mas ainda não oferece memória limitada, armazenamento externo ou limite configurável de issues. O roadmap trata isso antes de declarar suporte a arquivos muito grandes.

## Evolução

Os perfis ficam separados do parser para permitir contratos versionados. Um adaptador FHIR/OMOP futuro deve fixar uma versão, usar biblioteca de conformidade mantida e relatar somente as regras do perfil declarado; não deve transformar o perfil CSV próprio em uma alegação de compatibilidade.
