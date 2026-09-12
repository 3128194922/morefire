# MoreFire

MoreFire automatically manages every registered `BaseFireBlock` subclass. Campfires, torches and lanterns are intentionally outside the scope.

## KubeJS

Copy the contents of `kubejs/server_scripts` into the instance KubeJS directory, or use them as reference scripts. KubeJS is optional at runtime.

```js
MoreFire.get('minecraft:fire')
  .setEntityFireColor('#FF6A00')
  .setAutoEntityFireColor(true)
  .setBlockWaterExtinguish(false)
  .setEntityWaterExtinguish(false)
  .setDamage(2.0)
  .setFireTicks(200)
```

Attribute modifiers use `addition`, `multiply_base` or `multiply_total`:

```js
MoreFire.get('minecraft:soul_fire').addAttributeModifier({
  attribute: 'minecraft:generic.movement_speed',
  uuid: 'morefire:soul_fire_slow',
  operation: 'multiply_total',
  amount: -0.2
})

MoreFire.get('minecraft:soul_fire').addDynamicAttributeModifier({
  attribute: 'minecraft:generic.attack_damage',
  uuid: 'morefire:soul_fire_damage',
  operation: 'addition',
  amount: event => Math.min(10, event.remainingFireTicks / 20)
})
```

The public entity API is:

```js
MoreFire.getBurningFire(entity)
MoreFire.getFireTime(entity)
MoreFire.getFireTime(entity, 'minecraft:fire')
MoreFire.setFireTime(entity, 'minecraft:soul_fire', 200)
MoreFire.addFireTime(entity, 'minecraft:soul_fire', 40)
MoreFire.clearFire(entity)
MoreFire.damage(entity, 'minecraft:soul_fire', 2.0)
```

## Events

`MoreFireEvents.damage` allows scripts to modify or cancel fire damage. `MoreFireEvents.fireReplace` fires when one managed fire tries to replace another managed fire on the same entity. Calling `event.cancel()` rejects the replacement.
