# Tema do projeto

## Identificação

* **Nome do projeto:** Sistema de Gerenciamento de Planos de Academia
* **Tema:** Cadastro e gerenciamento de planos de academia e suas modalidades
* **Objetivo em uma frase:** Desenvolver uma API para cadastrar, consultar e gerenciar planos de academia, organizados por modalidade, com informações de duração e mensalidade.

## Entidade de classificação

* **Nome no singular:** Modalidade
* **Nome no plural:** Modalidades
* **Exemplo 1:** Musculação
* **Exemplo 2:** Natação

## Entidade principal

* **Nome no singular:** Plano
* **Nome no plural:** Planos
* **Código único:** Código do plano
* **Descrição:** Plano oferecido pela academia, contendo sua modalidade, duração e valor da mensalidade.
* **Medida quantitativa:** Duração em meses
* **Valor monetário:** Mensalidade
* **Data relevante:** Não se aplica
* **Status:** Ativo ou Inativo

## Relacionamento

* **Uma classificação pode possuir vários:** Planos
* **Cada registro principal pertence a:** Uma Modalidade

## Três exemplos de registros

1. **Musculação | Plano Básico | PL001 | 1 mês | R$ 110,00**
2. **Musculação | Plano Anual | PL002 | 12 meses | R$ 1.080**
3. **Natação | Plano Mnesal| PL003 | 1 mês | R$ 120,00**
4. **Natação | Plano Trimestral | PL004 | 3 meses | R$ 300,00**

## Correspondência com suporteos2026

| Referência | Academia |
|---|---|
| `GrupoProduto` | `Modalidade` |
| `Produto` | `Plano` |
| `codigoBarras` / saldo / valor | `codigo` / `duracaoMeses` / `mensalidade` |
| `Cliente` | `Aluno` |
| `Colaborador` | `Instrutor` |
| `Venda` | `Matricula` |
| `Fornecedor` | `Fornecedor` (opcional) |
