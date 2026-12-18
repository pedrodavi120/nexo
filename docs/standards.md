# Padrões e interoperabilidade

## CSV

O parser implementa um subconjunto prático do formato de quoting documentado no [RFC 4180](https://www.rfc-editor.org/rfc/rfc4180/). O perfil `nexo-research-csv/1` é próprio do projeto e não é uma especificação de dados clínicos.

## FHIR e outros modelos clínicos

Nexo **não lê nem valida FHIR**. A [especificação HL7 FHIR](https://hl7.org/fhir/) é um padrão de troca de dados de saúde com versões e perfis diferentes; um futuro adaptador terá de selecionar e fixar a versão, implementar o perfil declarado e usar biblioteca de conformidade mantida. CSV com colunas de aparência clínica não é FHIR.

O mesmo princípio vale para OMOP CDM e vocabulários clínicos. Nenhuma compatibilidade será anunciada por semelhança de nomes. A integração precisa de uma versão declarada, casos de conformidade e documentação do subconjunto realmente suportado.
