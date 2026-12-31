---
navigation:
  title: Crop Analyzer
  parent: index.md
  icon: crop_analyzer
  position: 45
item_ids:
  - crop_analyzer
since: "0.13.0"
since_sections:
  Soil: "0.25.0"
  Crops: "0.25.0"
  Genes: "0.25.0"
---

# Crop Analyzer

<RecipeFor id="crop_analyzer" />

The <ItemLink id="crop_analyzer" /> calculates what two plants give when you [breed](breeding.md) them.

## Choose the Parents

**Plants:** right-click two plants in <ItemLink id="crop_sticks" />, and then the crossed sticks where the child would grow. The
screen opens after the crossed sticks. They can be anywhere, not only between the two plants. While you hold the analyzer,
the parents are marked blue in the world and the crossed sticks green.

- Right-click a selected plant or the selected crossed sticks to deselect them. When the parents change, select the
  crossed sticks again.
- Right-click a third plant to start a new selection.
- Right-click into the air to open the screen again. Sneak and right-click into the air to clear the selection.

**Seeds:** right-click into the air and put seeds into the slots. You get them back when you close the screen. Seeds take
the place of selected plants, so you can also compare a plant with a seed.

## Results

At the top, the screen shows how long the crossed sticks need on average, and the **soil** of the child. At the
left are two tabs, **Genes** and **Crops**.

![The Crops tab of the Crop Analyzer, with the soil known](images/crop-analyzer-crops.png)

### Soil

The soil below the crossed sticks decides which crops the child can be. The analyzer knows it if you selected two plants
and the crossed sticks. Otherwise, and with seeds, the soil is unknown.

### Crops

The **Crops** tab lists every crop the child can be, with its chance. If the parents are good enough for a
[new crop](new-crops.md), it is in the list. Green bars are crops that neither parent is.

- **Soil known:** the chances are exact for that soil. Crops the parents could give, but that need another soil, are
  listed below with the soil they need.
- **Soil unknown:** the chances expect that every crop grows there, and each crop shows the soil it needs.

Scroll the list with the mouse wheel. Hover over a crop to see its soil.

### Genes

The **Genes** tab has a table with one line for each gene. Its columns:

- **The parents:** their two [alleles](genetics.md). The bright one takes effect. Climate and Trait are shown with their
  first letter.
- **Child:** the values that the child can have. The wider a value is, the more likely it is. Green is better than both
  parents, orange is worse than both, and gray is in between. For Climate and Trait, gray is the most likely value and
  yellow are the others.
- **Better:** the chance that the child is better than both parents.

Hover over the alleles of a parent to see them in full. Hover over the rest of the line to see which alleles the child can
get.

**Fertilizer**, at the top right, shows the chances for parents with enough [Nutrients](soil.md). It is on by itself if you selected two
plants that both have enough. You can switch it to compare. It does not fertilize the plants.

If a selected plant is infested by [weeds](weeds.md), the chances include the higher mutation chance of infested parents.

With only one parent, it shows the copy that you get from one parent.
