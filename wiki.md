# Recipe Syntax

## JSON

- `"type"`: always `"environmentalgenerators:generator"`.
- `"blocks"`: a list of input block IDs, such as `["minecraft:stone", "minecraft:dirt"]`. It must not be empty.
- `"tag"`: a single input block tag, written without `#`, such as `"minecraft:logs"`.
- Each recipe needs exactly one of `"blocks"` or `"tag"`.
- `"energy"`: the amount of FE generated every generation tick (max: 2147483647). The length of a generation tick is set by `generationTickRate` in `config/environmentalgenerators-server.toml`.
- `"decayChance"` (optional): the percent chance (0–100) that the block decays each generation tick. Defaults to `0`, meaning it never decays.
- `"becomes"` (optional): the blocks a decayed block can turn into. Each entry has a `"block"` and a `"weight"`. Weights are relative; JEI will display the actual chance in percent.
- `"onlyFluidSourceCounts"` (optional): if `false`, flowing fluids will also work as input. Defaults to `true`.

If several recipes match a block, recipes listing it in `"blocks"` take priority over tag recipes. Within the same kind, the one with the highest energy is used.

### Examples:

Stone generates 10 FE per generation tick.
Every generation tick, it has a 5% chance to decay.
When it decays, it turns into either Cobblestone (62.5% chance) or Gravel (37.5% chance).

```json
{
  "type": "environmentalgenerators:generator",
  "blocks": ["minecraft:stone"],
  "energy": 10,
  "decayChance": 5.0,
  "becomes": [
    { "block": "minecraft:cobblestone", "weight": 50 },
    { "block": "minecraft:gravel", "weight": 30 }
  ]
}
```

Blocks tagged `minecraft:logs` generates 250 FE per generation tick.
They never decay.

```json
{
  "type": "environmentalgenerators:generator",
  "tag": "minecraft:logs",
  "energy": 250
}
```

Water source blocks generate 20 FE per generation tick.
Every generation tick, they have a 10% chance to turn into Ice.
Flowing water counts.

```json
{
  "type": "environmentalgenerators:generator",
  "blocks": ["minecraft:water"],
  "energy": 20,
  "decayChance": 10.0,
  "becomes": [
    { "block": "minecraft:ice", "weight": 1 }
  ],
  "onlyFluidSourceCounts": false
}
```

# KubeJS Integration

## Remove all generator recipes not added by KubeJS

```javascript
ServerEvents.recipes(event => {
    event.remove({ type: 'environmentalgenerators:generator' });
});
```

## Add recipes

### The number passed to `generator()` is the energy per generation tick.

Stone generates 10 FE per generation tick.
Every generation tick, it has a 5% chance to decay.
When decayed, it turns into either Cobblestone (62.5% chance) or Gravel (37.5% chance).

```js
ServerEvents.recipes(event => {
  event.recipes.environmentalgenerators.generator(10)
    .blocks(['minecraft:stone'])
    .decayChance(5)
    .becomes([
      { "block": "minecraft:cobblestone", "weight": 50 },
      { "block": "minecraft:gravel", "weight": 30 }
    ])
})
```

Blocks tagged a `minecraft:logs` generates 250 FE per generation tick.
They never decay.

```js
ServerEvents.recipes(event => {
  event.recipes.environmentalgenerators.generator(250).tag('minecraft:leaves')
})
```

Water source blocks generate 20 FE per generation tick.
Every generation tick, they have a 10% chance to turn into Ice.
Flowing water counts.

```js
ServerEvents.recipes(event => {
  event.recipes.environmentalgenerators.generator(20)
    .blocks(['minecraft:water'])
    .decayChance(10)
    .becomes([{ block: 'minecraft:ice', weight: 1 }])
    .onlyFluidSourceCounts(false)
})
```

You can add `.id('path_here')` to change the generated recipe ID.