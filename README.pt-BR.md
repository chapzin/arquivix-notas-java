# arquivix-notas (Java)

**SDK em Java (17+, java.net.http e Jackson) para a API do [Arquivix Notas](https://notas.arquivix.com).** Cadastre empresas, calcule impostos, emita notas, acompanhe por webhook e baixe PDF e XML. English: [README.md](README.md).

Situação: a NFS-e está em produção. NF-e, NFC-e e CT-e funcionam por enquanto só em homologação (teste); a produção vem em breve. Regimes: MEI e Simples Nacional.

Contrato: OpenAPI 0.4.0, 129 operações, cópia em [`src/test/resources/openapi.json`](src/test/resources/openapi.json). Toda operação tem método, e o teste de cobertura confere. A lista completa de recursos e métodos está no [README.md](README.md).

## Instalação

```xml
<dependency>
  <groupId>com.arquivix.notas</groupId>
  <artifactId>arquivix-notas</artifactId>
  <version>0.4.0</version>
</dependency>
```

## Primeiros passos

Comece com uma chave `arquivix_test_...`: as notas emitidas com ela não têm valor fiscal.

```java
Arquivix arquivix = Arquivix.builder().build(); // lê ARQUIVIX_API_KEY

switch (arquivix.companies().list(10, null).join()) {
    case Result.Ok<Paginated<Company>> ok -> System.out.println(ok.data().data().size());
    case Result.Err<Paginated<Company>> err -> System.err.println(err.error().code());
}
```

## Faturamento do ano e limite do MEI

```java
RevenueSummary resumo = arquivix.companies().revenueSummary(empresaId, 2026).join() instanceof Result.Ok<RevenueSummary> ok ? ok.data() : null;
// resumo.faturadoAno(), resumo.limiteVigente(), resumo.percentualUsado(),
// resumo.faixa() ("ok", "atencao", "passou" ou null), resumo.porMes() (12 meses)
```

Soma as NFS-e autorizadas do ano pela data de competência e compara com o limite do regime. Sem o ano, usa o ano corrente. `faixa` vale `ok`, `atencao` (a partir de 80% do limite), `passou` ou nulo quando não há limite.

## NF-e, NFC-e e CT-e (homologação)

```java
arquivix.companies().getNfeSettings(empresaId, "sefaz");
arquivix.invoices().validate(corpoNfe, true);          // simulação, nada é emitido
arquivix.invoices().createNfe(corpoNfe, "pedido-1");
arquivix.invoices().numberGaps("nfe", empresaId);
arquivix.cte().readiness(empresaId);
```

Uma chave de produção recebe `NFE_PRODUCTION_DISABLED` enquanto a produção não for liberada.

## Sugestão de código de serviço (prévia)

`serviceCodes().suggest` segue a rota `GET /service-codes/suggest`, que ainda não está no contrato publicado; até entrar, a API pode responder `404`.

```java
ServiceCodeSuggestion s = ((Result.Ok<ServiceCodeSuggestion>) arquivix.serviceCodes()
        .suggest("criação de sites", empresaId).join()).data();
// s.candidatos().get(0).cTribNac(), descricao(), confianca(); s.avisoMei() para empresa MEI
```
