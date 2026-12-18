<p align="center">
  <img src="assets/logo-horizontal.png" alt="Nexo" width="190">
</p>

<p align="center"><strong>Um quality gate local para dados de pesquisa em saúde.</strong></p>

<p align="center">
  <img src="assets/cover.png" alt="Registros de pesquisa conectados por marcas de validação">
</p>

Nexo é uma ferramenta em Java para validar a estrutura e a integridade básica de arquivos tabulares usados em pesquisa clínica. Ela lê um perfil CSV documentado, transmite erros por códigos estáveis e linhas físicas do arquivo e evita imprimir valores da fonte.

> **Estado:** protótipo funcional em desenvolvimento inicial. O perfil atual é próprio do Nexo; ele não declara compatibilidade com FHIR ou OMOP e não prova anonimização, validade clínica ou conformidade regulatória.

## Problema e limite

Erros simples de estrutura e consistência atrasam análises e são difíceis de reproduzir quando cada projeto escreve um validador diferente. Nexo centraliza um conjunto pequeno de regras determinísticas que pode rodar antes da análise, localmente e sem alterar a fonte.

Nexo não interpreta valores clínicos, calcula risco, recomenda cuidado ou decide elegibilidade. A validação estrutural é uma etapa de engenharia de dados, não uma aprovação ética ou clínica.

## O que funciona hoje

- Valida o perfil versionado `nexo-research-csv/1`.
- Faz parsing streaming de CSV UTF-8 com aspas, campos com vírgulas, aspas escapadas e quebras de linha embutidas.
- Verifica cabeçalhos obrigatórios, colunas duplicadas/vazias e nomes que podem indicar identificadores diretos.
- Verifica chaves pseudônimas vazias/duplicadas, timestamp com fuso, código conceitual e valor não vazio.
- Relata somente contagem, código da regra e linha; não relata valores de célula.
- Roda com Java 17 e biblioteca padrão, sem serviço externo nem dependências de runtime.

## Início rápido

Requisitos: JDK 17 ou superior, com `javac` e `java` no `PATH`.

### Linux e macOS

```sh
sh scripts/run.sh validate caminho/para/dados.csv
sh scripts/check.sh
```

### Windows PowerShell

```powershell
.\scripts\run.ps1 validate .\caminho\para\dados.csv
.\scripts\check.ps1
```

O comando não escreve no CSV nem faz chamadas de rede. O perfil completo, as regras e os códigos de saída estão em [perfil CSV v1](docs/profile-v1.md) e [referência da CLI](docs/cli.md).

## Contrato de entrada

O cabeçalho requer as colunas abaixo. O parser aceita colunas adicionais se não houver duplicatas ou nomes suspeitos.

```text
record_key,subject_key,observed_at,concept_code,value,unit
```

`record_key` e `subject_key` devem ser chaves pseudônimas. Elas ainda podem ser dados pessoais e devem ser tratadas como sensíveis. O cabeçalho pode conter um BOM UTF-8; nomes são aparados e comparados sem distinção entre maiúsculas e minúsculas.

## Privacidade e uso

Nexo é local e somente leitura. Relatórios não incluem valores, chaves, caminho do arquivo nem trechos da linha inválida. Uma heurística de nomes de coluna interrompe a validação quando encontra campos suspeitos; ela não inspeciona o conteúdo e não prova que uma tabela foi desidentificada.

Use somente arquivos que você tem autorização para processar, nos ambientes aprovados pelo responsável pelos dados e pela pesquisa. Não coloque dados reais, identificadores ou resultados clínicos em issues, testes, documentação ou screenshots. Veja [modelo de privacidade](docs/privacy.md).

## Documentação

- [Perfil, regras e semântica](docs/profile-v1.md)
- [Formato CSV aceito](docs/csv-format.md)
- [CLI e códigos de saída](docs/cli.md)
- [Privacidade e limites](docs/privacy.md)
- [Arquitetura](docs/architecture.md)
- [Padrões e não conformidades](docs/standards.md)
- [ADR-001: validador local e limitado](docs/decisions/ADR-001-scope.md)
- [ADR-002: contrato de perfil versionado](docs/decisions/ADR-002-profile-contract.md)
- [Roadmap](ROADMAP.md)
- [Histórico de mudanças](CHANGELOG.md)

## Desenvolvimento

```sh
sh scripts/check.sh
```

Os testes geram valores sintéticos em tempo de execução e ficam em `src/test/java`. Não adicione arquivos de pacientes ou participantes. Consulte [CONTRIBUTING](CONTRIBUTING.md), [AGENTS.md](AGENTS.md) e [SECURITY](SECURITY.md).

## Licença

MIT. Veja [LICENSE](LICENSE).
