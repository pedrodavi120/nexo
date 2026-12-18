<p align="center"><img src="assets/logo-horizontal.png" alt="Nexo" width="240"></p>

<p align="center"><strong>Revise o impacto de mudanças no Data Dictionary antes do upload.</strong></p>

Nexo é uma ferramenta Java local para comparar duas versões de um Data Dictionary exportado pelo REDCap. Ela sinaliza remoções de campos e alterações de metadados que podem mudar o significado, a entrada ou a interpretação dos dados. Pesquisadores, data managers e equipes de integração podem colocar a revisão no fluxo de pull request ou CI.

Nexo não se conecta ao REDCap, não vê registros existentes e não aplica mudanças. Um bloqueio significa “pare e revise o impacto”; não significa que dados foram comprovadamente perdidos.

## Em 30 segundos

Requer JDK 17+ com `javac` e `java` no `PATH`.

```powershell
.\scripts\run.ps1 dictionary diff .\current.csv .\proposed.csv --format json
```

Linux e macOS:

```sh
sh scripts/run.sh dictionary diff current.csv proposed.csv --format json
```

Para executar o diff em pipeline, compile/build a aplicação e escolha o limiar de falha:

```sh
nexo dictionary diff current.csv proposed.csv --format sarif --fail-on review
```

`--fail-on review` (padrão) retorna `1` quando encontra mudança que exige revisão; `--fail-on blocker` retorna `1` somente para mudanças bloqueantes; `--fail-on none` nunca falha por achado. Erro de sintaxe ou uso retorna `2`.

## O que é comparado

- Campos removidos: `blocker`, pois valores existentes podem ficar órfãos ou ser descartados após implantação.
- Mudanças de identificador de registro: `blocker`.
- Tipo, rótulo, opções/cálculo, lógica condicional, validações e demais metadados alterados: `review`.
- Campos adicionados: `info`.

O formato de entrada é o CSV padrão de 18 colunas do REDCap Data Dictionary. A saída omite os valores de células e rótulos, inclui código estável, severidade, nome da variável e orientação resumida. `human`, `json` e `sarif` são aceitos em `--format`.

## Limites de confiança

O Nexo analisa apenas definições de esquema. Não lê CSV de registros, valores de participantes, configurações do projeto nem estado do servidor. Não conhece se um campo removido contém dados, se uma alteração é segura em determinado projeto, nem interpreta completamente a gramática de Branching Logic. O Data Manager deve conferir os achados com o projeto, a documentação e o plano de migração antes de importar o dicionário.

O Nexo complementa as ferramentas de diff/lint existentes ao oferecer um quality gate Java e saídas orientadas a automação. A hipótese de que esse fluxo resolve uma lacuna real ainda precisa de validação com data managers; o projeto não afirma que não existam ferramentas comparáveis.

## Documentação

- [CLI, saída e códigos de saída](docs/cli.md)
- [Formato REDCap Data Dictionary](docs/dictionary-format.md)
- [Semântica e severidades](docs/change-rules.md)
- [Privacidade e limites](docs/privacy.md)
- [Arquitetura](docs/architecture.md)
- [Glossário](docs/glossary.md)
- [Padrões e referências](docs/standards.md)
- [ADR-001: ferramenta local e somente leitura](docs/decisions/ADR-001-scope.md)
- [Roadmap](ROADMAP.md) · [Changelog](CHANGELOG.md) · [Contribuição](CONTRIBUTING.md)

## Desenvolvimento

PowerShell:

```powershell
.\scripts\check.ps1
```

Linux/macOS:

```sh
sh scripts/check.sh
```

Os testes usam Data Dictionaries artificiais gerados em código em `src/test/java`. Não adicione exportações reais, dados de participantes ou identificadores ao repositório. Consulte [AGENTS.md](AGENTS.md) e [SECURITY.md](SECURITY.md).

## Licença

MIT. Veja [LICENSE](LICENSE).
