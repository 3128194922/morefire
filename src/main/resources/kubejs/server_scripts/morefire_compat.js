// MoreFire reference-fire compatibility.
// Every entry is optional: missing mods are skipped automatically.
function configureFire(id, callback) {
  if (!MoreFire.exists(id)) return
  callback(MoreFire.get(id))
}

configureFire('minecraft:fire', fire => {
  fire.setDefinitionColor(0xFF6A00)
    .setUseVanillaEntityFireAnimation(true)
    .setAutoEntityFireColor(true)
    .setBlockRainExtinguish(true)
    .setBlockWaterExtinguish(true)
    .setEntityRainExtinguish(true)
    .setEntityWaterExtinguish(true)
    .setDamage(1.0)
    .setFireTicks(160)
})

configureFire('minecraft:soul_fire', fire => {
  fire.setDefinitionColor(0x4CFFF2)
    .setAutoEntityFireColor(true)
    .setBlockRainExtinguish(false)
    .setBlockWaterExtinguish(false)
    .setEntityRainExtinguish(false)
    .setEntityWaterExtinguish(false)
    .setDamage(2.0)
    .setFireTicks(160)
})

configureFire('dungeonsdelight:living_fire', fire => {
  fire.setDefinitionColor(0x77FF62)
    .setAutoEntityFireColor(true)
    .setBlockRainExtinguish(false)
    .setBlockWaterExtinguish(false)
    .setEntityRainExtinguish(true)
    .setEntityWaterExtinguish(false)
    .setDamage(2.0)
    .addAttributeModifier({
      attribute: 'minecraft:generic.armor',
      uuid: 'morefire:living_fire_armor',
      operation: 'addition',
      amount: -4.0
    })
    .setFireTicks(160)
})

configureFire('endergetic:ender_fire', fire => {
  fire.setDefinitionColor(0xB15CFF)
    .setAutoEntityFireColor(true)
    .setBlockRainExtinguish(false)
    .setBlockWaterExtinguish(false)
    .setEntityRainExtinguish(false)
    .setEntityWaterExtinguish(false)
    .setDamage(3.0)
    .setFireTicks(200)
})

configureFire('netherexp:ancient_fire', fire => {
  fire.setDefinitionColor(0xFF4A20)
    .setAutoEntityFireColor(true)
    .setBlockRainExtinguish(false)
    .setBlockWaterExtinguish(false)
    .setEntityRainExtinguish(false)
    .setEntityWaterExtinguish(false)
    .setDamage(0.0)
    .setFireTicks(160)
})

configureFire('caverns_and_chasms:cupric_fire', fire => {
  fire.setDefinitionColor(0x4ED7CE)
    .setAutoEntityFireColor(true)
    .setBlockRainExtinguish(true)
    .setBlockWaterExtinguish(true)
    .setEntityRainExtinguish(true)
    .setEntityWaterExtinguish(true)
    .setDamage(0.5)
    .setFireTicks(160)
})
