---
navigation:
  title: Genetics
  parent: index.md
  icon: minecraft:spider_eye
  position: 30
since: "0.3.0"
---

# Genetics

Two plants of the same kind are rarely equal. The difference is written in their genes.

## Genes

| Gene | Values | Effect |
| --- | --- | --- |
| Growth | 1 to 10 | Grows faster, but needs more Nutrients |
| Yield | 1 to 10 | More items per harvest, but needs more Nutrients |
| Fertility | 1 to 10 | Breeds faster |
| Resilience | 1 to 10 | Grows better without water |
| Climate | Cold, Temperate, Hot | No effect yet |
| Trait | None or a special property | Frugal: needs fewer Nutrients. Others: no effect yet |

Some new crops need parents with certain genes. See [Soil](soil.md) for water and Nutrients.

## Alleles

A plant has two alleles for each gene, one from each parent. Tooltips show the value that takes effect, and then both
alleles:

> Growth: 5 [5 | 9]

Alleles from 1 to 7 are **dominant**. Alleles from 8 to 10 are **recessive**.

| Alleles | Example | Result |
| --- | --- | --- |
| Both dominant | 4 and 6 | 6, the higher one |
| One of each | 5 and 9 | 5, the dominant one |
| Both recessive | 8 and 10 | 9, the average |

To get a value above 7, a plant needs two recessive alleles.

A recessive allele next to a dominant one is hidden, but the plant can still pass it on. So two plants that both show
Growth 5 can have a child with Growth 9.

Cold, Hot and all Traits show only if both alleles are the same.
